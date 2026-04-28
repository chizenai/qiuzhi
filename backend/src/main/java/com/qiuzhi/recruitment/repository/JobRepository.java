package com.qiuzhi.recruitment.repository;

import com.qiuzhi.recruitment.entity.Job;
import com.qiuzhi.recruitment.entity.Recruiter;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface JobRepository extends JpaRepository<Job, Long> {
    List<Job> findByRecruiter(Recruiter recruiter);
    Page<Job> findByStatusOrderByCreatedAtDesc(Integer status, Pageable pageable);
    
    @Query("SELECT j FROM Job j LEFT JOIN j.recruiter r WHERE j.status = 1 " +
           "AND (:keyword IS NULL OR :keyword = '' OR j.title LIKE %:keyword% OR j.description LIKE %:keyword% OR r.companyName LIKE %:keyword%) " +
           "AND (:city IS NULL OR :city = '' OR j.city = :city) " +
           "AND (:category IS NULL OR :category = '' OR j.category = :category)")
    Page<Job> searchJobs(
        @Param("keyword") String keyword,
        @Param("city") String city,
        @Param("category") String category,
        Pageable pageable
    );
}
