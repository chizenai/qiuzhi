package com.qiuzhi.recruitment.controller;

import com.qiuzhi.recruitment.entity.JobSeeker;
import com.qiuzhi.recruitment.entity.Role;
import com.qiuzhi.recruitment.entity.User;
import com.qiuzhi.recruitment.service.JobSeekerService;
import com.qiuzhi.recruitment.service.UserService;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/job-seekers")
public class JobSeekerController {
    
    @Autowired
    private JobSeekerService jobSeekerService;
    
    @Autowired
    private UserService userService;
    
    @GetMapping("/profile")
    public ResponseEntity<?> getProfile(Authentication authentication) {
        String username = authentication.getName();
        Optional<User> userOpt = userService.findByUsername(username);
        if (userOpt.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "用户不存在"));
        }
        
        Optional<JobSeeker> jobSeekerOpt = jobSeekerService.findByUser(userOpt.get());
        if (jobSeekerOpt.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "不是求职者"));
        }
        
        JobSeeker js = jobSeekerOpt.get();
        Map<String, Object> result = new HashMap<>();
        result.put("id", js.getId());
        result.put("realName", js.getRealName());
        result.put("gender", js.getGender());
        result.put("birthDate", js.getBirthDate());
        result.put("phone", js.getPhone());
        result.put("email", js.getEmail());
        result.put("address", js.getAddress());
        result.put("education", js.getEducation());
        result.put("major", js.getMajor());
        result.put("school", js.getSchool());
        result.put("workExperience", js.getWorkExperience());
        result.put("expectedSalary", js.getExpectedSalary());
        result.put("expectedPosition", js.getExpectedPosition());
        result.put("expectedCity", js.getExpectedCity());
        result.put("selfIntroduction", js.getSelfIntroduction());
        result.put("resumeUrl", js.getResumeUrl());
        result.put("status", js.getStatus());
        
        return ResponseEntity.ok(result);
    }
    
    @PutMapping("/profile")
    public ResponseEntity<?> updateProfile(@RequestBody JobSeekerProfileRequest request,
                                           Authentication authentication) {
        String username = authentication.getName();
        Optional<User> userOpt = userService.findByUsername(username);
        if (userOpt.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "用户不存在"));
        }
        
        Optional<JobSeeker> jobSeekerOpt = jobSeekerService.findByUser(userOpt.get());
        if (jobSeekerOpt.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "不是求职者"));
        }
        
        JobSeeker js = jobSeekerOpt.get();
        
        if (request.getRealName() != null) js.setRealName(request.getRealName());
        if (request.getGender() != null) js.setGender(request.getGender());
        if (request.getBirthDate() != null) js.setBirthDate(request.getBirthDate());
        if (request.getPhone() != null) js.setPhone(request.getPhone());
        if (request.getEmail() != null) js.setEmail(request.getEmail());
        if (request.getAddress() != null) js.setAddress(request.getAddress());
        if (request.getEducation() != null) js.setEducation(request.getEducation());
        if (request.getMajor() != null) js.setMajor(request.getMajor());
        if (request.getSchool() != null) js.setSchool(request.getSchool());
        if (request.getWorkExperience() != null) js.setWorkExperience(request.getWorkExperience());
        if (request.getExpectedSalary() != null) js.setExpectedSalary(request.getExpectedSalary());
        if (request.getExpectedPosition() != null) js.setExpectedPosition(request.getExpectedPosition());
        if (request.getExpectedCity() != null) js.setExpectedCity(request.getExpectedCity());
        if (request.getSelfIntroduction() != null) js.setSelfIntroduction(request.getSelfIntroduction());
        
        jobSeekerService.updateJobSeeker(js);
        
        return ResponseEntity.ok(Map.of("message", "更新成功"));
    }
}

@Data
class JobSeekerProfileRequest {
    private String realName;
    private Integer gender;
    private LocalDate birthDate;
    private String phone;
    private String email;
    private String address;
    private String education;
    private String major;
    private String school;
    private Integer workExperience;
    private String expectedSalary;
    private String expectedPosition;
    private String expectedCity;
    private String selfIntroduction;
}
