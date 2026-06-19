package com.example.demo.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.demo.annotation.RequireRole;
import com.example.demo.constant.Constants;
import com.example.demo.dto.Result;
import com.example.demo.dto.PageResult;
import com.example.demo.entity.Course;
import com.example.demo.service.CourseService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/courses")
@RequiredArgsConstructor
public class CourseController {

    private final CourseService courseService;

    @PostMapping
    @RequireRole(Constants.ROLE_TEACHER)
    public Result<Course> create(HttpServletRequest request, @RequestBody Course course) {
        Long userId = (Long) request.getAttribute(Constants.REQUEST_USER_ID);
        course.setTeacherId(userId);
        return Result.ok(courseService.create(course));
    }

    @PutMapping("/{id}")
    @RequireRole(Constants.ROLE_TEACHER)
    public Result<Course> update(@PathVariable Long id, @RequestBody Course course) {
        course.setId(id);
        return Result.ok(courseService.update(course));
    }

    @DeleteMapping("/{id}")
    @RequireRole(Constants.ROLE_TEACHER)
    public Result<Void> delete(@PathVariable Long id) {
        courseService.delete(id);
        return Result.ok();
    }

    @GetMapping("/{id}")
    public Result<Course> getById(@PathVariable Long id) {
        return Result.ok(courseService.getById(id));
    }

    @GetMapping
    public Result<PageResult<Course>> page(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long teacherId) {
        IPage<Course> result = courseService.page(page, size, teacherId);
        return Result.ok(PageResult.of(result.getTotal(), result.getCurrent(), result.getSize(), result.getRecords()));
    }

    @GetMapping("/my-teach")
    @RequireRole(Constants.ROLE_TEACHER)
    public Result<List<Course>> myTeachCourses(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute(Constants.REQUEST_USER_ID);
        return Result.ok(courseService.listByTeacherId(userId));
    }

    @GetMapping("/my-learn")
    @RequireRole(Constants.ROLE_STUDENT)
    public Result<List<Course>> myLearnCourses(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute(Constants.REQUEST_USER_ID);
        return Result.ok(courseService.listByStudentId(userId));
    }

    @PostMapping("/{courseId}/join")
    @RequireRole(Constants.ROLE_STUDENT)
    public Result<Void> joinCourse(HttpServletRequest request, @PathVariable Long courseId) {
        Long userId = (Long) request.getAttribute(Constants.REQUEST_USER_ID);
        courseService.joinCourse(courseId, userId);
        return Result.ok();
    }
}
