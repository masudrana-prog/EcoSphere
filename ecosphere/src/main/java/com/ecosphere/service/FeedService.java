package com.ecosphere.service;

import com.ecosphere.dto.PostView;
import com.ecosphere.entity.AppUser;
import com.ecosphere.entity.Post;
import com.ecosphere.entity.PostComment;
import com.ecosphere.entity.PostLike;
import com.ecosphere.repository.NotificationRepo;
import com.ecosphere.repository.PostCommentRepo;
import com.ecosphere.repository.PostLikeRepo;
import com.ecosphere.repository.PostRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.NoSuchElementException;
import java.util.Optional;

/** News feed: posts, likes, comments and shares. */
@Service @RequiredArgsConstructor
public class FeedService {
  private static final int PAGE_SIZE=10;
  private final PostRepo posts; private final PostLikeRepo likes; private final PostCommentRepo comments;
  private final NotificationService notifications; private final NotificationRepo notificationRepo; private final FileStorageService files;

  public Page<PostView> feed(AppUser me,int page){
    return posts.findAllByOrderByCreatedAtDescIdDesc(PageRequest.of(Math.max(page,0),PAGE_SIZE)).map(p->view(p,me));
  }
  public PostView one(Long id,AppUser me){ return view(get(id),me); }

  public Post create(AppUser me,String content,MultipartFile photo) throws IOException {
    String text=clean(content,2000);
    String image=files.storeImage(photo);
    if(text==null&&image==null) throw new IllegalArgumentException("Write something or add a photo.");
    Post p=new Post(); p.setAuthor(me); p.setContent(text); p.setImageUrl(image); return posts.save(p);
  }

  @Transactional
  public void toggleLike(Long id,AppUser me){
    Post p=get(id); Optional<PostLike> old=likes.findByPostAndUser(p,me);
    if(old.isPresent()){ likes.delete(old.get()); return; }
    PostLike l=new PostLike(); l.setPost(p); l.setUser(me); likes.save(l);
    tell(p,me,"New like",me.getName()+" liked your post.",true);
  }

  @Transactional
  public void comment(Long id,AppUser me,String body){
    String text=clean(body,1000);
    if(text==null) throw new IllegalArgumentException("Comment cannot be empty.");
    Post p=get(id); PostComment c=new PostComment(); c.setPost(p); c.setAuthor(me); c.setBody(text); comments.save(c);
    tell(p,me,"New comment",me.getName()+" commented on your post.",false);
  }

  @Transactional
  public Post share(Long id,AppUser me,String note){
    Post p=get(id);
    Post original=p.isRepost()?p.getSharedFrom():p;
    if(original==null) throw new IllegalArgumentException("The original post was deleted.");
    Post s=new Post(); s.setAuthor(me); s.setContent(clean(note,2000)); s.setRepost(true); s.setSharedFrom(original); posts.save(s);
    tell(original,me,"Post shared",me.getName()+" shared your post.",false);
    return s;
  }

  @Transactional
  public void deletePost(Long id,AppUser me){
    Post p=get(id); requireOwner(p.getAuthor(),me);
    for(Post s:posts.findBySharedFrom(p)) s.setSharedFrom(null);
    likes.deleteByPost(p); comments.deleteByPost(p); posts.delete(p);
  }

  /** Returns the id of the post the comment belonged to. */
  @Transactional
  public Long deleteComment(Long id,AppUser me){
    PostComment c=comments.findById(id).orElseThrow(()->new NoSuchElementException("Comment not found."));
    requireOwner(c.getAuthor(),me); Long postId=c.getPost().getId(); comments.delete(c); return postId;
  }

  private PostView view(Post p,AppUser me){
    return new PostView(p,likes.countByPost(p),likes.findByPostAndUser(p,me).isPresent(),posts.countBySharedFrom(p),comments.findByPostOrderByCreatedAtAscIdAsc(p));
  }
  private Post get(Long id){ return posts.findById(id).orElseThrow(()->new NoSuchElementException("Post not found.")); }
  private void requireOwner(AppUser owner,AppUser me){
    if(!owner.getId().equals(me.getId())&&!"ADMIN".equals(me.getRole())) throw new SecurityException("You cannot delete this.");
  }
  private static String clean(String s,int max){
    if(s==null||s.isBlank()) return null;
    String t=s.replace("\r\n","\n").trim();
    if(t.length()>max) throw new IllegalArgumentException("Please keep it under "+max+" characters.");
    return t;
  }
  /** Notify the post owner, never about their own action. */
  private void tell(Post p,AppUser me,String title,String message,boolean once){
    AppUser owner=p.getAuthor(); if(owner.getId().equals(me.getId())) return;
    String link="/feed/post/"+p.getId();
    // liking and unliking again must not flood the owner
    if(once&&notificationRepo.existsByRecipientAndTitleAndLinkAndSenderAndSeenFalse(owner,title,link,me.getName())) return;
    notifications.notify(owner,title,message,"INFO",link);
  }
}
