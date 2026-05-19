package com.example.hospital.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.hospital.entity.Hospital;
import com.example.hospital.dto.query.HospitalQuery;

public interface HospitalService {
    Page<Hospital> pageQuery(int page, int pageSize, HospitalQuery query);
    Hospital getById(Long id);
}
