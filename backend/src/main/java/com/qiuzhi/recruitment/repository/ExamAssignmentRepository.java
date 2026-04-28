package com.qiuzhi.recruitment.repository;

import com.qiuzhi.recruitment.entity.Exam;
import com.qiuzhi.recruitment.entity.ExamAssignment;
import com.qiuzhi.recruitment.entity.JobSeeker;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ExamAssignmentRepository extends JpaRepository<ExamAssignment, Long> {
    List<ExamAssignment> findByExam(Exam exam);
    List<ExamAssignment> findByJobSeeker(JobSeeker jobSeeker);
    Optional<ExamAssignment> findByExamAndJobSeeker(Exam exam, JobSeeker jobSeeker);
    List<ExamAssignment> findByExamRecruiterIdOrderByCreatedAtDesc(Long recruiterId);
}
