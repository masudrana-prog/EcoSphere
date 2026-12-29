package com.ecosphere.repository;

import com.ecosphere.entity.AppUser;
import com.ecosphere.entity.Post;
import com.ecosphere.entity.PostLike;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PostLikeRepo extends JpaRepository<PostLike,Long>{
  Optional<PostLike> findByPostAndUser(Post post,AppUser user); long countByPost(Post post);
  void deleteByPost(Post post); boolean existsByUser(AppUser user);
}
