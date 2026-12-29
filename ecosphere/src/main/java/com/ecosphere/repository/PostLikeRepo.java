package com.ecosphere.repository;
import com.ecosphere.entity.*; import org.springframework.data.jpa.repository.*; import java.util.*;

public interface PostLikeRepo extends JpaRepository<PostLike,Long>{
  Optional<PostLike> findByPostAndUser(Post post,AppUser user); long countByPost(Post post);
  void deleteByPost(Post post); boolean existsByUser(AppUser user);
}
