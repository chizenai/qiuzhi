package com.qiuzhi.recruitment.service;

import com.qiuzhi.recruitment.entity.Exam;
import com.qiuzhi.recruitment.entity.ExamAssignment;
import com.qiuzhi.recruitment.entity.ExamQuestion;
import com.qiuzhi.recruitment.entity.JobSeeker;
import com.qiuzhi.recruitment.entity.Recruiter;
import com.qiuzhi.recruitment.repository.ExamAssignmentRepository;
import com.qiuzhi.recruitment.repository.ExamQuestionRepository;
import com.qiuzhi.recruitment.repository.ExamRepository;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class ExamService {
    
    @Autowired
    private ExamRepository examRepository;
    
    @Autowired
    private ExamQuestionRepository examQuestionRepository;
    
    @Autowired
    private ExamAssignmentRepository examAssignmentRepository;
    
    @Transactional
    public Exam createExam(Exam exam, Recruiter recruiter) {
        exam.setRecruiter(recruiter);
        exam.setStatus(Exam.STATUS_DRAFT);
        return examRepository.save(exam);
    }
    
    @Transactional
    public Exam updateExam(Exam exam) {
        return examRepository.save(exam);
    }
    
    @Transactional
    public void deleteExam(Long examId) {
        examRepository.deleteById(examId);
    }
    
    @Transactional
    public ExamQuestion addQuestion(Long examId, ExamQuestion question) {
        Exam exam = examRepository.findById(examId)
            .orElseThrow(() -> new RuntimeException("Exam not found"));
        
        question.setExam(exam);
        return examQuestionRepository.save(question);
    }
    
    @Transactional
    public List<ExamQuestion> importQuestionsFromExcel(Long examId, MultipartFile file) throws IOException {
        Exam exam = examRepository.findById(examId)
            .orElseThrow(() -> new RuntimeException("Exam not found"));
        
        List<ExamQuestion> questions = new ArrayList<>();
        
        try (InputStream is = file.getInputStream();
             Workbook workbook = new XSSFWorkbook(is)) {
            
            Sheet sheet = workbook.getSheetAt(0);
            
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;
                
                ExamQuestion question = new ExamQuestion();
                question.setExam(exam);
                
                question.setType(getCellIntValue(row.getCell(0)));
                question.setQuestion(getCellStringValue(row.getCell(1)));
                question.setOptionA(getCellStringValue(row.getCell(2)));
                question.setOptionB(getCellStringValue(row.getCell(3)));
                question.setOptionC(getCellStringValue(row.getCell(4)));
                question.setOptionD(getCellStringValue(row.getCell(5)));
                question.setCorrectAnswer(getCellStringValue(row.getCell(6)));
                question.setScore(getCellIntValue(row.getCell(7)));
                question.setSortOrder(i);
                
                questions.add(examQuestionRepository.save(question));
            }
        }
        
        return questions;
    }
    
    private String getCellStringValue(Cell cell) {
        if (cell == null) return null;
        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue();
            case NUMERIC -> String.valueOf((long) cell.getNumericCellValue());
            default -> null;
        };
    }
    
    private int getCellIntValue(Cell cell) {
        if (cell == null) return 0;
        return switch (cell.getCellType()) {
            case NUMERIC -> (int) cell.getNumericCellValue();
            case STRING -> {
                try {
                    yield Integer.parseInt(cell.getStringCellValue().trim());
                } catch (NumberFormatException e) {
                    yield 0;
                }
            }
            default -> 0;
        };
    }
    
    @Transactional
    public Exam publishExam(Long examId) {
        Exam exam = examRepository.findById(examId)
            .orElseThrow(() -> new RuntimeException("Exam not found"));
        exam.setStatus(Exam.STATUS_PUBLISHED);
        return examRepository.save(exam);
    }
    
    @Transactional
    public ExamAssignment assignExam(Long examId, JobSeeker jobSeeker) {
        Exam exam = examRepository.findById(examId)
            .orElseThrow(() -> new RuntimeException("Exam not found"));
        
        Optional<ExamAssignment> existing = examAssignmentRepository.findByExamAndJobSeeker(exam, jobSeeker);
        if (existing.isPresent()) {
            throw new RuntimeException("Exam already assigned");
        }
        
        ExamAssignment assignment = new ExamAssignment();
        assignment.setExam(exam);
        assignment.setJobSeeker(jobSeeker);
        assignment.setStatus(ExamAssignment.STATUS_ASSIGNED);
        
        return examAssignmentRepository.save(assignment);
    }
    
    @Transactional
    public ExamAssignment startExam(Long assignmentId) {
        ExamAssignment assignment = examAssignmentRepository.findById(assignmentId)
            .orElseThrow(() -> new RuntimeException("Assignment not found"));
        
        if (assignment.getStatus() != ExamAssignment.STATUS_ASSIGNED) {
            throw new RuntimeException("Exam cannot be started");
        }
        
        assignment.setStatus(ExamAssignment.STATUS_IN_PROGRESS);
        assignment.setStartTime(LocalDateTime.now());
        return examAssignmentRepository.save(assignment);
    }
    
    @Transactional
    public ExamAssignment submitExam(Long assignmentId, String answers) {
        ExamAssignment assignment = examAssignmentRepository.findById(assignmentId)
            .orElseThrow(() -> new RuntimeException("Assignment not found"));
        
        if (assignment.getStatus() != ExamAssignment.STATUS_IN_PROGRESS) {
            throw new RuntimeException("Exam cannot be submitted");
        }
        
        assignment.setStatus(ExamAssignment.STATUS_SUBMITTED);
        assignment.setSubmitTime(LocalDateTime.now());
        assignment.setAnswers(answers);
        
        int score = calculateScore(assignment.getExam(), answers);
        assignment.setScore(score);
        assignment.setStatus(ExamAssignment.STATUS_GRADED);
        
        return examAssignmentRepository.save(assignment);
    }
    
    private int calculateScore(Exam exam, String answersJson) {
        return 0;
    }
    
    public Optional<Exam> findById(Long id) {
        return examRepository.findById(id);
    }
    
    public List<Exam> findByRecruiter(Recruiter recruiter) {
        return examRepository.findByRecruiterOrderByCreatedAtDesc(recruiter);
    }
    
    public List<ExamQuestion> getQuestions(Long examId) {
        Exam exam = examRepository.findById(examId)
            .orElseThrow(() -> new RuntimeException("Exam not found"));
        return examQuestionRepository.findByExamOrderBySortOrderAsc(exam);
    }
    
    public Optional<ExamAssignment> findAssignmentById(Long id) {
        return examAssignmentRepository.findById(id);
    }
    
    public List<ExamAssignment> findAssignmentsByRecruiterId(Long recruiterId) {
        return examAssignmentRepository.findByExamRecruiterIdOrderByCreatedAtDesc(recruiterId);
    }
    
    public List<ExamAssignment> findAssignmentsByJobSeeker(JobSeeker jobSeeker) {
        return examAssignmentRepository.findByJobSeeker(jobSeeker);
    }
}
