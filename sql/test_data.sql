-- =============================================
-- 学习系统测试数据
-- 执行前请先执行 learning_system.sql 创建表结构
-- =============================================

USE learning_system;

-- 禁用外键检查
SET FOREIGN_KEY_CHECKS = 0;

-- 清空已有数据（保留初始用户和角色）
DELETE FROM comment;
DELETE FROM discussion;
DELETE FROM course_collection;
DELETE FROM exam_record;
DELETE FROM learn_record;
DELETE FROM exam_question;
DELETE FROM exam;
DELETE FROM question;
DELETE FROM course_video;
DELETE FROM course_chapter;
DELETE FROM course;
DELETE FROM sys_user_role WHERE user_id > 3;
DELETE FROM sys_user WHERE id > 3;

-- 重置自增ID
ALTER TABLE sys_user AUTO_INCREMENT = 4;
ALTER TABLE course AUTO_INCREMENT = 1;
ALTER TABLE course_chapter AUTO_INCREMENT = 1;
ALTER TABLE course_video AUTO_INCREMENT = 1;
ALTER TABLE question AUTO_INCREMENT = 1;
ALTER TABLE exam AUTO_INCREMENT = 1;
ALTER TABLE exam_question AUTO_INCREMENT = 1;
ALTER TABLE learn_record AUTO_INCREMENT = 1;
ALTER TABLE exam_record AUTO_INCREMENT = 1;
ALTER TABLE course_collection AUTO_INCREMENT = 1;
ALTER TABLE discussion AUTO_INCREMENT = 1;
ALTER TABLE comment AUTO_INCREMENT = 1;

-- 启用外键检查
SET FOREIGN_KEY_CHECKS = 1;

-- =============================================
-- 1. 添加更多用户（学生和教师）
-- 密码都是123456
-- 用户ID从4开始
-- =============================================
INSERT INTO sys_user (username, password, nickname, email, phone, gender, status) VALUES
('teacher2', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '李老师', 'teacher2@example.com', '13800000002', 1, 1),
('teacher3', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '王老师', 'teacher3@example.com', '13800000003', 2, 1),
('student2', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '张三', 'student2@example.com', '13900000001', 1, 1),
('student3', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '李四', 'student3@example.com', '13900000002', 1, 1),
('student4', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '王五', 'student4@example.com', '13900000003', 1, 1),
('student5', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '赵六', 'student5@example.com', '13900000004', 2, 1),
('student6', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '钱七', 'student6@example.com', '13900000005', 1, 1),
('student7', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '孙八', 'student7@example.com', '13900000006', 2, 1),
('student8', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '周九', 'student8@example.com', '13900000007', 1, 1),
('student9', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '吴十', 'student9@example.com', '13900000008', 1, 1),
('student10', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '郑十一', 'student10@example.com', '13900000009', 2, 1),
('student11', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '冯十二', 'student11@example.com', '13900000010', 1, 1),
('student12', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '陈十三', 'student12@example.com', '13900000011', 1, 1);

-- 分配用户角色（使用子查询获取真实ID）
INSERT INTO sys_user_role (user_id, role_id) 
SELECT id, 2 FROM sys_user WHERE username IN ('teacher2', 'teacher3');

INSERT INTO sys_user_role (user_id, role_id) 
SELECT id, 3 FROM sys_user WHERE username LIKE 'student%' AND username != 'student';

