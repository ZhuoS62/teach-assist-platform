package com.example.demo;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.demo.entity.*;
import com.example.demo.mapper.*;
import com.example.demo.service.impl.GradeServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * TC-UT-09 成绩计算单元测试
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("GradeService 单元测试")
class GradeServiceTest {

    @Mock
    private GradeMapper gradeMapper;
    @Mock
    private CourseStudentMapper courseStudentMapper;
    @Mock
    private HomeworkSubmissionMapper submissionMapper;
    @Mock
    private AttendanceRecordMapper attendanceRecordMapper;
    @Mock
    private AttendanceMapper attendanceMapper;
    @Mock
    private HomeworkMapper homeworkMapper;

    @InjectMocks
    private GradeServiceImpl gradeService;

    @Test
    @DisplayName("TC-UT-09: 签到1/1+作业得分80 → homeworkAvg=80, attRate=100, finalScore=86.0")
    void calculateGrades() {
        Long courseId = 1L;
        Long studentId = 2L;

        // 课程有1名学生
        CourseStudent cs = new CourseStudent();
        cs.setStudentId(studentId);
        cs.setCourseId(courseId);
        when(courseStudentMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(List.of(cs));

        // 1次作业
        Homework hw = new Homework();
        hw.setId(10L);
        hw.setCourseId(courseId);
        when(homeworkMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(List.of(hw));

        // 1次签到
        Attendance att = new Attendance();
        att.setId(20L);
        att.setCourseId(courseId);
        when(attendanceMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(List.of(att));

        // 学生作业得分80
        HomeworkSubmission sub = new HomeworkSubmission();
        sub.setStudentId(studentId);
        sub.setHomeworkId(10L);
        sub.setScore(80);
        when(submissionMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(List.of(sub));

        // 学生签到1次（满勤）
        when(attendanceRecordMapper.selectCount(any(LambdaQueryWrapper.class)))
                .thenReturn(1L);

        // 该学生尚无成绩记录
        when(gradeMapper.selectOne(any(LambdaQueryWrapper.class)))
                .thenReturn(null);
        when(gradeMapper.insert(any(Grade.class))).thenReturn(1);

        gradeService.calculateGrades(courseId);

        ArgumentCaptor<Grade> captor = ArgumentCaptor.forClass(Grade.class);
        verify(gradeMapper).insert(captor.capture());

        Grade grade = captor.getValue();
        assertEquals(studentId, grade.getStudentId());
        assertEquals(courseId, grade.getCourseId());
        // hwAvg = 80/1 = 80.00
        assertEquals(0, new BigDecimal("80.00").compareTo(grade.getHomeworkScoreAvg()));
        // attRate = 1/1 * 100 = 100.00
        assertEquals(0, new BigDecimal("100.00").compareTo(grade.getAttendanceRate()));
        // finalScore = 80*0.7 + 100*0.3 = 56 + 30 = 86.00
        assertEquals(0, new BigDecimal("86.00").compareTo(grade.getFinalScore()));
    }

    @Test
    @DisplayName("无作业无签到时，成绩应为：hwAvg=0, attRate=100, finalScore=30.0")
    void calculateGradesNoHomeworkNoAttendance() {
        Long courseId = 1L;
        Long studentId = 2L;

        CourseStudent cs = new CourseStudent();
        cs.setStudentId(studentId);
        when(courseStudentMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(List.of(cs));

        // 无作业、无签到
        when(homeworkMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(Collections.emptyList());
        when(attendanceMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(Collections.emptyList());

        when(gradeMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);
        when(gradeMapper.insert(any(Grade.class))).thenReturn(1);

        gradeService.calculateGrades(courseId);

        ArgumentCaptor<Grade> captor = ArgumentCaptor.forClass(Grade.class);
        verify(gradeMapper).insert(captor.capture());

        Grade grade = captor.getValue();
        // hwAvg = 0, attRate = 100 (默认), finalScore = 0*0.7 + 100*0.3 = 30.00
        assertEquals(0, BigDecimal.ZERO.compareTo(grade.getHomeworkScoreAvg()));
        assertEquals(0, new BigDecimal("100.00").compareTo(grade.getAttendanceRate()));
        assertEquals(0, new BigDecimal("30.00").compareTo(grade.getFinalScore()));
    }

    @Test
    @DisplayName("已有成绩记录时应update而非insert")
    void calculateGradesUpdatesExisting() {
        Long courseId = 1L;
        Long studentId = 2L;

        CourseStudent cs = new CourseStudent();
        cs.setStudentId(studentId);
        when(courseStudentMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(List.of(cs));

        when(homeworkMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(Collections.emptyList());
        when(attendanceMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(Collections.emptyList());

        Grade existing = new Grade();
        existing.setId(100L);
        existing.setStudentId(studentId);
        existing.setCourseId(courseId);
        when(gradeMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(existing);
        when(gradeMapper.updateById(any(Grade.class))).thenReturn(1);

        gradeService.calculateGrades(courseId);

        verify(gradeMapper, never()).insert(any());
        verify(gradeMapper).updateById(any(Grade.class));
    }
}
