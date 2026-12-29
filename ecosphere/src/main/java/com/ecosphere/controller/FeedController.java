package com.ecosphere.controller;

import com.ecosphere.entity.AppUser;
import com.ecosphere.service.UserLookup;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.security.Principal;
import java.util.List;
import java.util.NoSuchElementException;

/** News feed, open to every logged-in role. */
@Controller @RequestMapping("/feed") @RequiredArgsConstructor
public class FeedController {
  private final FeedService feed; private final UserLookup lookup;
  private AppUser user(Principal p){ return lookup.byEmail(p.getName()); }

  @GetMapping String list(@RequestParam(defaultValue="0") int page,Principal p,Model m){
    var result=feed.feed(user(p),page);
    m.addAttribute("items",result.getContent()); m.addAttribute("page",result.getNumber()); m.addAttribute("hasNext",result.hasNext()); m.addAttribute("single",false); return "feed";
  }
  @GetMapping("/post/{id}") String one(@PathVariable Long id,Principal p,Model m,RedirectAttributes ra){
    try{ m.addAttribute("items",List.of(feed.one(id,user(p)))); }
    catch(NoSuchElementException e){ ra.addFlashAttribute("error",e.getMessage()); return "redirect:/feed"; }
    m.addAttribute("page",0); m.addAttribute("hasNext",false); m.addAttribute("single",true); return "feed";
  }
  @PostMapping String create(@RequestParam(required=false) String content,@RequestParam(required=false) MultipartFile photo,Principal p,RedirectAttributes ra) throws IOException {
    try{ feed.create(user(p),content,photo); ra.addFlashAttribute("success","Posted."); }catch(IllegalArgumentException e){ ra.addFlashAttribute("error",e.getMessage()); }
    return "redirect:/feed";
  }
  @PostMapping("/{id}/like") String like(@PathVariable Long id,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="false") boolean single,Principal p,RedirectAttributes ra){
    run(ra,()->feed.toggleLike(id,user(p))); return back(id,page,single);
  }
  @PostMapping("/{id}/comment") String comment(@PathVariable Long id,@RequestParam String body,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="false") boolean single,Principal p,RedirectAttributes ra){
    run(ra,()->feed.comment(id,user(p),body)); return back(id,page,single);
  }
  @PostMapping("/{id}/share") String share(@PathVariable Long id,@RequestParam(required=false) String note,Principal p,RedirectAttributes ra){
    run(ra,()->{ feed.share(id,user(p),note); ra.addFlashAttribute("success","Shared to the feed."); }); return "redirect:/feed";
  }
  @PostMapping("/{id}/delete") String delete(@PathVariable Long id,Principal p,RedirectAttributes ra){
    run(ra,()->{ feed.deletePost(id,user(p)); ra.addFlashAttribute("success","Post deleted."); }); return "redirect:/feed";
  }
  @PostMapping("/comment/{id}/delete") String deleteComment(@PathVariable Long id,@RequestParam Long postId,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="false") boolean single,Principal p,RedirectAttributes ra){
    run(ra,()->feed.deleteComment(id,user(p))); return back(postId,page,single);
  }

  private void run(RedirectAttributes ra,Runnable action){
    try{ action.run(); }
    catch(IllegalArgumentException|NoSuchElementException|SecurityException e){ ra.addFlashAttribute("error",e.getMessage()); }
    catch(org.springframework.dao.DataIntegrityViolationException e){ ra.addFlashAttribute("error","Please try again."); } // e.g. double-clicked Like
  }
  private static String back(Long id,int page,boolean single){ return single?"redirect:/feed/post/"+id:"redirect:/feed?page="+page+"#post-"+id; }
}
