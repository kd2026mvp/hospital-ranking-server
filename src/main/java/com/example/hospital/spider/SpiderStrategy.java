package com.example.hospital.spider;

/**
 * 爬虫策略接口，支持 Mock 和真实爬虫两种实现
 */
public interface SpiderStrategy {

    /**
     * 拉取最新数据并更新数据库中的评分
     * @return 更新的记录数
     */
    int fetchLatestData();

    /**
     * 返回数据源类型标识，用于记录到 t_data_source_record.source_type
     */
    default String getSourceType() {
        return "UNKNOWN";
    }
}
