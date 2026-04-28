package com.qiuzhi.recruitment.controller;

import com.qiuzhi.recruitment.entity.SecurityQuestion;
import com.qiuzhi.recruitment.entity.User;
import com.qiuzhi.recruitment.service.SecurityQuestionService;
import com.qiuzhi.recruitment.service.UserService;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/password-reset")
public class PasswordResetController {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private SecurityQuestionService securityQuestionService;
    
    @GetMapping("/questions")
    public ResponseEntity<?> getSecurityQuestions() {
        List<SecurityQuestion> questions = securityQuestionService.findAllActive();
        return ResponseEntity.ok(questions);
    }
    
    @PostMapping("/check-username")
    public ResponseEntity<?> checkUsername(@RequestBody CheckUsernameRequest request) {
        Optional<User> userOpt = userService.findByUsername(request.getUsername());
        if (userOpt.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "用户名不存在"));
        }
        
        User user = userOpt.get();
        if (user.getSecurityQuestion() == null || user.getSecurityQuestion().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "该用户未设置密保问题，请联系管理员"));
        }
        
        Map<String, Object> response = new HashMap<>();
        response.put("securityQuestion", user.getSecurityQuestion());
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/verify-answer")
    public ResponseEntity<?> verifyAnswer(@RequestBody VerifyAnswerRequest request) {
        boolean valid = userService.validateSecurityAnswer(request.getUsername(), request.getAnswer());
        if (!valid) {
            return ResponseEntity.badRequest().body(Map.of("error", "密保答案错误"));
        }
        
        return ResponseEntity.ok(Map.of("message", "验证成功", "valid", true));
    }
    
    @PostMapping("/reset")
    public ResponseEntity<?> resetPassword(@RequestBody ResetPasswordRequest request) {
        Optional<User> userOpt = userService.findByUsername(request.getUsername());
        if (userOpt.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "用户名不存在"));
        }
        
        boolean valid = userService.validateSecurityAnswer(request.getUsername(), request.getAnswer());
        if (!valid) {
            return ResponseEntity.badRequest().body(Map.of("error", "密保答案错误"));
        }
        
        if (request.getNewPassword() == null || request.getNewPassword().length() < 6) {
            return ResponseEntity.badRequest().body(Map.of("error", "密码长度至少6位"));
        }
        
        boolean success = userService.resetPassword(request.getUsername(), request.getNewPassword());
        if (success) {
            return ResponseEntity.ok(Map.of("message", "密码重置成功"));
        }
        return ResponseEntity.badRequest().body(Map.of("error", "密码重置失败"));
    }
}

@Data
class CheckUsernameRequest {
    private String username;
}

@Data
class VerifyAnswerRequest {
    private String username;
    private String answer;
}

@Data
class ResetPasswordRequest {
    private String username;
    private String answer;
    private String newPassword;
}
