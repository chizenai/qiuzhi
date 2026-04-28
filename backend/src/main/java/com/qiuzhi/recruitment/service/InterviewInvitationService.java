package com.qiuzhi.recruitment.service;

import com.qiuzhi.recruitment.entity.InterviewInvitation;
import com.qiuzhi.recruitment.entity.JobApplication;
import com.qiuzhi.recruitment.entity.JobSeeker;
import com.qiuzhi.recruitment.entity.Recruiter;
import com.qiuzhi.recruitment.repository.InterviewInvitationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
public class InterviewInvitationService {
    
    @Autowired
    private InterviewInvitationRepository interviewInvitationRepository;
    
    public List<InterviewInvitation> findByJobSeeker(JobSeeker jobSeeker) {
        return interviewInvitationRepository.findByJobSeekerOrderByCreatedAtDesc(jobSeeker);
    }
    
    public List<InterviewInvitation> findByRecruiter(Recruiter recruiter) {
        return interviewInvitationRepository.findByRecruiterOrderByCreatedAtDesc(recruiter);
    }
    
    public Optional<InterviewInvitation> findById(Long id) {
        return interviewInvitationRepository.findById(id);
    }
    
    @Transactional
    public InterviewInvitation createInvitation(InterviewInvitation invitation) {
        return interviewInvitationRepository.save(invitation);
    }
    
    @Transactional
    public InterviewInvitation updateStatus(Long id, Integer status, Long jobSeekerId) {
        Optional<InterviewInvitation> invitationOpt = interviewInvitationRepository.findById(id);
        if (invitationOpt.isPresent()) {
            InterviewInvitation invitation = invitationOpt.get();
            if (invitation.getJobSeeker().getId().equals(jobSeekerId)) {
                invitation.setStatus(status);
                return interviewInvitationRepository.save(invitation);
            }
        }
        return null;
    }
    
    @Transactional
    public InterviewInvitation updateInvitation(Long id, InterviewInvitation details) {
        Optional<InterviewInvitation> invitationOpt = interviewInvitationRepository.findById(id);
        if (invitationOpt.isPresent()) {
            InterviewInvitation invitation = invitationOpt.get();
            invitation.setInterviewTime(details.getInterviewTime());
            invitation.setInterviewLocation(details.getInterviewLocation());
            invitation.setInterviewType(details.getInterviewType());
            invitation.setContactPerson(details.getContactPerson());
            invitation.setContactPhone(details.getContactPhone());
            invitation.setNotes(details.getNotes());
            return interviewInvitationRepository.save(invitation);
        }
        return null;
    }
}
