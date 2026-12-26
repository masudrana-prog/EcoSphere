package com.ecosphere.entity;
import jakarta.persistence.*; import lombok.Data; import java.time.*;

@Entity @Data
public class Message {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne private AppUser sender; @ManyToOne private AppUser recipient; @Column(length=1000) private String body;
    private LocalDateTime createdAt=LocalDateTime.now();
}
