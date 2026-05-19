package com.example.hospital.service.impl;

import com.example.hospital.entity.DataSourceRecord;
import com.example.hospital.mapper.DataSourceRecordMapper;
import com.example.hospital.service.DataRefreshService;
import com.example.hospital.service.RankingService;
import com.example.hospital.spider.SpiderStrategy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class DataRefreshServiceImpl implements DataRefreshService {

    private final SpiderStrategy spiderStrategy;
    private final RankingService rankingService;
    private final DataSourceRecordMapper recordMapper;

    @Override
    @Async
    public void refresh() {
        long start = System.currentTimeMillis();
        DataSourceRecord record = new DataSourceRecord();
        record.setSourceType(spiderStrategy.getSourceType());
        record.setExecutedAt(LocalDateTime.now());
        record.setStatus("RUNNING");
        recordMapper.insert(record);

        try {
            int count = spiderStrategy.fetchLatestData();
            rankingService.calculateAllRankings();

            long duration = System.currentTimeMillis() - start;
            record.setStatus("SUCCESS");
            record.setRecordCount(count);
            record.setDurationMs(duration);
            recordMapper.updateById(record);

            log.info("数据刷新成功, 更新 {} 条记录, 耗时 {}ms", count, duration);
        } catch (Exception e) {
            log.error("数据刷新失败", e);
            long duration = System.currentTimeMillis() - start;
            record.setStatus("FAIL");
            record.setErrorMsg(e.getMessage());
            record.setDurationMs(duration);
            recordMapper.updateById(record);
        }
    }
}
