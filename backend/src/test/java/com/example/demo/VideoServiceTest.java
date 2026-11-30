package com.example.demo;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo.exception.BusinessException;
import com.example.demo.entity.Video;
import com.example.demo.mapper.VideoMapper;
import com.example.demo.service.impl.VideoServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * VideoService 单元测试
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("VideoService 单元测试")
class VideoServiceTest {

    @Mock
    private VideoMapper videoMapper;

    @InjectMocks
    private VideoServiceImpl videoService;

    private Video video;

    @BeforeEach
    void setUp() {
        video = new Video();
        video.setId(1L);
        video.setCourseId(10L);
        video.setTitle("Spring Boot 入门");
        video.setUrl("/files/sb01.mp4");
    }

    @Test
    @DisplayName("上传视频应调用 insert 并返回原对象")
    void uploadSuccess() {
        when(videoMapper.insert(any(Video.class))).thenReturn(1);
        Video result = videoService.upload(video);
        assertSame(video, result);
        verify(videoMapper).insert(video);
    }

    @Test
    @DisplayName("getById 视频存在应返回对象")
    void getByIdSuccess() {
        when(videoMapper.selectById(1L)).thenReturn(video);
        Video result = videoService.getById(1L);
        assertEquals("Spring Boot 入门", result.getTitle());
    }

    @Test
    @DisplayName("getById 视频不存在应抛出 404")
    void getByIdNotFound() {
        when(videoMapper.selectById(99L)).thenReturn(null);
        BusinessException ex = assertThrows(BusinessException.class,
                () -> videoService.getById(99L));
        assertEquals(404, ex.getCode());
        assertEquals("视频不存在", ex.getMessage());
    }

    @Test
    @DisplayName("按课程分页应使用 selectPage")
    @SuppressWarnings({"unchecked", "rawtypes"})
    void pageByCourseId() {
        Page<Video> page = new Page<>(1, 10);
        page.setRecords(List.of(video));
        when(videoMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn((Page) page);

        IPage<Video> result = videoService.pageByCourseId(1, 10, 10L);
        assertNotNull(result);
        assertEquals(1, result.getRecords().size());
    }

    @Test
    @DisplayName("删除应调用 deleteById")
    void delete() {
        when(videoMapper.deleteById(1L)).thenReturn(1);
        videoService.delete(1L);
        verify(videoMapper).deleteById(1L);
    }
}
