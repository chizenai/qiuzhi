package com.qiuzhi.recruitment.controller;

import com.qiuzhi.recruitment.entity.Job;
import com.qiuzhi.recruitment.entity.Recruiter;
import com.qiuzhi.recruitment.entity.User;
import com.qiuzhi.recruitment.service.JobService;
import com.qiuzhi.recruitment.service.RecruiterService;
import com.qiuzhi.recruitment.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/jobs")
public class JobController {
    
    @Autowired
    private JobService jobService;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private RecruiterService recruiterService;
    
    @GetMapping("/public/search")
    public ResponseEntity<?> searchJobs(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Page<Job> jobs = jobService.searchJobs(keyword, city, category, page, size);
        
        Map<String, Object> response = new HashMap<>();
        response.put("content", jobs.getContent().stream().map(this::buildJobInfo).toList());
        response.put("totalElements", jobs.getTotalElements());
        response.put("totalPages", jobs.getTotalPages());
        response.put("currentPage", jobs.getNumber());
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/public/{id}")
    public ResponseEntity<?> getJobById(@PathVariable Long id) {
        return jobService.findById(id)
            .map(job -> {
                jobService.incrementViewCount(id);
                return ResponseEntity.ok(buildJobInfo(job));
            })
            .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/public")
    public ResponseEntity<?> getAllJobs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Page<Job> jobs = jobService.findAllActiveJobs(page, size);
        
        Map<String, Object> response = new HashMap<>();
        response.put("content", jobs.getContent().stream().map(this::buildJobInfo).toList());
        response.put("totalElements", jobs.getTotalElements());
        response.put("totalPages", jobs.getTotalPages());
        response.put("currentPage", jobs.getNumber());
        
        return ResponseEntity.ok(response);
    }
    
    @PostMapping
    public ResponseEntity<?> createJob(@RequestBody Job job, Authentication authentication) {
        String username = authentication.getName();
        User user = userService.findByUsername(username).orElseThrow();
        
        Recruiter recruiter = recruiterService.findByUser(user)
            .orElseThrow(() -> new RuntimeException("Not a recruiter"));
        
        Job createdJob = jobService.createJob(job, recruiter);
        return ResponseEntity.ok(buildJobInfo(createdJob));
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<?> updateJob(@PathVariable Long id, @RequestBody Job job, Authentication authentication) {
        String username = authentication.getName();
        User user = userService.findByUsername(username).orElseThrow();
        
        Job existingJob = jobService.findById(id)
            .orElseThrow(() -> new RuntimeException("Job not found"));
        
        if (!existingJob.getRecruiter().getUser().getId().equals(user.getId())) {
            return ResponseEntity.status(403).body(Map.of("error", "Not authorized"));
        }
        
        job.setId(id);
        Job updatedJob = jobService.updateJob(job);
        return ResponseEntity.ok(buildJobInfo(updatedJob));
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteJob(@PathVariable Long id, Authentication authentication) {
        String username = authentication.getName();
        User user = userService.findByUsername(username).orElseThrow();
        
        Job job = jobService.findById(id)
            .orElseThrow(() -> new RuntimeException("Job not found"));
        
        if (!job.getRecruiter().getUser().getId().equals(user.getId())) {
            return ResponseEntity.status(403).body(Map.of("error", "Not authorized"));
        }
        
        jobService.deleteJob(id);
        return ResponseEntity.ok(Map.of("message", "Job deleted"));
    }
    
    @GetMapping("/my")
    public ResponseEntity<?> getMyJobs(Authentication authentication) {
        String username = authentication.getName();
        User user = userService.findByUsername(username).orElseThrow();
        
        Recruiter recruiter = recruiterService.findByUser(user)
            .orElseThrow(() -> new RuntimeException("Not a recruiter"));
        
        List<Job> jobs = jobService.findByRecruiter(recruiter);
        return ResponseEntity.ok(jobs.stream().map(this::buildJobInfo).toList());
    }
    
    private Map<String, Object> buildJobInfo(Job job) {
        Map<String, Object> info = new HashMap<>();
        info.put("id", job.getId());
        info.put("title", job.getTitle());
        info.put("description", job.getDescription());
        info.put("requirements", job.getRequirements());
        info.put("salaryMin", job.getSalaryMin());
        info.put("salaryMax", job.getSalaryMax());
        info.put("salaryDisplay", job.getSalaryDisplay());
        info.put("city", job.getCity());
        info.put("address", job.getAddress());
        info.put("category", job.getCategory());
        info.put("workExperience", job.getWorkExperience());
        info.put("education", job.getEducation());
        info.put("jobType", job.getJobType());
        info.put("viewCount", job.getViewCount());
        info.put("status", job.getStatus());
        info.put("createdAt", job.getCreatedAt());
        
        if (job.getRecruiter() != null) {
            Map<String, Object> recruiterInfo = new HashMap<>();
            recruiterInfo.put("id", job.getRecruiter().getId());
            recruiterInfo.put("companyName", job.getRecruiter().getCompanyName());
            recruiterInfo.put("companyLogo", job.getRecruiter().getCompanyLogo());
            info.put("recruiter", recruiterInfo);
        }
        
        return info;
    }
}
