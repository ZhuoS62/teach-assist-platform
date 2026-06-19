package com.example.demo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo.exception.BusinessException;
import com.example.demo.entity.Course;
import com.example.demo.entity.CourseStudent;
import com.example.demo.mapper.CourseMapper;
import com.example.demo.mapper.CourseStudentMapper;
import com.example.demo.service.CourseService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CourseServiceImpl implements CourseService {

    private final CourseMapper courseMapper;
    private final CourseStudentMapper courseStudentMapper;

    @Override
    public Course create(Course course) {
        course.setStatus(1);
        courseMapper.insert(course);
        return course;
    }

    @Override
    public Course update(Course course) {
        courseMapper.updateById(course);
        return courseMapper.selectById(course.getId());
    }

    @Override
    public void delete(Long id) {
        courseMapper.deleteById(id);
    }

    @Override
    public Course getById(Long id) {
        Course course = courseMapper.selectById(id);
        if (course == null) {
            throw new BusinessException(404, "课程不存在");
        }
        return course;
    }

    @Override
    public IPage<Course> page(int page, int size, Long teacherId) {
        LambdaQueryWrapper<Course> wrapper = new LambdaQueryWrapper<>();
        if (teacherId != null) {
            wrapper.eq(Course::getTeacherId, teacherId);
        }
        wrapper.orderByDesc(Course::getCreateTime);
        return courseMapper.selectPage(new Page<>(page, size), wrapper);
    }

    @Override
    public List<Course> listByStudentId(Long studentId) {
        LambdaQueryWrapper<CourseStudent> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CourseStudent::getStudentId, studentId);
        List<Long> courseIds = courseStudentMapper.selectList(wrapper)
                .stream().map(CourseStudent::getCourseId).collect(Collectors.toList());

        if (courseIds.isEmpty()) {
            return List.of();
        }
        return courseMapper.selectBatchIds(courseIds);
    }

    @Override
    @Transactional
    public void joinCourse(Long courseId, Long studentId) {
        LambdaQueryWrapper<CourseStudent> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CourseStudent::getCourseId, courseId)
               .eq(CourseStudent::getStudentId, studentId);
        if (courseStudentMapper.selectCount(wrapper) > 0) {
            throw new BusinessException("已加入该课程");
        }

        CourseStudent cs = new CourseStudent();
        cs.setCourseId(courseId);
        cs.setStudentId(studentId);
        courseStudentMapper.insert(cs);
    }

    @Override
    public List<Course> listByTeacherId(Long teacherId) {
        LambdaQueryWrapper<Course> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Course::getTeacherId, teacherId)
               .orderByDesc(Course::getCreateTime);
        return courseMapper.selectList(wrapper);
    }
}
