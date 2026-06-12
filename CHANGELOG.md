# 开发日志

## 2026-06-08 — 项目初始化
- 2026-06-08T10:30:00+08:00 — 添加 Spring Boot 3.0.5 依赖，配置 Maven 项目结构
- 2026-06-08T11:00:00+08:00 — 配置 application-dev.yml，Druid 监控页面 /druid/*
- 2026-06-08T14:00:00+08:00 — 12 张表 DDL：t_user/t_course/t_video/t_courseware/t_homework 等
- 2026-06-08T15:30:00+08:00 — MyBatisPlusConfig.java，分页拦截器，逻辑删除
- 2026-06-08T16:00:00+08:00 — User 实体映射 t_user，UserMapper 基础 CRUD
- 2026-06-08T17:00:00+08:00 — Vue 3.4 + TypeScript + Vite 5，安装依赖
- 2026-06-09T09:00:00+08:00 — AuthController.register，MD5 密码加密，参数校验
- 2026-06-09T10:00:00+08:00 — AuthController.login，jjwt 0.12.3 签发 Token
- 2026-06-09T11:00:00+08:00 — Token 生成、解析、有效期 7 天
- 2026-06-09T14:00:00+08:00 — 解析 Bearer Token，注入 userId/role 到 request attribute
- 2026-06-09T15:00:00+08:00 — WebMvcConfig，排除 /auth/login、/auth/register
- 2026-06-09T16:00:00+08:00 — LoginView.vue，Axios 拦截器自动加 Token
- 2026-06-09T17:00:00+08:00 — auth store，token/role 持久化 localStorage
- 2026-06-10T09:00:00+08:00 — 教师端/学生端路由分组，角色校验与跳转
- 2026-06-10T10:00:00+08:00 — 左侧菜单栏 + 顶栏 + 内容区，教师/学生动态菜单
- 2026-06-10T11:00:00+08:00 — AOP 角色鉴权，403 无权限拦截
- 2026-06-10T14:00:00+08:00 — GlobalExceptionHandler，BusinessException
- 2026-06-10T15:00:00+08:00 — CourseController CRUD，课程创建/编辑/列表
- 2026-06-10T16:00:00+08:00 — 加入课程、退出课程、我的课程列表
- 2026-06-10T17:00:00+08:00 — CoursesView，教师创建课程、学生加入课程
- 2026-06-11T09:00:00+08:00 — FileServiceImpl，UUID 防冲突，100MB 限制
- 2026-06-11T10:00:00+08:00 — FileController，Content-Disposition 设置
- 2026-06-11T11:00:00+08:00 — WebMvcConfig，file:absolutePath 映射 /files/**
- 2026-06-11T14:00:00+08:00 — Swagger UI /swagger-ui.html，API 分组
- 2026-06-11T15:00:00+08:00 — VideosView，上传视频，自动获取时长
- 2026-06-12T09:00:00+08:00 — VideoController，分页查询、上传、删除
- 2026-06-12T10:00:00+08:00 — CoursewareController，课件上传下载
