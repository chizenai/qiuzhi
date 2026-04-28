package com.qiuzhi.recruitment.controller;

import com.qiuzhi.recruitment.entity.JobSeeker;
import com.qiuzhi.recruitment.entity.Recruiter;
import com.qiuzhi.recruitment.entity.Role;
import com.qiuzhi.recruitment.entity.User;
import com.qiuzhi.recruitment.security.JwtTokenProvider;
import com.qiuzhi.recruitment.service.JobSeekerService;
import com.qiuzhi.recruitment.service.RecruiterService;
import com.qiuzhi.recruitment.service.UserService;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    
    @Autowired
    private AuthenticationManager authenticationManager;
    
    @Autowired
    private JwtTokenProvider tokenProvider;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private JobSeekerService jobSeekerService;
    
    @Autowired
    private RecruiterService recruiterService;
    
    @PostMapping("/login")
    public ResponseEntity<?> authenticateUser(@RequestBody LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(
                loginRequest.getUsername(),
                loginRequest.getPassword()
            )
        );
        
        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = tokenProvider.generateToken(authentication);
        
        Optional<User> userOpt = userService.findByUsername(loginRequest.getUsername());
        if (userOpt.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "用户不存在"));
        }
        
        User user = userOpt.get();
        Set<String> roles = user.getRoles().stream()
            .map(Role::getName)
            .collect(Collectors.toSet());
        
        Map<String, Object> response = new HashMap<>();
        response.put("token", jwt);
        response.put("user", buildUserInfo(user));
        
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/register")
    @Transactional(rollbackFor = Exception.class)
    public ResponseEntity<?> registerUser(@RequestBody RegisterRequest registerRequest) {
        User user = userService.registerUser(
            registerRequest.getUsername(),
            registerRequest.getPassword(),
            registerRequest.getEmail(),
            registerRequest.getSecurityQuestion(),
            registerRequest.getSecurityAnswer()
        );
        
        String role = registerRequest.getRole();
        if (role != null && !role.isEmpty()) {
            user = userService.addRoleToUser(user, role);
            
            if (Role.JOB_SEEKER.equals(role)) {
                JobSeeker jobSeeker = new JobSeeker();
                jobSeeker.setEmail(user.getEmail());
                jobSeekerService.createJobSeeker(jobSeeker, user);
            } else if (Role.RECRUITER.equals(role)) {
                Recruiter recruiter = new Recruiter();
                recruiter.setCompanyName("待完善");
                recruiter.setContactEmail(user.getEmail());
                recruiterService.createRecruiter(recruiter, user);
            }
        }
        
        Map<String, Object> response = new HashMap<>();
        response.put("message", "User registered successfully");
        response.put("user", buildUserInfo(user));
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser(Authentication authentication) {
        if (authentication == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "Not authenticated"));
        }
        
        String username = authentication.getName();
        User user = userService.findByUsername(username).orElse(null);
        
        if (user == null) {
            return ResponseEntity.notFound().build();
        }
        
        return ResponseEntity.ok(buildUserInfo(user));
    }
    
    private Map<String, Object> buildUserInfo(User user) {
        Map<String, Object> info = new HashMap<>();
        info.put("id", user.getId());
        info.put("username", user.getUsername());
        info.put("email", user.getEmail());
        info.put("phone", user.getPhone());
        info.put("avatar", user.getAvatar());
        info.put("status", user.getStatus());
        
        Set<String> roles = user.getRoles().stream()
            .map(Role::getName)
            .collect(Collectors.toSet());
        info.put("roles", roles);
        
        jobSeekerService.findByUser(user).ifPresent(js -> {
            Map<String, Object> jsInfo = new HashMap<>();
            jsInfo.put("id", js.getId());
            jsInfo.put("realName", js.getRealName());
            jsInfo.put("resumeUrl", js.getResumeUrl());
            info.put("jobSeeker", jsInfo);
        });
        
        recruiterService.findByUser(user).ifPresent(rec -> {
            Map<String, Object> recInfo = new HashMap<>();
            recInfo.put("id", rec.getId());
            recInfo.put("companyName", rec.getCompanyName());
            recInfo.put("companyLogo", rec.getCompanyLogo());
            info.put("recruiter", recInfo);
        });
        
        return info;
    }
}

@Data
class LoginRequest {
    private String username;
    private String password;
}

@Data
class RegisterRequest {
    private String username;
    private String password;
    private String email;
    private String role;
    private String securityQuestion;
    private String securityAnswer;
}
