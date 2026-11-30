# 高校教辅平台 (Teach Assist Platform)

基于 **Spring Boot 3 + Vue 3 + MyBatis-Plus + MySQL** 的全栈 Web 应用，为高校师生提供教学辅助服务。

## 项目简介

- **教师端**：课程管理、视频/课件/作业上传、签到发起、成绩自动计算、AI 助教
- **学生端**：加入课程、视频学习、课件下载、作业提交、互改作业、签到打卡、成绩查看、AI 助教

## 技术栈

| 层级 | 技术 | 版本 |
|------|------|------|
| 后端框架 | Spring Boot | 3.0.5 |
| Web 层 | Spring MVC | 6.0.7 |
| ORM | MyBatis-Plus | 3.5.5 |
| 连接池 | Druid | 1.2.24 |
| 数据库 | MySQL | 8.0.33 |
| 认证 | jjwt (JWT) | 0.12.3 |
| API 文档 | SpringDoc OpenAPI | 2.1.0 |
| 前端框架 | Vue 3 | 3.4 |
| 构建工具 | Vite | 5.2 |
| 状态管理 | Pinia | 2.1 |
| 路由 | Vue Router | 4.3 |
| HTTP 客户端 | Axios | 1.7 |
| 语言 | Java 17 / TypeScript 5.4 | — |

## 项目结构

```
J2EE期末项目/
├── backend/                # Spring Boot 后端
│   ├── src/main/java/com/example/demo/
│   │   ├── controller/           # 10 个 REST 控制器
│   │   ├── service/              # 业务逻辑层（接口 + 实现）
│   │   ├── mapper/               # MyBatis-Plus 数据访问
│   │   ├── entity/               # 12 个数据库实体
│   │   ├── dto/                  # 数据传输对象
│   │   ├── config/               # 5 个配置类
│   │   ├── interceptor/          # JWT 认证拦截器
│   │   ├── aspect/               # AOP 角色权限切面
│   │   ├── annotation/           # @RequireRole 自定义注解
│   │   ├── exception/            # 全局异常处理
│   │   ├── util/                 # JWT 工具类
│   │   └── constant/             # 常量定义
│   └── sql/init.sql              # 12 张表 DDL
├── frontend/               # Vue 3 前端
│   └── src/
│       ├── api/                  # 11 个 API 模块 + Axios 拦截器
│       ├── router/               # 路由 + 导航守卫
│       ├── stores/               # Pinia 认证状态
│       ├── components/           # Layout 布局组件
│       ├── types/                # 14 个 TS 接口
│       └── features/
│           ├── teacher/          # 教师端 8 页面
│           ├── student/          # 学生端 8 页面
│           ├── auth/             # 登录与注册
│           └── ai/               # AI 助手（共享）
├── run.sh                        # 一键启动脚本
├── screenshots/                  # 核心代码截图
├── 提示词记录.md                  # 19 组 AI 提示词
└── 高校教辅平台-期末项目报告.docx   # 期末报告
```

现有 Java 层按 `controller → service → mapper` 协作。前端路由按角色和功能加载 `features/` 页面，HTTP 请求继续由 `src/api/` 封装，公共布局保留在 `components/`。本次只调整代码组织，不改变 URL、接口、数据库或部署端口。

从旧版更新：本地路径 `teach-backend/`、`teach-frontend/` 分别改为 `backend/`、`frontend/`。重新导入 IDE 中的后端 Maven 工程即可。根目录 `./run.sh` 用法不变。

## 核心功能

### 教师端

| 功能 | 说明 |
|------|------|
| 课程管理 | 创建/编辑课程，查看选课学生 |
| 视频管理 | 上传视频，自动获取时长和排序 |
| 课件管理 | 上传课件，支持 PDF/PPT/Word 等格式 |
| 作业管理 | 发布作业（含附件），查看提交，开启互改 |
| 签到管理 | 发起签到（自动 1 小时过期），查看明细 |
| 成绩管理 | 自动计算：作业平均分 × 0.7 + 签到率 × 0.3 |
| AI 助教 | DeepSeek API 驱动的智能问答 |

### 学生端

