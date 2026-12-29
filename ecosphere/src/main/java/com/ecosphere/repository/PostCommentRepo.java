package com.ecosphere.repository;

import com.ecosphere.entity.AppUser;
import com.ecosphere.entity.Post;
import com.ecosphere.entity.PostComment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PostCommentRepo extends JpaRepository<PostComment,Long>{
  List<PostComment> findByPostOrderByCreatedAtAscIdAsc(Post post);
  void deleteByPost(Post post); boolean existsByAuthor(AppUser author);
}