-- =============================================
-- 2. 添加课程数据
-- =============================================
INSERT INTO course (category_id, teacher_id, title, description, objectives, level, is_free, total_hour, learn_count, star_count, status, publish_time) VALUES
(8, 2, 'Vue3从入门到精通', 'Vue3是目前最流行的前端框架之一，本课程将带你从零基础学习Vue3的核心概念和实战技巧。', '掌握Vue3组合式API\n理解响应式原理\n能够独立开发Vue3项目', 2, 1, 48, 156, 89, 1, NOW()),
(12, 2, 'Spring Boot企业级开发实战', '本课程深入讲解Spring Boot框架，结合实际企业项目案例，帮助你成为Java后端开发高手。', '掌握Spring Boot核心特性\n熟悉MyBatis-Plus使用\n能够设计RESTful API', 2, 1, 60, 234, 156, 1, NOW()),
(7, (SELECT id FROM sys_user WHERE username = 'teacher2'), 'JavaScript高级程序设计', '深入学习JavaScript语言特性，包括ES6+新特性、异步编程、设计模式等高级主题。', '理解JavaScript运行机制\n掌握ES6+新特性\n熟悉常用设计模式', 3, 1, 40, 189, 98, 1, NOW()),
(11, (SELECT id FROM sys_user WHERE username = 'teacher2'), 'Python数据分析实战', '使用Python进行数据分析，学习Pandas、NumPy、Matplotlib等库的使用。', '掌握Python数据分析流程\n熟练使用Pandas处理数据\n能够进行数据可视化', 2, 1, 36, 145, 76, 1, NOW()),
(10, 2, 'Java基础入门教程', '零基础学习Java编程语言，从基础语法到面向对象编程，为后续学习打下坚实基础。', '掌握Java基础语法\n理解面向对象编程\n能够编写简单Java程序', 1, 1, 30, 312, 189, 1, NOW()),
(6, (SELECT id FROM sys_user WHERE username = 'teacher3'), 'HTML5+CSS3网页设计', '学习现代网页设计技术，掌握HTML5语义化标签和CSS3动画效果。', '掌握HTML5新特性\n熟练使用CSS3布局\n能够设计响应式网页', 1, 1, 24, 267, 134, 1, NOW()),
(9, (SELECT id FROM sys_user WHERE username = 'teacher3'), 'React18全家桶教程', 'React18最新版本教程，包含Hooks、Redux Toolkit、React Router等核心技术。', '掌握React Hooks\n理解状态管理\n熟悉React生态', 2, 1, 52, 178, 92, 1, NOW()),
(13, (SELECT id FROM sys_user WHERE username = 'teacher2'), 'Node.js后端开发', '使用Node.js构建后端服务，学习Express框架和MongoDB数据库。', '掌握Node.js核心模块\n熟悉Express框架\n能够搭建REST API', 2, 1, 32, 98, 45, 1, NOW());

-- =============================================
-- 3. 添加课程章节
-- =============================================
INSERT INTO course_chapter (course_id, title, sort, description) VALUES
-- Vue3课程章节
(1, '第一章：Vue3入门基础', 1, '了解Vue3的基本概念和环境搭建'),
(1, '第二章：模板语法与指令', 2, '学习Vue3的模板语法和常用指令'),
(1, '第三章：组合式API', 3, '深入理解组合式API的使用'),
(1, '第四章：组件开发', 4, '学习Vue3组件化开发'),
(1, '第五章：路由与状态管理', 5, '掌握Vue Router和Pinia'),
-- Spring Boot课程章节
(2, '第一章：Spring Boot快速入门', 1, 'Spring Boot项目创建与配置'),
(2, '第二章：Web开发基础', 2, 'Controller、Service、Repository层开发'),
(2, '第三章：数据库操作', 3, 'MyBatis-Plus集成与使用'),
(2, '第四章：安全认证', 4, 'Spring Security与JWT认证'),
(2, '第五章：项目实战', 5, '完整项目开发流程'),
-- JavaScript课程章节
(3, '第一章：JavaScript基础回顾', 1, 'JS基础语法复习'),
(3, '第二章：ES6+新特性', 2, '箭头函数、解构、模块化等'),
(3, '第三章：异步编程', 3, 'Promise、async/await'),
(3, '第四章：设计模式', 4, '常用设计模式实践'),
-- Python课程章节
(4, '第一章：Python基础', 1, 'Python语法基础'),
(4, '第二章：NumPy入门', 2, '数值计算库使用'),
(4, '第三章：Pandas数据处理', 3, '数据处理与分析'),
(4, '第四章：数据可视化', 4, 'Matplotlib图表绑制');

