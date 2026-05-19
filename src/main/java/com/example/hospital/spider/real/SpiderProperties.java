package com.example.hospital.spider.real;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 爬虫配置属性，前缀 spider
 */
@Data
@Component
@ConfigurationProperties(prefix = "spider")
public class SpiderProperties {
    /** 排名网站基础 URL */
    private String baseUrl = "https://rank.cn-healthcare.com";
    /** 请求间隔（毫秒），反爬虫 */
    private long requestDelay = 3000;
    /** User-Agent 请求头 */
    private String userAgent =
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36";
    /** HTTP 连接超时（毫秒） */
    private int connectTimeout = 10000;
    /** 数据源未变化时跳过爬取 */
    private boolean skipIfUnchanged = true;
    /** 医院名模糊匹配的最大 Levenshtein 编辑距离 */
    private int nameMatchThreshold = 3;
    /** 手动医院名称别名映射 */
    private List<HospitalAlias> hospitalAliases = new ArrayList<>();

    @Data
    public static class HospitalAlias {
        private String crawledName;
        private String dbShortName;
    }
}
