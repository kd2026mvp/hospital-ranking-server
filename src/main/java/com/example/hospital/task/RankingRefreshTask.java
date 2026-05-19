package com.example.hospital.task;

import com.example.hospital.service.DataRefreshService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 每小时整点执行的排名刷新定时任务
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RankingRefreshTask {

    private final DataRefreshService dataRefreshService;

    @Scheduled(cron = "0 0 * * * ?")
    public void refreshHourly() {
        log.info("定时排名刷新任务触发");
        dataRefreshService.refresh();
    }
}
