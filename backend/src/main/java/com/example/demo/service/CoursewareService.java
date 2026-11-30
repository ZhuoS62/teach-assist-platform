package com.example.demo.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.demo.entity.Courseware;

public interface CoursewareService {

    Courseware upload(Courseware courseware);

    Courseware getById(Long id);

    IPage<Courseware> pageByCourseId(int page, int size, Long courseId);

    void delete(Long id);
}
