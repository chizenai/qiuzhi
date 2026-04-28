package com.qiuzhi.recruitment.controller;

import com.qiuzhi.recruitment.entity.User;
import com.qiuzhi.recruitment.service.UserService;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/user")
public class UserProfileController {
    
    @Autowired
    private UserService userService;
    
    @PutMapping("/change-password")
    public ResponseEntity<?> changePassword(@RequestBody ChangePasswordRequest request, 
                                              Authentication authentication) {
        String username = authentication.getName();
        Optional<User> userOpt = userService.findByUsername(username);
        if (userOpt.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "用户不存在"));
        }
        
        if (request.getNewPassword() == null || request.getNewPassword().length() < 6) {
            return ResponseEntity.badRequest().body(Map.of("error", "新密码长度至少6位"));
        }
        
        boolean success = userService.changePassword(userOpt.get(), request.getOldPassword(), request.getNewPassword());
        if (success) {
            return ResponseEntity.ok(Map.of("message", "密码修改成功"));
        }
        return ResponseEntity.badRequest().body(Map.of("error", "原密码错误"));
    }
    
    @PutMapping("/profile")
    public ResponseEntity<?> updateProfile(@RequestBody UpdateProfileRequest request, 
                                            Authentication authentication) {
        String username = authentication.getName();
        Optional<User> userOpt = userService.findByUsername(username);
        if (userOpt.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "用户不存在"));
        }
        
        User user = userService.updateUserInfo(userOpt.get(), request.getPhone(), request.getAvatar());
        return ResponseEntity.ok(Map.of(
            "message", "更新成功",
            "phone", user.getPhone(),
            "avatar", user.getAvatar()
        ));
    }
    
    @PutMapping("/security-question")
    public ResponseEntity<?> updateSecurityQuestion(@RequestBody UpdateSecurityQuestionRequest request,
                                                      Authentication authentication) {
        String username = authentication.getName();
        Optional<User> userOpt = userService.findByUsername(username);
        if (userOpt.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "用户不存在"));
        }
        
        if (request.getSecurityQuestion() == null || request.getSecurityQuestion().isEmpty() ||
            request.getSecurityAnswer() == null || request.getSecurityAnswer().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "密保问题和答案不能为空"));
        }
        
        User user = userService.updateSecurityQuestion(userOpt.get(), 
            request.getSecurityQuestion(), request.getSecurityAnswer());
        
        return ResponseEntity.ok(Map.of(
            "message", "密保问题更新成功",
            "securityQuestion", user.getSecurityQuestion()
        ));
    }
}

@Data
class ChangePasswordRequest {
    private String oldPassword;
    private String newPassword;
}

@Data
class UpdateProfileRequest {
    private String phone;
    private String avatar;
}

@Data
class UpdateSecurityQuestionRequest {
    private String securityQuestion;
    private String securityAnswer;
}
