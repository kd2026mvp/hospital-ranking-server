package com.example.hospital.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("t_hospital")
public class Hospital {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String shortName;
    private String address;
    private String phone;
    private String website;
    private String description;
    private String level;
    private String type;
    private Integer establishedYear;
    private BigDecimal ratingScore;
    private Integer rankNational;
    private Integer rankBeijing;
    private String imgUrl;
    @TableField(insertStrategy = FieldStrategy.NEVER)
    private LocalDateTime createdAt;
    @TableField(insertStrategy = FieldStrategy.NEVER, updateStrategy = FieldStrategy.NEVER)
    private LocalDateTime updatedAt;
    @TableLogic
    private Integer deleted;
}