-- =============================================
-- 4. 添加课程视频
-- =============================================
INSERT INTO course_video (course_id, chapter_id, title, video_url, duration, sort, is_free, view_count) VALUES
-- Vue3课程视频
(1, 1, '1.1 Vue3简介与环境搭建', '/videos/vue3/1-1.mp4', 1200, 1, 1, 456),
(1, 1, '1.2 创建第一个Vue3应用', '/videos/vue3/1-2.mp4', 900, 2, 1, 389),
(1, 2, '2.1 模板语法基础', '/videos/vue3/2-1.mp4', 1100, 1, 0, 312),
(1, 2, '2.2 常用指令详解', '/videos/vue3/2-2.mp4', 1300, 2, 0, 287),
(1, 3, '3.1 setup函数与响应式', '/videos/vue3/3-1.mp4', 1500, 1, 0, 245),
(1, 3, '3.2 computed与watch', '/videos/vue3/3-2.mp4', 1200, 2, 0, 223),
-- Spring Boot课程视频
(2, 6, '1.1 Spring Boot简介', '/videos/springboot/1-1.mp4', 1000, 1, 1, 567),
(2, 6, '1.2 项目创建与结构', '/videos/springboot/1-2.mp4', 1100, 2, 1, 489),
(2, 7, '2.1 Controller开发', '/videos/springboot/2-1.mp4', 1400, 1, 0, 412),
(2, 7, '2.2 Service层设计', '/videos/springboot/2-2.mp4', 1200, 2, 0, 378),
(2, 8, '3.1 MyBatis-Plus入门', '/videos/springboot/3-1.mp4', 1600, 1, 0, 356),
(2, 8, '3.2 复杂查询与分页', '/videos/springboot/3-2.mp4', 1400, 2, 0, 312),
-- JavaScript课程视频
(3, 11, '1.1 变量与数据类型', '/videos/js/1-1.mp4', 900, 1, 1, 345),
(3, 12, '2.1 箭头函数详解', '/videos/js/2-1.mp4', 1100, 1, 0, 289),
(3, 13, '3.1 Promise基础', '/videos/js/3-1.mp4', 1300, 1, 0, 267);

