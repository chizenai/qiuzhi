package com.qiuzhi.recruitment.controller;

import com.qiuzhi.recruitment.entity.Message;
import com.qiuzhi.recruitment.entity.User;
import com.qiuzhi.recruitment.service.MessageService;
import com.qiuzhi.recruitment.service.UserService;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/messages")
public class MessageController {
    
    @Autowired
    private MessageService messageService;
    
    @Autowired
    private UserService userService;
    
    @PostMapping
    public ResponseEntity<?> sendMessage(@RequestBody SendMessageRequest request, Authentication authentication) {
        String username = authentication.getName();
        User sender = userService.findByUsername(username).orElseThrow();
        
        User receiver = userService.findById(request.getReceiverId())
            .orElseThrow(() -> new RuntimeException("Receiver not found"));
        
        Message message = messageService.sendMessage(sender, receiver, request.getContent(), request.getType());
        return ResponseEntity.ok(buildMessageInfo(message));
    }
    
    @GetMapping("/conversation/{otherUserId}")
    public ResponseEntity<?> getConversation(@PathVariable Long otherUserId, Authentication authentication) {
        String username = authentication.getName();
        User currentUser = userService.findByUsername(username).orElseThrow();
        
        User otherUser = userService.findById(otherUserId)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        List<Message> messages = messageService.getConversation(currentUser, otherUser);
        messageService.markAsRead(messages.stream()
            .filter(m -> m.getReceiver().getId().equals(currentUser.getId()))
            .toList());
        
        return ResponseEntity.ok(messages.stream().map(this::buildMessageInfo).toList());
    }
    
    @GetMapping("/unread-count")
    public ResponseEntity<?> getUnreadCount(Authentication authentication) {
        String username = authentication.getName();
        User user = userService.findByUsername(username).orElseThrow();
        
        long count = messageService.getUnreadCount(user);
        return ResponseEntity.ok(Map.of("count", count));
    }
    
    private Map<String, Object> buildMessageInfo(Message msg) {
        Map<String, Object> info = new HashMap<>();
        info.put("id", msg.getId());
        info.put("content", msg.getContent());
        info.put("type", msg.getType());
        info.put("isRead", msg.getIsRead());
        info.put("createdAt", msg.getCreatedAt());
        
        if (msg.getSender() != null) {
            Map<String, Object> senderInfo = new HashMap<>();
            senderInfo.put("id", msg.getSender().getId());
            senderInfo.put("username", msg.getSender().getUsername());
            senderInfo.put("avatar", msg.getSender().getAvatar());
            info.put("sender", senderInfo);
        }
        
        if (msg.getReceiver() != null) {
            Map<String, Object> receiverInfo = new HashMap<>();
            receiverInfo.put("id", msg.getReceiver().getId());
            receiverInfo.put("username", msg.getReceiver().getUsername());
            receiverInfo.put("avatar", msg.getReceiver().getAvatar());
            info.put("receiver", receiverInfo);
        }
        
        return info;
    }
}

@Data
class SendMessageRequest {
    private Long receiverId;
    private String content;
    private Integer type = 0;
}
