package com.entity;


import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Data
@Builder
public class MedicalRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private User patient;

    @ManyToOne
    private User doctor;
    @Column(name = "public_id")
    private String publicId;

    private String fileUrl;
    private String fileType;
    private String description;
    private LocalDateTime uploadedAt = LocalDateTime.now();
}