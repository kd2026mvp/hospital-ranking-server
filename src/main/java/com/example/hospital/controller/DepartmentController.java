package com.example.hospital.controller;

import com.example.hospital.common.Result;
import com.example.hospital.entity.Department;
import com.example.hospital.service.DepartmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "科室管理")
@RestController
@RequestMapping("/api/departments")
@RequiredArgsConstructor
public class DepartmentController {

    private final DepartmentService departmentService;

    @GetMapping
    @Operation(summary = "获取科室字典列表")
    public Result<List<Department>> list() {
        return Result.ok(departmentService.listAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取科室详情")
    public Result<Department> detail(@PathVariable Long id) {
        return Result.ok(departmentService.getById(id));
    }
}
