package com.example.hospital.controller;

import com.example.hospital.common.Result;
import com.example.hospital.dto.DashboardDTO;
import com.example.hospital.dto.HospitalRankDTO;
import com.example.hospital.entity.DataSourceRecord;
import com.example.hospital.mapper.*;
import com.example.hospital.service.RankingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;

@Tag(name = "首页概览")
@RestController
@RequestMapping("/api/overview")
@RequiredArgsConstructor
public class OverviewController {

    private final HospitalMapper hospitalMapper;
    private final DepartmentMapper departmentMapper;
    private final DoctorMapper doctorMapper;
    private final DataSourceRecordMapper recordMapper;
    private final RankingService rankingService;

    @GetMapping("/dashboard")
    @Operation(summary = "获取首页仪表盘数据")
    public Result<DashboardDTO> dashboard() {
        DashboardDTO dto = new DashboardDTO();
        dto.setHospitalCount(hospitalMapper.selectCount(null));
        dto.setDepartmentCount(departmentMapper.selectCount(null));
        dto.setDoctorCount(doctorMapper.selectCount(null));

        // 获取上次数据刷新时间
        List<DataSourceRecord> records = recordMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<DataSourceRecord>()
                        .eq(DataSourceRecord::getStatus, "SUCCESS")
                        .orderByDesc(DataSourceRecord::getExecutedAt)
                        .last("LIMIT 1"));
        dto.setLastUpdateTime(records.isEmpty() ? LocalDateTime.now() : records.get(0).getExecutedAt());

        // Top5 医院
        List<HospitalRankDTO> topHospitals = rankingService.getHospitalRanking(null, 5);
        dto.setTopHospitals(topHospitals);

        return Result.ok(dto);
    }
}
