package com.example.demo.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.demo.annotation.RequireRole;
import com.example.demo.constant.Constants;
import com.example.demo.dto.Result;
import com.example.demo.dto.PageResult;
import com.example.demo.entity.Homework;
import com.example.demo.entity.HomeworkSubmission;
import com.example.demo.service.HomeworkService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class HomeworkController {

    private final HomeworkService homeworkService;

    @PostMapping("/courses/{courseId}/homeworks")
    @RequireRole(Constants.ROLE_TEACHER)
    public Result<Homework> publish(@PathVariable Long courseId, @RequestBody Homework homework) {
        homework.setCourseId(courseId);
        return Result.ok(homeworkService.publish(homework));
    }

    @GetMapping("/homeworks/{id}")
    public Result<Homework> getById(@PathVariable Long id) {
        return Result.ok(homeworkService.getById(id));
    }

    @GetMapping("/courses/{courseId}/homeworks")
    public Result<PageResult<Homework>> page(
            @PathVariable Long courseId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        IPage<Homework> result = homeworkService.pageByCourseId(page, size, courseId);
        return Result.ok(PageResult.of(result.getTotal(), result.getCurrent(), result.getSize(), result.getRecords()));
    }

    @DeleteMapping("/homeworks/{id}")
    @RequireRole(Constants.ROLE_TEACHER)
    public Result<Void> delete(@PathVariable Long id) {
        homeworkService.delete(id);
        return Result.ok();
    }

    @PostMapping("/homeworks/{homeworkId}/submissions")
    @RequireRole(Constants.ROLE_STUDENT)
    public Result<HomeworkSubmission> submit(HttpServletRequest request,
                                             @PathVariable Long homeworkId,
                                             @RequestBody HomeworkSubmission submission) {
        Long userId = (Long) request.getAttribute(Constants.REQUEST_USER_ID);
        submission.setHomeworkId(homeworkId);
        submission.setStudentId(userId);
        return Result.ok(homeworkService.submit(submission));
    }

    @GetMapping("/homeworks/{homeworkId}/submissions")
    public Result<PageResult<HomeworkSubmission>> submissions(
            @PathVariable Long homeworkId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        IPage<HomeworkSubmission> result = homeworkService.pageSubmissions(page, size, homeworkId);
        return Result.ok(PageResult.of(result.getTotal(), result.getCurrent(), result.getSize(), result.getRecords()));
    }

    @GetMapping("/courses/{courseId}/my-submissions")
    @RequireRole(Constants.ROLE_STUDENT)
    public Result<List<HomeworkSubmission>> mySubmissions(HttpServletRequest request,
                                                          @PathVariable Long courseId) {
        Long userId = (Long) request.getAttribute(Constants.REQUEST_USER_ID);
        return Result.ok(homeworkService.listSubmissionsByStudent(userId, courseId));
    }
}
