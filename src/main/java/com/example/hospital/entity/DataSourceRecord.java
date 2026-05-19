package com.example.hospital.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("t_data_source_record")
public class DataSourceRecord {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String sourceType;
    private LocalDateTime executedAt;
    private String status;
    private Integer recordCount;
    private String errorMsg;
    private Long durationMs;
    @TableField(insertStrategy = FieldStrategy.NEVER)
    private LocalDateTime createdAt;
}
