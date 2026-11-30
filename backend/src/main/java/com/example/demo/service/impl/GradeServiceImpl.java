package com.example.demo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.demo.entity.*;
import com.example.demo.mapper.*;
import com.example.demo.service.GradeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GradeServiceImpl implements GradeService {

    private final GradeMapper gradeMapper;
    private final CourseStudentMapper courseStudentMapper;
    private final HomeworkSubmissionMapper submissionMapper;
    private final AttendanceRecordMapper attendanceRecordMapper;
    private final AttendanceMapper attendanceMapper;
    private final HomeworkMapper homeworkMapper;
    private final UserMapper userMapper;

    @Override
    @Transactional
    public void calculateGrades(Long courseId) {
        LambdaQueryWrapper<CourseStudent> csWrapper = new LambdaQueryWrapper<>();
        csWrapper.eq(CourseStudent::getCourseId, courseId);
        List<CourseStudent> students = courseStudentMapper.selectList(csWrapper);

        LambdaQueryWrapper<Homework> hwWrapper = new LambdaQueryWrapper<>();
        hwWrapper.eq(Homework::getCourseId, courseId);
        List<Long> homeworkIds = homeworkMapper.selectList(hwWrapper)
                .stream().map(Homework::getId).toList();

        LambdaQueryWrapper<Attendance> attWrapper = new LambdaQueryWrapper<>();
        attWrapper.eq(Attendance::getCourseId, courseId);
        List<Long> attendanceIds = attendanceMapper.selectList(attWrapper)
                .stream().map(Attendance::getId).toList();

        for (CourseStudent cs : students) {
            Long studentId = cs.getStudentId();

            BigDecimal hwAvg = BigDecimal.ZERO;
            if (!homeworkIds.isEmpty()) {
                LambdaQueryWrapper<HomeworkSubmission> subWrapper = new LambdaQueryWrapper<>();
                subWrapper.eq(HomeworkSubmission::getStudentId, studentId)
                          .in(HomeworkSubmission::getHomeworkId, homeworkIds);
                List<HomeworkSubmission> submissions = submissionMapper.selectList(subWrapper);
                int total = submissions.size();
                int sum = submissions.stream()
                        .mapToInt(s -> s.getScore() != null ? s.getScore() : 0)
                        .sum();
                hwAvg = BigDecimal.valueOf(homeworkIds.isEmpty() ? 0 : (double) sum / homeworkIds.size())
                        .setScale(2, RoundingMode.HALF_UP);
            }

            BigDecimal attRate = BigDecimal.valueOf(100);
            if (!attendanceIds.isEmpty()) {
                LambdaQueryWrapper<AttendanceRecord> recWrapper = new LambdaQueryWrapper<>();
                recWrapper.eq(AttendanceRecord::getStudentId, studentId)
                          .in(AttendanceRecord::getAttendanceId, attendanceIds);
                long checkCount = attendanceRecordMapper.selectCount(recWrapper);
                attRate = BigDecimal.valueOf((double) checkCount / attendanceIds.size() * 100)
                        .setScale(2, RoundingMode.HALF_UP);
            }

            BigDecimal finalScore = hwAvg.multiply(BigDecimal.valueOf(0.7))
                    .add(attRate.multiply(BigDecimal.valueOf(0.3)))
                    .setScale(2, RoundingMode.HALF_UP);

            LambdaQueryWrapper<Grade> gradeWrapper = new LambdaQueryWrapper<>();
            gradeWrapper.eq(Grade::getStudentId, studentId)
                       .eq(Grade::getCourseId, courseId);
            Grade grade = gradeMapper.selectOne(gradeWrapper);
            if (grade == null) {
                grade = new Grade();
                grade.setStudentId(studentId);
                grade.setCourseId(courseId);
                grade.setHomeworkScoreAvg(hwAvg);
                grade.setAttendanceRate(attRate);
                grade.setFinalScore(finalScore);
                gradeMapper.insert(grade);
            } else {
                grade.setHomeworkScoreAvg(hwAvg);
                grade.setAttendanceRate(attRate);
                grade.setFinalScore(finalScore);
                gradeMapper.updateById(grade);
            }
        }
    }

    @Override
    public List<Grade> listByCourseId(Long courseId) {
        LambdaQueryWrapper<Grade> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Grade::getCourseId, courseId)
               .orderByDesc(Grade::getFinalScore);
        List<Grade> grades = gradeMapper.selectList(wrapper);

        if (!grades.isEmpty()) {
            List<Long> studentIds = grades.stream()
                    .map(Grade::getStudentId).distinct().collect(Collectors.toList());
            List<User> users = userMapper.selectBatchIds(studentIds);
            Map<Long, String> nameMap = users.stream()
                    .collect(Collectors.toMap(User::getId, User::getRealName, (a, b) -> a));
            for (Grade g : grades) {
                g.setStudentName(nameMap.getOrDefault(g.getStudentId(), "未知"));
            }
        }
        return grades;
    }

    @Override
    public Grade getByStudentAndCourse(Long studentId, Long courseId) {
        LambdaQueryWrapper<Grade> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Grade::getStudentId, studentId)
               .eq(Grade::getCourseId, courseId);
        return gradeMapper.selectOne(wrapper);
    }
}
