package com.qiuzhi.recruitment.service;

import com.qiuzhi.recruitment.entity.FAQ;
import com.qiuzhi.recruitment.repository.FAQRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
public class FAQService {
    
    @Autowired
    private FAQRepository faqRepository;
    
    public List<FAQ> findAllActive() {
        return faqRepository.findByStatusOrderBySortOrderAsc(1);
    }
    
    public List<FAQ> findByCategory(String category) {
        return faqRepository.findByCategoryAndStatusOrderBySortOrderAsc(category, 1);
    }
    
    public List<FAQ> findAll() {
        return faqRepository.findAllByOrderBySortOrderAsc();
    }
    
    public Optional<FAQ> findById(Long id) {
        return faqRepository.findById(id);
    }
    
    @Transactional
    public FAQ incrementViewCount(Long id) {
        Optional<FAQ> faqOpt = faqRepository.findById(id);
        if (faqOpt.isPresent()) {
            FAQ faq = faqOpt.get();
            faq.setViewCount(faq.getViewCount() + 1);
            return faqRepository.save(faq);
        }
        return null;
    }
    
    @Transactional
    public FAQ createFAQ(FAQ faq) {
        return faqRepository.save(faq);
    }
    
    @Transactional
    public FAQ updateFAQ(Long id, FAQ faqDetails) {
        Optional<FAQ> faqOpt = faqRepository.findById(id);
        if (faqOpt.isPresent()) {
            FAQ faq = faqOpt.get();
            faq.setCategory(faqDetails.getCategory());
            faq.setQuestion(faqDetails.getQuestion());
            faq.setAnswer(faqDetails.getAnswer());
            faq.setSortOrder(faqDetails.getSortOrder());
            faq.setStatus(faqDetails.getStatus());
            return faqRepository.save(faq);
        }
        return null;
    }
    
    @Transactional
    public void deleteFAQ(Long id) {
        faqRepository.deleteById(id);
    }
}
