package com.qiuzhi.recruitment.repository;

import com.qiuzhi.recruitment.entity.InterviewInvitation;
import com.qiuzhi.recruitment.entity.JobSeeker;
import com.qiuzhi.recruitment.entity.Recruiter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface InterviewInvitationRepository extends JpaRepository<InterviewInvitation, Long> {
    List<InterviewInvitation> findByJobSeekerOrderByCreatedAtDesc(JobSeeker jobSeeker);
    List<InterviewInvitation> findByRecruiterOrderByCreatedAtDesc(Recruiter recruiter);
}
