package com.example.demo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.demo.config.AiConfig.AiProperties;
import com.example.demo.dto.ChatRequest;
import com.example.demo.dto.ChatResponse;
import com.example.demo.entity.*;
import com.example.demo.exception.BusinessException;
import com.example.demo.mapper.*;
import com.example.demo.service.AiService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
@RequiredArgsConstructor
public class AiServiceImpl implements AiService {

    private final RestTemplate restTemplate;
    private final AiProperties aiProperties;
    private final CourseMapper courseMapper;
    private final HomeworkMapper homeworkMapper;
    private final HomeworkSubmissionMapper homeworkSubmissionMapper;
    private final AttendanceMapper attendanceMapper;
    private final AttendanceRecordMapper attendanceRecordMapper;
    private final VideoMapper videoMapper;
    private final CoursewareMapper coursewareMapper;
    private final GradeMapper gradeMapper;
    private final PeerReviewMapper peerReviewMapper;
    private final CourseStudentMapper courseStudentMapper;
    private final AiMessageMapper aiMessageMapper;

    @Override
    public ChatResponse chat(ChatRequest request) {
        if (aiProperties.getApiKey() == null || aiProperties.getApiKey().isBlank()) {
            throw new BusinessException("AI服务未配置，请在 application.yml 中设置 ai.api-key");
        }

        // 保存用户消息
        if (request.getUserId() != null) {
            AiMessage userMsg = new AiMessage();
            userMsg.setUserId(request.getUserId());
            userMsg.setCourseId(request.getCourseId());
            userMsg.setRole("user");
            userMsg.setContent(request.getQuestion());
            aiMessageMapper.insert(userMsg);
        }

        List<Map<String, String>> messages = new ArrayList<>();

        Map<String, String> systemMsg = new HashMap<>();
        systemMsg.put("role", "system");
        systemMsg.put("content", buildSystemPrompt(request));
        messages.add(systemMsg);

        Map<String, String> userMsg = new HashMap<>();
        userMsg.put("role", "user");
        userMsg.put("content", request.getQuestion());
        messages.add(userMsg);

        Map<String, Object> body = new HashMap<>();
        body.put("model", aiProperties.getModel());
        body.put("messages", messages);

        String url = aiProperties.getBaseUrl() + "/chat/completions";
        try {
            org.springframework.http.HttpHeaders headers = new org.springframework.http.HttpHeaders();
            headers.set("Authorization", "Bearer " + aiProperties.getApiKey());
            headers.set("Content-Type", "application/json");

            @SuppressWarnings("unchecked")
            Map<String, Object> response = restTemplate.postForObject(url,
                    new org.springframework.http.HttpEntity<>(body, headers), Map.class);

            if (response == null) throw new BusinessException("AI服务返回为空");

            @SuppressWarnings("unchecked")
            List<Map<String, Object>> choices = (List<Map<String, Object>>) response.get("choices");
            if (choices == null || choices.isEmpty()) throw new BusinessException("AI服务未返回有效回答");

            @SuppressWarnings("unchecked")
            Map<String, Object> message = (Map<String, Object>) choices.get(0).get("message");
            String content = (String) message.get("content");

            // 保存AI回复
            if (request.getUserId() != null) {
                AiMessage aiMsg = new AiMessage();
                aiMsg.setUserId(request.getUserId());
                aiMsg.setCourseId(request.getCourseId());
                aiMsg.setRole("ai");
                aiMsg.setContent(content);
                aiMessageMapper.insert(aiMsg);
            }

            return new ChatResponse(content, aiProperties.getModel());

        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException("AI服务调用失败: " + e.getMessage());
        }
    }

