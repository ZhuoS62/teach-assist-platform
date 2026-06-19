package com.example.demo.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.demo.entity.Video;

public interface VideoService {

    Video upload(Video video);

    Video getById(Long id);

    IPage<Video> pageByCourseId(int page, int size, Long courseId);

    void delete(Long id);
}
