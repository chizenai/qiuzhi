package com.qiuzhi.recruitment.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "notifications")
public class Notification {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @Column(nullable = false, length = 255)
    private String title;
    
    @Column(columnDefinition = "TEXT")
    private String content;
    
    @Column(length = 50)
    private String type;
    
    @Column(name = "related_id")
    private Long relatedId;
    
    @Column(name = "is_read")
    private Boolean isRead = false;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    public static final String TYPE_SYSTEM = "SYSTEM";
    public static final String TYPE_JOB = "JOB";
    public static final String TYPE_APPLICATION = "APPLICATION";
    public static final String TYPE_INTERVIEW = "INTERVIEW";
    public static final String TYPE_MESSAGE = "MESSAGE";
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
