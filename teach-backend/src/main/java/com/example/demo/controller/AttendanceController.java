package com.example.demo.controller;

import com.example.demo.annotation.RequireRole;
import com.example.demo.constant.Constants;
import com.example.demo.dto.Result;
import com.example.demo.entity.Attendance;
import com.example.demo.entity.AttendanceRecord;
import com.example.demo.service.AttendanceService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/courses/{courseId}/attendances")
@RequiredArgsConstructor
public class AttendanceController {

    private final AttendanceService attendanceService;

    @PostMapping
    @RequireRole(Constants.ROLE_TEACHER)
    public Result<Attendance> start(HttpServletRequest request,
                                    @PathVariable Long courseId,
                                    @RequestBody Attendance attendance) {
        Long userId = (Long) request.getAttribute(Constants.REQUEST_USER_ID);
        attendance.setCourseId(courseId);
        attendance.setTeacherId(userId);
        return Result.ok(attendanceService.start(attendance));
    }

    @GetMapping("/{id}")
    public Result<Attendance> getById(@PathVariable Long id) {
        return Result.ok(attendanceService.getById(id));
    }

    @PutMapping("/{id}/end")
    @RequireRole(Constants.ROLE_TEACHER)
    public Result<Void> end(@PathVariable Long id) {
        attendanceService.end(id);
        return Result.ok();
    }

    @GetMapping
    public Result<List<Attendance>> list(@PathVariable Long courseId) {
        return Result.ok(attendanceService.listByCourseId(courseId));
    }

    @PostMapping("/{id}/check-in")
    @RequireRole(Constants.ROLE_STUDENT)
    public Result<AttendanceRecord> checkIn(HttpServletRequest request,
                                            @PathVariable Long id,
                                            @RequestBody Map<String, String> body) {
        Long userId = (Long) request.getAttribute(Constants.REQUEST_USER_ID);
        String code = body.get("code");
        return Result.ok(attendanceService.checkIn(id, userId, code));
    }

    @GetMapping("/{id}/records")
    public Result<List<AttendanceRecord>> records(@PathVariable Long id) {
        return Result.ok(attendanceService.listRecords(id));
    }
}
