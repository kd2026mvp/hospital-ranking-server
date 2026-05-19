package com.example.hospital.dto.query;

import lombok.Data;

@Data
public class RankingQuery {
    private Long departmentId;
    private Long hospitalId;
    private String keyword;
}
