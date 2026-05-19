package com.example.hospital.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.hospital.common.Result;
import com.example.hospital.entity.Doctor;
import com.example.hospital.service.DoctorService;
import com.example.hospital.dto.query.DoctorQuery;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "医生管理")
@RestController
@RequestMapping("/api/doctors")
@RequiredArgsConstructor
public class DoctorController {

    private final DoctorService doctorService;

    @GetMapping
    @Operation(summary = "分页查询医生列表")
    public Result<Page<Doctor>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize,
            DoctorQuery query) {
        return Result.ok(doctorService.pageQuery(page, pageSize, query));
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取医生详情")
    public Result<Doctor> detail(@PathVariable Long id) {
        return Result.ok(doctorService.getById(id));
    }
}
