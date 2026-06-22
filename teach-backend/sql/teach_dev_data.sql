mysqldump: [Warning] Using a password on the command line interface can be insecure.
-- MySQL dump 10.13  Distrib 8.0.30, for macos12 (arm64)
--
-- Host: localhost    Database: teach_dev
-- ------------------------------------------------------
-- Server version	8.0.30

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `t_ai_message`
--

DROP TABLE IF EXISTS `t_ai_message`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `t_ai_message` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `course_id` bigint DEFAULT NULL COMMENT '课程ID',
  `role` varchar(10) NOT NULL COMMENT '角色: user/ai',
  `content` text NOT NULL COMMENT '消息内容',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_user` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=21 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='AI聊天记录表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `t_ai_message`
--

LOCK TABLES `t_ai_message` WRITE;
/*!40000 ALTER TABLE `t_ai_message` DISABLE KEYS */;
INSERT INTO `t_ai_message` (`id`, `user_id`, `course_id`, `role`, `content`, `create_time`) VALUES (1,1,NULL,'user','你好','2026-06-19 21:53:07');
INSERT INTO `t_ai_message` (`id`, `user_id`, `course_id`, `role`, `content`, `create_time`) VALUES (2,1,NULL,'ai','你好！为了更好地为你解答问题，请问你目前正在学习哪门课程？例如高等数学、程序设计、大学英语等，我可以根据课程内容提供更准确的帮助。','2026-06-19 21:53:08');
INSERT INTO `t_ai_message` (`id`, `user_id`, `course_id`, `role`, `content`, `create_time`) VALUES (3,2,1,'user','签到码是多少','2026-06-19 21:57:18');
INSERT INTO `t_ai_message` (`id`, `user_id`, `course_id`, `role`, `content`, `create_time`) VALUES (4,2,1,'ai','你已成功完成3次签到（9527、5678、2024），还有1次签到码1687待打卡。请先确认你想了解哪个签到码的具体信息？建议先完成未打卡的签到哦。','2026-06-19 21:57:19');
INSERT INTO `t_ai_message` (`id`, `user_id`, `course_id`, `role`, `content`, `create_time`) VALUES (5,2,1,'user','有什么教学视频可以看','2026-06-19 22:32:58');
INSERT INTO `t_ai_message` (`id`, `user_id`, `course_id`, `role`, `content`, `create_time`) VALUES (6,2,1,'ai','你可以在课程资源中找到《Sprint Boot精通视频》，时长500分50秒，建议结合课件《Sprint Boot（第一章）》一起学习。观看时，可以思考这个视频中包含了哪些Spring Boot的核心概念？这能帮助你更好地入门后续的实战开发。','2026-06-19 22:33:00');
INSERT INTO `t_ai_message` (`id`, `user_id`, `course_id`, `role`, `content`, `create_time`) VALUES (7,2,1,'user','有什么课件可以学习','2026-06-19 22:34:50');
INSERT INTO `t_ai_message` (`id`, `user_id`, `course_id`, `role`, `content`, `create_time`) VALUES (8,2,1,'ai','目前该课程暂无课件上传。建议你先参考视频《Sprint Boot精通视频》（时长500分50秒）进行学习，并结合作业要求动手实践。视频中的内容与作业任务（如RESTful API开发）直接相关，动手写代码会帮助你更好地理解。','2026-06-19 22:34:52');
INSERT INTO `t_ai_message` (`id`, `user_id`, `course_id`, `role`, `content`, `create_time`) VALUES (9,2,1,'user','有什么资料可以学习','2026-06-19 22:35:03');
INSERT INTO `t_ai_message` (`id`, `user_id`, `course_id`, `role`, `content`, `create_time`) VALUES (10,2,1,'ai','目前课程只有1个教学视频：**《Sprint Boot精通视频》**（时长500分50秒），暂无课件。建议你先观看该视频，结合视频内容完成作业。另外，你还有两项作业进行中，是否想了解它们的提交或互评进度？','2026-06-19 22:35:05');
INSERT INTO `t_ai_message` (`id`, `user_id`, `course_id`, `role`, `content`, `create_time`) VALUES (11,2,1,'user','1','2026-06-19 22:35:07');
INSERT INTO `t_ai_message` (`id`, `user_id`, `course_id`, `role`, `content`, `create_time`) VALUES (12,2,1,'ai','你好！我是这门《Java企业级开发》课程的AI助教。\n\n根据平台数据，你的情况如下：\n\n• **成绩**：当前最终成绩为 **22.50 分**，作业平均分0.00，签到率75.00%。整体偏低，建议尽快关注。\n• **作业**：两门作业都已提交（第一章课后习题、第二章编程作业），但成绩均为0。是否检查过作业是否被评分或互评完成？\n• **互评**：你还有**1条未评分**的互评任务，请尽快完成，否则可能影响你的作业成绩。\n• **签到**：目前有**2次签到未打卡**（签到码1687、9999）。签到率直接影响总评，记得及时完成。\n\n需要我帮你分析如何提升成绩，或讲解作业中的一个具体问题吗？','2026-06-19 22:35:10');
INSERT INTO `t_ai_message` (`id`, `user_id`, `course_id`, `role`, `content`, `create_time`) VALUES (13,2,1,'user','有什么资料可以让我学习','2026-06-19 22:38:10');
INSERT INTO `t_ai_message` (`id`, `user_id`, `course_id`, `role`, `content`, `create_time`) VALUES (14,2,1,'ai','你可以先看《Sprint Boot精通视频》（时长500分50秒），再结合课件《Sprint Boot（第一章）》学习基础内容。建议先浏览课件，理解概念后再看视频，这样效果更好。你需要我帮你梳理课件或视频的重点内容吗？','2026-06-19 22:38:12');
INSERT INTO `t_ai_message` (`id`, `user_id`, `course_id`, `role`, `content`, `create_time`) VALUES (15,2,1,'user','课件有什么可以学习的','2026-06-19 22:38:20');
INSERT INTO `t_ai_message` (`id`, `user_id`, `course_id`, `role`, `content`, `create_time`) VALUES (16,2,1,'ai','根据平台数据，当前课件仅有一个文件：**Sprint Boot（第一章）**，为PDF格式。你可以从该课件中学习以下内容：\n\n- **Spring Boot基础**：这是第一章的核心，包括框架简介、环境搭建、快速入门等。\n- **配合视频学习**：附带的“Sprint Boot精通视频”（时长约500分钟）可以辅助理解课件中的概念。\n\n提示：课件名称中的“Sprint”可能是“Spring”的笔误，实际为Spring Boot。建议你先下载课件，浏览目录，然后带着问题观看视频，比如：**Spring Boot的自动配置是如何实现的？** 这能帮你更主动地消化内容。','2026-06-19 22:38:23');
INSERT INTO `t_ai_message` (`id`, `user_id`, `course_id`, `role`, `content`, `create_time`) VALUES (17,1,1,'user','学生 今天都到了吗','2026-06-19 22:53:56');
INSERT INTO `t_ai_message` (`id`, `user_id`, `course_id`, `role`, `content`, `create_time`) VALUES (18,1,1,'ai','根据签到记录，今天（06月19日）发起了两次签到：签到码2026（22:27开始）和签到码9999（20:25开始）。这两次签到目前都显示“进行中”，且你本人尚未打卡。\n\n建议你立即查看当前是否有未完成的签到，并完成打卡。另外，其他同学是否已签到，平台暂未显示具体名单，你可以联系老师或查看签到详情页面确认。','2026-06-19 22:53:59');
INSERT INTO `t_ai_message` (`id`, `user_id`, `course_id`, `role`, `content`, `create_time`) VALUES (19,1,1,'user','李同学最近成绩怎么样','2026-06-19 22:54:31');
INSERT INTO `t_ai_message` (`id`, `user_id`, `course_id`, `role`, `content`, `create_time`) VALUES (20,1,1,'ai','目前老师在课程中还未公布成绩，所以关于李同学的具体成绩还无法查询。建议李同学主动检查自己的作业提交和签到完成情况，这两方面是影响成绩的重要因素。从平台数据看，李同学有两项作业正在进行中，还有多次签到未完成，是否需要提醒她先关注这些能自主把握的部分？','2026-06-19 22:54:33');
/*!40000 ALTER TABLE `t_ai_message` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `t_attendance`
--

DROP TABLE IF EXISTS `t_attendance`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `t_attendance` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `course_id` bigint NOT NULL COMMENT '课程ID',
  `teacher_id` bigint NOT NULL COMMENT '教师ID',
  `code` varchar(20) NOT NULL COMMENT '签到码',
  `start_time` datetime DEFAULT NULL COMMENT '开始时间',
  `end_time` datetime DEFAULT NULL COMMENT '结束时间',
  `status` int DEFAULT '1' COMMENT '状态: 1进行中 0已结束',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_course` (`course_id`)
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='签到表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `t_attendance`
--

