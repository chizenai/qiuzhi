package com.qiuzhi.recruitment.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "exam_assignments", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"exam_id", "job_seeker_id"})
})
public class ExamAssignment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "exam_id", nullable = false)
    private Exam exam;
    
    @ManyToOne
    @JoinColumn(name = "job_seeker_id", nullable = false)
    private JobSeeker jobSeeker;
    
    @ManyToOne
    @JoinColumn(name = "job_application_id")
    private JobApplication jobApplication;
    
    @Column(columnDefinition = "INT DEFAULT 0")
    private Integer status = 0;
    
    @Column(name = "start_time")
    private LocalDateTime startTime;
    
    @Column(name = "submit_time")
    private LocalDateTime submitTime;
    
    private Integer score;
    
    @Column(columnDefinition = "TEXT")
    private String answers;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    public static final int STATUS_ASSIGNED = 0;
    public static final int STATUS_IN_PROGRESS = 1;
    public static final int STATUS_SUBMITTED = 2;
    public static final int STATUS_GRADED = 3;
    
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
