package com.example.demo;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.demo.exception.BusinessException;
import com.example.demo.entity.Homework;
import com.example.demo.entity.HomeworkSubmission;
import com.example.demo.entity.PeerReview;
import com.example.demo.mapper.HomeworkMapper;
import com.example.demo.mapper.HomeworkSubmissionMapper;
import com.example.demo.mapper.PeerReviewMapper;
import com.example.demo.service.impl.PeerReviewServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * TC-UT-07 / TC-UT-08 互改分配单元测试
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("PeerReviewService 单元测试")
class PeerReviewServiceTest {

    @Mock
    private PeerReviewMapper peerReviewMapper;

    @Mock
    private HomeworkSubmissionMapper submissionMapper;

    @Mock
    private HomeworkMapper homeworkMapper;

    @InjectMocks
    private PeerReviewServiceImpl peerReviewService;

    @Test
    @DisplayName("TC-UT-07: 2名学生提交的作业，应生成2条PeerReview（环形分配）")
    void assignReviewsSuccess() {
        Homework homework = new Homework();
        homework.setId(1L);
        homework.setEnablePeerReview(1);
        when(homeworkMapper.selectById(1L)).thenReturn(homework);

        HomeworkSubmission sub1 = new HomeworkSubmission();
        sub1.setId(10L);
        sub1.setHomeworkId(1L);
        sub1.setStudentId(1L);
        HomeworkSubmission sub2 = new HomeworkSubmission();
        sub2.setId(11L);
        sub2.setHomeworkId(1L);
        sub2.setStudentId(2L);

        when(submissionMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(Arrays.asList(sub1, sub2));
        when(peerReviewMapper.insert(any())).thenReturn(1);

        peerReviewService.assignReviews(1L, 1L);

        verify(peerReviewMapper, times(2)).insert(any());
    }

    @Test
    @DisplayName("TC-UT-08: 仅1名学生提交，应抛出BusinessException('提交人数不足')")
    void assignReviewsInsufficientStudents() {
        Homework homework = new Homework();
        homework.setId(1L);
        homework.setEnablePeerReview(1);
        when(homeworkMapper.selectById(1L)).thenReturn(homework);

        HomeworkSubmission sub1 = new HomeworkSubmission();
        sub1.setId(10L);
        sub1.setStudentId(1L);
        when(submissionMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(Collections.singletonList(sub1));

        BusinessException ex = assertThrows(BusinessException.class,
                () -> peerReviewService.assignReviews(1L, 1L));
        assertEquals("提交人数不足，无法互改", ex.getMessage());
    }

    @Test
    @DisplayName("作业未开启互改应抛出BusinessException")
    void assignReviewsNotEnabled() {
        Homework homework = new Homework();
        homework.setId(1L);
        homework.setEnablePeerReview(0);
        when(homeworkMapper.selectById(1L)).thenReturn(homework);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> peerReviewService.assignReviews(1L, 1L));
        assertEquals("该作业未开启互改", ex.getMessage());
    }

    @Test
    @DisplayName("作业不存在应抛出404")
    void assignReviewsHomeworkNotFound() {
        when(homeworkMapper.selectById(99L)).thenReturn(null);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> peerReviewService.assignReviews(99L, 1L));
        assertEquals(404, ex.getCode());
    }

    @Test
    @DisplayName("submitReview: 互改记录不存在应抛出404")
    void submitReviewNotFound() {
        PeerReview review = new PeerReview();
        review.setId(99L);
        when(peerReviewMapper.selectById(99L)).thenReturn(null);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> peerReviewService.submitReview(review));
        assertEquals(404, ex.getCode());
    }

    @Test
    @DisplayName("submitReview: 成功时应更新PeerReview并同步Submission的score")
    void submitReviewSuccess() {
        PeerReview existing = new PeerReview();
        existing.setId(1L);
        existing.setSubmissionId(100L);
        when(peerReviewMapper.selectById(1L)).thenReturn(existing);

        HomeworkSubmission submission = new HomeworkSubmission();
        submission.setId(100L);
        when(submissionMapper.selectById(100L)).thenReturn(submission);

        PeerReview review = new PeerReview();
        review.setId(1L);
        review.setScore(88);
        review.setComment("写得不错");

        PeerReview result = peerReviewService.submitReview(review);

        assertNotNull(result);
        assertEquals(88, result.getScore());
        assertEquals("写得不错", result.getComment());
        assertNotNull(result.getReviewTime());
        verify(peerReviewMapper).updateById(existing);
        verify(submissionMapper).updateById(submission);
        assertEquals(88, submission.getScore());
    }
}
