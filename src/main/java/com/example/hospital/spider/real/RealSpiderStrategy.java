package com.example.hospital.spider.real;

import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.example.hospital.entity.Hospital;
import com.example.hospital.entity.HospitalDepartment;
import com.example.hospital.mapper.HospitalDepartmentMapper;
import com.example.hospital.mapper.HospitalMapper;
import com.example.hospital.spider.SpiderStrategy;
import com.example.hospital.spider.real.model.CrawledHospital;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 真实爬虫实现：从复旦医院排行榜数据源爬取真实数据
 * 只在 spider.type=real 时激活
 *
 * 数据来源：复旦版中国医院排行榜（每年 11 月发布）
 * 2023年起改为等级制（A++++ ~ A），本策略将等级映射为数值评分
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "spider.type", havingValue = "real")
public class RealSpiderStrategy implements SpiderStrategy {

    private final HospitalMapper hospitalMapper;
    private final HospitalDepartmentMapper hospitalDepartmentMapper;
    private final FudanRankingParser parser;
    private final HospitalNameMatcher hospitalNameMatcher;
    private final SpiderProperties spiderProperties;

    private volatile LocalDateTime lastSuccessfulCrawl;

    @Override
    public String getSourceType() {
        return "CRAWLER";
    }

    @Override
    @Transactional
    public int fetchLatestData() {
        int count = 0;
        log.info("真实爬虫数据刷新开始...");

        try {
            String url = spiderProperties.getBaseUrl();
            String html = parser.fetchPageAsString(url);
            List<CrawledHospital> crawledHospitals = parser.parseHospitalRanking(html);

            if (crawledHospitals.isEmpty()) {
                log.warn("爬虫未获取到任何医院排名数据，跳过更新");
                return 0;
            }

            log.info("共爬取到 {} 家医院（全国）", crawledHospitals.size());
            int matchedBeijing = 0;

            for (CrawledHospital crawled : crawledHospitals) {
                Hospital matched = hospitalNameMatcher.match(crawled.getName());
                if (matched == null) {
                    continue; // 非北京目标医院，跳过
                }
                matchedBeijing++;

                // 将爬取到的等级评分映射到各科室
                if (crawled.getReputationScore() != null) {
                    int deptCount = updateDepartmentScores(
                            matched.getId(), crawled.getReputationScore());
                    count += deptCount;
                }

                log.info("已更新医院: {} → 等级评分: {}",
                        matched.getName(), crawled.getReputationScore());
            }

            log.info("真实爬虫数据刷新完成: 全国{}家, 匹配北京{}家, 更新{}条科室评分",
                    crawledHospitals.size(), matchedBeijing, count);
            lastSuccessfulCrawl = LocalDateTime.now();

        } catch (Exception e) {
            log.error("真实爬虫数据刷新失败: {}", e.getMessage(), e);
            throw new RuntimeException("爬虫数据获取失败", e);
        }

        return count;
    }

    /**
     * 将医院等级评分按比例分配到各科室
     * 策略：保留各科室相对强弱关系，整体向真实评分靠拢
     */
    private int updateDepartmentScores(Long hospitalId, BigDecimal reputationScore) {
        List<HospitalDepartment> depts = hospitalDepartmentMapper.selectList(null);
        depts = depts.stream()
                .filter(d -> d.getHospitalId().equals(hospitalId))
                .toList();

        if (depts.isEmpty()) return 0;

        BigDecimal avgCurrent = depts.stream()
                .map(HospitalDepartment::getRatingScore)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(depts.size()), 2, RoundingMode.HALF_UP);

        // 60%向真实评分靠拢，40%保留原有相对差异
        BigDecimal blend = BigDecimal.valueOf(0.6);
        int count = 0;

        for (HospitalDepartment hd : depts) {
            BigDecimal current = hd.getRatingScore();
            BigDecimal ratio = current.divide(
                    avgCurrent.compareTo(BigDecimal.ZERO) > 0 ? avgCurrent : BigDecimal.ONE,
                    4, RoundingMode.HALF_UP);
            BigDecimal target = reputationScore.multiply(ratio);
            BigDecimal newScore = current.multiply(BigDecimal.ONE.subtract(blend))
                    .add(target.multiply(blend))
                    .setScale(2, RoundingMode.HALF_UP);

            if (newScore.compareTo(BigDecimal.valueOf(100)) > 0) newScore = BigDecimal.valueOf(100);
            if (newScore.compareTo(BigDecimal.valueOf(60)) < 0) newScore = BigDecimal.valueOf(60);

            hospitalDepartmentMapper.update(null,
                    new UpdateWrapper<HospitalDepartment>()
                            .eq("id", hd.getId())
                            .set("rating_score", newScore));
            count++;
        }
        return count;
    }
}
