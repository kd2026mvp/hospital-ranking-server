package com.example.hospital.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class HospitalRankDTO {
    private Long id;
    private String name;
    private String shortName;
    private String type;
    private String level;
    private BigDecimal ratingScore;
    private Integer rankBeijing;
    private Integer rankNational;
    private Integer strongDeptCount;
}
