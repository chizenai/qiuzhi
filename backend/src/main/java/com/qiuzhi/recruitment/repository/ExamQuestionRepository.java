package com.qiuzhi.recruitment.repository;

import com.qiuzhi.recruitment.entity.Exam;
import com.qiuzhi.recruitment.entity.ExamQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ExamQuestionRepository extends JpaRepository<ExamQuestion, Long> {
    List<ExamQuestion> findByExamOrderBySortOrderAsc(Exam exam);
    void deleteByExam(Exam exam);
}
