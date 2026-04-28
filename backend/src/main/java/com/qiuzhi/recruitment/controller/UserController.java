package com.qiuzhi.recruitment.controller;

import com.qiuzhi.recruitment.entity.JobSeeker;
import com.qiuzhi.recruitment.entity.Recruiter;
import com.qiuzhi.recruitment.entity.Role;
import com.qiuzhi.recruitment.entity.RoleApplication;
import com.qiuzhi.recruitment.entity.User;
import com.qiuzhi.recruitment.service.JobSeekerService;
import com.qiuzhi.recruitment.service.RecruiterService;
import com.qiuzhi.recruitment.service.RoleApplicationService;
import com.qiuzhi.recruitment.service.UserService;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private JobSeekerService jobSeekerService;
    
    @Autowired
    private RecruiterService recruiterService;
    
    @Autowired
    private RoleApplicationService roleApplicationService;
    
    @PutMapping("/profile")
    public ResponseEntity<?> updateProfile(@RequestBody Map<String, Object> updates, Authentication authentication) {
        String username = authentication.getName();
        User user = userService.findByUsername(username).orElseThrow();
        
        if (updates.containsKey("phone")) {
            user.setPhone((String) updates.get("phone"));
        }
        if (updates.containsKey("avatar")) {
            user.setAvatar((String) updates.get("avatar"));
        }
        
        userService.save(user);
        return ResponseEntity.ok(buildUserInfo(user));
    }
    
    @PutMapping("/job-seeker/profile")
    public ResponseEntity<?> updateJobSeekerProfile(@RequestBody JobSeeker jobSeeker, Authentication authentication) {
        String username = authentication.getName();
        User user = userService.findByUsername(username).orElseThrow();
        
        JobSeeker existing = jobSeekerService.findByUser(user)
            .orElseThrow(() -> new RuntimeException("Not a job seeker"));
        
        jobSeeker.setId(existing.getId());
        jobSeeker.setUser(user);
        
        JobSeeker updated = jobSeekerService.updateJobSeeker(jobSeeker);
        return ResponseEntity.ok(updated);
    }
    
    @PutMapping("/recruiter/profile")
    public ResponseEntity<?> updateRecruiterProfile(@RequestBody Recruiter recruiter, Authentication authentication) {
        String username = authentication.getName();
        User user = userService.findByUsername(username).orElseThrow();
        
        Recruiter existing = recruiterService.findByUser(user)
            .orElseThrow(() -> new RuntimeException("Not a recruiter"));
        
        recruiter.setId(existing.getId());
        recruiter.setUser(user);
        
        Recruiter updated = recruiterService.updateRecruiter(recruiter);
        return ResponseEntity.ok(updated);
    }
    
    @PostMapping("/apply-role")
    public ResponseEntity<?> applyForRole(@RequestBody RoleApplicationRequest request, Authentication authentication) {
        String username = authentication.getName();
        User user = userService.findByUsername(username).orElseThrow();
        
        try {
            RoleApplication application = roleApplicationService.createApplication(
                user, request.getTargetRole(), request.getReason()
            );
            return ResponseEntity.ok(application);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    @GetMapping("/my-applications")
    public ResponseEntity<?> getMyApplications(Authentication authentication) {
        String username = authentication.getName();
        User user = userService.findByUsername(username).orElseThrow();
        
        List<RoleApplication> applications = roleApplicationService.findByUser(user);
        return ResponseEntity.ok(applications);
    }
    
    @GetMapping("/admin/role-applications")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getPendingRoleApplications() {
        List<RoleApplication> applications = roleApplicationService.findPendingApplications();
        return ResponseEntity.ok(applications.stream().map(this::buildApplicationInfo).toList());
    }
    
    @PostMapping("/admin/role-applications/{id}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> approveRoleApplication(@PathVariable Long id) {
        try {
            RoleApplication application = roleApplicationService.approveApplication(id);
            return ResponseEntity.ok(application);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    @PostMapping("/admin/role-applications/{id}/reject")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> rejectRoleApplication(@PathVariable Long id, @RequestBody Map<String, String> body) {
        try {
            String reason = body.get("reason");
            RoleApplication application = roleApplicationService.rejectApplication(id, reason);
            return ResponseEntity.ok(application);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    private Map<String, Object> buildApplicationInfo(RoleApplication app) {
        Map<String, Object> info = new HashMap<>();
        info.put("id", app.getId());
        info.put("targetRole", app.getTargetRole());
        info.put("status", app.getStatus());
        info.put("reason", app.getReason());
        info.put("rejectReason", app.getRejectReason());
        info.put("createdAt", app.getCreatedAt());
        info.put("updatedAt", app.getUpdatedAt());
        
        if (app.getUser() != null) {
            Map<String, Object> userInfo = new HashMap<>();
            userInfo.put("id", app.getUser().getId());
            userInfo.put("username", app.getUser().getUsername());
            userInfo.put("email", app.getUser().getEmail());
            info.put("user", userInfo);
        }
        
        return info;
    }
    
    private Map<String, Object> buildUserInfo(User user) {
        Map<String, Object> info = new HashMap<>();
        info.put("id", user.getId());
        info.put("username", user.getUsername());
        info.put("email", user.getEmail());
        info.put("phone", user.getPhone());
        info.put("avatar", user.getAvatar());
        info.put("roles", user.getRoles().stream().map(Role::getName).toList());
        return info;
    }
}

@Data
class RoleApplicationRequest {
    private String targetRole;
    private String reason;
}
