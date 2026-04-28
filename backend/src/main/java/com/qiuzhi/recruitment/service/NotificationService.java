package com.qiuzhi.recruitment.service;

import com.qiuzhi.recruitment.entity.Notification;
import com.qiuzhi.recruitment.entity.User;
import com.qiuzhi.recruitment.repository.NotificationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
public class NotificationService {
    
    @Autowired
    private NotificationRepository notificationRepository;
    
    public List<Notification> findByUser(User user) {
        return notificationRepository.findByUserOrderByCreatedAtDesc(user);
    }
    
    public List<Notification> findUnreadByUser(User user) {
        return notificationRepository.findByUserAndIsReadOrderByCreatedAtDesc(user, false);
    }
    
    public long countUnreadByUser(User user) {
        return notificationRepository.countByUserAndIsRead(user, false);
    }
    
    @Transactional
    public Notification createNotification(Notification notification) {
        return notificationRepository.save(notification);
    }
    
    @Transactional
    public Notification markAsRead(Long id, Long userId) {
        Optional<Notification> notificationOpt = notificationRepository.findById(id);
        if (notificationOpt.isPresent()) {
            Notification notification = notificationOpt.get();
            if (notification.getUser().getId().equals(userId)) {
                notification.setIsRead(true);
                return notificationRepository.save(notification);
            }
        }
        return null;
    }
    
    @Transactional
    public void markAllAsRead(User user) {
        List<Notification> unread = notificationRepository.findByUserAndIsReadOrderByCreatedAtDesc(user, false);
        for (Notification notification : unread) {
            notification.setIsRead(true);
            notificationRepository.save(notification);
        }
    }
    
    @Transactional
    public void deleteNotification(Long id, Long userId) {
        Optional<Notification> notificationOpt = notificationRepository.findById(id);
        if (notificationOpt.isPresent() && notificationOpt.get().getUser().getId().equals(userId)) {
            notificationRepository.deleteById(id);
        }
    }
    
    @Transactional
    public void deleteAllByUser(User user) {
        notificationRepository.deleteByUser(user);
    }
}
