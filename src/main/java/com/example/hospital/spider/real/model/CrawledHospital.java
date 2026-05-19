package com.example.hospital.spider.real.model;

import lombok.Data;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 爬取到的医院排名数据中间模型
 */
@Data
public class CrawledHospital {
    /** 爬取到的医院全名 */
    private String name;
    /** 全国排名 */
    private Integer nationalRank;
    /** 声誉得分 */
    private BigDecimal reputationScore;
    /** 科研得分 */
    private BigDecimal researchScore;
    /** 综合得分 */
    private BigDecimal totalScore;
    /** 各专科评分 */
    private List<CrawledDepartmentScore> departmentScores = new ArrayList<>();
}
