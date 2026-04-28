package com.qiuzhi.recruitment.service;

import com.qiuzhi.recruitment.entity.SecurityQuestion;
import com.qiuzhi.recruitment.repository.SecurityQuestionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class SecurityQuestionService {
    
    @Autowired
    private SecurityQuestionRepository securityQuestionRepository;
    
    public List<SecurityQuestion> findAllActive() {
        return securityQuestionRepository.findByStatusOrderBySortOrderAsc(1);
    }
    
    public List<SecurityQuestion> findAll() {
        return securityQuestionRepository.findAll();
    }
}
