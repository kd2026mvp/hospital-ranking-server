package com.example.hospital.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("t_ranking_history")
public class RankingHistory {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String entityType;
    private Long entityId;
    private Long subEntityId;
    private BigDecimal score;
    @TableField("`rank`")
    private Integer rank;
    private LocalDateTime rankingDate;
    @TableField(insertStrategy = FieldStrategy.NEVER)
    private LocalDateTime createdAt;
}
