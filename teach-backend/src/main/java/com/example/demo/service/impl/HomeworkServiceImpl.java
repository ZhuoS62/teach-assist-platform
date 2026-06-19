package com.example.demo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo.exception.BusinessException;
import com.example.demo.entity.Homework;
import com.example.demo.entity.HomeworkSubmission;
import com.example.demo.mapper.HomeworkMapper;
import com.example.demo.mapper.HomeworkSubmissionMapper;
import com.example.demo.service.HomeworkService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class HomeworkServiceImpl implements HomeworkService {

    private final HomeworkMapper homeworkMapper;
    private final HomeworkSubmissionMapper submissionMapper;

    @Override
    public Homework publish(Homework homework) {
        homeworkMapper.insert(homework);
        return homework;
    }

    @Override
    public Homework getById(Long id) {
        Homework homework = homeworkMapper.selectById(id);
        if (homework == null) {
            throw new BusinessException(404, "作业不存在");
        }
        return homework;
    }

    @Override
    public IPage<Homework> pageByCourseId(int page, int size, Long courseId) {
        LambdaQueryWrapper<Homework> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Homework::getCourseId, courseId)
               .orderByDesc(Homework::getCreateTime);
        return homeworkMapper.selectPage(new Page<>(page, size), wrapper);
    }

    @Override
    public void delete(Long id) {
        homeworkMapper.deleteById(id);
    }

    @Override
    public HomeworkSubmission submit(HomeworkSubmission submission) {
        Homework homework = homeworkMapper.selectById(submission.getHomeworkId());
        if (homework == null) {
            throw new BusinessException(404, "作业不存在");
        }
        if (homework.getDeadline() != null && LocalDateTime.now().isAfter(homework.getDeadline())) {
            throw new BusinessException("作业已截止提交");
        }

        LambdaQueryWrapper<HomeworkSubmission> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(HomeworkSubmission::getHomeworkId, submission.getHomeworkId())
               .eq(HomeworkSubmission::getStudentId, submission.getStudentId());
        if (submissionMapper.selectCount(wrapper) > 0) {
            throw new BusinessException("已提交过该作业");
        }

        submission.setSubmitTime(LocalDateTime.now());
        submission.setStatus(1);
        submissionMapper.insert(submission);
        return submission;
    }

    @Override
    public IPage<HomeworkSubmission> pageSubmissions(int page, int size, Long homeworkId) {
        LambdaQueryWrapper<HomeworkSubmission> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(HomeworkSubmission::getHomeworkId, homeworkId)
               .orderByDesc(HomeworkSubmission::getSubmitTime);
        return submissionMapper.selectPage(new Page<>(page, size), wrapper);
    }

    @Override
    public List<HomeworkSubmission> listSubmissionsByStudent(Long studentId, Long courseId) {
        LambdaQueryWrapper<HomeworkSubmission> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(HomeworkSubmission::getStudentId, studentId);
        if (courseId != null) {
            wrapper.apply("homework_id IN (SELECT id FROM t_homework WHERE course_id = {0})", courseId);
        }
        return submissionMapper.selectList(wrapper);
    }

    @Override
    public HomeworkSubmission getSubmissionById(Long submissionId) {
        return submissionMapper.selectById(submissionId);
    }
}
