package com.example.demo.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_attendance_record")
public class AttendanceRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long attendanceId;

    private Long studentId;

    private LocalDateTime checkTime;

    private String status;

    @TableField(exist = false)
    private String studentName;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
