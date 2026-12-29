package com.ecosphere.entity;
import jakarta.persistence.*; import lombok.Data; import java.time.LocalDateTime;

/** A comment on a news feed post. */
@Entity @Table(name="post_comments") @Data
public class PostComment {
  @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
  @ManyToOne(optional=false) private Post post;
  @ManyToOne(optional=false) private AppUser author;
  @Column(length=1000) private String body;
  private LocalDateTime createdAt = LocalDateTime.now();
}
