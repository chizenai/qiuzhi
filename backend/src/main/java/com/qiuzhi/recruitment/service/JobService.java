package com.qiuzhi.recruitment.service;

import com.qiuzhi.recruitment.entity.Job;
import com.qiuzhi.recruitment.entity.Recruiter;
import com.qiuzhi.recruitment.repository.JobRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
public class JobService {
    
    @Autowired
    private JobRepository jobRepository;
    
    @Transactional
    public Job createJob(Job job, Recruiter recruiter) {
        job.setRecruiter(recruiter);
        job.setStatus(1);
        job.setViewCount(0);
        return jobRepository.save(job);
    }
    
    @Transactional
    public Job updateJob(Job job) {
        return jobRepository.save(job);
    }
    
    @Transactional
    public void deleteJob(Long id) {
        jobRepository.deleteById(id);
    }
    
    public Optional<Job> findById(Long id) {
        return jobRepository.findById(id);
    }
    
    public List<Job> findByRecruiter(Recruiter recruiter) {
        return jobRepository.findByRecruiter(recruiter);
    }
    
    public Page<Job> findAllActiveJobs(int page, int size) {
        return jobRepository.findByStatusOrderByCreatedAtDesc(1, 
            PageRequest.of(page, size, Sort.by("createdAt").descending()));
    }
    
    public Page<Job> searchJobs(String keyword, String city, String category, int page, int size) {
        return jobRepository.searchJobs(keyword, city, category,
            PageRequest.of(page, size, Sort.by("createdAt").descending()));
    }
    
    @Transactional
    public void incrementViewCount(Long jobId) {
        jobRepository.findById(jobId).ifPresent(job -> {
            job.setViewCount(job.getViewCount() + 1);
            jobRepository.save(job);
        });
    }
}
