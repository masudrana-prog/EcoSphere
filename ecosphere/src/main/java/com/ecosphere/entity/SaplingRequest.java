package com.ecosphere.entity;
import jakarta.persistence.*; import lombok.Data; import java.time.*;

@Entity @Data
public class SaplingRequest {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne private AppUser requester; @ManyToOne private AppUser supplier;
    private String treeName, contactName, phone, address, payment, trxId;
    private int quantity; private double unitPrice, deliveryCharge;
    private String status="OPEN"; // OPEN, OFFERED, CONFIRMED, PACKED, ON_THE_WAY, DELIVERED
    private LocalDateTime createdAt=LocalDateTime.now();
}
