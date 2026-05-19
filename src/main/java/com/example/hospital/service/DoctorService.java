package com.example.hospital.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.hospital.entity.Doctor;
import com.example.hospital.dto.query.DoctorQuery;

public interface DoctorService {
    Page<Doctor> pageQuery(int page, int pageSize, DoctorQuery query);
    Doctor getById(Long id);
}
