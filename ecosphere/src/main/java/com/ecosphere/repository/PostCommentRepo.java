package com.ecosphere.repository;
import com.ecosphere.entity.*; import org.springframework.data.jpa.repository.*; import java.util.*;

public interface PostCommentRepo extends JpaRepository<PostComment,Long>{
  List<PostComment> findByPostOrderByCreatedAtAscIdAsc(Post post);
  void deleteByPost(Post post); boolean existsByAuthor(AppUser author);
}
