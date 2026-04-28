package com.qiuzhi.recruitment.controller;

import com.qiuzhi.recruitment.entity.FAQ;
import com.qiuzhi.recruitment.entity.Role;
import com.qiuzhi.recruitment.entity.User;
import com.qiuzhi.recruitment.service.FAQService;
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
@RequestMapping("/api/faq")
public class FAQController {
    
    @Autowired
    private FAQService faqService;
    
    @Autowired
    private UserService userService;
    
    @GetMapping("/list")
    public ResponseEntity<?> getActiveFAQs(@RequestParam(required = false) String category) {
        List<FAQ> faqs;
        if (category != null && !category.isEmpty()) {
            faqs = faqService.findByCategory(category);
        } else {
            faqs = faqService.findAllActive();
        }
        return ResponseEntity.ok(faqs);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<?> getFAQById(@PathVariable Long id) {
        Optional<FAQ> faqOpt = faqService.findById(id);
        if (faqOpt.isPresent()) {
            faqService.incrementViewCount(id);
            return ResponseEntity.ok(faqOpt.get());
        }
        return ResponseEntity.notFound().build();
    }
    
    @GetMapping("/admin/list")
    public ResponseEntity<?> getAllFAQs(Authentication authentication) {
        String username = authentication.getName();
        Optional<User> userOpt = userService.findByUsername(username);
        if (userOpt.isEmpty() || !userService.hasRole(userOpt.get(), Role.ADMIN)) {
            return ResponseEntity.status(403).body(Map.of("error", "无权限"));
        }
        List<FAQ> faqs = faqService.findAll();
        return ResponseEntity.ok(faqs);
    }
    
    @PostMapping("/admin")
    public ResponseEntity<?> createFAQ(@RequestBody FAQ faq, Authentication authentication) {
        String username = authentication.getName();
        Optional<User> userOpt = userService.findByUsername(username);
        if (userOpt.isEmpty() || !userService.hasRole(userOpt.get(), Role.ADMIN)) {
            return ResponseEntity.status(403).body(Map.of("error", "无权限"));
        }
        FAQ created = faqService.createFAQ(faq);
        return ResponseEntity.ok(created);
    }
    
    @PutMapping("/admin/{id}")
    public ResponseEntity<?> updateFAQ(@PathVariable Long id, @RequestBody FAQ faq, 
                                        Authentication authentication) {
        String username = authentication.getName();
        Optional<User> userOpt = userService.findByUsername(username);
        if (userOpt.isEmpty() || !userService.hasRole(userOpt.get(), Role.ADMIN)) {
            return ResponseEntity.status(403).body(Map.of("error", "无权限"));
        }
        FAQ updated = faqService.updateFAQ(id, faq);
        if (updated != null) {
            return ResponseEntity.ok(updated);
        }
        return ResponseEntity.notFound().build();
    }
    
    @DeleteMapping("/admin/{id}")
    public ResponseEntity<?> deleteFAQ(@PathVariable Long id, Authentication authentication) {
        String username = authentication.getName();
        Optional<User> userOpt = userService.findByUsername(username);
        if (userOpt.isEmpty() || !userService.hasRole(userOpt.get(), Role.ADMIN)) {
            return ResponseEntity.status(403).body(Map.of("error", "无权限"));
        }
        faqService.deleteFAQ(id);
        return ResponseEntity.ok(Map.of("message", "删除成功"));
    }
}
