package com.example.hospital.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.hospital.common.Result;
import com.example.hospital.entity.DataSourceRecord;
import com.example.hospital.mapper.DataSourceRecordMapper;
import com.example.hospital.service.DataRefreshService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "管理接口")
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final DataRefreshService dataRefreshService;
    private final DataSourceRecordMapper recordMapper;

    @PostMapping("/data/refresh")
    @Operation(summary = "手动触发数据刷新")
    public Result<String> refresh() {
        dataRefreshService.refresh();
        return Result.ok("数据刷新已触发，请稍后查看结果");
    }

    @GetMapping("/data/sources")
    @Operation(summary = "数据来源执行记录")
    public Result<Page<DataSourceRecord>> sources(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize) {
        return Result.ok(recordMapper.selectPage(
                new Page<>(page, pageSize),
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<DataSourceRecord>()
                        .orderByDesc(DataSourceRecord::getExecutedAt)));
    }
}
