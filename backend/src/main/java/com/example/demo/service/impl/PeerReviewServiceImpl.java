package com.example.demo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.demo.exception.BusinessException;
import com.example.demo.entity.Homework;
import com.example.demo.entity.HomeworkSubmission;
import com.example.demo.entity.PeerReview;
import com.example.demo.mapper.HomeworkMapper;
import com.example.demo.mapper.HomeworkSubmissionMapper;
import com.example.demo.mapper.PeerReviewMapper;
import com.example.demo.service.PeerReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PeerReviewServiceImpl implements PeerReviewService {

    private final PeerReviewMapper peerReviewMapper;
    private final HomeworkSubmissionMapper submissionMapper;
    private final HomeworkMapper homeworkMapper;

    @Override
    @Transactional
    public void assignReviews(Long homeworkId, Long teacherId) {
        Homework homework = homeworkMapper.selectById(homeworkId);
        if (homework == null) {
            throw new BusinessException(404, "作业不存在");
        }
        if (homework.getEnablePeerReview() == null || homework.getEnablePeerReview() != 1) {
            throw new BusinessException("该作业未开启互改");
        }

        LambdaQueryWrapper<HomeworkSubmission> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(HomeworkSubmission::getHomeworkId, homeworkId);
        List<HomeworkSubmission> submissions = submissionMapper.selectList(wrapper);

        if (submissions.size() < 2) {
            throw new BusinessException("提交人数不足，无法互改");
        }

        List<Long> studentIds = new ArrayList<>();
        for (HomeworkSubmission s : submissions) {
            studentIds.add(s.getStudentId());
        }
        Collections.shuffle(studentIds);

        for (int i = 0; i < studentIds.size(); i++) {
            Long reviewerId = studentIds.get(i);
            Long revieweeId = studentIds.get((i + 1) % studentIds.size());

            PeerReview review = new PeerReview();
            review.setHomeworkId(homeworkId);
            review.setReviewerId(reviewerId);
            review.setRevieweeId(revieweeId);
            review.setSubmissionId(submissions.get(i).getId());
            peerReviewMapper.insert(review);
        }
    }

    @Override
    public PeerReview submitReview(PeerReview review) {
        PeerReview existing = peerReviewMapper.selectById(review.getId());
        if (existing == null) {
            throw new BusinessException(404, "互改记录不存在");
        }

        existing.setScore(review.getScore());
        existing.setComment(review.getComment());
        existing.setReviewTime(LocalDateTime.now());
        peerReviewMapper.updateById(existing);

        HomeworkSubmission submission = submissionMapper.selectById(existing.getSubmissionId());
        if (submission != null) {
            submission.setScore(review.getScore());
            submissionMapper.updateById(submission);
        }

        return existing;
    }

    @Override
    public List<PeerReview> listByReviewer(Long reviewerId, Long homeworkId) {
        LambdaQueryWrapper<PeerReview> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PeerReview::getReviewerId, reviewerId)
               .eq(PeerReview::getHomeworkId, homeworkId);
        return peerReviewMapper.selectList(wrapper);
    }

    @Override
    public List<PeerReview> listByHomeworkId(Long homeworkId) {
        LambdaQueryWrapper<PeerReview> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PeerReview::getHomeworkId, homeworkId);
        return peerReviewMapper.selectList(wrapper);
    }
}
