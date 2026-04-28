package com.qiuzhi.recruitment.repository;

import com.qiuzhi.recruitment.entity.Job;
import com.qiuzhi.recruitment.entity.JobApplication;
import com.qiuzhi.recruitment.entity.JobSeeker;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {
    List<JobApplication> findByJobSeeker(JobSeeker jobSeeker);
    List<JobApplication> findByJob(Job job);
    List<JobApplication> findByJobRecruiterId(Long recruiterId);
    Optional<JobApplication> findByJobAndJobSeeker(Job job, JobSeeker jobSeeker);
    boolean existsByJobAndJobSeeker(Job job, JobSeeker jobSeeker);
}
