package com.qiuzhi.recruitment.service;

import com.qiuzhi.recruitment.entity.JobSeeker;
import com.qiuzhi.recruitment.entity.User;
import com.qiuzhi.recruitment.repository.JobSeekerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Optional;

@Service
public class JobSeekerService {
    
    @Autowired
    private JobSeekerRepository jobSeekerRepository;
    
    @Transactional
    public JobSeeker createJobSeeker(JobSeeker jobSeeker, User user) {
        jobSeeker.setUser(user);
        jobSeeker.setStatus(1);
        return jobSeekerRepository.save(jobSeeker);
    }
    
    @Transactional
    public JobSeeker updateJobSeeker(JobSeeker jobSeeker) {
        return jobSeekerRepository.save(jobSeeker);
    }
    
    public Optional<JobSeeker> findById(Long id) {
        return jobSeekerRepository.findById(id);
    }
    
    public Optional<JobSeeker> findByUser(User user) {
        return jobSeekerRepository.findByUser(user);
    }
    
    public Optional<JobSeeker> findByUserId(Long userId) {
        return jobSeekerRepository.findByUserId(userId);
    }
}
