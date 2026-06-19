package com.example.demo;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo.exception.BusinessException;
import com.example.demo.entity.Courseware;
import com.example.demo.mapper.CoursewareMapper;
import com.example.demo.service.impl.CoursewareServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * CoursewareService 单元测试
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("CoursewareService 单元测试")
class CoursewareServiceTest {

    @Mock
    private CoursewareMapper coursewareMapper;

    @InjectMocks
    private CoursewareServiceImpl coursewareService;

    private Courseware courseware;

    @BeforeEach
    void setUp() {
        courseware = new Courseware();
        courseware.setId(1L);
        courseware.setCourseId(10L);
        courseware.setTitle("第一章课件");
        courseware.setFileUrl("/files/ch01.pptx");
        courseware.setFileType("pptx");
        courseware.setFileSize(102400L);
    }

    @Test
    @DisplayName("上传课件应调用 insert")
    void uploadSuccess() {
        when(coursewareMapper.insert(any(Courseware.class))).thenReturn(1);
        Courseware result = coursewareService.upload(courseware);
        assertSame(courseware, result);
        verify(coursewareMapper).insert(courseware);
    }

    @Test
    @DisplayName("getById 课件不存在应抛出 404")
    void getByIdNotFound() {
        when(coursewareMapper.selectById(99L)).thenReturn(null);
        BusinessException ex = assertThrows(BusinessException.class,
                () -> coursewareService.getById(99L));
        assertEquals(404, ex.getCode());
        assertEquals("课件不存在", ex.getMessage());
    }

    @Test
    @DisplayName("getById 课件存在应返回")
    void getByIdSuccess() {
        when(coursewareMapper.selectById(1L)).thenReturn(courseware);
        Courseware result = coursewareService.getById(1L);
        assertEquals("第一章课件", result.getTitle());
    }

    @Test
    @DisplayName("分页查询应正常返回")
    @SuppressWarnings({"unchecked", "rawtypes"})
    void pageByCourseId() {
        Page<Courseware> page = new Page<>(1, 10);
        page.setRecords(List.of(courseware));
        when(coursewareMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn((Page) page);

        IPage<Courseware> result = coursewareService.pageByCourseId(1, 10, 10L);
        assertEquals(1, result.getRecords().size());
    }

    @Test
    @DisplayName("删除应调用 deleteById")
    void delete() {
        when(coursewareMapper.deleteById(1L)).thenReturn(1);
        coursewareService.delete(1L);
        verify(coursewareMapper).deleteById(1L);
    }
}
