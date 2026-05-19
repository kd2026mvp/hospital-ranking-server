package com.example.hospital.spider.real.model;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 爬取到的科室评分数据中间模型
 */
@Data
public class CrawledDepartmentScore {
    /** 爬取到的专科名称（可能是复旦专科名） */
    private String specialtyName;
    /** 声誉得分 */
    private BigDecimal reputationScore;
    /** 该专科的排名 */
    private Integer specialtyRank;
}
