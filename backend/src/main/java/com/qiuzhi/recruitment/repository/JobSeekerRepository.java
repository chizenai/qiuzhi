package com.qiuzhi.recruitment.repository;

import com.qiuzhi.recruitment.entity.JobSeeker;
import com.qiuzhi.recruitment.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface JobSeekerRepository extends JpaRepository<JobSeeker, Long> {
    Optional<JobSeeker> findByUser(User user);
    Optional<JobSeeker> findByUserId(Long userId);
}
