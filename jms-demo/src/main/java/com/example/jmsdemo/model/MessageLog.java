package com.example.jmsdemo.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Data;

@Data
@Entity
public class MessageLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String recipient;
    private String subject;

    @jakarta.persistence.Column(columnDefinition = "TEXT")
    private String body;  // Nội dung thư

    private String status; // VD: PENDING, SUCCESS, FAILED

    private long requestTimestamp;
    private long completeTimestamp;
}
