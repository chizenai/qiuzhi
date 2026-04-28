package com.qiuzhi.recruitment.repository;

import com.qiuzhi.recruitment.entity.FAQ;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface FAQRepository extends JpaRepository<FAQ, Long> {
    List<FAQ> findByStatusOrderBySortOrderAsc(Integer status);
    List<FAQ> findByCategoryAndStatusOrderBySortOrderAsc(String category, Integer status);
    List<FAQ> findAllByOrderBySortOrderAsc();
}
