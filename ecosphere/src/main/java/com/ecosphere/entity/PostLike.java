package com.ecosphere.entity;
import jakarta.persistence.*; import lombok.Data;

/** One like per user per post. */
@Entity @Table(name="post_likes",uniqueConstraints=@UniqueConstraint(columnNames={"post_id","user_id"})) @Data
public class PostLike {
  @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
  @ManyToOne(optional=false) private Post post;
  @ManyToOne(optional=false) private AppUser user;
}