LOCK TABLES `t_attendance` WRITE;
/*!40000 ALTER TABLE `t_attendance` DISABLE KEYS */;
INSERT INTO `t_attendance` (`id`, `course_id`, `teacher_id`, `code`, `start_time`, `end_time`, `status`, `create_time`) VALUES (1,1,1,'2024','2026-05-18 17:08:02',NULL,1,'2026-05-18 17:08:02');
INSERT INTO `t_attendance` (`id`, `course_id`, `teacher_id`, `code`, `start_time`, `end_time`, `status`, `create_time`) VALUES (2,1,1,'1687','2026-05-18 17:09:24',NULL,1,'2026-05-18 17:09:24');
INSERT INTO `t_attendance` (`id`, `course_id`, `teacher_id`, `code`, `start_time`, `end_time`, `status`, `create_time`) VALUES (3,3,1,'2262','2026-05-18 17:10:37',NULL,1,'2026-05-18 17:10:37');
INSERT INTO `t_attendance` (`id`, `course_id`, `teacher_id`, `code`, `start_time`, `end_time`, `status`, `create_time`) VALUES (4,1,1,'5678','2026-05-18 17:25:46',NULL,1,'2026-05-18 17:25:46');
INSERT INTO `t_attendance` (`id`, `course_id`, `teacher_id`, `code`, `start_time`, `end_time`, `status`, `create_time`) VALUES (5,1,1,'9527','2026-05-18 19:48:15',NULL,1,'2026-05-18 19:48:15');
INSERT INTO `t_attendance` (`id`, `course_id`, `teacher_id`, `code`, `start_time`, `end_time`, `status`, `create_time`) VALUES (6,1,1,'9999','2026-06-19 20:25:21',NULL,1,'2026-06-19 22:25:21');
INSERT INTO `t_attendance` (`id`, `course_id`, `teacher_id`, `code`, `start_time`, `end_time`, `status`, `create_time`) VALUES (7,1,1,'2026','2026-06-19 22:27:36',NULL,1,'2026-06-19 22:27:36');
/*!40000 ALTER TABLE `t_attendance` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `t_attendance_record`
--

DROP TABLE IF EXISTS `t_attendance_record`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `t_attendance_record` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `attendance_id` bigint NOT NULL COMMENT '签到ID',
  `student_id` bigint NOT NULL COMMENT '学生ID',
  `check_time` datetime DEFAULT NULL COMMENT '签到时间',
  `status` varchar(20) DEFAULT 'NORMAL' COMMENT '签到状态: NORMAL/LATE/ABSENT',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_attendance_student` (`attendance_id`,`student_id`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='签到记录表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `t_attendance_record`
--

LOCK TABLES `t_attendance_record` WRITE;
/*!40000 ALTER TABLE `t_attendance_record` DISABLE KEYS */;
INSERT INTO `t_attendance_record` (`id`, `attendance_id`, `student_id`, `check_time`, `status`, `create_time`) VALUES (1,1,2,'2026-05-18 17:08:02','NORMAL','2026-05-18 17:08:02');
INSERT INTO `t_attendance_record` (`id`, `attendance_id`, `student_id`, `check_time`, `status`, `create_time`) VALUES (2,4,2,'2026-05-18 17:26:12','NORMAL','2026-05-18 17:26:12');
INSERT INTO `t_attendance_record` (`id`, `attendance_id`, `student_id`, `check_time`, `status`, `create_time`) VALUES (3,5,2,'2026-05-18 19:48:15','NORMAL','2026-05-18 19:48:15');
INSERT INTO `t_attendance_record` (`id`, `attendance_id`, `student_id`, `check_time`, `status`, `create_time`) VALUES (4,7,2,'2026-06-19 22:27:47','NORMAL','2026-06-19 22:27:47');
/*!40000 ALTER TABLE `t_attendance_record` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `t_course`
--

DROP TABLE IF EXISTS `t_course`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `t_course` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(100) NOT NULL COMMENT '课程名称',
  `description` text COMMENT '课程描述',
  `teacher_id` bigint NOT NULL COMMENT '教师ID',
  `cover_image` varchar(255) DEFAULT NULL COMMENT '封面图片',
  `term` varchar(50) DEFAULT NULL COMMENT '学期',
  `status` int DEFAULT '1' COMMENT '状态: 1正常 0归档',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_teacher` (`teacher_id`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='课程表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `t_course`
--

LOCK TABLES `t_course` WRITE;
/*!40000 ALTER TABLE `t_course` DISABLE KEYS */;
INSERT INTO `t_course` (`id`, `name`, `description`, `teacher_id`, `cover_image`, `term`, `status`, `create_time`, `update_time`) VALUES (1,'Java企业级开发','Spring Boot + MyBatis-Plus',1,NULL,'2026春季学期',1,'2026-05-18 17:07:27','2026-05-18 17:07:27');
INSERT INTO `t_course` (`id`, `name`, `description`, `teacher_id`, `cover_image`, `term`, `status`, `create_time`, `update_time`) VALUES (2,'软件架构设计','微服务与分布式系统',1,NULL,'2026春季学期',1,'2026-05-18 17:07:27','2026-05-18 17:07:27');
INSERT INTO `t_course` (`id`, `name`, `description`, `teacher_id`, `cover_image`, `term`, `status`, `create_time`, `update_time`) VALUES (3,'Python程序设计','',1,NULL,'2027春季班',1,'2026-05-18 17:09:07','2026-05-18 17:09:07');
/*!40000 ALTER TABLE `t_course` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `t_course_student`
--

DROP TABLE IF EXISTS `t_course_student`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `t_course_student` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `course_id` bigint NOT NULL COMMENT '课程ID',
  `student_id` bigint NOT NULL COMMENT '学生ID',
  `join_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '加入时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_course_student` (`course_id`,`student_id`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='课程学生关联表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `t_course_student`
--

LOCK TABLES `t_course_student` WRITE;
/*!40000 ALTER TABLE `t_course_student` DISABLE KEYS */;
INSERT INTO `t_course_student` (`id`, `course_id`, `student_id`, `join_time`) VALUES (1,1,2,NULL);
INSERT INTO `t_course_student` (`id`, `course_id`, `student_id`, `join_time`) VALUES (2,3,2,NULL);
INSERT INTO `t_course_student` (`id`, `course_id`, `student_id`, `join_time`) VALUES (3,2,2,NULL);
INSERT INTO `t_course_student` (`id`, `course_id`, `student_id`, `join_time`) VALUES (4,1,3,NULL);
/*!40000 ALTER TABLE `t_course_student` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `t_courseware`
--

DROP TABLE IF EXISTS `t_courseware`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `t_courseware` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `course_id` bigint NOT NULL COMMENT '课程ID',
  `title` varchar(200) NOT NULL COMMENT '课件标题',
  `description` text COMMENT '课件描述',
  `file_url` varchar(500) NOT NULL COMMENT '文件URL',
  `file_type` varchar(50) DEFAULT NULL COMMENT '文件类型',
  `file_size` bigint DEFAULT NULL COMMENT '文件大小(字节)',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_course` (`course_id`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='课件表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `t_courseware`
--

LOCK TABLES `t_courseware` WRITE;
/*!40000 ALTER TABLE `t_courseware` DISABLE KEYS */;
INSERT INTO `t_courseware` (`id`, `course_id`, `title`, `description`, `file_url`, `file_type`, `file_size`, `create_time`) VALUES (3,1,'Sprint Boot（第一章）','环境搭建','/files/3a40f13e-6c14-422f-acfc-ef0073520905.pdf','pdf',169633,'2026-06-19 22:37:23');
/*!40000 ALTER TABLE `t_courseware` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `t_grade`
--

DROP TABLE IF EXISTS `t_grade`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `t_grade` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `student_id` bigint NOT NULL COMMENT '学生ID',
  `course_id` bigint NOT NULL COMMENT '课程ID',
  `homework_score_avg` decimal(5,2) DEFAULT NULL COMMENT '作业平均分',
  `attendance_rate` decimal(5,2) DEFAULT NULL COMMENT '签到率(%)',
  `final_score` decimal(5,2) DEFAULT NULL COMMENT '最终成绩',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_student_course` (`student_id`,`course_id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='成绩表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `t_grade`
--

LOCK TABLES `t_grade` WRITE;
/*!40000 ALTER TABLE `t_grade` DISABLE KEYS */;
INSERT INTO `t_grade` (`id`, `student_id`, `course_id`, `homework_score_avg`, `attendance_rate`, `final_score`, `create_time`, `update_time`) VALUES (1,2,1,0.00,66.67,20.00,'2026-05-18 17:08:02','2026-05-18 17:08:02');
INSERT INTO `t_grade` (`id`, `student_id`, `course_id`, `homework_score_avg`, `attendance_rate`, `final_score`, `create_time`, `update_time`) VALUES (2,3,1,42.50,0.00,29.75,'2026-06-19 22:53:13','2026-06-19 22:53:13');
/*!40000 ALTER TABLE `t_grade` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `t_homework`
--

DROP TABLE IF EXISTS `t_homework`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `t_homework` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `course_id` bigint NOT NULL COMMENT '课程ID',
  `title` varchar(200) NOT NULL COMMENT '作业标题',
  `description` text COMMENT '作业描述',
  `attachment_url` varchar(500) DEFAULT NULL COMMENT '附件URL',
  `deadline` datetime DEFAULT NULL COMMENT '截止时间',
  `enable_peer_review` int DEFAULT '0' COMMENT '是否开启互改: 1是 0否',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_course` (`course_id`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='作业表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `t_homework`
--

LOCK TABLES `t_homework` WRITE;
/*!40000 ALTER TABLE `t_homework` DISABLE KEYS */;
INSERT INTO `t_homework` (`id`, `course_id`, `title`, `description`, `attachment_url`, `deadline`, `enable_peer_review`, `create_time`, `update_time`) VALUES (1,1,'第一章课后习题','完成P15-P20的练习题',NULL,'2026-06-30 23:59:59',1,'2026-05-18 17:08:02','2026-05-18 17:08:02');
INSERT INTO `t_homework` (`id`, `course_id`, `title`, `description`, `attachment_url`, `deadline`, `enable_peer_review`, `create_time`, `update_time`) VALUES (2,1,'第二章编程作业','完成RESTful API开发',NULL,'2026-12-31 23:59:59',1,'2026-05-18 19:48:15','2026-05-18 19:48:15');
INSERT INTO `t_homework` (`id`, `course_id`, `title`, `description`, `attachment_url`, `deadline`, `enable_peer_review`, `create_time`, `update_time`) VALUES (3,1,'第三章','水仙花','/files/87f3604c-fcd7-4d88-aa4c-487bba894752.docx',NULL,1,'2026-06-19 23:12:25','2026-06-19 23:12:25');
/*!40000 ALTER TABLE `t_homework` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `t_homework_submission`
--

DROP TABLE IF EXISTS `t_homework_submission`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `t_homework_submission` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `homework_id` bigint NOT NULL COMMENT '作业ID',
  `student_id` bigint NOT NULL COMMENT '学生ID',
  `attachment_url` varchar(500) DEFAULT NULL COMMENT '附件URL',
  `comment` text COMMENT '备注',
  `submit_time` datetime DEFAULT NULL COMMENT '提交时间',
  `score` int DEFAULT NULL COMMENT '分数(0-100)',
  `status` int DEFAULT '1' COMMENT '状态: 1正常',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_homework` (`homework_id`),
  KEY `idx_student` (`student_id`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='作业提交表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `t_homework_submission`
--

LOCK TABLES `t_homework_submission` WRITE;
/*!40000 ALTER TABLE `t_homework_submission` DISABLE KEYS */;
INSERT INTO `t_homework_submission` (`id`, `homework_id`, `student_id`, `attachment_url`, `comment`, `submit_time`, `score`, `status`, `create_time`) VALUES (1,1,2,'/files/homework1.pdf','作业已完成','2026-05-18 17:08:02',NULL,1,'2026-05-18 17:08:02');
INSERT INTO `t_homework_submission` (`id`, `homework_id`, `student_id`, `attachment_url`, `comment`, `submit_time`, `score`, `status`, `create_time`) VALUES (2,2,2,'/files/hw2_submit.zip','作业已完成，请老师查收','2026-05-18 19:48:15',NULL,1,'2026-05-18 19:48:15');
INSERT INTO `t_homework_submission` (`id`, `homework_id`, `student_id`, `attachment_url`, `comment`, `submit_time`, `score`, `status`, `create_time`) VALUES (3,2,3,'/files/hw2_student2.zip','第二份作业提交-王同学','2026-05-18 20:03:48',85,1,'2026-05-18 20:03:48');
/*!40000 ALTER TABLE `t_homework_submission` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `t_peer_review`
--

DROP TABLE IF EXISTS `t_peer_review`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `t_peer_review` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `homework_id` bigint NOT NULL COMMENT '作业ID',
  `reviewer_id` bigint NOT NULL COMMENT '批改人ID',
  `reviewee_id` bigint NOT NULL COMMENT '被批改人ID',
  `submission_id` bigint DEFAULT NULL COMMENT '提交ID',
  `score` int DEFAULT NULL COMMENT '互改分数',
  `comment` text COMMENT '互改评语',
  `review_time` datetime DEFAULT NULL COMMENT '批改时间',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_homework` (`homework_id`),
  KEY `idx_reviewer` (`reviewer_id`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='互改作业表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `t_peer_review`
--

LOCK TABLES `t_peer_review` WRITE;
/*!40000 ALTER TABLE `t_peer_review` DISABLE KEYS */;
INSERT INTO `t_peer_review` (`id`, `homework_id`, `reviewer_id`, `reviewee_id`, `submission_id`, `score`, `comment`, `review_time`, `create_time`) VALUES (1,2,3,2,2,NULL,NULL,NULL,'2026-05-18 20:03:48');
INSERT INTO `t_peer_review` (`id`, `homework_id`, `reviewer_id`, `reviewee_id`, `submission_id`, `score`, `comment`, `review_time`, `create_time`) VALUES (2,2,2,3,3,85,'代码规范清晰，注释完整，很好！','2026-05-18 20:03:48','2026-05-18 20:03:48');
INSERT INTO `t_peer_review` (`id`, `homework_id`, `reviewer_id`, `reviewee_id`, `submission_id`, `score`, `comment`, `review_time`, `create_time`) VALUES (3,2,3,2,2,NULL,NULL,NULL,'2026-06-19 22:49:51');
INSERT INTO `t_peer_review` (`id`, `homework_id`, `reviewer_id`, `reviewee_id`, `submission_id`, `score`, `comment`, `review_time`, `create_time`) VALUES (4,2,2,3,3,NULL,NULL,NULL,'2026-06-19 22:49:51');
INSERT INTO `t_peer_review` (`id`, `homework_id`, `reviewer_id`, `reviewee_id`, `submission_id`, `score`, `comment`, `review_time`, `create_time`) VALUES (5,2,2,3,2,NULL,NULL,NULL,'2026-06-19 23:12:00');
INSERT INTO `t_peer_review` (`id`, `homework_id`, `reviewer_id`, `reviewee_id`, `submission_id`, `score`, `comment`, `review_time`, `create_time`) VALUES (6,2,3,2,3,NULL,NULL,NULL,'2026-06-19 23:12:00');
/*!40000 ALTER TABLE `t_peer_review` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `t_user`
--

DROP TABLE IF EXISTS `t_user`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `t_user` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `username` varchar(50) NOT NULL COMMENT '用户名',
  `password` varchar(128) NOT NULL COMMENT '密码(MD5加密)',
  `real_name` varchar(50) NOT NULL COMMENT '真实姓名',
  `role` varchar(20) NOT NULL COMMENT '角色: TEACHER/STUDENT',
  `email` varchar(100) DEFAULT NULL COMMENT '邮箱',
  `phone` varchar(20) DEFAULT NULL COMMENT '电话',
  `avatar` varchar(255) DEFAULT NULL COMMENT '头像URL',
  `status` int DEFAULT '1' COMMENT '状态: 1正常 0禁用',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `username` (`username`),
  KEY `idx_username` (`username`),
  KEY `idx_role` (`role`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `t_user`
--

LOCK TABLES `t_user` WRITE;
/*!40000 ALTER TABLE `t_user` DISABLE KEYS */;
INSERT INTO `t_user` (`id`, `username`, `password`, `real_name`, `role`, `email`, `phone`, `avatar`, `status`, `create_time`, `update_time`) VALUES (1,'teacher1','e10adc3949ba59abbe56e057f20f883e','张教授','TEACHER',NULL,NULL,NULL,1,'2026-05-18 17:07:27','2026-05-18 17:07:27');
INSERT INTO `t_user` (`id`, `username`, `password`, `real_name`, `role`, `email`, `phone`, `avatar`, `status`, `create_time`, `update_time`) VALUES (2,'student1','e10adc3949ba59abbe56e057f20f883e','李同学','STUDENT',NULL,NULL,NULL,1,'2026-05-18 17:07:27','2026-05-18 17:07:27');
INSERT INTO `t_user` (`id`, `username`, `password`, `real_name`, `role`, `email`, `phone`, `avatar`, `status`, `create_time`, `update_time`) VALUES (3,'student2','e10adc3949ba59abbe56e057f20f883e','王同学','STUDENT',NULL,NULL,NULL,1,'2026-05-18 19:58:50','2026-05-18 19:58:50');
INSERT INTO `t_user` (`id`, `username`, `password`, `real_name`, `role`, `email`, `phone`, `avatar`, `status`, `create_time`, `update_time`) VALUES (4,'testuser','5d7845ac6ee7cfffafc5fe5f35cf666d','测试','STUDENT',NULL,NULL,NULL,1,'2026-05-18 20:22:21','2026-05-18 20:22:21');
/*!40000 ALTER TABLE `t_user` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `t_video`
--

DROP TABLE IF EXISTS `t_video`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `t_video` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `course_id` bigint NOT NULL COMMENT '课程ID',
  `title` varchar(200) NOT NULL COMMENT '视频标题',
  `description` text COMMENT '视频描述',
  `url` varchar(500) NOT NULL COMMENT '视频URL',
  `duration` bigint DEFAULT NULL COMMENT '时长(秒)',
  `sort_order` int DEFAULT '0' COMMENT '排序',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_course` (`course_id`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='视频表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `t_video`
--

LOCK TABLES `t_video` WRITE;
/*!40000 ALTER TABLE `t_video` DISABLE KEYS */;
INSERT INTO `t_video` (`id`, `course_id`, `title`, `description`, `url`, `duration`, `sort_order`, `create_time`) VALUES (3,1,'Sprind精通视频','','/files/2475ed7d-0d75-4222-a2ea-0864b6ee1515.mp4',135,1,'2026-06-19 23:13:18');
/*!40000 ALTER TABLE `t_video` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-06-22 11:16:06
