package com.ecosphere.entity;
import jakarta.persistence.*; import lombok.Data; import java.time.LocalDateTime;

/** A news feed post; a share is a new post that points to the original. */
@Entity @Table(name="posts") @Data
public class Post {
  @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
  @ManyToOne(optional=false) private AppUser author;
  @Column(length=2000) private String content;
  private String imageUrl;
  private boolean repost;                      // stays true even if the original is deleted
  @ManyToOne private Post sharedFrom;          // always the original post, never another share
  private LocalDateTime createdAt = LocalDateTime.now();
}
