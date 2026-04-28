package com.qiuzhi.recruitment.repository;

import com.qiuzhi.recruitment.entity.SecurityQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface SecurityQuestionRepository extends JpaRepository<SecurityQuestion, Long> {
    List<SecurityQuestion> findByStatusOrderBySortOrderAsc(Integer status);
}
