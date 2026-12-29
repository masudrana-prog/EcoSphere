package com.ecosphere.repository;
import com.ecosphere.entity.*; import org.springframework.data.jpa.repository.*; import org.springframework.data.domain.*; import java.util.*;

public interface PostRepo extends JpaRepository<Post,Long>{
  Page<Post> findAllByOrderByCreatedAtDescIdDesc(Pageable page);
  List<Post> findBySharedFrom(Post original); long countBySharedFrom(Post original);
  boolean existsByAuthor(AppUser author);
}
