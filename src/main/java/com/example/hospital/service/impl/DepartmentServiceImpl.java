package com.example.hospital.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.hospital.entity.Department;
import com.example.hospital.entity.HospitalDepartment;
import com.example.hospital.mapper.DepartmentMapper;
import com.example.hospital.mapper.HospitalDepartmentMapper;
import com.example.hospital.service.DepartmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DepartmentServiceImpl implements DepartmentService {

    private final DepartmentMapper departmentMapper;
    private final HospitalDepartmentMapper hdMapper;

    @Override
    public List<Department> listAll() {
        return departmentMapper.selectList(
                new LambdaQueryWrapper<Department>().orderByAsc(Department::getSortOrder));
    }

    @Override
    public Department getById(Long id) {
        return departmentMapper.selectById(id);
    }

    @Override
    public List<HospitalDepartment> getByHospitalId(Long hospitalId) {
        return hdMapper.selectList(
                new LambdaQueryWrapper<HospitalDepartment>()
                        .eq(HospitalDepartment::getHospitalId, hospitalId)
                        .orderByDesc(HospitalDepartment::getRatingScore));
    }
}
