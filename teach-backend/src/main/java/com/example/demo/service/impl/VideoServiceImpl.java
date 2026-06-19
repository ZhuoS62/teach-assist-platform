package com.example.demo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo.exception.BusinessException;
import com.example.demo.entity.Video;
import com.example.demo.mapper.VideoMapper;
import com.example.demo.service.VideoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class VideoServiceImpl implements VideoService {

    private final VideoMapper videoMapper;

    @Override
    public Video upload(Video video) {
        videoMapper.insert(video);
        return video;
    }

    @Override
    public Video getById(Long id) {
        Video video = videoMapper.selectById(id);
        if (video == null) {
            throw new BusinessException(404, "视频不存在");
        }
        return video;
    }

    @Override
    public IPage<Video> pageByCourseId(int page, int size, Long courseId) {
        LambdaQueryWrapper<Video> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Video::getCourseId, courseId)
               .orderByAsc(Video::getSortOrder);
        return videoMapper.selectPage(new Page<>(page, size), wrapper);
    }

    @Override
    public void delete(Long id) {
        videoMapper.deleteById(id);
    }
}