-- =============================================
-- 5. 添加题库数据
-- =============================================
INSERT INTO question (course_id, chapter_id, question_type, title, options, answer, analysis, score, difficulty, create_by) VALUES
-- Vue3相关题目
(1, 1, 1, 'Vue3中，以下哪个是组合式API的核心函数？', '["A. data()", "B. setup()", "C. created()", "D. mounted()"]', 'B', 'setup()是组合式API的入口函数，在组件创建之前执行。', 5, 1, 2),
(1, 1, 1, 'Vue3的响应式系统是基于什么实现的？', '["A. Object.defineProperty", "B. Proxy", "C. getter/setter", "D. Observer"]', 'B', 'Vue3使用Proxy替代了Vue2的Object.defineProperty来实现响应式。', 5, 2, 2),
(1, 2, 1, 'v-model指令是哪两个属性的语法糖？', '["A. value和input", "B. modelValue和update:modelValue", "C. data和change", "D. bind和on"]', 'B', 'Vue3中v-model是modelValue属性和update:modelValue事件的语法糖。', 5, 2, 2),
(1, 3, 2, '以下哪些是Vue3的生命周期钩子？', '["A. onMounted", "B. onCreated", "C. onUpdated", "D. onUnmounted"]', 'A,C,D', 'Vue3没有onCreated，setup函数本身就相当于created。', 5, 2, 2),
(1, 3, 3, 'ref()和reactive()都可以创建响应式数据', '["正确", "错误"]', '正确', 'ref用于基本类型，reactive用于对象类型，都能创建响应式数据。', 5, 1, 2),
-- Spring Boot相关题目
(2, 6, 1, 'Spring Boot的核心注解是？', '["A. @Component", "B. @SpringBootApplication", "C. @Controller", "D. @Service"]', 'B', '@SpringBootApplication是Spring Boot应用的入口注解，包含了多个核心注解。', 5, 1, 2),
(2, 7, 1, 'RESTful API中，更新资源应该使用哪个HTTP方法？', '["A. GET", "B. POST", "C. PUT", "D. DELETE"]', 'C', 'PUT方法用于更新资源，POST用于创建，GET用于获取，DELETE用于删除。', 5, 1, 2),
(2, 8, 1, 'MyBatis-Plus的BaseMapper不包含以下哪个方法？', '["A. selectById", "B. insert", "C. selectAll", "D. updateById"]', 'C', 'BaseMapper没有selectAll方法，获取全部数据应使用selectList(null)。', 5, 2, 2),
(2, 8, 2, '以下哪些是MyBatis-Plus的特性？', '["A. 内置分页插件", "B. 代码生成器", "C. 自动填充", "D. 多租户支持"]', 'A,B,C,D', 'MyBatis-Plus提供了丰富的功能，包括以上所有特性。', 5, 2, 2),
(2, 9, 3, 'JWT Token一旦签发就无法撤销', '["正确", "错误"]', '正确', 'JWT是无状态的，一旦签发服务端无法主动撤销，只能等待过期。', 5, 2, 2),
-- JavaScript相关题目
(3, 11, 1, 'JavaScript中，typeof null的结果是？', '["A. null", "B. undefined", "C. object", "D. boolean"]', 'C', '这是JavaScript的一个历史bug，typeof null返回"object"。', 5, 2, 2),
(3, 12, 1, '箭头函数与普通函数的主要区别是？', '["A. 语法更简洁", "B. 没有自己的this", "C. 不能使用arguments", "D. 以上都是"]', 'D', '箭头函数语法简洁，没有自己的this和arguments对象。', 5, 2, 2),
(3, 13, 1, 'Promise的三种状态不包括？', '["A. pending", "B. fulfilled", "C. rejected", "D. completed"]', 'D', 'Promise只有三种状态：pending、fulfilled、rejected。', 5, 1, 2),
(3, 13, 3, 'async函数总是返回一个Promise', '["正确", "错误"]', '正确', 'async函数会自动将返回值包装成Promise对象。', 5, 1, 2),
-- Python相关题目
(4, 15, 1, 'Python中，列表推导式的正确语法是？', '["A. [x for x in range(10)]", "B. {x for x in range(10)}", "C. (x for x in range(10))", "D. <x for x in range(10)>"]', 'A', '方括号表示列表推导式，花括号是集合推导式，圆括号是生成器表达式。', 5, 1, 2),
(4, 16, 1, 'NumPy数组的主要优势是？', '["A. 语法简单", "B. 运算速度快", "C. 内存占用小", "D. 以上都是"]', 'D', 'NumPy数组在语法、速度和内存方面都有优势。', 5, 1, 2),
(4, 17, 1, 'Pandas中读取CSV文件的函数是？', '["A. read_csv()", "B. load_csv()", "C. import_csv()", "D. open_csv()"]', 'A', 'pd.read_csv()是Pandas读取CSV文件的标准方法。', 5, 1, 2),
-- Java相关题目
(5, NULL, 1, 'Java中，以下哪个不是基本数据类型？', '["A. int", "B. String", "C. boolean", "D. double"]', 'B', 'String是引用类型，不是基本数据类型。', 5, 1, 2),
(5, NULL, 1, 'Java中实现多态的方式有？', '["A. 方法重载", "B. 方法重写", "C. 接口实现", "D. 以上都是"]', 'D', '多态可以通过重载、重写和接口实现等方式实现。', 5, 2, 2),
(5, NULL, 3, 'Java中所有类都直接或间接继承自Object类', '["正确", "错误"]', '正确', 'Object是Java中所有类的根类。', 5, 1, 2);

-- =============================================
-- 6. 添加考试数据
-- =============================================
INSERT INTO exam (course_id, title, description, exam_type, total_score, pass_score, duration, status, create_by) VALUES
(1, 'Vue3基础测验', '测试Vue3基础知识掌握程度', 1, 25, 15, 30, 1, 2),
(1, 'Vue3期末考试', 'Vue3课程综合考核', 2, 100, 60, 90, 1, 2),
(1, 'Vue3组件化课后作业', '围绕组件通信与状态管理完成实践作业', 4, 30, 18, 45, 1, 2),
(2, 'Spring Boot基础测验', '测试Spring Boot基础知识', 1, 25, 15, 30, 1, 2),
(2, 'Spring Boot期末考试', 'Spring Boot课程综合考核', 2, 100, 60, 90, 1, 2),
(2, 'Spring Boot接口设计作业', '完成 RESTful 接口设计与异常处理实践', 4, 40, 24, 60, 1, 2),
(3, 'JavaScript高级测验', 'JavaScript高级特性测试', 1, 20, 12, 30, 1, 2),
(4, 'Python数据分析测验', 'Python数据分析能力测试', 1, 15, 9, 20, 1, 2),
(5, 'Java基础测验', 'Java基础知识考核', 1, 15, 9, 20, 1, 2);

