package com.example.hospital.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class DepartmentRankDTO {
    private Long hospitalId;
    private String hospitalName;
    private Long departmentId;
    private String departmentName;
    private BigDecimal ratingScore;
    private Integer rankInBeijing;
    private Integer isStrongest;
}
