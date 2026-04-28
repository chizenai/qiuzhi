package com.qiuzhi.recruitment.controller;

import com.qiuzhi.recruitment.entity.Recruiter;
import com.qiuzhi.recruitment.entity.User;
import com.qiuzhi.recruitment.service.RecruiterService;
import com.qiuzhi.recruitment.service.UserService;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/recruiters")
public class RecruiterController {
    
    @Autowired
    private RecruiterService recruiterService;
    
    @Autowired
    private UserService userService;
    
    @GetMapping("/profile")
    public ResponseEntity<?> getProfile(Authentication authentication) {
        String username = authentication.getName();
        Optional<User> userOpt = userService.findByUsername(username);
        if (userOpt.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "用户不存在"));
        }
        
        Optional<Recruiter> recruiterOpt = recruiterService.findByUser(userOpt.get());
        if (recruiterOpt.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "不是招聘者"));
        }
        
        Recruiter rec = recruiterOpt.get();
        Map<String, Object> result = new HashMap<>();
        result.put("id", rec.getId());
        result.put("companyName", rec.getCompanyName());
        result.put("contactName", rec.getContactName());
        result.put("contactPhone", rec.getContactPhone());
        result.put("contactEmail", rec.getContactEmail());
        result.put("companyAddress", rec.getCompanyAddress());
        result.put("companyDescription", rec.getCompanyDescription());
        result.put("companyLogo", rec.getCompanyLogo());
        result.put("industry", rec.getIndustry());
        result.put("scale", rec.getScale());
        result.put("status", rec.getStatus());
        
        return ResponseEntity.ok(result);
    }
    
    @PutMapping("/profile")
    public ResponseEntity<?> updateProfile(@RequestBody RecruiterProfileRequest request,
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
        
        Recruiter rec = recruiterOpt.get();
        
        if (request.getCompanyName() != null) rec.setCompanyName(request.getCompanyName());
        if (request.getContactName() != null) rec.setContactName(request.getContactName());
        if (request.getContactPhone() != null) rec.setContactPhone(request.getContactPhone());
        if (request.getContactEmail() != null) rec.setContactEmail(request.getContactEmail());
        if (request.getCompanyAddress() != null) rec.setCompanyAddress(request.getCompanyAddress());
        if (request.getCompanyDescription() != null) rec.setCompanyDescription(request.getCompanyDescription());
        if (request.getIndustry() != null) rec.setIndustry(request.getIndustry());
        if (request.getScale() != null) rec.setScale(request.getScale());
        
        recruiterService.updateRecruiter(rec);
        
        return ResponseEntity.ok(Map.of("message", "更新成功"));
    }
}

@Data
class RecruiterProfileRequest {
    private String companyName;
    private String contactName;
    private String contactPhone;
    private String contactEmail;
    private String companyAddress;
    private String companyDescription;
    private String industry;
    private String scale;
}
