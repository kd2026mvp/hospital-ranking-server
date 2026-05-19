package com.example.hospital.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class DoctorRankDTO {
    private Long id;
    private String name;
    private String title;
    private String specialty;
    private String hospitalName;
    private String departmentName;
    private BigDecimal ratingScore;
    private Integer patientCount;
    private Integer experienceYears;
}
