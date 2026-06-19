package com.example.demo.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.demo.annotation.RequireRole;
import com.example.demo.constant.Constants;
import com.example.demo.dto.Result;
import com.example.demo.dto.PageResult;
import com.example.demo.entity.Courseware;
import com.example.demo.service.CoursewareService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/courses/{courseId}/coursewares")
@RequiredArgsConstructor
public class CoursewareController {

    private final CoursewareService coursewareService;

    @PostMapping
    @RequireRole(Constants.ROLE_TEACHER)
    public Result<Courseware> upload(@PathVariable Long courseId, @RequestBody Courseware courseware) {
        courseware.setCourseId(courseId);
        return Result.ok(coursewareService.upload(courseware));
    }

    @GetMapping("/{id}")
    public Result<Courseware> getById(@PathVariable Long id) {
        return Result.ok(coursewareService.getById(id));
    }

    @GetMapping
    public Result<PageResult<Courseware>> page(
            @PathVariable Long courseId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        IPage<Courseware> result = coursewareService.pageByCourseId(page, size, courseId);
        return Result.ok(PageResult.of(result.getTotal(), result.getCurrent(), result.getSize(), result.getRecords()));
    }

    @DeleteMapping("/{id}")
    @RequireRole(Constants.ROLE_TEACHER)
    public Result<Void> delete(@PathVariable Long id) {
        coursewareService.delete(id);
        return Result.ok();
    }
}
