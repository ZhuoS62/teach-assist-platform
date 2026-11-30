package com.example.demo;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.demo.exception.BusinessException;
import com.example.demo.entity.Attendance;
import com.example.demo.entity.AttendanceRecord;
import com.example.demo.mapper.AttendanceMapper;
import com.example.demo.mapper.AttendanceRecordMapper;
import com.example.demo.service.impl.AttendanceServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * TC-UT-05 / TC-UT-06 签到打卡单元测试
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("AttendanceService 单元测试")
class AttendanceServiceTest {

    @Mock
    private AttendanceMapper attendanceMapper;

    @Mock
    private AttendanceRecordMapper recordMapper;

    @InjectMocks
    private AttendanceServiceImpl attendanceService;

    private Attendance attendance;

    @BeforeEach
    void setUp() {
        attendance = new Attendance();
        attendance.setId(1L);
        attendance.setCourseId(1L);
        attendance.setTeacherId(1L);
        attendance.setCode("5678");
        attendance.setStatus(1); // 进行中
        attendance.setEndTime(null);
    }

    @Test
    @DisplayName("TC-UT-05: 正确签到码打卡，应返回Record且status=NORMAL")
    void checkInSuccess() {
        when(attendanceMapper.selectById(1L)).thenReturn(attendance);
        when(recordMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);
        when(recordMapper.insert(any(AttendanceRecord.class))).thenReturn(1);

        AttendanceRecord result = attendanceService.checkIn(1L, 2L, "5678");

        assertNotNull(result);
        assertEquals("NORMAL", result.getStatus());
        assertEquals(1L, result.getAttendanceId());
        assertEquals(2L, result.getStudentId());
        assertNotNull(result.getCheckTime());
        verify(recordMapper).insert(any(AttendanceRecord.class));
    }

    @Test
    @DisplayName("TC-UT-06: 签到码错误应抛出BusinessException('签到码错误')")
    void checkInWrongCode() {
        when(attendanceMapper.selectById(1L)).thenReturn(attendance);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> attendanceService.checkIn(1L, 2L, "0000"));
        assertEquals("签到码错误", ex.getMessage());
    }

    @Test
    @DisplayName("签到已结束应抛出BusinessException")
    void checkInEnded() {
        attendance.setStatus(0);
        when(attendanceMapper.selectById(1L)).thenReturn(attendance);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> attendanceService.checkIn(1L, 2L, "5678"));
        assertEquals("签到已结束或不存在", ex.getMessage());
    }

    @Test
    @DisplayName("重复签到应抛出BusinessException('已签到，请勿重复签到')")
    void checkInDuplicate() {
        when(attendanceMapper.selectById(1L)).thenReturn(attendance);
        when(recordMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(1L);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> attendanceService.checkIn(1L, 2L, "5678"));
        assertEquals("已签到，请勿重复签到", ex.getMessage());
    }

    @Test
    @DisplayName("签到不存在应抛出BusinessException")
    void checkInNotFound() {
        when(attendanceMapper.selectById(99L)).thenReturn(null);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> attendanceService.checkIn(99L, 2L, "5678"));
        assertEquals("签到已结束或不存在", ex.getMessage());
    }
}
