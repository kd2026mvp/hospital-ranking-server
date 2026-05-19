package com.example.hospital.spider.mock;

import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.example.hospital.entity.HospitalDepartment;
import com.example.hospital.entity.Doctor;
import com.example.hospital.mapper.HospitalDepartmentMapper;
import com.example.hospital.mapper.DoctorMapper;
import com.example.hospital.spider.SpiderStrategy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Random;

/**
 * Mock 爬虫实现：随机微调评分（±3 分），模拟数据波动
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "spider.type", havingValue = "mock", matchIfMissing = true)
public class MockSpiderStrategy implements SpiderStrategy {

    private final HospitalDepartmentMapper hospitalDepartmentMapper;
    private final DoctorMapper doctorMapper;
    private final Random random = new Random();

    @Override
    public String getSourceType() {
        return "MOCK";
    }

    @Override
    public int fetchLatestData() {
        int count = 0;
        log.info("Mock 数据刷新开始...");

        // 随机微调科室评分
        List<HospitalDepartment> hdList = hospitalDepartmentMapper.selectList(null);
        for (HospitalDepartment hd : hdList) {
            BigDecimal adjustment = BigDecimal.valueOf(random.nextDouble() * 6 - 3)
                    .setScale(2, RoundingMode.HALF_UP);
            BigDecimal newScore = hd.getRatingScore().add(adjustment);
            if (newScore.compareTo(BigDecimal.valueOf(100)) > 0) newScore = BigDecimal.valueOf(100);
            if (newScore.compareTo(BigDecimal.valueOf(60)) < 0) newScore = BigDecimal.valueOf(60);

            hospitalDepartmentMapper.update(null,
                    new UpdateWrapper<HospitalDepartment>()
                            .eq("id", hd.getId())
                            .set("rating_score", newScore));
            count++;
        }

        // 随机微调医生评分
        List<Doctor> doctors = doctorMapper.selectList(null);
        for (Doctor doc : doctors) {
            BigDecimal adjustment = BigDecimal.valueOf(random.nextDouble() * 6 - 3)
                    .setScale(2, RoundingMode.HALF_UP);
            BigDecimal newScore = doc.getRatingScore().add(adjustment);
            if (newScore.compareTo(BigDecimal.valueOf(100)) > 0) newScore = BigDecimal.valueOf(100);
            if (newScore.compareTo(BigDecimal.valueOf(60)) < 0) newScore = BigDecimal.valueOf(60);

            doctorMapper.update(null,
                    new UpdateWrapper<Doctor>()
                            .eq("id", doc.getId())
                            .set("rating_score", newScore));
            count++;
        }

        log.info("Mock 数据刷新完成，更新 {} 条记录", count);
        return count;
    }
}
