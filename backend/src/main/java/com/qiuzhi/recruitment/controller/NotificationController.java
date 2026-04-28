package com.qiuzhi.recruitment.controller;

import com.qiuzhi.recruitment.entity.Notification;
import com.qiuzhi.recruitment.entity.User;
import com.qiuzhi.recruitment.service.NotificationService;
import com.qiuzhi.recruitment.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    
    @Autowired
    private NotificationService notificationService;
    
    @Autowired
    private UserService userService;
    
    @GetMapping
    public ResponseEntity<?> getNotifications(Authentication authentication,
                                               @RequestParam(required = false) Boolean unread) {
        String username = authentication.getName();
        Optional<User> userOpt = userService.findByUsername(username);
        if (userOpt.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "用户不存在"));
        }
        
        List<Notification> notifications;
        if (Boolean.TRUE.equals(unread)) {
            notifications = notificationService.findUnreadByUser(userOpt.get());
        } else {
            notifications = notificationService.findByUser(userOpt.get());
        }
        return ResponseEntity.ok(notifications);
    }
    
    @GetMapping("/unread-count")
    public ResponseEntity<?> getUnreadCount(Authentication authentication) {
        String username = authentication.getName();
        Optional<User> userOpt = userService.findByUsername(username);
        if (userOpt.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "用户不存在"));
        }
        
        long count = notificationService.countUnreadByUser(userOpt.get());
        return ResponseEntity.ok(Map.of("count", count));
    }
    
    @PutMapping("/{id}/read")
    public ResponseEntity<?> markAsRead(@PathVariable Long id, Authentication authentication) {
        String username = authentication.getName();
        Optional<User> userOpt = userService.findByUsername(username);
        if (userOpt.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "用户不存在"));
        }
        
        Notification notification = notificationService.markAsRead(id, userOpt.get().getId());
        if (notification != null) {
            return ResponseEntity.ok(notification);
        }
        return ResponseEntity.notFound().build();
    }
    
    @PutMapping("/read-all")
    public ResponseEntity<?> markAllAsRead(Authentication authentication) {
        String username = authentication.getName();
        Optional<User> userOpt = userService.findByUsername(username);
        if (userOpt.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "用户不存在"));
        }
        
        notificationService.markAllAsRead(userOpt.get());
        return ResponseEntity.ok(Map.of("message", "全部已读"));
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteNotification(@PathVariable Long id, Authentication authentication) {
        String username = authentication.getName();
        Optional<User> userOpt = userService.findByUsername(username);
        if (userOpt.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "用户不存在"));
        }
        
        notificationService.deleteNotification(id, userOpt.get().getId());
        return ResponseEntity.ok(Map.of("message", "删除成功"));
    }
    
    @DeleteMapping("/all")
    public ResponseEntity<?> deleteAll(Authentication authentication) {
        String username = authentication.getName();
        Optional<User> userOpt = userService.findByUsername(username);
        if (userOpt.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "用户不存在"));
        }
        
        notificationService.deleteAllByUser(userOpt.get());
        return ResponseEntity.ok(Map.of("message", "清空成功"));
    }
}
