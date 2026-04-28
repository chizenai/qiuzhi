package com.qiuzhi.recruitment.service;

import com.qiuzhi.recruitment.entity.Job;
import com.qiuzhi.recruitment.entity.JobApplication;
import com.qiuzhi.recruitment.entity.JobSeeker;
import com.qiuzhi.recruitment.repository.JobApplicationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
public class JobApplicationService {
    
    @Autowired
    private JobApplicationRepository jobApplicationRepository;
    
    @Transactional
    public JobApplication applyForJob(Job job, JobSeeker jobSeeker, String resumeUrl, String coverLetter) {
        if (jobApplicationRepository.existsByJobAndJobSeeker(job, jobSeeker)) {
            throw new RuntimeException("You have already applied for this job");
        }
        
        JobApplication application = new JobApplication();
        application.setJob(job);
        application.setJobSeeker(jobSeeker);
        application.setResumeUrl(resumeUrl);
        application.setCoverLetter(coverLetter);
        application.setStatus(JobApplication.STATUS_PENDING);
        
        return jobApplicationRepository.save(application);
    }
    
    @Transactional
    public JobApplication updateStatus(Long applicationId, Integer status) {
        JobApplication application = jobApplicationRepository.findById(applicationId)
            .orElseThrow(() -> new RuntimeException("Application not found"));
        application.setStatus(status);
        return jobApplicationRepository.save(application);
    }
    
    public List<JobApplication> findByJobSeeker(JobSeeker jobSeeker) {
        return jobApplicationRepository.findByJobSeeker(jobSeeker);
    }
    
    public List<JobApplication> findByRecruiterId(Long recruiterId) {
        return jobApplicationRepository.findByJobRecruiterId(recruiterId);
    }
    
    public Optional<JobApplication> findById(Long id) {
        return jobApplicationRepository.findById(id);
    }
}
