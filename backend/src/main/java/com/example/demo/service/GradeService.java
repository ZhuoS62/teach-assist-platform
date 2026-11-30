package com.example.demo.service;

import com.example.demo.entity.Grade;

import java.util.List;

public interface GradeService {

    void calculateGrades(Long courseId);

    List<Grade> listByCourseId(Long courseId);

    Grade getByStudentAndCourse(Long studentId, Long courseId);
}
