package com.qiuzhi.recruitment.repository;

import com.qiuzhi.recruitment.entity.RoleApplication;
import com.qiuzhi.recruitment.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface RoleApplicationRepository extends JpaRepository<RoleApplication, Long> {
    List<RoleApplication> findByStatus(Integer status);
    List<RoleApplication> findByUser(User user);
    Optional<RoleApplication> findByUserAndStatus(User user, Integer status);
}
