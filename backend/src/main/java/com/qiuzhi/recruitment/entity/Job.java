package com.qiuzhi.recruitment.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "jobs")
public class Job {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "recruiter_id", nullable = false)
    private Recruiter recruiter;
    
    @Column(nullable = false, length = 100)
    private String title;
    
    @Column(columnDefinition = "TEXT", nullable = false)
    private String description;
    
    @Column(columnDefinition = "TEXT")
    private String requirements;
    
    @Column(name = "salary_min")
    private Integer salaryMin;
    
    @Column(name = "salary_max")
    private Integer salaryMax;
    
    @Column(name = "salary_display", length = 50)
    private String salaryDisplay;
    
    @Column(length = 100)
    private String city;
    
    @Column(length = 255)
    private String address;
    
    @Column(length = 100)
    private String category;
    
    @Column(name = "work_experience", length = 50)
    private String workExperience;
    
    @Column(length = 50)
    private String education;
    
    @Column(name = "job_type", length = 50)
    private String jobType;
    
    @Column(name = "view_count")
    private Integer viewCount = 0;
    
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
        if (viewCount == null) viewCount = 0;
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
