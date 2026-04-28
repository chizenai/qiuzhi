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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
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
    
    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);
    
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
        logger.info("用户尝试登录: username={}", loginRequest.getUsername());
        
        Optional<User> userOpt = userService.findByUsername(loginRequest.getUsername());
        if (userOpt.isEmpty()) {
            logger.warn("登录失败: 用户不存在 - username={}", loginRequest.getUsername());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", "用户名或密码错误"));
        }
        
        User user = userOpt.get();
        if (user.getStatus() != 1) {
            logger.warn("登录失败: 账号已禁用 - username={}", loginRequest.getUsername());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", "账号已被禁用，请联系管理员"));
        }
        
        try {
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                    loginRequest.getUsername(),
                    loginRequest.getPassword()
                )
            );
            
            SecurityContextHolder.getContext().setAuthentication(authentication);
            String jwt = tokenProvider.generateToken(authentication);
            
            Set<String> roles = user.getRoles().stream()
                .map(Role::getName)
                .collect(Collectors.toSet());
            
            Map<String, Object> response = new HashMap<>();
            response.put("token", jwt);
            response.put("user", buildUserInfo(user));
            
            logger.info("登录成功: username={}, roles={}", user.getUsername(), roles);
            return ResponseEntity.ok(response);
            
        } catch (BadCredentialsException e) {
            logger.warn("登录失败: 密码错误 - username={}", loginRequest.getUsername());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", "用户名或密码错误"));
        } catch (DisabledException e) {
            logger.warn("登录失败: 账号已禁用 - username={}", loginRequest.getUsername());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", "账号已被禁用，请联系管理员"));
        } catch (Exception e) {
            logger.error("登录失败: 未知错误 - username={}, error={}", loginRequest.getUsername(), e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", "登录失败，请稍后重试"));
        }
    }
    
    @PostMapping("/register")
    @Transactional(rollbackFor = Exception.class)
    public ResponseEntity<?> registerUser(@RequestBody RegisterRequest registerRequest) {
        logger.info("用户尝试注册: username={}, email={}, role={}", 
            registerRequest.getUsername(), 
            registerRequest.getEmail(), 
            registerRequest.getRole());
        
        try {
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
            
            logger.info("注册成功: username={}, userId={}", user.getUsername(), user.getId());
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "注册成功");
            response.put("user", buildUserInfo(user));
            
            return ResponseEntity.ok(response);
            
        } catch (RuntimeException e) {
            logger.warn("注册失败: username={}, error={}", registerRequest.getUsername(), e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            logger.error("注册失败: 未知错误 - username={}, error={}", registerRequest.getUsername(), e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "注册失败，请稍后重试"));
        }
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
