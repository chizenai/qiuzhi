package com.qiuzhi.recruitment.repository;

import com.qiuzhi.recruitment.entity.Exam;
import com.qiuzhi.recruitment.entity.Recruiter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ExamRepository extends JpaRepository<Exam, Long> {
    List<Exam> findByRecruiter(Recruiter recruiter);
    List<Exam> findByRecruiterOrderByCreatedAtDesc(Recruiter recruiter);
}
