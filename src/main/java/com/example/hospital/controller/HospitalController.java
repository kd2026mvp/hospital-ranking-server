package com.example.hospital.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.hospital.common.Result;
import com.example.hospital.entity.Hospital;
import com.example.hospital.entity.HospitalDepartment;
import com.example.hospital.service.HospitalService;
import com.example.hospital.service.DepartmentService;
import com.example.hospital.dto.query.HospitalQuery;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "医院管理")
@RestController
@RequestMapping("/api/hospitals")
@RequiredArgsConstructor
public class HospitalController {

    private final HospitalService hospitalService;
    private final DepartmentService departmentService;

    @GetMapping
    @Operation(summary = "分页查询医院列表")
    public Result<Page<Hospital>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize,
            HospitalQuery query) {
        return Result.ok(hospitalService.pageQuery(page, pageSize, query));
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取医院详情")
    public Result<Hospital> detail(@PathVariable Long id) {
        return Result.ok(hospitalService.getById(id));
    }

    @GetMapping("/{id}/departments")
    @Operation(summary = "获取医院下所有科室及评分")
    public Result<List<HospitalDepartment>> departments(@PathVariable Long id) {
        return Result.ok(departmentService.getByHospitalId(id));
    }
}