-- 关联考试与题目
INSERT INTO exam_question (exam_id, question_id, score, sort) VALUES
-- Vue3基础测验
(1, 1, 5, 1), (1, 2, 5, 2), (1, 3, 5, 3), (1, 4, 5, 4), (1, 5, 5, 5),
-- Vue3课后作业
(3, 1, 10, 1), (3, 2, 10, 2), (3, 5, 10, 3),
-- Spring Boot基础测验
(4, 6, 5, 1), (4, 7, 5, 2), (4, 8, 5, 3), (4, 9, 5, 4), (4, 10, 5, 5),
-- Spring Boot课后作业
(6, 6, 10, 1), (6, 7, 10, 2), (6, 10, 20, 3),
-- JavaScript测验
(7, 11, 5, 1), (7, 12, 5, 2), (7, 13, 5, 3), (7, 14, 5, 4),
-- Python测验
(8, 15, 5, 1), (8, 16, 5, 2), (8, 17, 5, 3),
-- Java测验
(9, 18, 5, 1), (9, 19, 5, 2), (9, 20, 5, 3);

-- =============================================
-- 7. 添加学习记录（使用子查询获取用户ID）
-- =============================================
INSERT INTO learn_record (user_id, course_id, video_id, current_duration, total_duration, progress, is_complete, last_study_time, create_time) VALUES
(3, 1, 1, 1200, 1200, 100.00, 1, DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_SUB(NOW(), INTERVAL 3 DAY)),
(3, 1, 2, 900, 900, 100.00, 1, DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_SUB(NOW(), INTERVAL 2 DAY)),
(3, 1, 3, 600, 1100, 54.55, 0, NOW(), NOW()),
((SELECT id FROM sys_user WHERE username = 'student2'), 1, 1, 1200, 1200, 100.00, 1, DATE_SUB(NOW(), INTERVAL 2 DAY), DATE_SUB(NOW(), INTERVAL 5 DAY)),
((SELECT id FROM sys_user WHERE username = 'student2'), 2, 7, 1000, 1000, 100.00, 1, NOW(), DATE_SUB(NOW(), INTERVAL 1 DAY)),
((SELECT id FROM sys_user WHERE username = 'student3'), 2, 7, 1000, 1000, 100.00, 1, DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_SUB(NOW(), INTERVAL 3 DAY)),
((SELECT id FROM sys_user WHERE username = 'student3'), 2, 8, 800, 1100, 72.73, 0, NOW(), NOW()),
((SELECT id FROM sys_user WHERE username = 'student4'), 1, 1, 1200, 1200, 100.00, 1, NOW(), DATE_SUB(NOW(), INTERVAL 1 DAY)),
((SELECT id FROM sys_user WHERE username = 'student4'), 3, 13, 900, 900, 100.00, 1, NOW(), NOW()),
((SELECT id FROM sys_user WHERE username = 'student5'), 2, 7, 500, 1000, 50.00, 0, DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_SUB(NOW(), INTERVAL 2 DAY)),
((SELECT id FROM sys_user WHERE username = 'student6'), 1, 1, 1200, 1200, 100.00, 1, DATE_SUB(NOW(), INTERVAL 3 DAY), DATE_SUB(NOW(), INTERVAL 5 DAY)),
((SELECT id FROM sys_user WHERE username = 'student6'), 1, 2, 900, 900, 100.00, 1, DATE_SUB(NOW(), INTERVAL 2 DAY), DATE_SUB(NOW(), INTERVAL 4 DAY)),
((SELECT id FROM sys_user WHERE username = 'student7'), 2, 7, 1000, 1000, 100.00, 1, NOW(), DATE_SUB(NOW(), INTERVAL 1 DAY)),
((SELECT id FROM sys_user WHERE username = 'student8'), 3, 14, 800, 1100, 72.73, 0, NOW(), NOW()),
((SELECT id FROM sys_user WHERE username = 'student9'), 1, 1, 600, 1200, 50.00, 0, NOW(), NOW()),
((SELECT id FROM sys_user WHERE username = 'student10'), 2, 9, 1400, 1400, 100.00, 1, NOW(), DATE_SUB(NOW(), INTERVAL 2 DAY)),
((SELECT id FROM sys_user WHERE username = 'student11'), 1, 5, 1500, 1500, 100.00, 1, DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_SUB(NOW(), INTERVAL 3 DAY)),
((SELECT id FROM sys_user WHERE username = 'student12'), 2, 11, 1000, 1600, 62.50, 0, NOW(), NOW());

