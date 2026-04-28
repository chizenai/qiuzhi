package com.qiuzhi.recruitment.config;

import com.qiuzhi.recruitment.entity.FAQ;
import com.qiuzhi.recruitment.entity.Job;
import com.qiuzhi.recruitment.entity.Recruiter;
import com.qiuzhi.recruitment.entity.Role;
import com.qiuzhi.recruitment.entity.SecurityQuestion;
import com.qiuzhi.recruitment.entity.User;
import com.qiuzhi.recruitment.repository.FAQRepository;
import com.qiuzhi.recruitment.repository.JobRepository;
import com.qiuzhi.recruitment.repository.RecruiterRepository;
import com.qiuzhi.recruitment.repository.RoleRepository;
import com.qiuzhi.recruitment.repository.SecurityQuestionRepository;
import com.qiuzhi.recruitment.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

@Component
public class DataInitializer implements CommandLineRunner {
    
    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);
    
    @Autowired
    private RoleRepository roleRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private RecruiterRepository recruiterRepository;
    
    @Autowired
    private JobRepository jobRepository;
    
    @Autowired
    private SecurityQuestionRepository securityQuestionRepository;
    
    @Autowired
    private FAQRepository faqRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Override
    @Transactional
    public void run(String... args) {
        logger.info("开始初始化数据...");
        try {
            initializeRoles();
            initializeAdmin();
            initializeSecurityQuestions();
            initializeFAQs();
            initializeTestData();
            logger.info("数据初始化完成");
        } catch (Exception e) {
            logger.error("数据初始化失败: {}", e.getMessage(), e);
        }
    }
    
    private void initializeSecurityQuestions() {
        logger.info("初始化密保问题...");
        if (securityQuestionRepository.count() > 0) {
            logger.info("密保问题已存在，跳过初始化");
            return;
        }
        
        createSecurityQuestion("您的出生地是哪里？", 1);
        createSecurityQuestion("您母亲的 maiden name 是？", 2);
        createSecurityQuestion("您最喜欢的颜色是？", 3);
        createSecurityQuestion("您小学的名字是？", 4);
        createSecurityQuestion("您的第一个宠物名字是？", 5);
        createSecurityQuestion("您最喜欢的电影是？", 6);
        createSecurityQuestion("您的座右铭是？", 7);
        createSecurityQuestion("您父亲的生日是？", 8);
        
        logger.info("密保问题初始化完成");
    }
    
    private void createSecurityQuestion(String questionText, int sortOrder) {
        SecurityQuestion question = new SecurityQuestion();
        question.setQuestionText(questionText);
        question.setSortOrder(sortOrder);
        question.setStatus(1);
        securityQuestionRepository.save(question);
    }
    
    private void initializeFAQs() {
        logger.info("初始化FAQ数据...");
        if (faqRepository.count() > 0) {
            logger.info("FAQ数据已存在，跳过初始化");
            return;
        }
        
        createFAQ("账户相关", "如何注册账号？", "点击首页右上角的\"注册\"按钮，填写用户名、邮箱、密码，并选择您的角色（求职者或招聘者），完成注册后即可登录使用。", 1);
        createFAQ("账户相关", "忘记密码怎么办？", "在登录页面点击\"忘记密码\"链接，输入您的用户名，系统会显示您注册时设置的密保问题，回答正确后即可重置密码。", 2);
        createFAQ("账户相关", "如何修改个人信息？", "登录后，点击右上角头像，选择\"个人中心\"，在个人设置页面可以修改您的基本信息、联系方式等。", 3);
        
        createFAQ("求职者相关", "如何编辑简历？", "登录后，点击右上角头像进入个人中心，选择\"简历编辑\"即可完善您的个人简历信息，包括教育背景、工作经历、技能等。", 1);
        createFAQ("求职者相关", "如何投递简历？", "在职位列表页面浏览感兴趣的职位，点击职位详情页的\"立即投递\"按钮即可投递简历。请确保您的简历信息已完善。", 2);
        createFAQ("求职者相关", "如何查看投递记录？", "登录后，点击顶部导航的\"我的投递\"或在个人中心选择\"投递记录\"，即可查看您投递过的所有职位及其状态。", 3);
        createFAQ("求职者相关", "如何收藏职位？", "在职位详情页点击\"收藏\"按钮即可收藏该职位。您可以在个人中心的\"收藏夹\"中查看所有收藏的职位。", 4);
        
        createFAQ("招聘者相关", "如何发布职位？", "登录后，点击顶部导航的\"发布职位\"，填写职位信息（包括职位名称、薪资、要求等），提交后即可发布。", 1);
        createFAQ("招聘者相关", "如何管理公司信息？", "登录后，进入个人中心，选择\"公司信息管理\"即可编辑和维护您的公司信息，包括公司名称、简介、联系方式等。", 2);
        createFAQ("招聘者相关", "如何筛选简历？", "登录后，点击顶部导航的\"收到的简历\"，可以查看所有投递您职位的简历，并对简历进行筛选、标记状态等操作。", 3);
        
        createFAQ("其他问题", "系统支持哪些浏览器？", "本系统支持主流现代浏览器，包括 Chrome、Firefox、Safari、Edge 等。建议使用最新版本以获得最佳体验。", 1);
        createFAQ("其他问题", "遇到问题如何联系客服？", "您可以通过帮助中心查看常见问题解答。如仍有疑问，请发送邮件至 support@qiuzhi.com 联系我们。", 2);
        
        logger.info("FAQ数据初始化完成");
    }
    
    private void createFAQ(String category, String question, String answer, int sortOrder) {
        FAQ faq = new FAQ();
        faq.setCategory(category);
        faq.setQuestion(question);
        faq.setAnswer(answer);
        faq.setSortOrder(sortOrder);
        faq.setStatus(1);
        faq.setViewCount(0);
        faqRepository.save(faq);
    }
    
    private void initializeRoles() {
        logger.info("初始化角色...");
        createRoleIfNotExists(Role.ADMIN, "系统管理员");
        createRoleIfNotExists(Role.USER, "普通用户");
        createRoleIfNotExists(Role.JOB_SEEKER, "求职者");
        createRoleIfNotExists(Role.RECRUITER, "招聘者");
        logger.info("角色初始化完成");
    }
    
    private void createRoleIfNotExists(String roleName, String description) {
        if (!roleRepository.existsByName(roleName)) {
            Role role = new Role();
            role.setName(roleName);
            role.setDescription(description);
            roleRepository.save(role);
            logger.info("创建角色: {}", roleName);
        }
    }
    
    private void initializeAdmin() {
        if (!userRepository.existsByUsername("admin")) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setEmail("admin@qiuzhi.com");
            admin.setStatus(1);
            
            Role adminRole = roleRepository.findByName(Role.ADMIN)
                .orElseThrow(() -> new RuntimeException("ADMIN角色不存在"));
            Set<Role> roles = new HashSet<>();
            roles.add(adminRole);
            admin.setRoles(roles);
            
            userRepository.save(admin);
            logger.info("创建管理员用户: admin / admin123");
        }
    }
    
    private void initializeTestData() {
        logger.info("检查测试数据...");
        
        boolean hasJobs;
        try {
            hasJobs = jobRepository.count() > 0;
        } catch (Exception e) {
            logger.warn("检查职位数量失败，假设没有测试数据: {}", e.getMessage());
            hasJobs = false;
        }
        
        if (hasJobs) {
            logger.info("已存在测试数据，跳过初始化");
            return;
        }
        
        if (!userRepository.existsByUsername("recruiter")) {
            logger.info("创建测试招聘者用户: recruiter / 123456");
            
            User recruiterUser = new User();
            recruiterUser.setUsername("recruiter");
            recruiterUser.setPassword(passwordEncoder.encode("123456"));
            recruiterUser.setEmail("recruiter@test.com");
            recruiterUser.setStatus(1);
            
            Optional<Role> recruiterRoleOpt = roleRepository.findByName(Role.RECRUITER);
            Optional<Role> userRoleOpt = roleRepository.findByName(Role.USER);
            
            if (recruiterRoleOpt.isPresent() && userRoleOpt.isPresent()) {
                Set<Role> roles = new HashSet<>();
                roles.add(userRoleOpt.get());
                roles.add(recruiterRoleOpt.get());
                recruiterUser.setRoles(roles);
                
                userRepository.save(recruiterUser);
                
                Recruiter recruiter = new Recruiter();
                recruiter.setUser(recruiterUser);
                recruiter.setCompanyName("字节跳动科技有限公司");
                recruiter.setContactName("张经理");
                recruiter.setContactPhone("13800138001");
                recruiter.setCompanyDescription("字节跳动是一家全球化的互联网科技公司，旗下拥有抖音、TikTok、今日头条等多款知名产品。");
                recruiterRepository.save(recruiter);
                
                createJob(recruiter, "高级Java开发工程师", "25K-35K", 25000, 35000, 
                    "北京", "本科", "3-5年", "技术开发", "全职", 
                    "岗位职责：\n1. 负责公司核心业务系统的后端开发和维护\n2. 参与系统架构设计和技术选型\n3. 优化系统性能，提升用户体验\n4. 与产品团队密切合作，推动产品迭代\n\n任职要求：\n1. 本科及以上学历，计算机相关专业\n2. 3年以上Java开发经验\n3. 熟悉Spring Boot、MyBatis等主流框架\n4. 有高并发系统开发经验优先");
                
                createJob(recruiter, "前端开发工程师", "20K-30K", 20000, 30000, 
                    "上海", "本科", "1-3年", "技术开发", "全职", 
                    "岗位职责：\n1. 负责Web前端页面的开发和维护\n2. 与后端团队协作，实现前后端交互\n3. 优化前端性能和用户体验\n\n任职要求：\n1. 熟悉Vue.js或React框架\n2. 了解HTML5、CSS3、JavaScript\n3. 有移动端适配经验优先");
            }
        }
        
        if (!userRepository.existsByUsername("recruiter2")) {
            logger.info("创建测试招聘者用户: recruiter2 / 123456");
            
            User recruiterUser2 = new User();
            recruiterUser2.setUsername("recruiter2");
            recruiterUser2.setPassword(passwordEncoder.encode("123456"));
            recruiterUser2.setEmail("recruiter2@test.com");
            recruiterUser2.setStatus(1);
            
            Optional<Role> recruiterRoleOpt = roleRepository.findByName(Role.RECRUITER);
            Optional<Role> userRoleOpt = roleRepository.findByName(Role.USER);
            
            if (recruiterRoleOpt.isPresent() && userRoleOpt.isPresent()) {
                Set<Role> roles = new HashSet<>();
                roles.add(userRoleOpt.get());
                roles.add(recruiterRoleOpt.get());
                recruiterUser2.setRoles(roles);
                
                userRepository.save(recruiterUser2);
                
                Recruiter recruiter2 = new Recruiter();
                recruiter2.setUser(recruiterUser2);
                recruiter2.setCompanyName("阿里巴巴集团");
                recruiter2.setContactName("李总监");
                recruiter2.setContactPhone("13900139002");
                recruiter2.setCompanyDescription("阿里巴巴集团是全球领先的电子商务和云计算公司。");
                recruiterRepository.save(recruiter2);
                
                createJob(recruiter2, "产品经理", "18K-28K", 18000, 28000, 
                    "杭州", "本科", "3-5年", "产品设计", "全职", 
                    "岗位职责：\n1. 负责产品需求分析和规划\n2. 撰写产品文档，协调开发团队\n3. 跟踪产品上线和用户反馈\n\n任职要求：\n1. 有电商产品经验优先\n2. 熟悉产品设计流程\n3. 良好的沟通协调能力");
                
                createJob(recruiter2, "UI设计师", "12K-20K", 12000, 20000, 
                    "深圳", "本科", "1-3年", "产品设计", "全职", 
                    "岗位职责：\n1. 负责产品界面设计\n2. 制作设计规范和组件库\n3. 跟进设计落地效果\n\n任职要求：\n1. 熟练使用Figma、Sketch等设计工具\n2. 有移动端设计经验\n3. 良好的审美和创意能力");
            }
        }
        
        if (!userRepository.existsByUsername("jobseeker")) {
            logger.info("创建测试求职者用户: jobseeker / 123456");
            
            User jobSeekerUser = new User();
            jobSeekerUser.setUsername("jobseeker");
            jobSeekerUser.setPassword(passwordEncoder.encode("123456"));
            jobSeekerUser.setEmail("jobseeker@test.com");
            jobSeekerUser.setStatus(1);
            
            Optional<Role> jobSeekerRoleOpt = roleRepository.findByName(Role.JOB_SEEKER);
            Optional<Role> userRoleOpt = roleRepository.findByName(Role.USER);
            
            if (jobSeekerRoleOpt.isPresent() && userRoleOpt.isPresent()) {
                Set<Role> roles = new HashSet<>();
                roles.add(userRoleOpt.get());
                roles.add(jobSeekerRoleOpt.get());
                jobSeekerUser.setRoles(roles);
                
                userRepository.save(jobSeekerUser);
            }
        }
    }
    
    private void createJob(Recruiter recruiter, String title, String salaryDisplay, 
                           Integer minSalary, Integer maxSalary, String city, 
                           String education, String workExperience, String category, 
                           String jobType, String description) {
        Job job = new Job();
        job.setRecruiter(recruiter);
        job.setTitle(title);
        job.setSalaryDisplay(salaryDisplay);
        job.setSalaryMin(minSalary);
        job.setSalaryMax(maxSalary);
        job.setCity(city);
        job.setEducation(education);
        job.setWorkExperience(workExperience);
        job.setCategory(category);
        job.setJobType(jobType);
        job.setDescription(description);
        job.setStatus(1);
        job.setViewCount(0);
        jobRepository.save(job);
        logger.info("创建职位: {}", title);
    }
}
