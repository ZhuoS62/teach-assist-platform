package com.example.demo.controller;

import com.example.demo.annotation.RequireRole;
import com.example.demo.constant.Constants;
import com.example.demo.dto.Result;
import com.example.demo.entity.Grade;
import com.example.demo.service.GradeService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class GradeController {

    private final GradeService gradeService;

    @PostMapping("/courses/{courseId}/grades/calculate")
    @RequireRole(Constants.ROLE_TEACHER)
    public Result<Void> calculate(@PathVariable Long courseId) {
        gradeService.calculateGrades(courseId);
        return Result.ok();
    }

    @GetMapping("/courses/{courseId}/grades")
    @RequireRole(Constants.ROLE_TEACHER)
    public Result<List<Grade>> listByCourse(@PathVariable Long courseId) {
        return Result.ok(gradeService.listByCourseId(courseId));
    }

    @GetMapping("/courses/{courseId}/grades/my")
    @RequireRole(Constants.ROLE_STUDENT)
    public Result<Grade> myGrade(HttpServletRequest request, @PathVariable Long courseId) {
        Long userId = (Long) request.getAttribute(Constants.REQUEST_USER_ID);
        return Result.ok(gradeService.getByStudentAndCourse(userId, courseId));
    }
}
