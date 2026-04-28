package com.qiuzhi.recruitment.controller;

import com.qiuzhi.recruitment.entity.Job;
import com.qiuzhi.recruitment.entity.JobApplication;
import com.qiuzhi.recruitment.entity.JobSeeker;
import com.qiuzhi.recruitment.entity.Recruiter;
import com.qiuzhi.recruitment.entity.User;
import com.qiuzhi.recruitment.service.JobApplicationService;
import com.qiuzhi.recruitment.service.JobSeekerService;
import com.qiuzhi.recruitment.service.JobService;
import com.qiuzhi.recruitment.service.RecruiterService;
import com.qiuzhi.recruitment.service.UserService;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/applications")
public class JobApplicationController {
    
    @Autowired
    private JobApplicationService jobApplicationService;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private JobSeekerService jobSeekerService;
    
    @Autowired
    private JobService jobService;
    
    @Autowired
    private RecruiterService recruiterService;
    
    @PostMapping
    public ResponseEntity<?> applyForJob(@RequestBody ApplyRequest request, Authentication authentication) {
        String username = authentication.getName();
        User user = userService.findByUsername(username).orElseThrow();
        
        JobSeeker jobSeeker = jobSeekerService.findByUser(user)
            .orElseThrow(() -> new RuntimeException("Not a job seeker"));
        
        Job job = jobService.findById(request.getJobId())
            .orElseThrow(() -> new RuntimeException("Job not found"));
        
        try {
            JobApplication application = jobApplicationService.applyForJob(
                job, jobSeeker, request.getResumeUrl(), request.getCoverLetter()
            );
            return ResponseEntity.ok(buildApplicationInfo(application));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    @GetMapping("/my")
    public ResponseEntity<?> getMyApplications(Authentication authentication) {
        String username = authentication.getName();
        User user = userService.findByUsername(username).orElseThrow();
        
        JobSeeker jobSeeker = jobSeekerService.findByUser(user)
            .orElseThrow(() -> new RuntimeException("Not a job seeker"));
        
        List<JobApplication> applications = jobApplicationService.findByJobSeeker(jobSeeker);
        return ResponseEntity.ok(applications.stream().map(this::buildApplicationInfo).toList());
    }
    
    @GetMapping("/received")
    public ResponseEntity<?> getReceivedApplications(Authentication authentication) {
        String username = authentication.getName();
        User user = userService.findByUsername(username).orElseThrow();
        
        Recruiter recruiter = recruiterService.findByUser(user)
            .orElseThrow(() -> new RuntimeException("Not a recruiter"));
        
        List<JobApplication> applications = jobApplicationService.findByRecruiterId(recruiter.getId());
        return ResponseEntity.ok(applications.stream().map(this::buildApplicationInfo).toList());
    }
    
    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateApplicationStatus(@PathVariable Long id, @RequestBody StatusUpdateRequest request, Authentication authentication) {
        String username = authentication.getName();
        User user = userService.findByUsername(username).orElseThrow();
        
        JobApplication application = jobApplicationService.findById(id)
            .orElseThrow(() -> new RuntimeException("Application not found"));
        
        if (!application.getJob().getRecruiter().getUser().getId().equals(user.getId())) {
            return ResponseEntity.status(403).body(Map.of("error", "Not authorized"));
        }
        
        JobApplication updated = jobApplicationService.updateStatus(id, request.getStatus());
        return ResponseEntity.ok(buildApplicationInfo(updated));
    }
    
    private Map<String, Object> buildApplicationInfo(JobApplication app) {
        Map<String, Object> info = new HashMap<>();
        info.put("id", app.getId());
        info.put("resumeUrl", app.getResumeUrl());
        info.put("coverLetter", app.getCoverLetter());
        info.put("status", app.getStatus());
        info.put("createdAt", app.getCreatedAt());
        info.put("updatedAt", app.getUpdatedAt());
        
        if (app.getJob() != null) {
            Map<String, Object> jobInfo = new HashMap<>();
            jobInfo.put("id", app.getJob().getId());
            jobInfo.put("title", app.getJob().getTitle());
            jobInfo.put("salaryDisplay", app.getJob().getSalaryDisplay());
            jobInfo.put("city", app.getJob().getCity());
            info.put("job", jobInfo);
            
            if (app.getJob().getRecruiter() != null) {
                Map<String, Object> recInfo = new HashMap<>();
                recInfo.put("id", app.getJob().getRecruiter().getId());
                recInfo.put("companyName", app.getJob().getRecruiter().getCompanyName());
                info.put("recruiter", recInfo);
            }
        }
        
        if (app.getJobSeeker() != null) {
            Map<String, Object> jsInfo = new HashMap<>();
            jsInfo.put("id", app.getJobSeeker().getId());
            jsInfo.put("realName", app.getJobSeeker().getRealName());
            jsInfo.put("education", app.getJobSeeker().getEducation());
            jsInfo.put("workExperience", app.getJobSeeker().getWorkExperience());
            jsInfo.put("resumeUrl", app.getJobSeeker().getResumeUrl());
            
            if (app.getJobSeeker().getUser() != null) {
                jsInfo.put("username", app.getJobSeeker().getUser().getUsername());
                jsInfo.put("avatar", app.getJobSeeker().getUser().getAvatar());
            }
            info.put("jobSeeker", jsInfo);
        }
        
        return info;
    }
}

@Data
class ApplyRequest {
    private Long jobId;
    private String resumeUrl;
    private String coverLetter;
}

@Data
class StatusUpdateRequest {
    private Integer status;
}
