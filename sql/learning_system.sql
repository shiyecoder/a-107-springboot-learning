-- =============================================
-- 基于Spring Boot的学习系统数据库设计
-- 数据库名：learning_system
-- 创建时间：2026-01-27
-- =============================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS learning_system DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

USE learning_system;

-- =============================================
-- 一、系统权限管理模块（5个表）
-- =============================================

-- 1. 用户表
DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    username VARCHAR(50) NOT NULL COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码',
    nickname VARCHAR(50) DEFAULT NULL COMMENT '昵称',
    email VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    phone VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    avatar VARCHAR(255) DEFAULT NULL COMMENT '头像地址',
    gender TINYINT DEFAULT 0 COMMENT '性别（0未知 1男 2女）',
    status TINYINT DEFAULT 1 COMMENT '状态（0禁用 1正常）',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    last_login_time DATETIME DEFAULT NULL COMMENT '最后登录时间',
    del_flag TINYINT DEFAULT 0 COMMENT '删除标志（0存在 1删除）',
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username),
    KEY idx_phone (phone),
    KEY idx_email (email)
) ENGINE=InnoDB AUTO_INCREMENT=1 COMMENT='用户表';

-- 2. 角色表
DROP TABLE IF EXISTS sys_role;
CREATE TABLE sys_role (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '角色ID',
    role_name VARCHAR(50) NOT NULL COMMENT '角色名称',
    role_key VARCHAR(50) NOT NULL COMMENT '角色权限标识',
    sort INT DEFAULT 0 COMMENT '显示顺序',
    status TINYINT DEFAULT 1 COMMENT '状态（0禁用 1正常）',
    remark VARCHAR(255) DEFAULT NULL COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    del_flag TINYINT DEFAULT 0 COMMENT '删除标志（0存在 1删除）',
    PRIMARY KEY (id),
    UNIQUE KEY uk_role_key (role_key)
) ENGINE=InnoDB AUTO_INCREMENT=1 COMMENT='角色表';

-- 3. 菜单表
DROP TABLE IF EXISTS sys_menu;
CREATE TABLE sys_menu (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '菜单ID',
    parent_id BIGINT DEFAULT 0 COMMENT '父菜单ID',
    menu_name VARCHAR(50) NOT NULL COMMENT '菜单名称',
    path VARCHAR(200) DEFAULT NULL COMMENT '路由地址',
    component VARCHAR(255) DEFAULT NULL COMMENT '组件路径',
    perms VARCHAR(100) DEFAULT NULL COMMENT '权限标识',
    icon VARCHAR(100) DEFAULT NULL COMMENT '菜单图标',
    menu_type CHAR(1) DEFAULT 'M' COMMENT '菜单类型（M目录 C菜单 F按钮）',
    visible TINYINT DEFAULT 1 COMMENT '是否可见（0隐藏 1显示）',
    sort INT DEFAULT 0 COMMENT '显示顺序',
    status TINYINT DEFAULT 1 COMMENT '状态（0禁用 1正常）',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    del_flag TINYINT DEFAULT 0 COMMENT '删除标志（0存在 1删除）',
    PRIMARY KEY (id),
    KEY idx_parent_id (parent_id)
) ENGINE=InnoDB AUTO_INCREMENT=1 COMMENT='菜单表';

