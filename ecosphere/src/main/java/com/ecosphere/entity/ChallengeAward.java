package com.ecosphere.entity;
import jakarta.persistence.*; import lombok.Data;

@Entity @Data
@Table(uniqueConstraints=@UniqueConstraint(columnNames={"userId","period","code"}))
public class ChallengeAward {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    private Long userId; private String period, code; private int points;
}