-- =============================================
-- 8. 添加考试记录
-- =============================================
INSERT INTO exam_record (user_id, exam_id, start_time, submit_time, score, is_pass, status, create_time) VALUES
-- 各种成绩分布
(3, 1, DATE_SUB(NOW(), INTERVAL 2 DAY), DATE_SUB(NOW(), INTERVAL 2 DAY), 25, 1, 2, DATE_SUB(NOW(), INTERVAL 2 DAY)),
((SELECT id FROM sys_user WHERE username = 'student2'), 1, DATE_SUB(NOW(), INTERVAL 3 DAY), DATE_SUB(NOW(), INTERVAL 3 DAY), 20, 1, 2, DATE_SUB(NOW(), INTERVAL 3 DAY)),
((SELECT id FROM sys_user WHERE username = 'student3'), 1, DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_SUB(NOW(), INTERVAL 1 DAY), 15, 1, 2, DATE_SUB(NOW(), INTERVAL 1 DAY)),
((SELECT id FROM sys_user WHERE username = 'student4'), 1, NOW(), NOW(), 10, 0, 2, NOW()),
((SELECT id FROM sys_user WHERE username = 'student5'), 3, DATE_SUB(NOW(), INTERVAL 2 DAY), DATE_SUB(NOW(), INTERVAL 2 DAY), 28, 1, 2, DATE_SUB(NOW(), INTERVAL 2 DAY)),
((SELECT id FROM sys_user WHERE username = 'student6'), 3, DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_SUB(NOW(), INTERVAL 1 DAY), 22, 1, 2, DATE_SUB(NOW(), INTERVAL 1 DAY)),
((SELECT id FROM sys_user WHERE username = 'student7'), 4, NOW(), NOW(), 15, 1, 2, NOW()),
((SELECT id FROM sys_user WHERE username = 'student8'), 6, DATE_SUB(NOW(), INTERVAL 4 DAY), DATE_SUB(NOW(), INTERVAL 4 DAY), 36, 1, 2, DATE_SUB(NOW(), INTERVAL 4 DAY)),
((SELECT id FROM sys_user WHERE username = 'student9'), 7, DATE_SUB(NOW(), INTERVAL 3 DAY), DATE_SUB(NOW(), INTERVAL 3 DAY), 15, 1, 2, DATE_SUB(NOW(), INTERVAL 3 DAY)),
((SELECT id FROM sys_user WHERE username = 'student10'), 8, DATE_SUB(NOW(), INTERVAL 2 DAY), DATE_SUB(NOW(), INTERVAL 2 DAY), 15, 1, 2, DATE_SUB(NOW(), INTERVAL 2 DAY)),
((SELECT id FROM sys_user WHERE username = 'student11'), 8, DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_SUB(NOW(), INTERVAL 1 DAY), 10, 1, 2, DATE_SUB(NOW(), INTERVAL 1 DAY)),
((SELECT id FROM sys_user WHERE username = 'student12'), 9, NOW(), NOW(), 15, 1, 2, NOW()),
-- 模拟更多考试记录用于成绩分布图表
(3, 4, DATE_SUB(NOW(), INTERVAL 5 DAY), DATE_SUB(NOW(), INTERVAL 5 DAY), 92, 1, 2, DATE_SUB(NOW(), INTERVAL 5 DAY)),
((SELECT id FROM sys_user WHERE username = 'student2'), 4, DATE_SUB(NOW(), INTERVAL 4 DAY), DATE_SUB(NOW(), INTERVAL 4 DAY), 85, 1, 2, DATE_SUB(NOW(), INTERVAL 4 DAY)),
((SELECT id FROM sys_user WHERE username = 'student3'), 4, DATE_SUB(NOW(), INTERVAL 3 DAY), DATE_SUB(NOW(), INTERVAL 3 DAY), 78, 1, 2, DATE_SUB(NOW(), INTERVAL 3 DAY)),
((SELECT id FROM sys_user WHERE username = 'student4'), 4, DATE_SUB(NOW(), INTERVAL 2 DAY), DATE_SUB(NOW(), INTERVAL 2 DAY), 65, 1, 2, DATE_SUB(NOW(), INTERVAL 2 DAY)),
((SELECT id FROM sys_user WHERE username = 'student5'), 1, DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_SUB(NOW(), INTERVAL 1 DAY), 55, 0, 2, DATE_SUB(NOW(), INTERVAL 1 DAY)),
((SELECT id FROM sys_user WHERE username = 'student6'), 1, NOW(), NOW(), 45, 0, 2, NOW()),
((SELECT id FROM sys_user WHERE username = 'student7'), 7, DATE_SUB(NOW(), INTERVAL 2 DAY), DATE_SUB(NOW(), INTERVAL 2 DAY), 88, 1, 2, DATE_SUB(NOW(), INTERVAL 2 DAY)),
((SELECT id FROM sys_user WHERE username = 'student8'), 8, DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_SUB(NOW(), INTERVAL 1 DAY), 72, 1, 2, DATE_SUB(NOW(), INTERVAL 1 DAY)),
((SELECT id FROM sys_user WHERE username = 'student9'), 6, NOW(), NOW(), 20, 0, 2, NOW());