    @Override
    public List<AiMessage> history(Long userId, Long courseId) {
        LambdaQueryWrapper<AiMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AiMessage::getUserId, userId);
        if (courseId != null) wrapper.eq(AiMessage::getCourseId, courseId);
        wrapper.orderByAsc(AiMessage::getCreateTime);
        return aiMessageMapper.selectList(wrapper);
    }

    // ==================== 构建系统提示词 ====================

    private String buildSystemPrompt(ChatRequest request) {
        Long courseId = request.getCourseId();
        Long userId = request.getUserId();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MM月dd日 HH:mm");

        StringBuilder sb = new StringBuilder(aiProperties.getSystemPrompt());

        if (courseId == null) {
            sb.append("\n\n提示用户选择一个课程以便获取更精确的信息。");
            return sb.toString();
        }

        Course course = courseMapper.selectById(courseId);
        if (course == null) return sb.toString();

        sb.append("\n\n══════ 平台真实数据，请据此回答 ══════");
        sb.append("\n\n📖 课程：《").append(course.getName()).append("》");
        if (course.getDescription() != null && !course.getDescription().isBlank())
            sb.append(" — ").append(course.getDescription());

        // 1. 视频
        appendVideos(sb, courseId);

        // 2. 课件
        appendCoursewares(sb, courseId);

        // 3. 作业
        appendHomeworks(sb, courseId, fmt);

        // 4. 个人作业提交
        appendSubmissions(sb, courseId, userId, fmt);

        // 5. 签到
        appendAttendances(sb, courseId, fmt);

        // 6. 个人签到记录
        appendAttendanceRecords(sb, courseId, userId, fmt);

        // 7. 成绩
        appendGrade(sb, courseId, userId);

        // 8. 互评
        appendPeerReviews(sb, courseId, userId, fmt);

        // 9. 课程统计
        appendCourseStats(sb, courseId);

        return sb.toString();
    }

    private void appendVideos(StringBuilder sb, Long courseId) {
        List<Video> list = videoMapper.selectList(
                new LambdaQueryWrapper<Video>().eq(Video::getCourseId, courseId).orderByAsc(Video::getSortOrder));
        if (list.isEmpty()) { sb.append("\n\n🎬 视频：暂无"); return; }
        sb.append("\n\n🎬 视频（共").append(list.size()).append("个）");
        int i = 1;
        for (Video v : list) {
            sb.append("\n  ").append(i++).append(". ").append(v.getTitle());
            if (v.getDescription() != null && !v.getDescription().isBlank()) sb.append(" — ").append(v.getDescription());
            if (v.getDuration() != null) sb.append(" | ").append(v.getDuration() / 60).append("分").append(v.getDuration() % 60).append("秒");
        }
    }

    private void appendCoursewares(StringBuilder sb, Long courseId) {
        List<Courseware> list = coursewareMapper.selectList(
                new LambdaQueryWrapper<Courseware>().eq(Courseware::getCourseId, courseId).orderByDesc(Courseware::getCreateTime));
        if (list.isEmpty()) { sb.append("\n\n📑 课件：暂无"); return; }
        sb.append("\n\n📑 课件（共").append(list.size()).append("个）");
        int i = 1;
        for (Courseware cw : list) {
            sb.append("\n  ").append(i++).append(". ").append(cw.getTitle());
            if (cw.getFileType() != null) sb.append(" [").append(cw.getFileType()).append("]");
        }
    }

    private void appendHomeworks(StringBuilder sb, Long courseId, DateTimeFormatter fmt) {
        List<Homework> list = homeworkMapper.selectList(
                new LambdaQueryWrapper<Homework>().eq(Homework::getCourseId, courseId).orderByDesc(Homework::getCreateTime));
        if (list.isEmpty()) { sb.append("\n\n📝 作业：暂无"); return; }
        sb.append("\n\n📝 作业（共").append(list.size()).append("个）");
        int i = 1;
        for (Homework hw : list) {
            sb.append("\n  ").append(i++).append(". ").append(hw.getTitle());
            if (hw.getDescription() != null && !hw.getDescription().isBlank()) sb.append(" — ").append(hw.getDescription());
            if (hw.getDeadline() != null) {
                sb.append(" | 截止").append(hw.getDeadline().format(fmt));
                sb.append(hw.getDeadline().isBefore(LocalDateTime.now()) ? "（已截止）" : "（进行中）");
            }
            if (hw.getEnablePeerReview() != null && hw.getEnablePeerReview() == 1) sb.append(" | 互评中");
        }
    }

    private void appendSubmissions(StringBuilder sb, Long courseId, Long userId, DateTimeFormatter fmt) {
        if (userId == null) return;
        List<Homework> homeworks = homeworkMapper.selectList(
                new LambdaQueryWrapper<Homework>().eq(Homework::getCourseId, courseId));
        if (homeworks.isEmpty()) return;

        sb.append("\n\n📤 我的提交");
        boolean hasAny = false;
        for (Homework hw : homeworks) {
            HomeworkSubmission sub = homeworkSubmissionMapper.selectOne(
                    new LambdaQueryWrapper<HomeworkSubmission>()
                            .eq(HomeworkSubmission::getHomeworkId, hw.getId())
                            .eq(HomeworkSubmission::getStudentId, userId));
            if (sub != null) {
                hasAny = true;
                sb.append("\n  ✅ ").append(hw.getTitle());
                if (sub.getSubmitTime() != null) sb.append(" | 提交于").append(sub.getSubmitTime().format(fmt));
                if (sub.getScore() != null) sb.append(" | 得分").append(sub.getScore());
                if (sub.getStatus() != null && sub.getStatus() == 0) sb.append(" | 未通过");
            } else {
                // 检查是否已截止
                if (hw.getDeadline() != null && hw.getDeadline().isBefore(LocalDateTime.now())) {
                    sb.append("\n  ❌ ").append(hw.getTitle()).append(" — 已截止未提交");
                    hasAny = true;
                }
            }
        }
        if (!hasAny) sb.append("\n  暂无提交记录，请尽快完成作业");
    }

    private void appendAttendances(StringBuilder sb, Long courseId, DateTimeFormatter fmt) {
        List<Attendance> list = attendanceMapper.selectList(
                new LambdaQueryWrapper<Attendance>().eq(Attendance::getCourseId, courseId).orderByDesc(Attendance::getCreateTime));
        if (list.isEmpty()) { sb.append("\n\n📋 签到：暂无"); return; }
        sb.append("\n\n📋 签到（共").append(list.size()).append("次）");
        int i = 1;
        for (Attendance att : list) {
            sb.append("\n  ").append(i++).append(". 签到码").append(att.getCode());
            if (att.getStartTime() != null) sb.append(" | 开始").append(att.getStartTime().format(fmt));
            if (att.getEndTime() != null) sb.append(" | 结束").append(att.getEndTime().format(fmt));
            sb.append(att.getStatus() != null && att.getStatus() == 1 ? " | 进行中" : " | 已结束");
        }
    }

    private void appendAttendanceRecords(StringBuilder sb, Long courseId, Long userId, DateTimeFormatter fmt) {
        if (userId == null) return;
        List<Attendance> attendances = attendanceMapper.selectList(
                new LambdaQueryWrapper<Attendance>().eq(Attendance::getCourseId, courseId));
        if (attendances.isEmpty()) return;

        sb.append("\n\n📋 我的签到记录");
        boolean hasAny = false;
        for (Attendance att : attendances) {
            AttendanceRecord record = attendanceRecordMapper.selectOne(
                    new LambdaQueryWrapper<AttendanceRecord>()
                            .eq(AttendanceRecord::getAttendanceId, att.getId())
                            .eq(AttendanceRecord::getStudentId, userId));
            if (record != null) {
                hasAny = true;
                sb.append("\n  ✅ 签到码").append(att.getCode());
                if (record.getCheckTime() != null) sb.append(" | 打卡").append(record.getCheckTime().format(fmt));
                if (record.getStatus() != null) sb.append(" | ").append(record.getStatus());
            } else if (att.getStatus() != null && att.getStatus() == 1) {
                sb.append("\n  ⚠️ 签到码").append(att.getCode()).append(" — 进行中，你还没打卡");
                hasAny = true;
            }
        }
        if (!hasAny) sb.append("\n  暂无签到记录");
    }

    private void appendGrade(StringBuilder sb, Long courseId, Long userId) {
        if (userId == null) return;
        Grade grade = gradeMapper.selectOne(
                new LambdaQueryWrapper<Grade>().eq(Grade::getStudentId, userId).eq(Grade::getCourseId, courseId));
        if (grade == null) { sb.append("\n\n🏆 成绩：老师暂未公布"); return; }
        sb.append("\n\n🏆 我的成绩");
        if (grade.getHomeworkScoreAvg() != null) sb.append("\n  作业平均分：").append(grade.getHomeworkScoreAvg());
        if (grade.getAttendanceRate() != null) sb.append("\n  签到率：").append(grade.getAttendanceRate()).append("%");
        if (grade.getFinalScore() != null) sb.append("\n  最终成绩：").append(grade.getFinalScore());
    }

    private void appendPeerReviews(StringBuilder sb, Long courseId, Long userId, DateTimeFormatter fmt) {
        if (userId == null) return;
        // 别人给我的评价
        List<PeerReview> reviews = peerReviewMapper.selectList(
                new LambdaQueryWrapper<PeerReview>().eq(PeerReview::getRevieweeId, userId).orderByDesc(PeerReview::getCreateTime));
        // 过滤出本课程的作业互评
        List<Homework> courseHomeworks = homeworkMapper.selectList(
                new LambdaQueryWrapper<Homework>().eq(Homework::getCourseId, courseId));
        Set<Long> hwIds = new HashSet<>();
        for (Homework hw : courseHomeworks) hwIds.add(hw.getId());

        List<PeerReview> courseReviews = new ArrayList<>();
        for (PeerReview pr : reviews) {
            if (hwIds.contains(pr.getHomeworkId())) courseReviews.add(pr);
        }

        if (courseReviews.isEmpty()) { sb.append("\n\n🤝 互评：暂无同学评价"); return; }
        sb.append("\n\n🤝 互评（共").append(courseReviews.size()).append("条）");
        for (PeerReview pr : courseReviews) {
            sb.append("\n  · ").append(pr.getScore() != null ? pr.getScore() + "分" : "未评分");
            if (pr.getComment() != null && !pr.getComment().isBlank()) sb.append(" — ").append(pr.getComment());
            if (pr.getReviewTime() != null) sb.append(" | ").append(pr.getReviewTime().format(fmt));
        }
    }

    private void appendCourseStats(StringBuilder sb, Long courseId) {
        Long count = courseStudentMapper.selectCount(
                new LambdaQueryWrapper<CourseStudent>().eq(CourseStudent::getCourseId, courseId));
        sb.append("\n\n📊 课程统计：").append(count).append("名学生加入");
    }
}
