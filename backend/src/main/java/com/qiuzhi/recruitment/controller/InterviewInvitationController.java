package com.qiuzhi.recruitment.controller;

import com.qiuzhi.recruitment.entity.InterviewInvitation;
import com.qiuzhi.recruitment.entity.JobApplication;
import com.qiuzhi.recruitment.entity.JobSeeker;
import com.qiuzhi.recruitment.entity.Recruiter;
import com.qiuzhi.recruitment.entity.Role;
import com.qiuzhi.recruitment.entity.User;
import com.qiuzhi.recruitment.repository.JobApplicationRepository;
import com.qiuzhi.recruitment.service.InterviewInvitationService;
import com.qiuzhi.recruitment.service.JobSeekerService;
import com.qiuzhi.recruitment.service.RecruiterService;
import com.qiuzhi.recruitment.service.UserService;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/interviews")
public class InterviewInvitationController {
    
    @Autowired
    private InterviewInvitationService interviewInvitationService;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private JobSeekerService jobSeekerService;
    
    @Autowired
    private RecruiterService recruiterService;
    
    @Autowired
    private JobApplicationRepository jobApplicationRepository;
    
    @GetMapping("/my-invitations")
    public ResponseEntity<?> getMyInvitations(Authentication authentication) {
        String username = authentication.getName();
        Optional<User> userOpt = userService.findByUsername(username);
        if (userOpt.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "用户不存在"));
        }
        
        Optional<JobSeeker> jobSeekerOpt = jobSeekerService.findByUser(userOpt.get());
        if (jobSeekerOpt.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "不是求职者"));
        }
        
        List<InterviewInvitation> invitations = interviewInvitationService.findByJobSeeker(jobSeekerOpt.get());
        List<Map<String, Object>> result = invitations.stream().map(inv -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", inv.getId());
            map.put("interviewTime", inv.getInterviewTime());
            map.put("interviewLocation", inv.getInterviewLocation());
            map.put("interviewType", inv.getInterviewType());
            map.put("contactPerson", inv.getContactPerson());
            map.put("contactPhone", inv.getContactPhone());
            map.put("notes", inv.getNotes());
            map.put("status", inv.getStatus());
            map.put("createdAt", inv.getCreatedAt());
            map.put("updatedAt", inv.getUpdatedAt());
            
            if (inv.getJobApplication() != null) {
                Map<String, Object> appMap = new HashMap<>();
                appMap.put("id", inv.getJobApplication().getId());
                if (inv.getJobApplication().getJob() != null) {
                    appMap.put("jobTitle", inv.getJobApplication().getJob().getTitle());
                }
                map.put("jobApplication", appMap);
            }
            
            if (inv.getRecruiter() != null) {
                Map<String, Object> recMap = new HashMap<>();
                recMap.put("id", inv.getRecruiter().getId());
                recMap.put("companyName", inv.getRecruiter().getCompanyName());
                map.put("recruiter", recMap);
            }
            
            return map;
        }).collect(Collectors.toList());
        
        return ResponseEntity.ok(result);
    }
    
    @GetMapping("/sent-invitations")
    public ResponseEntity<?> getSentInvitations(Authentication authentication) {
        String username = authentication.getName();
        Optional<User> userOpt = userService.findByUsername(username);
        if (userOpt.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "用户不存在"));
        }
        
        Optional<Recruiter> recruiterOpt = recruiterService.findByUser(userOpt.get());
        if (recruiterOpt.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "不是招聘者"));
        }
        
        List<InterviewInvitation> invitations = interviewInvitationService.findByRecruiter(recruiterOpt.get());
        List<Map<String, Object>> result = invitations.stream().map(inv -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", inv.getId());
            map.put("interviewTime", inv.getInterviewTime());
            map.put("interviewLocation", inv.getInterviewLocation());
            map.put("interviewType", inv.getInterviewType());
            map.put("contactPerson", inv.getContactPerson());
            map.put("contactPhone", inv.getContactPhone());
            map.put("notes", inv.getNotes());
            map.put("status", inv.getStatus());
            map.put("createdAt", inv.getCreatedAt());
            map.put("updatedAt", inv.getUpdatedAt());
            
            if (inv.getJobSeeker() != null) {
                Map<String, Object> jsMap = new HashMap<>();
                jsMap.put("id", inv.getJobSeeker().getId());
                jsMap.put("realName", inv.getJobSeeker().getRealName());
                jsMap.put("email", inv.getJobSeeker().getEmail());
                jsMap.put("phone", inv.getJobSeeker().getPhone());
                map.put("jobSeeker", jsMap);
            }
            
            if (inv.getJobApplication() != null) {
                Map<String, Object> appMap = new HashMap<>();
                appMap.put("id", inv.getJobApplication().getId());
                if (inv.getJobApplication().getJob() != null) {
                    appMap.put("jobTitle", inv.getJobApplication().getJob().getTitle());
                }
                map.put("jobApplication", appMap);
            }
            
            return map;
        }).collect(Collectors.toList());
        
        return ResponseEntity.ok(result);
    }
    
    @PostMapping
    public ResponseEntity<?> createInvitation(@RequestBody CreateInvitationRequest request,
                                                Authentication authentication) {
        String username = authentication.getName();
        Optional<User> userOpt = userService.findByUsername(username);
        if (userOpt.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "用户不存在"));
        }
        
        Optional<Recruiter> recruiterOpt = recruiterService.findByUser(userOpt.get());
        if (recruiterOpt.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "不是招聘者"));
        }
        
        Optional<JobApplication> jobAppOpt = jobApplicationRepository.findById(request.getJobApplicationId());
        if (jobAppOpt.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "申请记录不存在"));
        }
        
        JobApplication jobApp = jobAppOpt.get();
        if (!jobApp.getJob().getRecruiter().getId().equals(recruiterOpt.get().getId())) {
            return ResponseEntity.badRequest().body(Map.of("error", "无权限操作此申请"));
        }
        
        InterviewInvitation invitation = new InterviewInvitation();
        invitation.setJobApplication(jobApp);
        invitation.setRecruiter(recruiterOpt.get());
        invitation.setJobSeeker(jobApp.getJobSeeker());
        invitation.setInterviewTime(request.getInterviewTime());
        invitation.setInterviewLocation(request.getInterviewLocation());
        invitation.setInterviewType(request.getInterviewType());
        invitation.setContactPerson(request.getContactPerson());
        invitation.setContactPhone(request.getContactPhone());
        invitation.setNotes(request.getNotes());
        invitation.setStatus(InterviewInvitation.STATUS_PENDING);
        
        InterviewInvitation created = interviewInvitationService.createInvitation(invitation);
        return ResponseEntity.ok(created);
    }
    
    @PutMapping("/{id}/accept")
    public ResponseEntity<?> acceptInvitation(@PathVariable Long id, Authentication authentication) {
        String username = authentication.getName();
        Optional<User> userOpt = userService.findByUsername(username);
        if (userOpt.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "用户不存在"));
        }
        
        Optional<JobSeeker> jobSeekerOpt = jobSeekerService.findByUser(userOpt.get());
        if (jobSeekerOpt.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "不是求职者"));
        }
        
        InterviewInvitation updated = interviewInvitationService.updateStatus(
            id, InterviewInvitation.STATUS_ACCEPTED, jobSeekerOpt.get().getId());
        if (updated != null) {
            return ResponseEntity.ok(updated);
        }
        return ResponseEntity.notFound().build();
    }
    
    @PutMapping("/{id}/decline")
    public ResponseEntity<?> declineInvitation(@PathVariable Long id, Authentication authentication) {
        String username = authentication.getName();
        Optional<User> userOpt = userService.findByUsername(username);
        if (userOpt.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "用户不存在"));
        }
        
        Optional<JobSeeker> jobSeekerOpt = jobSeekerService.findByUser(userOpt.get());
        if (jobSeekerOpt.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "不是求职者"));
        }
        
        InterviewInvitation updated = interviewInvitationService.updateStatus(
            id, InterviewInvitation.STATUS_DECLINED, jobSeekerOpt.get().getId());
        if (updated != null) {
            return ResponseEntity.ok(updated);
        }
        return ResponseEntity.notFound().build();
    }
}

@Data
class CreateInvitationRequest {
    private Long jobApplicationId;
    private LocalDateTime interviewTime;
    private String interviewLocation;
    private String interviewType;
    private String contactPerson;
    private String contactPhone;
    private String notes;
}
