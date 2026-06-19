package com.example.demo.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.demo.entity.Homework;
import com.example.demo.entity.HomeworkSubmission;

import java.util.List;

public interface HomeworkService {

    Homework publish(Homework homework);

    Homework getById(Long id);

    IPage<Homework> pageByCourseId(int page, int size, Long courseId);

    void delete(Long id);

    HomeworkSubmission submit(HomeworkSubmission submission);

    IPage<HomeworkSubmission> pageSubmissions(int page, int size, Long homeworkId);

    List<HomeworkSubmission> listSubmissionsByStudent(Long studentId, Long courseId);

    HomeworkSubmission getSubmissionById(Long submissionId);
}
