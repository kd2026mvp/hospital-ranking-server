package com.example.hospital.dto.query;

import lombok.Data;

@Data
public class HospitalQuery {
    private String name;
    private String type;
    private String sortBy = "ratingScore";
    private String sortOrder = "desc";
}
