package com.example.hospital.dto.query;

import lombok.Data;

@Data
public class DoctorQuery {
    private Long hospitalId;
    private Long departmentId;
    private String title;
    private String sortBy = "ratingScore";
    private String sortOrder = "desc";
}
