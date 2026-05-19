package com.example.hospital.controller;

import com.example.hospital.common.Result;
import com.example.hospital.dto.DepartmentRankDTO;
import com.example.hospital.dto.DoctorRankDTO;
import com.example.hospital.dto.HospitalRankDTO;
import com.example.hospital.entity.RankingHistory;
import com.example.hospital.service.RankingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "排名查询")
@RestController
@RequestMapping("/api/rankings")
@RequiredArgsConstructor
public class RankingController {

    private final RankingService rankingService;

    @GetMapping("/hospitals")
    @Operation(summary = "医院综合排名")
    public Result<List<HospitalRankDTO>> hospitalRanking(
            @RequestParam(required = false) String type,
            @RequestParam(defaultValue = "0") int topN) {
        return Result.ok(rankingService.getHospitalRanking(type, topN));
    }

    @GetMapping("/departments")
    @Operation(summary = "科室排名（指定科室在各医院的排名）")
    public Result<List<DepartmentRankDTO>> departmentRanking(
            @RequestParam Long departmentId) {
        return Result.ok(rankingService.getDepartmentRanking(departmentId));
    }

    @GetMapping("/doctors")
    @Operation(summary = "医生排名")
    public Result<List<DoctorRankDTO>> doctorRanking(
            @RequestParam(required = false) Long hospitalId,
            @RequestParam(required = false) Long departmentId,
            @RequestParam(defaultValue = "50") int topN) {
        return Result.ok(rankingService.getDoctorRanking(hospitalId, departmentId, topN));
    }

    @GetMapping("/history")
    @Operation(summary = "排名变化历史")
    public Result<List<RankingHistory>> history(
            @RequestParam String entityType,
            @RequestParam Long entityId,
            @RequestParam(defaultValue = "7") int days) {
        return Result.ok(rankingService.getRankingHistory(entityType, entityId, days));
    }
}
