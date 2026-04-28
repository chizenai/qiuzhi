package com.qiuzhi.recruitment.controller;

import com.qiuzhi.recruitment.entity.Favorite;
import com.qiuzhi.recruitment.entity.Job;
import com.qiuzhi.recruitment.entity.User;
import com.qiuzhi.recruitment.service.FavoriteService;
import com.qiuzhi.recruitment.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/favorites")
public class FavoriteController {
    
    @Autowired
    private FavoriteService favoriteService;
    
    @Autowired
    private UserService userService;
    
    @GetMapping
    public ResponseEntity<?> getFavorites(Authentication authentication) {
        String username = authentication.getName();
        Optional<User> userOpt = userService.findByUsername(username);
        if (userOpt.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "用户不存在"));
        }
        
        List<Favorite> favorites = favoriteService.findByUser(userOpt.get());
        List<Map<String, Object>> result = favorites.stream().map(fav -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", fav.getId());
            map.put("createdAt", fav.getCreatedAt());
            Job job = fav.getJob();
            if (job != null) {
                map.put("jobId", job.getId());
                map.put("jobTitle", job.getTitle());
                map.put("salaryDisplay", job.getSalaryDisplay());
                map.put("city", job.getCity());
                map.put("education", job.getEducation());
                map.put("workExperience", job.getWorkExperience());
            }
            return map;
        }).collect(Collectors.toList());
        
        return ResponseEntity.ok(result);
    }
    
    @PostMapping("/{jobId}")
    public ResponseEntity<?> addFavorite(@PathVariable Long jobId, Authentication authentication) {
        String username = authentication.getName();
        Optional<User> userOpt = userService.findByUsername(username);
        if (userOpt.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "用户不存在"));
        }
        
        try {
            Favorite favorite = favoriteService.addFavorite(userOpt.get(), jobId);
            return ResponseEntity.ok(Map.of("message", "收藏成功", "favoriteId", favorite.getId()));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    @DeleteMapping("/{jobId}")
    public ResponseEntity<?> removeFavorite(@PathVariable Long jobId, Authentication authentication) {
        String username = authentication.getName();
        Optional<User> userOpt = userService.findByUsername(username);
        if (userOpt.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "用户不存在"));
        }
        
        favoriteService.removeFavorite(userOpt.get(), jobId);
        return ResponseEntity.ok(Map.of("message", "取消收藏成功"));
    }
    
    @DeleteMapping("/by-id/{favoriteId}")
    public ResponseEntity<?> removeFavoriteById(@PathVariable Long favoriteId, Authentication authentication) {
        String username = authentication.getName();
        Optional<User> userOpt = userService.findByUsername(username);
        if (userOpt.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "用户不存在"));
        }
        
        favoriteService.removeFavoriteById(userOpt.get(), favoriteId);
        return ResponseEntity.ok(Map.of("message", "取消收藏成功"));
    }
    
    @GetMapping("/check/{jobId}")
    public ResponseEntity<?> checkFavorite(@PathVariable Long jobId, Authentication authentication) {
        String username = authentication.getName();
        Optional<User> userOpt = userService.findByUsername(username);
        if (userOpt.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "用户不存在"));
        }
        
        boolean isFavorite = favoriteService.isFavorite(userOpt.get(), jobId);
        return ResponseEntity.ok(Map.of("isFavorite", isFavorite));
    }
}