-- =============================================
-- 9. 添加课程收藏
-- =============================================
INSERT INTO course_collection (user_id, course_id) VALUES
(3, 1), (3, 2), (3, 5),
((SELECT id FROM sys_user WHERE username = 'student2'), 1),
((SELECT id FROM sys_user WHERE username = 'student2'), 3),
((SELECT id FROM sys_user WHERE username = 'student3'), 2),
((SELECT id FROM sys_user WHERE username = 'student3'), 4),
((SELECT id FROM sys_user WHERE username = 'student4'), 1),
((SELECT id FROM sys_user WHERE username = 'student4'), 2),
((SELECT id FROM sys_user WHERE username = 'student4'), 3),
((SELECT id FROM sys_user WHERE username = 'student5'), 5),
((SELECT id FROM sys_user WHERE username = 'student5'), 6),
((SELECT id FROM sys_user WHERE username = 'student6'), 1),
((SELECT id FROM sys_user WHERE username = 'student6'), 7),
((SELECT id FROM sys_user WHERE username = 'student7'), 2),
((SELECT id FROM sys_user WHERE username = 'student7'), 8),
((SELECT id FROM sys_user WHERE username = 'student8'), 3),
((SELECT id FROM sys_user WHERE username = 'student8'), 4),
((SELECT id FROM sys_user WHERE username = 'student9'), 1),
((SELECT id FROM sys_user WHERE username = 'student9'), 5),
((SELECT id FROM sys_user WHERE username = 'student10'), 2),
((SELECT id FROM sys_user WHERE username = 'student10'), 6),
((SELECT id FROM sys_user WHERE username = 'student11'), 1),
((SELECT id FROM sys_user WHERE username = 'student11'), 3),
((SELECT id FROM sys_user WHERE username = 'student11'), 7),
((SELECT id FROM sys_user WHERE username = 'student12'), 4),
((SELECT id FROM sys_user WHERE username = 'student12'), 8);

