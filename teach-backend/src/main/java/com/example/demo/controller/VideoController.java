package com.example.demo.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.demo.annotation.RequireRole;
import com.example.demo.constant.Constants;
import com.example.demo.dto.Result;
import com.example.demo.dto.PageResult;
import com.example.demo.entity.Video;
import com.example.demo.service.VideoService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/courses/{courseId}/videos")
@RequiredArgsConstructor
public class VideoController {

    private final VideoService videoService;

    @PostMapping
    @RequireRole(Constants.ROLE_TEACHER)
    public Result<Video> upload(@PathVariable Long courseId, @RequestBody Video video) {
        video.setCourseId(courseId);
        return Result.ok(videoService.upload(video));
    }

    @GetMapping("/{id}")
    public Result<Video> getById(@PathVariable Long id) {
        return Result.ok(videoService.getById(id));
    }

    @GetMapping
    public Result<PageResult<Video>> page(
            @PathVariable Long courseId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        IPage<Video> result = videoService.pageByCourseId(page, size, courseId);
        return Result.ok(PageResult.of(result.getTotal(), result.getCurrent(), result.getSize(), result.getRecords()));
    }

    @DeleteMapping("/{id}")
    @RequireRole(Constants.ROLE_TEACHER)
    public Result<Void> delete(@PathVariable Long id) {
        videoService.delete(id);
        return Result.ok();
    }
}