| 功能 | 说明 |
|------|------|
| 加入课程 | 浏览并加入教师开设的课程 |
| 课程视频 | 在线播放课程视频 |
| 课件下载 | 下载课件（Content-Disposition 正确文件名） |
| 作业提交 | 提交作业（支持文件上传 + 手动链接） |
| 互改作业 | 环形随机分配算法，互相批改 |
| 签到打卡 | 输入签到码打卡（1 小时内有效） |
| 成绩查看 | 查看综合成绩与明细 |
| AI 助教 | DeepSeek API 驱动的智能问答 |

## 环境要求

| 软件 | 最低版本 | 说明 |
|------|---------|------|
| JDK | 17 | 编译与运行 |
| Node.js | 18 | 前端构建 |
| MySQL | 8.0 | 数据库（本机或远程） |
| Maven | 3.8 | 后端构建 |
| Git | 2.0 | 版本管理 |

## 快速开始

```bash
# 1. 克隆项目
git clone https://github.com/ZhuoS62/teach-assist-platform.git
cd teach-assist-platform

# 2. 初始化数据库
mysql -u root -p < backend/sql/init.sql

# 3. 修改数据库密码
# 编辑 backend/src/main/resources/application-dev.yml
# 将 spring.datasource.password 改为你的 MySQL 密码

# 4. 构建后端
cd backend && mvn clean package -DskipTests && cd ..

# 5. 安装前端依赖
cd frontend && npm ci && cd ..

# 6. 一键启动
./run.sh start
```

访问 `http://localhost:5173`，默认账号：

| 角色 | 用户名 | 密码 |
|------|--------|------|
| 教师 | teacher1 | 123456 |
| 学生 | student1 | 123456 |

Swagger 文档：`http://localhost:8080/swagger-ui.html`

## API 速查

| 方法 | 路径 | 权限 | 说明 |
|------|------|------|------|
| POST | `/api/v1/auth/login` | 匿名 | 登录 |
| POST | `/api/v1/auth/register` | 匿名 | 注册 |
| GET | `/api/v1/courses/my-teach` | 教师 | 我教的课程 |
| GET | `/api/v1/courses/my-learn` | 学生 | 我学的课程 |
| POST | `/api/v1/files/upload` | 登录 | 文件上传 |
| GET | `/api/v1/files/{filename}` | 匿名 | 文件下载 |
| POST | `/api/v1/videos/upload` | 教师 | 上传视频 |
| POST | `/api/v1/attendance/start` | 教师 | 发起签到 |
| POST | `/api/v1/attendance/check-in` | 学生 | 签到打卡 |
| POST | `/api/v1/homework/create` | 教师 | 发布作业 |
| POST | `/api/v1/homework/submit` | 学生 | 提交作业 |
| POST | `/api/v1/grade/calculate` | 教师 | 计算成绩 |
| POST | `/api/v1/peer-review/assign` | 教师 | 分配互改 |
| POST | `/api/v1/peer-review/submit` | 学生 | 提交互改 |

## 安全设计

```
请求 → AuthInterceptor（JWT 解析） → RoleAspect（@RequireRole 鉴权） → Controller
              ↓ 失败 401                      ↓ 失败 403
```

- JWT Token 有效期 7 天，Bearer 方式传递
- 密码 MD5 加盐加密存储
- 跨角色访问自动拦截并跳转
- 文件上传大小限制 100MB，UUID 防冲突命名

## 成绩计算公式

```
最终成绩 = 作业平均分 × 0.7 + 签到率 × 0.3

作业平均分 = Σ 所有作业得分 ÷ 作业总数
签到率 = 签到次数 ÷ 总签到次数 × 100%
```

## 互改作业算法

```
所有提交者 ID → Collections.shuffle() 随机打乱 → 环形分配
学生[i] 批改 学生[(i+1) % n] 的作业
最后一位批改第一位的作业，形成闭环
```

## 团队分工

| 姓名 | 角色 | 职责 |
|------|------|------|
| 陈涛 | 后端开发 | Spring Boot 架构、API 设计、数据库、安全认证 |
| 陈炫 | 前端开发 | Vue 3 组件、路由、状态管理、页面交互 |
| 何华辉 | 文档与 AI | 技术文档、期末报告、AI 提示词工程 |

## 开发日志

