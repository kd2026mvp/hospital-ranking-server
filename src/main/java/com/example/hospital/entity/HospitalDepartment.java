package com.example.hospital.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("t_hospital_department")
public class HospitalDepartment {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long hospitalId;
    private Long departmentId;
    private BigDecimal ratingScore;
    private Integer bedCount;
    private Integer dailyOutpatient;
    private Integer isStrongest;
    private Integer rankInHospital;
    private Integer rankInBeijing;
    @TableField(insertStrategy = FieldStrategy.NEVER)
    private LocalDateTime createdAt;
    @TableField(insertStrategy = FieldStrategy.NEVER, updateStrategy = FieldStrategy.NEVER)
    private LocalDateTime updatedAt;
}
