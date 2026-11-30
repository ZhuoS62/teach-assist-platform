package com.example.demo.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.demo.entity.Course;

import java.util.List;

public interface CourseService {

    Course create(Course course);

    Course update(Course course);

    void delete(Long id);

    Course getById(Long id);

    IPage<Course> page(int page, int size, Long teacherId);

    List<Course> listByStudentId(Long studentId);

    void joinCourse(Long courseId, Long studentId);

    List<Course> listByTeacherId(Long teacherId);
}
