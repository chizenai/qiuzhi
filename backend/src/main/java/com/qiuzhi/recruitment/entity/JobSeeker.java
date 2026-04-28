package com.qiuzhi.recruitment.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "job_seekers")
public class JobSeeker {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @OneToOne
    @JoinColumn(name = "user_id", unique = true, nullable = false)
    private User user;
    
    @Column(name = "real_name", length = 50)
    private String realName;
    
    private Integer gender;
    
    @Column(name = "birth_date")
    private LocalDate birthDate;
    
    @Column(length = 20)
    private String phone;
    
    @Column(length = 100)
    private String email;
    
    @Column(length = 255)
    private String address;
    
    @Column(length = 100)
    private String education;
    
    @Column(length = 100)
    private String major;
    
    @Column(length = 100)
    private String school;
    
    @Column(name = "work_experience")
    private Integer workExperience = 0;
    
    @Column(name = "expected_salary", length = 50)
    private String expectedSalary;
    
    @Column(name = "expected_position", length = 100)
    private String expectedPosition;
    
    @Column(name = "expected_city", length = 100)
    private String expectedCity;
    
    @Column(name = "self_introduction", columnDefinition = "TEXT")
    private String selfIntroduction;
    
    @Column(name = "resume_url", length = 255)
    private String resumeUrl;
    
    @Column(columnDefinition = "INT DEFAULT 1")
    private Integer status = 1;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
