package com.example.demo.service;

import com.example.demo.entity.Attendance;
import com.example.demo.entity.AttendanceRecord;

import java.util.List;

public interface AttendanceService {

    Attendance start(Attendance attendance);

    Attendance getById(Long id);

    void end(Long attendanceId);

    List<Attendance> listByCourseId(Long courseId);

    AttendanceRecord checkIn(Long attendanceId, Long studentId, String code);

    List<AttendanceRecord> listRecords(Long attendanceId);

    List<AttendanceRecord> listStudentRecords(Long studentId, Long courseId);
}
