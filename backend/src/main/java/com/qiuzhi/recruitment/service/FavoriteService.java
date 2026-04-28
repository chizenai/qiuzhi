package com.qiuzhi.recruitment.service;

import com.qiuzhi.recruitment.entity.Favorite;
import com.qiuzhi.recruitment.entity.Job;
import com.qiuzhi.recruitment.entity.User;
import com.qiuzhi.recruitment.repository.FavoriteRepository;
import com.qiuzhi.recruitment.repository.JobRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
public class FavoriteService {
    
    @Autowired
    private FavoriteRepository favoriteRepository;
    
    @Autowired
    private JobRepository jobRepository;
    
    public List<Favorite> findByUser(User user) {
        return favoriteRepository.findByUserOrderByCreatedAtDesc(user);
    }
    
    public boolean isFavorite(User user, Long jobId) {
        Optional<Job> jobOpt = jobRepository.findById(jobId);
        if (jobOpt.isPresent()) {
            return favoriteRepository.existsByUserAndJob(user, jobOpt.get());
        }
        return false;
    }
    
    @Transactional
    public Favorite addFavorite(User user, Long jobId) {
        Optional<Job> jobOpt = jobRepository.findById(jobId);
        if (jobOpt.isPresent()) {
            Job job = jobOpt.get();
            if (favoriteRepository.existsByUserAndJob(user, job)) {
                throw new RuntimeException("该职位已收藏");
            }
            Favorite favorite = new Favorite();
            favorite.setUser(user);
            favorite.setJob(job);
            return favoriteRepository.save(favorite);
        }
        throw new RuntimeException("职位不存在");
    }
    
    @Transactional
    public void removeFavorite(User user, Long jobId) {
        Optional<Job> jobOpt = jobRepository.findById(jobId);
        if (jobOpt.isPresent()) {
            favoriteRepository.deleteByUserAndJob(user, jobOpt.get());
        }
    }
    
    @Transactional
    public void removeFavoriteById(User user, Long favoriteId) {
        Optional<Favorite> favoriteOpt = favoriteRepository.findById(favoriteId);
        if (favoriteOpt.isPresent() && favoriteOpt.get().getUser().getId().equals(user.getId())) {
            favoriteRepository.deleteById(favoriteId);
        }
    }
}
