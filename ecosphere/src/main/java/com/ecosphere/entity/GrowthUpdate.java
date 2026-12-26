package com.ecosphere.entity;
import jakarta.persistence.*; import lombok.Data; import java.time.*;

@Entity @Data
public class GrowthUpdate {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    private Long plantationId; private String photoUrl, health;
    private LocalDateTime createdAt=LocalDateTime.now();
}
