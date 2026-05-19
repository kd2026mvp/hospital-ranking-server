package com.example.hospital.service;

import com.example.hospital.dto.DepartmentRankDTO;
import com.example.hospital.dto.DoctorRankDTO;
import com.example.hospital.dto.HospitalRankDTO;
import com.example.hospital.entity.RankingHistory;

import java.util.List;

public interface RankingService {

    /** 计算所有排名（医院综合排名、科室排名、医生排名、最强科室标记、快照） */
    void calculateAllRankings();

    /** 获取医院综合排名 */
    List<HospitalRankDTO> getHospitalRanking(String type, int topN);

    /** 获取科室排名（指定科室在各医院的排名） */
    List<DepartmentRankDTO> getDepartmentRanking(Long departmentId);

    /** 获取医生排名 */
    List<DoctorRankDTO> getDoctorRanking(Long hospitalId, Long departmentId, int topN);

    /** 获取排名历史 */
    List<RankingHistory> getRankingHistory(String entityType, Long entityId, int days);
}
