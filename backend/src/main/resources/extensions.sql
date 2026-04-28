-- 密保问题表
CREATE TABLE IF NOT EXISTS security_questions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    question_text VARCHAR(255) NOT NULL UNIQUE,
    status INT DEFAULT 1,
    sort_order INT DEFAULT 0,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 用户密保答案表
CREATE TABLE IF NOT EXISTS user_security_answers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    question_id BIGINT NOT NULL,
    answer VARCHAR(255) NOT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (question_id) REFERENCES security_questions(id) ON DELETE CASCADE,
    UNIQUE KEY unique_user_question (user_id, question_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 帮助中心FAQ表
CREATE TABLE IF NOT EXISTS faqs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    category VARCHAR(100) NOT NULL,
    question TEXT NOT NULL,
    answer TEXT NOT NULL,
    status INT DEFAULT 1,
    sort_order INT DEFAULT 0,
    view_count INT DEFAULT 0,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 收藏夹表
CREATE TABLE IF NOT EXISTS favorites (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    job_id BIGINT NOT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (job_id) REFERENCES jobs(id) ON DELETE CASCADE,
    UNIQUE KEY unique_user_job (user_id, job_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 面试邀请表
CREATE TABLE IF NOT EXISTS interview_invitations (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    job_application_id BIGINT NOT NULL,
    recruiter_id BIGINT NOT NULL,
    job_seeker_id BIGINT NOT NULL,
    interview_time DATETIME,
    interview_location VARCHAR(255),
    interview_type VARCHAR(50),
    contact_person VARCHAR(50),
    contact_phone VARCHAR(20),
    notes TEXT,
    status INT DEFAULT 0,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (job_application_id) REFERENCES job_applications(id) ON DELETE CASCADE,
    FOREIGN KEY (recruiter_id) REFERENCES recruiters(id) ON DELETE CASCADE,
    FOREIGN KEY (job_seeker_id) REFERENCES job_seekers(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 通知表
CREATE TABLE IF NOT EXISTS notifications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    title VARCHAR(255) NOT NULL,
    content TEXT,
    type VARCHAR(50),
    related_id BIGINT,
    is_read BOOLEAN DEFAULT FALSE,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 为users表添加密保问题相关字段（兼容旧数据）
ALTER TABLE users ADD COLUMN IF NOT EXISTS security_question VARCHAR(255);
ALTER TABLE users ADD COLUMN IF NOT EXISTS security_answer VARCHAR(255);

-- 插入默认密保问题
INSERT IGNORE INTO security_questions (question_text, sort_order) VALUES
('您的出生地是哪里？', 1),
('您母亲的 maiden name 是？', 2),
('您最喜欢的颜色是？', 3),
('您小学的名字是？', 4),
('您的第一个宠物名字是？', 5),
('您最喜欢的电影是？', 6),
('您的座右铭是？', 7),
('您父亲的生日是？', 8);

-- 插入默认FAQ数据
INSERT IGNORE INTO faqs (category, question, answer, sort_order) VALUES
('账户相关', '如何注册账号？', '点击首页右上角的"注册"按钮，填写用户名、邮箱、密码，并选择您的角色（求职者或招聘者），完成注册后即可登录使用。', 1),
('账户相关', '忘记密码怎么办？', '在登录页面点击"忘记密码"链接，输入您的用户名，系统会显示您注册时设置的密保问题，回答正确后即可重置密码。', 2),
('账户相关', '如何修改个人信息？', '登录后，点击右上角头像，选择"个人中心"，在个人设置页面可以修改您的基本信息、联系方式等。', 3),
('求职者相关', '如何编辑简历？', '登录后，点击右上角头像进入个人中心，选择"简历编辑"即可完善您的个人简历信息，包括教育背景、工作经历、技能等。', 1),
('求职者相关', '如何投递简历？', '在职位列表页面浏览感兴趣的职位，点击职位详情页的"立即投递"按钮即可投递简历。请确保您的简历信息已完善。', 2),
('求职者相关', '如何查看投递记录？', '登录后，点击顶部导航的"我的投递"或在个人中心选择"投递记录"，即可查看您投递过的所有职位及其状态。', 3),
('求职者相关', '如何收藏职位？', '在职位详情页点击"收藏"按钮即可收藏该职位。您可以在个人中心的"收藏夹"中查看所有收藏的职位。', 4),
('招聘者相关', '如何发布职位？', '登录后，点击顶部导航的"发布职位"，填写职位信息（包括职位名称、薪资、要求等），提交后即可发布。', 1),
('招聘者相关', '如何管理公司信息？', '登录后，进入个人中心，选择"公司信息管理"即可编辑和维护您的公司信息，包括公司名称、简介、联系方式等。', 2),
('招聘者相关', '如何筛选简历？', '登录后，点击顶部导航的"收到的简历"，可以查看所有投递您职位的简历，并对简历进行筛选、标记状态等操作。', 3),
('其他问题', '系统支持哪些浏览器？', '本系统支持主流现代浏览器，包括 Chrome、Firefox、Safari、Edge 等。建议使用最新版本以获得最佳体验。', 1),
('其他问题', '遇到问题如何联系客服？', '您可以通过帮助中心查看常见问题解答。如仍有疑问，请发送邮件至 support@qiuzhi.com 联系我们。', 2);
