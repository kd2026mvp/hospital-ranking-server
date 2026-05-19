package com.example.hospital.dto;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class DashboardDTO {
    private long hospitalCount;
    private long departmentCount;
    private long doctorCount;
    private LocalDateTime lastUpdateTime;
    private List<HospitalRankDTO> topHospitals;
}
