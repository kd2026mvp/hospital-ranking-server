package com.example.hospital.service;

import com.example.hospital.entity.Department;
import com.example.hospital.entity.HospitalDepartment;

import java.util.List;

public interface DepartmentService {
    List<Department> listAll();
    Department getById(Long id);
    List<HospitalDepartment> getByHospitalId(Long hospitalId);
}
