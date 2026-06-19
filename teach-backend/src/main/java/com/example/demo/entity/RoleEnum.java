package com.example.demo.entity;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.Getter;

@Getter
public enum RoleEnum {

    TEACHER("TEACHER", "教师"),
    STUDENT("STUDENT", "学生");

    @EnumValue
    private final String code;
    private final String desc;

    RoleEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
