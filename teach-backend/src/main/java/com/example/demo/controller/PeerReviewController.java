package com.example.demo.controller;

import com.example.demo.annotation.RequireRole;
import com.example.demo.constant.Constants;
import com.example.demo.dto.Result;
import com.example.demo.entity.PeerReview;
import com.example.demo.service.PeerReviewService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/homeworks/{homeworkId}/peer-reviews")
@RequiredArgsConstructor
public class PeerReviewController {

    private final PeerReviewService peerReviewService;

    @PostMapping("/assign")
    @RequireRole(Constants.ROLE_TEACHER)
    public Result<Void> assign(HttpServletRequest request, @PathVariable Long homeworkId) {
        Long userId = (Long) request.getAttribute(Constants.REQUEST_USER_ID);
        peerReviewService.assignReviews(homeworkId, userId);
        return Result.ok();
    }

    @GetMapping
    public Result<List<PeerReview>> list(@PathVariable Long homeworkId) {
        return Result.ok(peerReviewService.listByHomeworkId(homeworkId));
    }

    @GetMapping("/my")
    @RequireRole(Constants.ROLE_STUDENT)
    public Result<List<PeerReview>> myReviews(HttpServletRequest request, @PathVariable Long homeworkId) {
        Long userId = (Long) request.getAttribute(Constants.REQUEST_USER_ID);
        return Result.ok(peerReviewService.listByReviewer(userId, homeworkId));
    }

    @PutMapping("/{reviewId}")
    @RequireRole(Constants.ROLE_STUDENT)
    public Result<PeerReview> submitReview(@PathVariable Long reviewId, @RequestBody PeerReview review) {
        review.setId(reviewId);
        return Result.ok(peerReviewService.submitReview(review));
    }
}