-- 4. 用户角色关联表
DROP TABLE IF EXISTS sys_user_role;
CREATE TABLE sys_user_role (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_role (user_id, role_id),
    KEY idx_user_id (user_id),
    KEY idx_role_id (role_id),
    CONSTRAINT fk_user_role_user FOREIGN KEY (user_id) REFERENCES sys_user(id) ON DELETE CASCADE,
    CONSTRAINT fk_user_role_role FOREIGN KEY (role_id) REFERENCES sys_role(id) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=1 COMMENT='用户角色关联表';

-- 5. 角色菜单关联表
DROP TABLE IF EXISTS sys_role_menu;
CREATE TABLE sys_role_menu (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    menu_id BIGINT NOT NULL COMMENT '菜单ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_role_menu (role_id, menu_id),
    KEY idx_role_id (role_id),
    KEY idx_menu_id (menu_id),
    CONSTRAINT fk_role_menu_role FOREIGN KEY (role_id) REFERENCES sys_role(id) ON DELETE CASCADE,
    CONSTRAINT fk_role_menu_menu FOREIGN KEY (menu_id) REFERENCES sys_menu(id) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=1 COMMENT='角色菜单关联表';

-- =============================================
-- 二、课程管理模块（5个表）
-- =============================================

-- 6. 课程分类表
DROP TABLE IF EXISTS course_category;
CREATE TABLE course_category (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '分类ID',
    parent_id BIGINT DEFAULT 0 COMMENT '父分类ID',
    name VARCHAR(50) NOT NULL COMMENT '分类名称',
    icon VARCHAR(255) DEFAULT NULL COMMENT '分类图标',
    sort INT DEFAULT 0 COMMENT '排序',
    status TINYINT DEFAULT 1 COMMENT '状态（0禁用 1正常）',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    del_flag TINYINT DEFAULT 0 COMMENT '删除标志（0存在 1删除）',
    PRIMARY KEY (id),
    KEY idx_parent_id (parent_id)
) ENGINE=InnoDB AUTO_INCREMENT=1 COMMENT='课程分类表';

-- 7. 课程表
DROP TABLE IF EXISTS course;
CREATE TABLE course (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '课程ID',
    category_id BIGINT NOT NULL COMMENT '分类ID',
    teacher_id BIGINT NOT NULL COMMENT '教师ID（关联用户表）',
    title VARCHAR(100) NOT NULL COMMENT '课程标题',
    cover VARCHAR(255) DEFAULT NULL COMMENT '课程封面',
    description TEXT DEFAULT NULL COMMENT '课程简介',
    objectives TEXT DEFAULT NULL COMMENT '学习目标',
    level TINYINT DEFAULT 1 COMMENT '难度等级（1初级 2中级 3高级）',
    price DECIMAL(10,2) DEFAULT 0.00 COMMENT '课程价格',
    is_free TINYINT DEFAULT 1 COMMENT '是否免费（0否 1是）',
    total_hour INT DEFAULT 0 COMMENT '总课时',
    total_duration INT DEFAULT 0 COMMENT '总时长（分钟）',
    learn_count INT DEFAULT 0 COMMENT '学习人数',
    star_count INT DEFAULT 0 COMMENT '收藏人数',
    status TINYINT DEFAULT 0 COMMENT '状态（0草稿 1已发布 2已下架）',
    publish_time DATETIME DEFAULT NULL COMMENT '发布时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    del_flag TINYINT DEFAULT 0 COMMENT '删除标志（0存在 1删除）',
    PRIMARY KEY (id),
    KEY idx_category_id (category_id),
    KEY idx_teacher_id (teacher_id),
    KEY idx_status (status),
    CONSTRAINT fk_course_category FOREIGN KEY (category_id) REFERENCES course_category(id),
    CONSTRAINT fk_course_teacher FOREIGN KEY (teacher_id) REFERENCES sys_user(id)
) ENGINE=InnoDB AUTO_INCREMENT=1 COMMENT='课程表';

-- 8. 课程章节表
DROP TABLE IF EXISTS course_chapter;
CREATE TABLE course_chapter (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '章节ID',
    course_id BIGINT NOT NULL COMMENT '课程ID',
    title VARCHAR(100) NOT NULL COMMENT '章节标题',
    sort INT DEFAULT 0 COMMENT '排序',
    description VARCHAR(500) DEFAULT NULL COMMENT '章节描述',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    del_flag TINYINT DEFAULT 0 COMMENT '删除标志（0存在 1删除）',
    PRIMARY KEY (id),
    KEY idx_course_id (course_id),
    CONSTRAINT fk_chapter_course FOREIGN KEY (course_id) REFERENCES course(id) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=1 COMMENT='课程章节表';

-- 9. 课程视频/课时表
DROP TABLE IF EXISTS course_video;
CREATE TABLE course_video (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '视频ID',
    course_id BIGINT NOT NULL COMMENT '课程ID',
    chapter_id BIGINT NOT NULL COMMENT '章节ID',
    title VARCHAR(100) NOT NULL COMMENT '视频标题',
    video_url VARCHAR(500) DEFAULT NULL COMMENT '视频地址',
    duration INT DEFAULT 0 COMMENT '视频时长（秒）',
    sort INT DEFAULT 0 COMMENT '排序',
    is_free TINYINT DEFAULT 0 COMMENT '是否免费试看（0否 1是）',
    view_count INT DEFAULT 0 COMMENT '播放次数',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    del_flag TINYINT DEFAULT 0 COMMENT '删除标志（0存在 1删除）',
    PRIMARY KEY (id),
    KEY idx_course_id (course_id),
    KEY idx_chapter_id (chapter_id),
    CONSTRAINT fk_video_course FOREIGN KEY (course_id) REFERENCES course(id) ON DELETE CASCADE,
    CONSTRAINT fk_video_chapter FOREIGN KEY (chapter_id) REFERENCES course_chapter(id) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=1 COMMENT='课程视频表';

-- 10. 课程资料表
DROP TABLE IF EXISTS course_material;
CREATE TABLE course_material (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '资料ID',
    course_id BIGINT NOT NULL COMMENT '课程ID',
    chapter_id BIGINT DEFAULT NULL COMMENT '章节ID（可为空，表示课程级资料）',
    title VARCHAR(100) NOT NULL COMMENT '资料标题',
    file_url VARCHAR(500) NOT NULL COMMENT '文件地址',
    file_name VARCHAR(200) NOT NULL COMMENT '文件名称',
    file_type VARCHAR(50) DEFAULT NULL COMMENT '文件类型',
    file_size BIGINT DEFAULT 0 COMMENT '文件大小（字节）',
    download_count INT DEFAULT 0 COMMENT '下载次数',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    del_flag TINYINT DEFAULT 0 COMMENT '删除标志（0存在 1删除）',
    PRIMARY KEY (id),
    KEY idx_course_id (course_id),
    KEY idx_chapter_id (chapter_id),
    CONSTRAINT fk_material_course FOREIGN KEY (course_id) REFERENCES course(id) ON DELETE CASCADE,
    CONSTRAINT fk_material_chapter FOREIGN KEY (chapter_id) REFERENCES course_chapter(id) ON DELETE SET NULL
) ENGINE=InnoDB AUTO_INCREMENT=1 COMMENT='课程资料表';

-- =============================================
-- 三、学习记录模块（2个表）
-- =============================================

-- 11. 学习记录表
DROP TABLE IF EXISTS learn_record;
CREATE TABLE learn_record (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '记录ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    course_id BIGINT NOT NULL COMMENT '课程ID',
    video_id BIGINT NOT NULL COMMENT '视频ID',
    current_duration INT DEFAULT 0 COMMENT '当前观看时长（秒）',
    total_duration INT DEFAULT 0 COMMENT '视频总时长（秒）',
    progress DECIMAL(5,2) DEFAULT 0.00 COMMENT '学习进度（百分比）',
    is_complete TINYINT DEFAULT 0 COMMENT '是否完成（0否 1是）',
    last_study_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '最后学习时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_video (user_id, video_id),
    KEY idx_user_id (user_id),
    KEY idx_course_id (course_id),
    KEY idx_video_id (video_id),
    CONSTRAINT fk_learn_user FOREIGN KEY (user_id) REFERENCES sys_user(id) ON DELETE CASCADE,
    CONSTRAINT fk_learn_course FOREIGN KEY (course_id) REFERENCES course(id) ON DELETE CASCADE,
    CONSTRAINT fk_learn_video FOREIGN KEY (video_id) REFERENCES course_video(id) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=1 COMMENT='学习记录表';

-- 12. 课程收藏表
DROP TABLE IF EXISTS course_collection;
CREATE TABLE course_collection (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '收藏ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    course_id BIGINT NOT NULL COMMENT '课程ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_course (user_id, course_id),
    KEY idx_user_id (user_id),
    KEY idx_course_id (course_id),
    CONSTRAINT fk_collection_user FOREIGN KEY (user_id) REFERENCES sys_user(id) ON DELETE CASCADE,
    CONSTRAINT fk_collection_course FOREIGN KEY (course_id) REFERENCES course(id) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=1 COMMENT='课程收藏表';

-- =============================================
-- 四、考试测试模块（4个表）
-- =============================================

-- 13. 试题表
DROP TABLE IF EXISTS question;
CREATE TABLE question (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '试题ID',
    course_id BIGINT NOT NULL COMMENT '所属课程ID',
    chapter_id BIGINT DEFAULT NULL COMMENT '所属章节ID',
    question_type TINYINT NOT NULL COMMENT '题目类型（1单选 2多选 3判断 4填空 5简答）',
    title TEXT NOT NULL COMMENT '题目内容',
    options TEXT DEFAULT NULL COMMENT '选项（JSON格式）',
    answer TEXT NOT NULL COMMENT '正确答案',
    analysis TEXT DEFAULT NULL COMMENT '答案解析',
    score INT DEFAULT 1 COMMENT '分值',
    difficulty TINYINT DEFAULT 1 COMMENT '难度（1简单 2中等 3困难）',
    create_by BIGINT DEFAULT NULL COMMENT '创建人ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    del_flag TINYINT DEFAULT 0 COMMENT '删除标志（0存在 1删除）',
    PRIMARY KEY (id),
    KEY idx_course_id (course_id),
    KEY idx_chapter_id (chapter_id),
    KEY idx_question_type (question_type),
    CONSTRAINT fk_question_course FOREIGN KEY (course_id) REFERENCES course(id) ON DELETE CASCADE,
    CONSTRAINT fk_question_chapter FOREIGN KEY (chapter_id) REFERENCES course_chapter(id) ON DELETE SET NULL
) ENGINE=InnoDB AUTO_INCREMENT=1 COMMENT='试题表';

-- 14. 考试/测试表
DROP TABLE IF EXISTS exam;
CREATE TABLE exam (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '考试ID',
    course_id BIGINT NOT NULL COMMENT '所属课程ID',
    title VARCHAR(100) NOT NULL COMMENT '考试标题',
    description VARCHAR(500) DEFAULT NULL COMMENT '考试说明',
    exam_type TINYINT DEFAULT 1 COMMENT '考试类型（1章节测试 2期末考试 3模拟考试 4课后作业）',
    total_score INT DEFAULT 100 COMMENT '总分',
    pass_score INT DEFAULT 60 COMMENT '及格分数',
    duration INT DEFAULT 60 COMMENT '考试时长（分钟）',
    start_time DATETIME DEFAULT NULL COMMENT '开始时间',
    end_time DATETIME DEFAULT NULL COMMENT '结束时间',
    attempt_limit INT DEFAULT 0 COMMENT '答题次数限制（0表示不限）',
    status TINYINT DEFAULT 0 COMMENT '状态（0未发布 1已发布 2已结束）',
    create_by BIGINT DEFAULT NULL COMMENT '创建人ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    del_flag TINYINT DEFAULT 0 COMMENT '删除标志（0存在 1删除）',
    PRIMARY KEY (id),
    KEY idx_course_id (course_id),
    KEY idx_status (status),
    CONSTRAINT fk_exam_course FOREIGN KEY (course_id) REFERENCES course(id) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=1 COMMENT='考试表';

-- 15. 考试题目关联表
DROP TABLE IF EXISTS exam_question;
CREATE TABLE exam_question (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    exam_id BIGINT NOT NULL COMMENT '考试ID',
    question_id BIGINT NOT NULL COMMENT '试题ID',
    score INT DEFAULT 1 COMMENT '该题分值',
    sort INT DEFAULT 0 COMMENT '题目顺序',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_exam_question (exam_id, question_id),
    KEY idx_exam_id (exam_id),
    KEY idx_question_id (question_id),
    CONSTRAINT fk_eq_exam FOREIGN KEY (exam_id) REFERENCES exam(id) ON DELETE CASCADE,
    CONSTRAINT fk_eq_question FOREIGN KEY (question_id) REFERENCES question(id) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=1 COMMENT='考试题目关联表';

-- 16. 考试记录表
DROP TABLE IF EXISTS exam_record;
CREATE TABLE exam_record (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '记录ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    exam_id BIGINT NOT NULL COMMENT '考试ID',
    start_time DATETIME DEFAULT NULL COMMENT '开始答题时间',
    submit_time DATETIME DEFAULT NULL COMMENT '提交时间',
    user_answers TEXT DEFAULT NULL COMMENT '用户答案（JSON格式）',
    score INT DEFAULT NULL COMMENT '得分',
    is_pass TINYINT DEFAULT NULL COMMENT '是否及格（0否 1是）',
    status TINYINT DEFAULT 0 COMMENT '状态（0答题中 1已提交 2已批改）',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_user_id (user_id),
    KEY idx_exam_id (exam_id),
    CONSTRAINT fk_record_user FOREIGN KEY (user_id) REFERENCES sys_user(id) ON DELETE CASCADE,
    CONSTRAINT fk_record_exam FOREIGN KEY (exam_id) REFERENCES exam(id) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=1 COMMENT='考试记录表';

-- =============================================
-- 五、学习社区模块（2个表）
-- =============================================

-- 17. 讨论帖子表
DROP TABLE IF EXISTS discussion;
CREATE TABLE discussion (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '帖子ID',
    course_id BIGINT DEFAULT NULL COMMENT '关联课程ID（可为空，表示公共讨论区）',
    user_id BIGINT NOT NULL COMMENT '发帖用户ID',
    title VARCHAR(200) NOT NULL COMMENT '帖子标题',
    content TEXT NOT NULL COMMENT '帖子内容',
    view_count INT DEFAULT 0 COMMENT '浏览次数',
    reply_count INT DEFAULT 0 COMMENT '回复数量',
    like_count INT DEFAULT 0 COMMENT '点赞数量',
    is_top TINYINT DEFAULT 0 COMMENT '是否置顶（0否 1是）',
    is_essence TINYINT DEFAULT 0 COMMENT '是否精华（0否 1是）',
    status TINYINT DEFAULT 1 COMMENT '状态（0隐藏 1正常）',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    del_flag TINYINT DEFAULT 0 COMMENT '删除标志（0存在 1删除）',
    PRIMARY KEY (id),
    KEY idx_course_id (course_id),
    KEY idx_user_id (user_id),
    KEY idx_create_time (create_time),
    CONSTRAINT fk_discussion_course FOREIGN KEY (course_id) REFERENCES course(id) ON DELETE SET NULL,
    CONSTRAINT fk_discussion_user FOREIGN KEY (user_id) REFERENCES sys_user(id) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=1 COMMENT='讨论帖子表';

-- 18. 评论回复表
DROP TABLE IF EXISTS comment;
CREATE TABLE comment (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '评论ID',
    discussion_id BIGINT NOT NULL COMMENT '帖子ID',
    user_id BIGINT NOT NULL COMMENT '评论用户ID',
    parent_id BIGINT DEFAULT 0 COMMENT '父评论ID（0表示一级评论）',
    reply_user_id BIGINT DEFAULT NULL COMMENT '回复目标用户ID',
    content TEXT NOT NULL COMMENT '评论内容',
    like_count INT DEFAULT 0 COMMENT '点赞数量',
    status TINYINT DEFAULT 1 COMMENT '状态（0隐藏 1正常）',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    del_flag TINYINT DEFAULT 0 COMMENT '删除标志（0存在 1删除）',
    PRIMARY KEY (id),
    KEY idx_discussion_id (discussion_id),
    KEY idx_user_id (user_id),
    KEY idx_parent_id (parent_id),
    CONSTRAINT fk_comment_discussion FOREIGN KEY (discussion_id) REFERENCES discussion(id) ON DELETE CASCADE,
    CONSTRAINT fk_comment_user FOREIGN KEY (user_id) REFERENCES sys_user(id) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=1 COMMENT='评论回复表';

-- =============================================
-- 六、初始化数据
-- =============================================

-- 初始化角色数据
INSERT INTO sys_role (role_name, role_key, sort, remark) VALUES
('超级管理员', 'admin', 1, '拥有系统全部权限'),
('教师', 'teacher', 2, '可以创建和管理课程、考试'),
('学生', 'student', 3, '可以学习课程、参加考试');

-- 初始化用户（密码为123456的BCrypt加密结果）
INSERT INTO sys_user (username, password, nickname, status) VALUES
('admin', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '系统管理员', 1),
('teacher', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '张老师', 1),
('student', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '李同学', 1);

-- 关联用户与角色
INSERT INTO sys_user_role (user_id, role_id) VALUES 
(1, 1),  -- admin -> 超级管理员
(2, 2),  -- teacher -> 教师
(3, 3);  -- student -> 学生

-- 初始化菜单数据
INSERT INTO sys_menu (parent_id, menu_name, path, component, perms, icon, menu_type, sort) VALUES
-- 一级菜单
(0, '系统管理', '/system', NULL, NULL, 'setting', 'M', 1),
(0, '课程管理', '/course', NULL, NULL, 'reading', 'M', 2),
(0, '考试管理', '/exam', NULL, NULL, 'edit-pen', 'M', 3),
(0, '学习中心', '/learn', NULL, NULL, 'monitor', 'M', 4),
(0, '社区交流', '/community', NULL, NULL, 'chat-dot-round', 'M', 5),

-- 系统管理子菜单
(1, '用户管理', '/system/user', 'system/user/index', 'system:user:list', 'user', 'C', 1),
(1, '角色管理', '/system/role', 'system/role/index', 'system:role:list', 'peoples', 'C', 2),
(1, '菜单管理', '/system/menu', 'system/menu/index', 'system:menu:list', 'tree-table', 'C', 3),

-- 课程管理子菜单
(2, '课程分类', '/course/category', 'course/category/index', 'course:category:list', 'folder', 'C', 1),
(2, '课程列表', '/course/list', 'course/list/index', 'course:list:list', 'document', 'C', 2),
(2, '课程资料', '/course/material', 'course/material/index', 'course:material:list', 'files', 'C', 3),

-- 考试管理子菜单
(3, '题库管理', '/exam/question', 'exam/question/index', 'exam:question:list', 'question', 'C', 1),
(3, '考试列表', '/exam/list', 'exam/list/index', 'exam:list:list', 'form', 'C', 2),
(3, '成绩管理', '/exam/score', 'exam/score/index', 'exam:score:list', 'chart', 'C', 3),

-- 学习中心子菜单
(4, '我的课程', '/learn/mycourse', 'learn/mycourse/index', 'learn:mycourse:list', 'notebook', 'C', 1),
(4, '学习记录', '/learn/record', 'learn/record/index', 'learn:record:list', 'time', 'C', 2),
(4, '我的收藏', '/learn/collection', 'learn/collection/index', 'learn:collection:list', 'star', 'C', 3),

-- 社区交流子菜单
(5, '讨论区', '/community/discussion', 'community/discussion/index', 'community:discussion:list', 'comment', 'C', 1),
(5, '我的帖子', '/community/mypost', 'community/mypost/index', 'community:mypost:list', 'postcard', 'C', 2);

-- 初始化课程分类
INSERT INTO course_category (parent_id, name, sort) VALUES
(0, '前端开发', 1),
(0, '后端开发', 2),
(0, '移动开发', 3),
(0, '数据库', 4),
(0, '人工智能', 5),
(1, 'HTML/CSS', 1),
(1, 'JavaScript', 2),
(1, 'Vue.js', 3),
(1, 'React', 4),
(2, 'Java', 1),
(2, 'Python', 2),
(2, 'Spring Boot', 3),
(2, 'Node.js', 4);

-- 为角色分配菜单权限
-- 管理员拥有所有菜单权限
INSERT INTO sys_role_menu (role_id, menu_id) 
SELECT 1, id FROM sys_menu;

-- 教师拥有课程管理、考试管理、社区交流权限
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(2, 2), (2, 9), (2, 10), (2, 11),
(2, 3), (2, 12), (2, 13), (2, 14),
(2, 5), (2, 18), (2, 19);

-- 学生拥有学习中心、社区交流权限
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(3, 4), (3, 15), (3, 16), (3, 17),
(3, 5), (3, 18), (3, 19);


