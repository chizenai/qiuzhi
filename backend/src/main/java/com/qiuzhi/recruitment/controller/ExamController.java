package com.qiuzhi.recruitment.controller;

import com.qiuzhi.recruitment.entity.Exam;
import com.qiuzhi.recruitment.entity.ExamAssignment;
import com.qiuzhi.recruitment.entity.ExamQuestion;
import com.qiuzhi.recruitment.entity.JobSeeker;
import com.qiuzhi.recruitment.entity.Recruiter;
import com.qiuzhi.recruitment.entity.User;
import com.qiuzhi.recruitment.service.ExamService;
import com.qiuzhi.recruitment.service.JobSeekerService;
import com.qiuzhi.recruitment.service.RecruiterService;
import com.qiuzhi.recruitment.service.UserService;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/exams")
public class ExamController {
    
    @Autowired
    private ExamService examService;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private RecruiterService recruiterService;
    
    @Autowired
    private JobSeekerService jobSeekerService;
    
    @PostMapping
    public ResponseEntity<?> createExam(@RequestBody Exam exam, Authentication authentication) {
        String username = authentication.getName();
        User user = userService.findByUsername(username).orElseThrow();
        
        Recruiter recruiter = recruiterService.findByUser(user)
            .orElseThrow(() -> new RuntimeException("Not a recruiter"));
        
        Exam created = examService.createExam(exam, recruiter);
        return ResponseEntity.ok(buildExamInfo(created));
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<?> updateExam(@PathVariable Long id, @RequestBody Exam exam, Authentication authentication) {
        String username = authentication.getName();
        User user = userService.findByUsername(username).orElseThrow();
        
        Exam existing = examService.findById(id)
            .orElseThrow(() -> new RuntimeException("Exam not found"));
        
        if (!existing.getRecruiter().getUser().getId().equals(user.getId())) {
            return ResponseEntity.status(403).body(Map.of("error", "Not authorized"));
        }
        
        exam.setId(id);
        Exam updated = examService.updateExam(exam);
        return ResponseEntity.ok(buildExamInfo(updated));
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteExam(@PathVariable Long id, Authentication authentication) {
        String username = authentication.getName();
        User user = userService.findByUsername(username).orElseThrow();
        
        Exam exam = examService.findById(id)
            .orElseThrow(() -> new RuntimeException("Exam not found"));
        
        if (!exam.getRecruiter().getUser().getId().equals(user.getId())) {
            return ResponseEntity.status(403).body(Map.of("error", "Not authorized"));
        }
        
        examService.deleteExam(id);
        return ResponseEntity.ok(Map.of("message", "Exam deleted"));
    }
    
    @PostMapping("/{examId}/questions")
    public ResponseEntity<?> addQuestion(@PathVariable Long examId, @RequestBody ExamQuestion question, Authentication authentication) {
        String username = authentication.getName();
        User user = userService.findByUsername(username).orElseThrow();
        
        Exam exam = examService.findById(examId)
            .orElseThrow(() -> new RuntimeException("Exam not found"));
        
        if (!exam.getRecruiter().getUser().getId().equals(user.getId())) {
            return ResponseEntity.status(403).body(Map.of("error", "Not authorized"));
        }
        
        ExamQuestion created = examService.addQuestion(examId, question);
        return ResponseEntity.ok(created);
    }
    
    @PostMapping("/{examId}/import-excel")
    public ResponseEntity<?> importQuestionsFromExcel(@PathVariable Long examId, @RequestParam("file") MultipartFile file, Authentication authentication) {
        String username = authentication.getName();
        User user = userService.findByUsername(username).orElseThrow();
        
        Exam exam = examService.findById(examId)
            .orElseThrow(() -> new RuntimeException("Exam not found"));
        
        if (!exam.getRecruiter().getUser().getId().equals(user.getId())) {
            return ResponseEntity.status(403).body(Map.of("error", "Not authorized"));
        }
        
        try {
            List<ExamQuestion> questions = examService.importQuestionsFromExcel(examId, file);
            return ResponseEntity.ok(questions);
        } catch (IOException e) {
            return ResponseEntity.badRequest().body(Map.of("error", "Failed to import: " + e.getMessage()));
        }
    }
    
    @PostMapping("/{examId}/publish")
    public ResponseEntity<?> publishExam(@PathVariable Long examId, Authentication authentication) {
        String username = authentication.getName();
        User user = userService.findByUsername(username).orElseThrow();
        
        Exam exam = examService.findById(examId)
            .orElseThrow(() -> new RuntimeException("Exam not found"));
        
        if (!exam.getRecruiter().getUser().getId().equals(user.getId())) {
            return ResponseEntity.status(403).body(Map.of("error", "Not authorized"));
        }
        
        Exam published = examService.publishExam(examId);
        return ResponseEntity.ok(buildExamInfo(published));
    }
    
    @PostMapping("/{examId}/assign/{jobSeekerId}")
    public ResponseEntity<?> assignExam(@PathVariable Long examId, @PathVariable Long jobSeekerId, Authentication authentication) {
        String username = authentication.getName();
        User user = userService.findByUsername(username).orElseThrow();
        
        Exam exam = examService.findById(examId)
            .orElseThrow(() -> new RuntimeException("Exam not found"));
        
        if (!exam.getRecruiter().getUser().getId().equals(user.getId())) {
            return ResponseEntity.status(403).body(Map.of("error", "Not authorized"));
        }
        
        JobSeeker jobSeeker = jobSeekerService.findById(jobSeekerId)
            .orElseThrow(() -> new RuntimeException("Job seeker not found"));
        
        try {
            ExamAssignment assignment = examService.assignExam(examId, jobSeeker);
            return ResponseEntity.ok(assignment);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    @GetMapping("/my")
    public ResponseEntity<?> getMyExams(Authentication authentication) {
        String username = authentication.getName();
        User user = userService.findByUsername(username).orElseThrow();
        
        Recruiter recruiter = recruiterService.findByUser(user)
            .orElseThrow(() -> new RuntimeException("Not a recruiter"));
        
        List<Exam> exams = examService.findByRecruiter(recruiter);
        return ResponseEntity.ok(exams.stream().map(this::buildExamInfo).toList());
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<?> getExam(@PathVariable Long id, Authentication authentication) {
        return examService.findById(id)
            .map(exam -> ResponseEntity.ok(buildExamInfo(exam)))
            .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/{id}/questions")
    public ResponseEntity<?> getExamQuestions(@PathVariable Long id, Authentication authentication) {
        List<ExamQuestion> questions = examService.getQuestions(id);
        return ResponseEntity.ok(questions);
    }
    
    @GetMapping("/assignments/received")
    public ResponseEntity<?> getReceivedAssignments(Authentication authentication) {
        String username = authentication.getName();
        User user = userService.findByUsername(username).orElseThrow();
        
        Recruiter recruiter = recruiterService.findByUser(user)
            .orElseThrow(() -> new RuntimeException("Not a recruiter"));
        
        List<ExamAssignment> assignments = examService.findAssignmentsByRecruiterId(recruiter.getId());
        return ResponseEntity.ok(assignments);
    }
    
    @GetMapping("/assignments/my")
    public ResponseEntity<?> getMyAssignments(Authentication authentication) {
        String username = authentication.getName();
        User user = userService.findByUsername(username).orElseThrow();
        
        JobSeeker jobSeeker = jobSeekerService.findByUser(user)
            .orElseThrow(() -> new RuntimeException("Not a job seeker"));
        
        List<ExamAssignment> assignments = examService.findAssignmentsByJobSeeker(jobSeeker);
        return ResponseEntity.ok(assignments);
    }
    
    @PostMapping("/assignments/{assignmentId}/start")
    public ResponseEntity<?> startExam(@PathVariable Long assignmentId, Authentication authentication) {
        try {
            ExamAssignment assignment = examService.startExam(assignmentId);
            return ResponseEntity.ok(assignment);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    @PostMapping("/assignments/{assignmentId}/submit")
    public ResponseEntity<?> submitExam(@PathVariable Long assignmentId, @RequestBody SubmitExamRequest request, Authentication authentication) {
        try {
            ExamAssignment assignment = examService.submitExam(assignmentId, request.getAnswers());
            return ResponseEntity.ok(assignment);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    private Map<String, Object> buildExamInfo(Exam exam) {
        Map<String, Object> info = new HashMap<>();
        info.put("id", exam.getId());
        info.put("title", exam.getTitle());
        info.put("description", exam.getDescription());
        info.put("duration", exam.getDuration());
        info.put("totalScore", exam.getTotalScore());
        info.put("passScore", exam.getPassScore());
        info.put("status", exam.getStatus());
        info.put("createdAt", exam.getCreatedAt());
        info.put("updatedAt", exam.getUpdatedAt());
        
        if (exam.getRecruiter() != null) {
            Map<String, Object> recInfo = new HashMap<>();
            recInfo.put("id", exam.getRecruiter().getId());
            recInfo.put("companyName", exam.getRecruiter().getCompanyName());
            info.put("recruiter", recInfo);
        }
        
        return info;
    }
}

@Data
class SubmitExamRequest {
    private String answers;
}
