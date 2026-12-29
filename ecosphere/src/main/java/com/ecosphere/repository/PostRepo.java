package com.ecosphere.repository;

import com.ecosphere.entity.AppUser;
import com.ecosphere.entity.Post;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PostRepo extends JpaRepository<Post,Long>{
  Page<Post> findAllByOrderByCreatedAtDescIdDesc(Pageable page);
  List<Post> findBySharedFrom(Post original); long countBySharedFrom(Post original);
  boolean existsByAuthor(AppUser author);
}
