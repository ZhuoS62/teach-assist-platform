package com.example.demo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.demo.exception.BusinessException;
import com.example.demo.entity.Attendance;
import com.example.demo.entity.AttendanceRecord;
import com.example.demo.entity.User;
import com.example.demo.mapper.AttendanceMapper;
import com.example.demo.mapper.AttendanceRecordMapper;
import com.example.demo.mapper.UserMapper;
import com.example.demo.service.AttendanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AttendanceServiceImpl implements AttendanceService {

    private final AttendanceMapper attendanceMapper;
    private final AttendanceRecordMapper recordMapper;
    private final UserMapper userMapper;

    @Override
    public Attendance start(Attendance attendance) {
        attendance.setStatus(1);
        attendance.setStartTime(LocalDateTime.now());
        attendanceMapper.insert(attendance);
        return attendance;
    }

    @Override
    public Attendance getById(Long id) {
        Attendance attendance = attendanceMapper.selectById(id);
        if (attendance == null) {
            throw new BusinessException(404, "签到不存在");
        }
        return attendance;
    }

    @Override
    public void end(Long attendanceId) {
        Attendance attendance = attendanceMapper.selectById(attendanceId);
        if (attendance == null) {
            throw new BusinessException(404, "签到不存在");
        }
        attendance.setStatus(0);
        attendance.setEndTime(LocalDateTime.now());
        attendanceMapper.updateById(attendance);
    }

    @Override
    public List<Attendance> listByCourseId(Long courseId) {
        LambdaQueryWrapper<Attendance> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Attendance::getCourseId, courseId)
               .orderByDesc(Attendance::getCreateTime);
        return attendanceMapper.selectList(wrapper);
    }

    @Override
    public AttendanceRecord checkIn(Long attendanceId, Long studentId, String code) {
        Attendance attendance = attendanceMapper.selectById(attendanceId);
        if (attendance == null || attendance.getStatus() != 1) {
            throw new BusinessException("签到已结束或不存在");
        }

        // 签到码1小时后过期
        if (attendance.getStartTime() != null
                && LocalDateTime.now().isAfter(attendance.getStartTime().plusHours(1))) {
            throw new BusinessException("签到码已过期（有效期1小时）");
        }

        if (!attendance.getCode().equals(code)) {
            throw new BusinessException("签到码错误");
        }

        LambdaQueryWrapper<AttendanceRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AttendanceRecord::getAttendanceId, attendanceId)
               .eq(AttendanceRecord::getStudentId, studentId);
        if (recordMapper.selectCount(wrapper) > 0) {
            throw new BusinessException("已签到，请勿重复签到");
        }

        AttendanceRecord record = new AttendanceRecord();
        record.setAttendanceId(attendanceId);
        record.setStudentId(studentId);
        record.setCheckTime(LocalDateTime.now());

        if (attendance.getEndTime() != null && LocalDateTime.now().isAfter(attendance.getEndTime())) {
            record.setStatus("LATE");
        } else {
            record.setStatus("NORMAL");
        }

        recordMapper.insert(record);
        return record;
    }

    @Override
    public List<AttendanceRecord> listRecords(Long attendanceId) {
        LambdaQueryWrapper<AttendanceRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AttendanceRecord::getAttendanceId, attendanceId)
               .orderByAsc(AttendanceRecord::getCheckTime);
        List<AttendanceRecord> records = recordMapper.selectList(wrapper);

        if (!records.isEmpty()) {
            List<Long> studentIds = records.stream()
                    .map(AttendanceRecord::getStudentId).distinct().collect(Collectors.toList());
            List<User> users = userMapper.selectBatchIds(studentIds);
            Map<Long, String> nameMap = users.stream()
                    .collect(Collectors.toMap(User::getId, User::getRealName, (a, b) -> a));
            for (AttendanceRecord r : records) {
                r.setStudentName(nameMap.getOrDefault(r.getStudentId(), "未知"));
            }
        }
        return records;
    }

    @Override
    public List<AttendanceRecord> listStudentRecords(Long studentId, Long courseId) {
        LambdaQueryWrapper<AttendanceRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AttendanceRecord::getStudentId, studentId);
        return recordMapper.selectList(wrapper);
    }
}
