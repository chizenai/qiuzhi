package com.qiuzhi.recruitment.service;

import com.qiuzhi.recruitment.entity.Role;
import com.qiuzhi.recruitment.entity.RoleApplication;
import com.qiuzhi.recruitment.entity.User;
import com.qiuzhi.recruitment.repository.RoleApplicationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
public class RoleApplicationService {
    
    @Autowired
    private RoleApplicationRepository roleApplicationRepository;
    
    @Autowired
    private UserService userService;
    
    @Transactional
    public RoleApplication createApplication(User user, String targetRole, String reason) {
        Optional<RoleApplication> existing = roleApplicationRepository.findByUserAndStatus(
            user, RoleApplication.STATUS_PENDING
        );
        
        if (existing.isPresent()) {
            RoleApplication app = existing.get();
            String roleName = app.getTargetRole().equals("JOB_SEEKER") ? "求职者" : "招聘者";
            throw new RuntimeException("您已有一个待审核的" + roleName + "申请，请等待管理员审核后再提交新申请");
        }
        
        if (user.getRoles().stream().anyMatch(r -> r.getName().equals(targetRole))) {
            String roleName = targetRole.equals("JOB_SEEKER") ? "求职者" : "招聘者";
            throw new RuntimeException("您已经是" + roleName + "了，无需重复申请");
        }
        
        RoleApplication application = new RoleApplication();
        application.setUser(user);
        application.setTargetRole(targetRole);
        application.setReason(reason);
        application.setStatus(RoleApplication.STATUS_PENDING);
        
        return roleApplicationRepository.save(application);
    }
    
    @Transactional
    public RoleApplication approveApplication(Long applicationId) {
        RoleApplication application = roleApplicationRepository.findById(applicationId)
            .orElseThrow(() -> new RuntimeException("Application not found"));
        
        if (application.getStatus() != RoleApplication.STATUS_PENDING) {
            throw new RuntimeException("Application is not pending");
        }
        
        User user = application.getUser();
        String roleName = application.getTargetRole();
        
        String roleEnum = switch (roleName.toUpperCase()) {
            case "JOB_SEEKER", "JOBSEEKER" -> Role.JOB_SEEKER;
            case "RECRUITER" -> Role.RECRUITER;
            default -> throw new RuntimeException("Invalid role");
        };
        
        userService.addRoleToUser(user, roleEnum);
        
        application.setStatus(RoleApplication.STATUS_APPROVED);
        return roleApplicationRepository.save(application);
    }
    
    @Transactional
    public RoleApplication rejectApplication(Long applicationId, String rejectReason) {
        RoleApplication application = roleApplicationRepository.findById(applicationId)
            .orElseThrow(() -> new RuntimeException("Application not found"));
        
        if (application.getStatus() != RoleApplication.STATUS_PENDING) {
            throw new RuntimeException("Application is not pending");
        }
        
        application.setStatus(RoleApplication.STATUS_REJECTED);
        application.setRejectReason(rejectReason);
        return roleApplicationRepository.save(application);
    }
    
    public List<RoleApplication> findPendingApplications() {
        return roleApplicationRepository.findByStatus(RoleApplication.STATUS_PENDING);
    }
    
    public List<RoleApplication> findByUser(User user) {
        return roleApplicationRepository.findByUser(user);
    }
    
    public Optional<RoleApplication> findById(Long id) {
        return roleApplicationRepository.findById(id);
    }
}
