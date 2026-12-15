# 基于SpringBoot+Vue的学习系统的设计与实现

**项目编号** `A-107`  
**技术栈** SpringBoot / Vue

需要源码、SQL 或配套资料，请通过[领取说明](https://github.com/shiyecoder/project-showcase/blob/main/GET-PROJECT.md)里的微信或抖音联系，发送「领取项目 A-107，基于SpringBoot+Vue的学习系统的设计与实现」。具体材料以回复为准。

## 项目简介

在线教学场景通常同时包含课程发布、学习过程跟踪、测试考核和学习互动。传统“课程资料分散、学习记录难追踪、考试管理独立”的方式，难以支撑一体化教学管理。本系统围绕“教、学、测、评、交流”链路，构建一个统一的学习平台。

为管理员提供课程、考试、公共、仪表盘、用户、Discussion等后台管理能力，保证基础数据可维护、业务记录可追溯。

**功能范围覆盖**　课程分类管理、文档视频资源、学习进度记录、学习社区发帖、在线测试抽题、自动判分解析。

路由统一由 frontend/src/router/index.js 管理。

#### 适用角色

- **管理员**　系统最高权限，负责全局监管、用户管理、数据维护、统计分析。
- **普通用户**　注册登录后使用系统的核心业务功能。

#### 核心功能

**课程教学**

课程分类树、课程列表、课程详情（CourseCategoryController、CourseController）。课程资料上传/下载/删除与下载次数统计（CourseMaterialController、CourseMaterialServiceImpl）。

考试/作业发布、结束、题目绑定、开始考试、提交答卷（ExamController）。

**学习社区**

帖子分页、帖子详情、发帖、编辑、删除（DiscussionController）。置顶/精华设置、评论树、评论点赞（DiscussionController + CommentServiceImpl）。

- **界面采用经典后台三栏结构**　顶部栏（系统名称 + 当前用户 + 退出） + 左侧菜单（按模块折叠） + 右侧内容区（路由视图）。菜单项与路由表一一对应，登录后按角色加载。

展示该模块的核心业务信息，字段与后端返回结构一致。

**界面设计原则**

- **布局**　管理端固定侧边栏 + 自适应内容区。小程序单列纵向滚动，底部 tabBar 不超过 5 项。
- **适配**　管理端最小宽度 1280px。小程序适配 iPhone 与主流安卓机型安全区。

用户密码在服务层通过 PasswordEncoder（BCrypt）加密保存。

Token 校验通过后，将用户认证信息写入 SecurityContextHolder。

该模块的接口由框架路由直接映射到处理函数，核心逻辑集中在服务端对数据表的读写与参数校验上。请求参数与返回结构遵循第 2 章 3.4 节的统一约定。

课程详情接口同时返回课程信息、章节视频、资料、收藏状态、学习进度、作业完成统计。

服务端按 user_id + video_id 维护学习记录，自动计算进度与完成状态。

#### 系统设计

**架构说明**

- **后端业务层**　Spring Boot + Spring Security + MyBatis-Plus，负责业务处理和权限控制。
- 前后端通过 REST API（统一前缀 /api）通信。

其余接口需携带 JWT，通过过滤器解析并写入 SecurityContext。

## 界面截图

[![演示视频 00:02](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-107/01.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-107/01.jpg)
[![管理员角色设计](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-107/02.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-107/02.jpg)

[![用户注册界面截图](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-107/03.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-107/03.jpg)
[![前台课程中心页面截图](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-107/04.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-107/04.jpg)

[![课程详情页面截图](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-107/05.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-107/05.jpg)
[![课程学习页面截图](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-107/06.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-107/06.jpg)

[![课程配套资料列表展示页面](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-107/07.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-107/07.jpg)
[![课程资料文件下载界面](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-107/08.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-107/08.jpg)

[![学生端正式考试列表界面](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-107/09.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-107/09.jpg)
[![考试历史成绩记录详情界面](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-107/10.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-107/10.jpg)

图片来自演示视频截帧、项目文档中的界面图。

### 演示视频

原项目包含演示视频。联系时发送「领取项目 A-107」，可一并询问对应视频。

[返回项目总目录](https://github.com/shiyecoder/project-showcase)