| 日期 | 内容 |
|------|------|
| 2026-06-19 | 全部 11 个页面课程下拉框默认选中"Java企业级开发" |
| 2026-06-18 | 成绩管理学生姓名填充、互改环形分配、代码截图生成 |
| 2026-06-17 | 教师端作业附件上传、视频自动获取时长 |
| 2026-06-16 | 签到模块完善：1小时过期、状态映射、反馈提示 |
| 2026-06-15 | 修复签到输入框联动 bug、课件下载文件名修复 |
| 2026-06-14 | 视频播放修复、作业提交文件上传、项目重构 |
| 2026-06-13 | 路由重构、数据表关联完善 |
| 2026-06-12 | API 拦截器、AOP 角色校验、Vite 代理配置 |
| 2026-06-11 | Swagger 接入、后端文件上传实现 |
| 2026-06-10 | JWT 认证实现、用户注册登录 |
| 2026-06-09 | MyBatis-Plus 配置、Druid 连接池 |
| 2026-06-08 | 项目初始化、数据库设计、前后端脚手架搭建 |

## 项目自评

### 一、功能点评分（0-5 分，满分 5 分）

共列举 12 项功能，其中 4 项亮点功能可记分。

| 序号 | 功能 | 说明 | 评分 |
|------|------|------|:--:|
| 1 | 用户注册登录 | MD5 加密，JWT 签发，角色区分 | — |
| 2 | 课程管理 | 教师创建课程，学生加入课程 | — |
| 3 | 视频上传与播放 | 自动获取时长，绝对路径静态映射 | — |
| 4 | 课件上传与下载 | Content-Disposition 正确文件名 | — |
| 5 | 作业发布与提交 | 支持附件上传，文件 + 链接双模式 | — |
| 6 | 签到打卡 | 签到码输入，1 小时过期，状态映射 | — |
| 7 | 成绩计算 | 作业 × 0.7 + 签到率 × 0.3 自动计算 | — |
| 8 | Swagger API 文档 | SpringDoc OpenAPI 在线接口文档 | — |
| 9 | 文件统一上传 | UUID 防冲突，100MB 限制，格式校验 | — |
| 10 | AI 助教 | DeepSeek API 驱动智能问答 | ★ 亮点 |
| 11 | 互改作业 | 环形随机分配，防重复互改 | ★ 亮点 |
| 12 | 角色权限控制 | `@RequireRole` 注解 + AOP 切面 | ★ 亮点 |

**亮点功能记分：**

| 亮点功能 | 评分理由 | 评分 |
|----------|----------|:--:|
| AI 助教 | 集成 DeepSeek API，支持流式对话，教师学生双端可用 | 5 |
| 互改作业 | Collections.shuffle 随机打乱 + 环形闭环分配，提交≥2 人才可开启 | 5 |
| 角色权限控制 | JWT 拦截器 + AOP 切面双层防线，注解式声明 `@RequireRole`，零侵入 | 5 |
| 文件统一上传 | UUID 防冲突 + 路径遍历防护 + 大小校验，上传下载分离解耦 | 5 |

### 二、优化算法（0-5 分）

| 序号 | 算法优化 | 说明 | 评分 |
|------|----------|------|:--:|
| 1 | 批量查询防 N+1 | `selectBatchIds()` 一次性查询所有学生姓名，`Map<Long, String>` 填充，避免循环查询 | 5 |
| 2 | UUID 防冲突存储 | UUID v4 碰撞概率 < 10⁻³⁶，RENAME 替代检查，零额外查询开销 | 5 |

### 三、安全性（0-5 分）

| 序号 | 安全措施 | 说明 | 评分 |
|------|----------|------|:--:|
| 1 | JWT + AOP 双层防线 | AuthInterceptor 认证 + RoleAspect 鉴权，Token 7 天过期，非法请求 401/403 拦截 | 5 |
| 2 | 文件上传安全 | 大小 100MB 上限，原始扩展名校验，UUID 重命名防路径遍历，`StandardCopyOption.REPLACE_EXISTING` 原子写入 | 4 |

### 四、客户体验性（0-5 分）

| 序号 | 体验优化 | 说明 | 评分 |
|------|----------|------|:--:|
| 1 | 11 页面课程默认选中 | `onMounted` 自动加载课程列表并匹配"Java企业级开发"，`watch` 联动数据刷新，零手动操作 | 5 |
| 2 | 签到即时反馈 | 成功绿色 / 失败红色提示，3 秒自动消失，`Record<id, string>` 隔离状态，各签到项互不干扰 | 5 |

---

## 许可证

本项目仅用于教育目的。
