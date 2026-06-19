package com.example.demo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo.exception.BusinessException;
import com.example.demo.entity.Courseware;
import com.example.demo.mapper.CoursewareMapper;
import com.example.demo.service.CoursewareService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CoursewareServiceImpl implements CoursewareService {

    private final CoursewareMapper coursewareMapper;

    @Override
    public Courseware upload(Courseware courseware) {
        coursewareMapper.insert(courseware);
        return courseware;
    }

    @Override
    public Courseware getById(Long id) {
        Courseware courseware = coursewareMapper.selectById(id);
        if (courseware == null) {
            throw new BusinessException(404, "课件不存在");
        }
        return courseware;
    }

    @Override
    public IPage<Courseware> pageByCourseId(int page, int size, Long courseId) {
        LambdaQueryWrapper<Courseware> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Courseware::getCourseId, courseId)
               .orderByDesc(Courseware::getCreateTime);
        return coursewareMapper.selectPage(new Page<>(page, size), wrapper);
    }

    @Override
    public void delete(Long id) {
        coursewareMapper.deleteById(id);
    }
}