-- =============================================
-- 10. 添加讨论帖子
-- =============================================
INSERT INTO discussion (course_id, user_id, title, content, view_count, reply_count, like_count, is_top, is_essence, status) VALUES
(1, 3, 'Vue3 setup语法糖使用心得', '最近在学习Vue3的setup语法糖，感觉比传统的选项式API简洁很多。分享一下我的使用心得...', 156, 3, 34, 0, 1, 1),
(1, (SELECT id FROM sys_user WHERE username = 'student2'), 'Vue3组件通信的几种方式', '在Vue3中，组件之间的通信有多种方式，包括props/emit、provide/inject、Pinia状态管理等...', 234, 2, 45, 1, 1, 1),
(2, (SELECT id FROM sys_user WHERE username = 'student3'), 'Spring Boot整合MyBatis-Plus踩坑记录', '记录一下在整合MyBatis-Plus过程中遇到的一些问题和解决方案...', 189, 1, 28, 0, 0, 1),
(2, (SELECT id FROM sys_user WHERE username = 'student4'), 'JWT认证实现方案讨论', '想请教大家在实现JWT认证时的最佳实践，特别是token刷新的处理...', 145, 1, 19, 0, 0, 1),
(3, (SELECT id FROM sys_user WHERE username = 'student5'), 'JavaScript Promise链式调用详解', '深入理解Promise的链式调用机制，避免回调地狱的最佳实践...', 178, 1, 23, 0, 1, 1),
(NULL, (SELECT id FROM sys_user WHERE username = 'student6'), '求助：如何系统学习编程？', '作为一个编程小白，想请教大家如何系统地学习编程，应该从哪里开始？', 312, 3, 56, 1, 0, 1),
(4, (SELECT id FROM sys_user WHERE username = 'student7'), 'Pandas数据处理技巧分享', '分享一些Pandas数据处理的高效技巧，帮助大家提高数据分析效率...', 167, 0, 31, 0, 0, 1),
(5, (SELECT id FROM sys_user WHERE username = 'student8'), 'Java面向对象三大特性理解', '总结一下Java面向对象的三大特性：封装、继承、多态的理解和应用...', 198, 0, 27, 0, 0, 1),
(NULL, (SELECT id FROM sys_user WHERE username = 'student9'), '学习编程的一些心得体会', '学习编程半年了，分享一下我的心得体会，希望对新手有帮助...', 256, 1, 42, 0, 1, 1),
(6, (SELECT id FROM sys_user WHERE username = 'student10'), 'CSS Flexbox布局完全指南', 'Flexbox是现代CSS布局的重要工具，这里整理了完整的使用指南...', 223, 1, 38, 0, 1, 1);

-- =============================================
-- 11. 添加评论回复
-- =============================================
INSERT INTO comment (discussion_id, user_id, parent_id, content, like_count, status) VALUES
(1, (SELECT id FROM sys_user WHERE username = 'student2'), 0, '写得很好，对我很有帮助！', 5, 1),
(1, (SELECT id FROM sys_user WHERE username = 'student3'), 0, '感谢分享，学到了很多', 3, 1),
(1, (SELECT id FROM sys_user WHERE username = 'student4'), 1, '同感，setup语法糖确实很方便', 2, 1),
(2, 3, 0, '总结得很全面，收藏了', 8, 1),
(2, (SELECT id FROM sys_user WHERE username = 'student5'), 0, '还可以用mitt实现跨组件通信', 4, 1),
(3, (SELECT id FROM sys_user WHERE username = 'student6'), 0, '我也遇到过这个问题，解决方案很实用', 6, 1),
(4, (SELECT id FROM sys_user WHERE username = 'student7'), 0, '可以使用双token方案，accessToken短期，refreshToken长期', 7, 1),
(5, (SELECT id FROM sys_user WHERE username = 'student8'), 0, 'Promise.all和Promise.race也很实用', 4, 1),
(6, 2, 0, '建议从Python或JavaScript入门，比较容易上手', 12, 1),
(6, (SELECT id FROM sys_user WHERE username = 'teacher2'), 0, '可以跟着课程系统学习，效果更好', 9, 1),
(6, (SELECT id FROM sys_user WHERE username = 'student9'), 2, '同意，有系统的课程学习效率更高', 3, 1),
(9, (SELECT id FROM sys_user WHERE username = 'student10'), 0, '写得太好了，给新手很大鼓励', 8, 1),
(10, (SELECT id FROM sys_user WHERE username = 'student11'), 0, 'Flex布局确实好用，Grid也推荐学习', 5, 1);

SELECT '====== 测试数据插入完成！======' as message;
SELECT CONCAT('用户总数: ', COUNT(*)) as info FROM sys_user WHERE del_flag = 0;
SELECT CONCAT('课程总数: ', COUNT(*)) as info FROM course WHERE del_flag = 0;
SELECT CONCAT('题目总数: ', COUNT(*)) as info FROM question WHERE del_flag = 0;
SELECT CONCAT('考试总数: ', COUNT(*)) as info FROM exam WHERE del_flag = 0;
SELECT CONCAT('学习记录: ', COUNT(*)) as info FROM learn_record;
SELECT CONCAT('考试记录: ', COUNT(*)) as info FROM exam_record;
SELECT CONCAT('讨论帖子: ', COUNT(*)) as info FROM discussion WHERE del_flag = 0;
