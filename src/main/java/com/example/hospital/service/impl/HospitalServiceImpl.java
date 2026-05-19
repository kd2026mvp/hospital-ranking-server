package com.example.hospital.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.hospital.entity.Hospital;
import com.example.hospital.mapper.HospitalMapper;
import com.example.hospital.dto.query.HospitalQuery;
import com.example.hospital.service.HospitalService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class HospitalServiceImpl implements HospitalService {

    private final HospitalMapper hospitalMapper;

    @Override
    public Page<Hospital> pageQuery(int page, int pageSize, HospitalQuery query) {
        LambdaQueryWrapper<Hospital> wrapper = new LambdaQueryWrapper<Hospital>()
                .like(query.getName() != null && !query.getName().isEmpty(),
                        Hospital::getName, query.getName())
                .eq(query.getType() != null && !query.getType().isEmpty(),
                        Hospital::getType, query.getType());

        if ("ratingScore".equals(query.getSortBy()) && "desc".equals(query.getSortOrder())) {
            wrapper.orderByDesc(Hospital::getRatingScore);
        } else if ("rankBeijing".equals(query.getSortBy())) {
            wrapper.orderByAsc(Hospital::getRankBeijing);
        }

        return hospitalMapper.selectPage(new Page<>(page, pageSize), wrapper);
    }

    @Override
    public Hospital getById(Long id) {
        return hospitalMapper.selectById(id);
    }
}
