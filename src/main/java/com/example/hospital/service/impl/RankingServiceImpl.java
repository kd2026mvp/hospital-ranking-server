package com.example.hospital.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.example.hospital.dto.*;
import com.example.hospital.entity.*;
import com.example.hospital.mapper.*;
import com.example.hospital.service.RankingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class RankingServiceImpl implements RankingService {

    private final HospitalMapper hospitalMapper;
    private final DepartmentMapper departmentMapper;
    private final DoctorMapper doctorMapper;
    private final HospitalDepartmentMapper hdMapper;
    private final RankingHistoryMapper historyMapper;

    @Value("${ranking.strongest-threshold:90}")
    private int strongestThreshold;

    @Value("${ranking.strongest-top-n:5}")
    private int strongestTopN;

    @Override
    @Transactional
    public void calculateAllRankings() {
        log.info("开始计算所有排名...");
        LocalDateTime now = LocalDateTime.now();

        // 1. 计算医院综合排名（该医院所有科室评分的加权平均）
        List<Hospital> hospitals = hospitalMapper.selectList(null);
        for (Hospital h : hospitals) {
            BigDecimal avgScore = hdMapper.avgScoreByHospital(h.getId());
            if (avgScore != null) {
                h.setRatingScore(avgScore.setScale(2, RoundingMode.HALF_UP));
            }
        }
        hospitals.sort(Comparator.comparing(Hospital::getRatingScore,
                Comparator.nullsLast(Comparator.naturalOrder())).reversed());
        for (int i = 0; i < hospitals.size(); i++) {
            Hospital h = hospitals.get(i);
            h.setRankBeijing(i + 1);
            hospitalMapper.updateById(h);

            // 快照
            RankingHistory snapshot = new RankingHistory();
            snapshot.setEntityType("HOSPITAL");
            snapshot.setEntityId(h.getId());
            snapshot.setScore(h.getRatingScore());
            snapshot.setRank(i + 1);
            snapshot.setRankingDate(now);
            historyMapper.insert(snapshot);
        }

        // 2. 科室维度排名（每个科室在各医院的排名）
        List<Department> depts = departmentMapper.selectList(null);
        for (Department dept : depts) {
            List<HospitalDepartment> list = hdMapper.selectList(
                    new LambdaQueryWrapper<HospitalDepartment>()
                            .eq(HospitalDepartment::getDepartmentId, dept.getId())
                            .orderByDesc(HospitalDepartment::getRatingScore));
            for (int i = 0; i < list.size(); i++) {
                HospitalDepartment hd = list.get(i);
                hd.setRankInBeijing(i + 1);
                hdMapper.updateById(hd);

                RankingHistory snapshot = new RankingHistory();
                snapshot.setEntityType("DEPARTMENT");
                snapshot.setEntityId(dept.getId());
                snapshot.setSubEntityId(hd.getHospitalId());
                snapshot.setScore(hd.getRatingScore());
                snapshot.setRank(i + 1);
                snapshot.setRankingDate(now);
                historyMapper.insert(snapshot);
            }
        }

        // 3. 标记最强科室
        hdMapper.resetStrongest();
        // 评分 >= 阈值
        hdMapper.markStrongest(strongestThreshold);
        // 每个科室全市 Top N
        for (Department dept : depts) {
            List<HospitalDepartment> topN = hdMapper.selectList(
                    new LambdaQueryWrapper<HospitalDepartment>()
                            .eq(HospitalDepartment::getDepartmentId, dept.getId())
                            .orderByDesc(HospitalDepartment::getRatingScore)
                            .last("LIMIT " + strongestTopN));
            for (HospitalDepartment hd : topN) {
                hd.setIsStrongest(1);
                hdMapper.updateById(hd);
            }
        }

        // 4. 医生排名快照
        List<Doctor> doctors = doctorMapper.selectList(
                new LambdaQueryWrapper<Doctor>().orderByDesc(Doctor::getRatingScore));
        for (int i = 0; i < doctors.size(); i++) {
            Doctor d = doctors.get(i);
            RankingHistory snapshot = new RankingHistory();
            snapshot.setEntityType("DOCTOR");
            snapshot.setEntityId(d.getId());
            snapshot.setSubEntityId(d.getDepartmentId());
            snapshot.setScore(d.getRatingScore());
            snapshot.setRank(i + 1);
            snapshot.setRankingDate(now);
            historyMapper.insert(snapshot);
        }

        log.info("排名计算完成: {} 家医院, {} 个科室, {} 位医生",
                hospitals.size(), depts.size(), doctors.size());
    }

    @Override
    public List<HospitalRankDTO> getHospitalRanking(String type, int topN) {
        LambdaQueryWrapper<Hospital> wrapper = new LambdaQueryWrapper<Hospital>()
                .eq(type != null && !type.isEmpty(), Hospital::getType, type)
                .orderByDesc(Hospital::getRatingScore)
                .last(topN > 0 ? "LIMIT " + topN : "");

        return hospitalMapper.selectList(wrapper).stream().map(h -> {
            HospitalRankDTO dto = new HospitalRankDTO();
            dto.setId(h.getId());
            dto.setName(h.getName());
            dto.setShortName(h.getShortName());
            dto.setType(h.getType());
            dto.setLevel(h.getLevel());
            dto.setRatingScore(h.getRatingScore());
            dto.setRankBeijing(h.getRankBeijing());
            dto.setRankNational(h.getRankNational());

            // 统计最强科室数量
            Long strongCount = hdMapper.selectCount(
                    new LambdaQueryWrapper<HospitalDepartment>()
                            .eq(HospitalDepartment::getHospitalId, h.getId())
                            .eq(HospitalDepartment::getIsStrongest, 1));
            dto.setStrongDeptCount(strongCount.intValue());
            return dto;
        }).collect(Collectors.toList());
    }

    @Override
    public List<DepartmentRankDTO> getDepartmentRanking(Long departmentId) {
        List<HospitalDepartment> list = hdMapper.selectList(
                new LambdaQueryWrapper<HospitalDepartment>()
                        .eq(HospitalDepartment::getDepartmentId, departmentId)
                        .orderByDesc(HospitalDepartment::getRatingScore));

        return list.stream().map(hd -> {
            DepartmentRankDTO dto = new DepartmentRankDTO();
            dto.setHospitalId(hd.getHospitalId());
            Hospital hospital = hospitalMapper.selectById(hd.getHospitalId());
            dto.setHospitalName(hospital != null ? hospital.getName() : "未知");
            dto.setDepartmentId(hd.getDepartmentId());
            Department dept = departmentMapper.selectById(hd.getDepartmentId());
            dto.setDepartmentName(dept != null ? dept.getName() : "未知");
            dto.setRatingScore(hd.getRatingScore());
            dto.setRankInBeijing(hd.getRankInBeijing());
            dto.setIsStrongest(hd.getIsStrongest());
            return dto;
        }).collect(Collectors.toList());
    }

    @Override
    public List<DoctorRankDTO> getDoctorRanking(Long hospitalId, Long departmentId, int topN) {
        LambdaQueryWrapper<Doctor> wrapper = new LambdaQueryWrapper<Doctor>()
                .eq(hospitalId != null, Doctor::getHospitalId, hospitalId)
                .eq(departmentId != null, Doctor::getDepartmentId, departmentId)
                .orderByDesc(Doctor::getRatingScore)
                .last(topN > 0 ? "LIMIT " + topN : "");

        return doctorMapper.selectList(wrapper).stream().map(d -> {
            DoctorRankDTO dto = new DoctorRankDTO();
            dto.setId(d.getId());
            dto.setName(d.getName());
            dto.setTitle(d.getTitle());
            dto.setSpecialty(d.getSpecialty());
            Hospital hospital = hospitalMapper.selectById(d.getHospitalId());
            dto.setHospitalName(hospital != null ? hospital.getName() : "未知");
            Department dept = departmentMapper.selectById(d.getDepartmentId());
            dto.setDepartmentName(dept != null ? dept.getName() : "未知");
            dto.setRatingScore(d.getRatingScore());
            dto.setPatientCount(d.getPatientCount());
            dto.setExperienceYears(d.getExperienceYears());
            return dto;
        }).collect(Collectors.toList());
    }

    @Override
    public List<RankingHistory> getRankingHistory(String entityType, Long entityId, int days) {
        return historyMapper.findHistory(entityType, entityId, days);
    }
}
