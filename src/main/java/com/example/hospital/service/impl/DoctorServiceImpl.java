package com.example.hospital.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.hospital.entity.Doctor;
import com.example.hospital.mapper.DoctorMapper;
import com.example.hospital.dto.query.DoctorQuery;
import com.example.hospital.service.DoctorService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DoctorServiceImpl implements DoctorService {

    private final DoctorMapper doctorMapper;

    @Override
    public Page<Doctor> pageQuery(int page, int pageSize, DoctorQuery query) {
        LambdaQueryWrapper<Doctor> wrapper = new LambdaQueryWrapper<Doctor>()
                .eq(query.getHospitalId() != null, Doctor::getHospitalId, query.getHospitalId())
                .eq(query.getDepartmentId() != null, Doctor::getDepartmentId, query.getDepartmentId())
                .eq(query.getTitle() != null && !query.getTitle().isEmpty(),
                        Doctor::getTitle, query.getTitle());

        if ("ratingScore".equals(query.getSortBy()) && "desc".equals(query.getSortOrder())) {
            wrapper.orderByDesc(Doctor::getRatingScore);
        }

        return doctorMapper.selectPage(new Page<>(page, pageSize), wrapper);
    }

    @Override
    public Doctor getById(Long id) {
        return doctorMapper.selectById(id);
    }
}
