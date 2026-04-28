package com.qiuzhi.recruitment.service;

import com.qiuzhi.recruitment.entity.Role;
import com.qiuzhi.recruitment.entity.User;
import com.qiuzhi.recruitment.repository.RoleRepository;
import com.qiuzhi.recruitment.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

@Service
public class UserService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private RoleRepository roleRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Transactional
    public User registerUser(String username, String password, String email, 
                             String securityQuestion, String securityAnswer) {
        if (userRepository.existsByUsername(username)) {
            throw new RuntimeException("Username already exists");
        }
        if (userRepository.existsByEmail(email)) {
            throw new RuntimeException("Email already exists");
        }
        
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setEmail(email);
        user.setSecurityQuestion(securityQuestion);
        user.setSecurityAnswer(securityAnswer);
        user.setStatus(1);
        
        Role userRole = roleRepository.findByName(Role.USER)
            .orElseGet(() -> {
                Role newRole = new Role();
                newRole.setName(Role.USER);
                newRole.setDescription("普通用户");
                return roleRepository.save(newRole);
            });
        
        Set<Role> roles = new HashSet<>();
        roles.add(userRole);
        user.setRoles(roles);
        
        return userRepository.save(user);
    }
    
    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }
    
    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }
    
    public User save(User user) {
        return userRepository.save(user);
    }
    
    @Transactional
    public User addRoleToUser(User user, String roleName) {
        Role role = roleRepository.findByName(roleName)
            .orElseGet(() -> {
                Role newRole = new Role();
                newRole.setName(roleName);
                return roleRepository.save(newRole);
            });
        
        user.getRoles().add(role);
        return userRepository.save(user);
    }
    
    public boolean hasRole(User user, String roleName) {
        return user.getRoles().stream()
            .anyMatch(role -> role.getName().equals(roleName));
    }
    
    @Transactional
    public boolean validateSecurityAnswer(String username, String answer) {
        Optional<User> userOpt = userRepository.findByUsername(username);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            return user.getSecurityAnswer() != null && user.getSecurityAnswer().equals(answer);
        }
        return false;
    }
    
    @Transactional
    public boolean resetPassword(String username, String newPassword) {
        Optional<User> userOpt = userRepository.findByUsername(username);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            user.setPassword(passwordEncoder.encode(newPassword));
            userRepository.save(user);
            return true;
        }
        return false;
    }
    
    @Transactional
    public boolean changePassword(User user, String oldPassword, String newPassword) {
        if (passwordEncoder.matches(oldPassword, user.getPassword())) {
            user.setPassword(passwordEncoder.encode(newPassword));
            userRepository.save(user);
            return true;
        }
        return false;
    }
    
    @Transactional
    public User updateUserInfo(User user, String phone, String avatar) {
        if (phone != null) {
            user.setPhone(phone);
        }
        if (avatar != null) {
            user.setAvatar(avatar);
        }
        return userRepository.save(user);
    }
    
    @Transactional
    public User updateSecurityQuestion(User user, String securityQuestion, String securityAnswer) {
        user.setSecurityQuestion(securityQuestion);
        user.setSecurityAnswer(securityAnswer);
        return userRepository.save(user);
    }
}
