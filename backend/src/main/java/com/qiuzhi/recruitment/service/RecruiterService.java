package com.qiuzhi.recruitment.service;

import com.qiuzhi.recruitment.entity.Recruiter;
import com.qiuzhi.recruitment.entity.User;
import com.qiuzhi.recruitment.repository.RecruiterRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Optional;

@Service
public class RecruiterService {
    
    @Autowired
    private RecruiterRepository recruiterRepository;
    
    @Transactional
    public Recruiter createRecruiter(Recruiter recruiter, User user) {
        recruiter.setUser(user);
        recruiter.setStatus(1);
        return recruiterRepository.save(recruiter);
    }
    
    @Transactional
    public Recruiter updateRecruiter(Recruiter recruiter) {
        return recruiterRepository.save(recruiter);
    }
    
    public Optional<Recruiter> findById(Long id) {
        return recruiterRepository.findById(id);
    }
    
    public Optional<Recruiter> findByUser(User user) {
        return recruiterRepository.findByUser(user);
    }
    
    public Optional<Recruiter> findByUserId(Long userId) {
        return recruiterRepository.findByUserId(userId);
    }
}
