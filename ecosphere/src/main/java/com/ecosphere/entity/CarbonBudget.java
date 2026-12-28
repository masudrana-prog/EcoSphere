package com.ecosphere.entity;
import jakarta.persistence.*; import lombok.*;

@Entity @Data @NoArgsConstructor @AllArgsConstructor
public class CarbonBudget {
    @Id private Long userId;
    private double limitKg;
}