package com.example.demo.service;

import com.example.demo.entity.PeerReview;

import java.util.List;

public interface PeerReviewService {

    void assignReviews(Long homeworkId, Long teacherId);

    PeerReview submitReview(PeerReview review);

    List<PeerReview> listByReviewer(Long reviewerId, Long homeworkId);

    List<PeerReview> listByHomeworkId(Long homeworkId);
}
