package com.example.demo;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.demo.exception.BusinessException;
import com.example.demo.entity.Homework;
import com.example.demo.entity.HomeworkSubmission;
import com.example.demo.mapper.HomeworkMapper;
import com.example.demo.mapper.HomeworkSubmissionMapper;
import com.example.demo.service.impl.HomeworkServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * TC-UT-03 / TC-UT-04 作业提交单元测试
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("HomeworkService 单元测试")
class HomeworkServiceTest {

    @Mock
    private HomeworkMapper homeworkMapper;

    @Mock
    private HomeworkSubmissionMapper submissionMapper;

    @InjectMocks
    private HomeworkServiceImpl homeworkService;

    private Homework homework;

    @BeforeEach
    void setUp() {
        homework = new Homework();
        homework.setId(1L);
        homework.setCourseId(1L);
        homework.setTitle("Java作业1");
        homework.setDeadline(LocalDateTime.now().plusDays(30));
        homework.setEnablePeerReview(1);
    }

    @Test
    @DisplayName("TC-UT-03: 正常提交作业，应返回Submission且submitTime非空、status=1")
    void submitSuccess() {
        when(homeworkMapper.selectById(1L)).thenReturn(homework);
        when(submissionMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);
        when(submissionMapper.insert(any(HomeworkSubmission.class))).thenReturn(1);

        HomeworkSubmission submission = new HomeworkSubmission();
        submission.setHomeworkId(1L);
        submission.setStudentId(2L);
        submission.setComment("完成");

        HomeworkSubmission result = homeworkService.submit(submission);

        assertNotNull(result);
        assertNotNull(result.getSubmitTime());
        assertEquals(1, result.getStatus());
        verify(submissionMapper).insert(any(HomeworkSubmission.class));
    }

    @Test
    @DisplayName("TC-UT-04: 重复提交应抛出BusinessException('已提交过该作业')")
    void submitDuplicate() {
        when(homeworkMapper.selectById(1L)).thenReturn(homework);
        when(submissionMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(1L);

        HomeworkSubmission submission = new HomeworkSubmission();
        submission.setHomeworkId(1L);
        submission.setStudentId(2L);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> homeworkService.submit(submission));
        assertEquals("已提交过该作业", ex.getMessage());
    }

    @Test
    @DisplayName("作业不存在应抛出BusinessException(404)")
    void submitHomeworkNotFound() {
        when(homeworkMapper.selectById(99L)).thenReturn(null);

        HomeworkSubmission submission = new HomeworkSubmission();
        submission.setHomeworkId(99L);
        submission.setStudentId(2L);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> homeworkService.submit(submission));
        assertEquals(404, ex.getCode());
    }

    @Test
    @DisplayName("作业已截止应抛出BusinessException('作业已截止提交')")
    void submitAfterDeadline() {
        homework.setDeadline(LocalDateTime.now().minusDays(1));
        when(homeworkMapper.selectById(1L)).thenReturn(homework);

        HomeworkSubmission submission = new HomeworkSubmission();
        submission.setHomeworkId(1L);
        submission.setStudentId(2L);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> homeworkService.submit(submission));
        assertEquals("作业已截止提交", ex.getMessage());
    }

    @Test
    @DisplayName("getById作业不存在应抛出404")
    void getByIdNotFound() {
        when(homeworkMapper.selectById(99L)).thenReturn(null);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> homeworkService.getById(99L));
        assertEquals(404, ex.getCode());
        assertEquals("作业不存在", ex.getMessage());
    }
}
