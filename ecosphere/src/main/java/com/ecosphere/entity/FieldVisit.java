package com.ecosphere.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;

@Entity @Data
public class FieldVisit {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    private Long plantationId;
    private String tree, volunteer, result;
    private LocalDate visitDate;
}
