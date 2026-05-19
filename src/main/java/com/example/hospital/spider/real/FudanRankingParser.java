package com.example.hospital.spider.real;

import com.example.hospital.spider.real.model.CrawledHospital;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 复旦医院排行榜解析器
 * 解析 Discuz 论坛打印视图中的文本格式排名数据
 *
 * 数据格式示例：
 *   1.A++++医院
 *   中国人民解放军总医院
 *   中国医学科学院北京协和医院
 *   ...
 *   2.A+++医院
 *   中日友好医院
 *   ...
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class FudanRankingParser {

    private final SpiderProperties spiderProperties;

    /** 等级到数值评分的映射 */
    private static final Map<String, BigDecimal> GRADE_SCORE_MAP = new LinkedHashMap<>();
    static {
        GRADE_SCORE_MAP.put("A\\+\\+\\+\\+", BigDecimal.valueOf(96));
        GRADE_SCORE_MAP.put("A\\+\\+\\+",    BigDecimal.valueOf(89));
        GRADE_SCORE_MAP.put("A\\+\\+",       BigDecimal.valueOf(83));
        GRADE_SCORE_MAP.put("A\\+",          BigDecimal.valueOf(76));
        GRADE_SCORE_MAP.put("A(?!\\+)",      BigDecimal.valueOf(68));
    }

    // 匹配等级标题行: "1.A++++医院" 或 "A++医院"
    private static final Pattern GRADE_PATTERN =
            Pattern.compile("\\d*\\.?\\s*(A[+]+)医院|^(A[+]+)医院", Pattern.MULTILINE);

    // 非医院名行（过滤用）
    private static final Set<String> SKIP_LINES = Set.of(
            "中医启疾光网", "作者:", "标题:", "时间:", "最新版中国医院排行发布",
            "2023中国医院排行榜(复旦版)", "同一级别不分先后，以行政编码和笔画为序",
            "复旦版《2023年度中国医院综合排行榜》",
            "中国医院排行榜-健康界");

    /**
     * 解析纯文本/HTML 中的复旦排名数据
     * 支持两种格式：
     * 1. Discuz 打印视图文本格式（主要）
     * 2. 传统 HTML 表格格式（回退）
     */
    public List<CrawledHospital> parseHospitalRanking(String html) {
        // 先尝试文本格式
        String text = stripHtml(html);
        List<CrawledHospital> results = parseTextFormat(text);

        if (results.isEmpty()) {
            log.info("文本格式未解析到数据，尝试 HTML 表格格式");
            results = parseHtmlTableFormat(html);
        }

        log.info("解析到 {} 家医院的排名数据", results.size());
        return results;
    }

    /**
     * 解析 Discuz 打印视图文本格式
     */
    private List<CrawledHospital> parseTextFormat(String text) {
        List<CrawledHospital> results = new ArrayList<>();
        String currentGrade = null;

        String[] lines = text.split("\\n");
        for (String rawLine : lines) {
            String line = rawLine.trim();
            if (line.isEmpty() || line.length() < 2) continue;

            // 跳过噪音行
            if (shouldSkipLine(line)) continue;

            // 检查是否是等级标题行
            String grade = detectGrade(line);
            if (grade != null) {
                currentGrade = grade;
                continue;
            }

            // 如果当前在某个等级块中，且是医院名
            if (currentGrade != null && isHospitalName(line)) {
                BigDecimal score = gradeToScore(currentGrade);
                CrawledHospital hospital = new CrawledHospital();
                hospital.setName(line);
                hospital.setReputationScore(score);
                hospital.setTotalScore(score);
                results.add(hospital);
            }
        }

        return results;
    }

    /**
     * 解析传统 HTML 表格格式（回退方案）
     */
    private List<CrawledHospital> parseHtmlTableFormat(String html) {
        List<CrawledHospital> results = new ArrayList<>();
        Document doc = Jsoup.parse(html);
        var tables = doc.select("table.rank-table, table.table, table");
        if (tables.isEmpty()) return results;

        var rows = tables.first().select("tr");
        boolean headerSkipped = false;

        for (var row : rows) {
            var cells = row.select("td, th");
            if (cells.size() < 3) continue;
            if (!headerSkipped) { headerSkipped = true; continue; }

            try {
                String rankText = cells.get(0).text().trim();
                if (!rankText.matches("\\d+")) continue;

                CrawledHospital hospital = new CrawledHospital();
                hospital.setNationalRank(Integer.parseInt(rankText));
                hospital.setName(cells.get(1).text().trim());
                if (cells.size() >= 5) {
                    hospital.setReputationScore(parseScore(cells.get(2).text()));
                    hospital.setResearchScore(parseScore(cells.get(3).text()));
                    hospital.setTotalScore(parseScore(cells.get(4).text()));
                }
                results.add(hospital);
            } catch (Exception e) {
                log.debug("跳过无法解析的表格行");
            }
        }
        return results;
    }

    /**
     * 从 URL 获取页面内容
     */
    public String fetchPageAsString(String url) throws Exception {
        log.info("获取页面: {}", url);

        long baseDelay = spiderProperties.getRequestDelay();
        long jitter = (long) (Math.random() * 1000);
        Thread.sleep(baseDelay + jitter);

        Document doc = Jsoup.connect(url)
                .userAgent(spiderProperties.getUserAgent())
                .timeout(spiderProperties.getConnectTimeout())
                .header("Accept", "text/html,application/xhtml+xml")
                .header("Accept-Language", "zh-CN,zh;q=0.9,en;q=0.8")
                .get();
        return doc.html();
    }

    /** 去除 HTML 标签，得到纯文本（保留 br 为换行符） */
    private String stripHtml(String html) {
        // br 标签转为换行符
        String text = html.replaceAll("(?i)<br\\s*/?>", "\n");
        // 移除 script/style 块
        text = text.replaceAll("(?is)<script[^>]*>.*?</script>", "");
        text = text.replaceAll("(?is)<style[^>]*>.*?</style>", "");
        // 移除其余 HTML 标签
        text = text.replaceAll("<[^>]+>", "");
        // 解码 HTML 实体
        text = text.replace("&nbsp;", " ")
                   .replace("&amp;", "&")
                   .replace("&lt;", "<")
                   .replace("&gt;", ">");
        return text;
    }

    /** 检测当前行是否为等级标题，返回等级标识符 */
    private String detectGrade(String line) {
        for (String gradePattern : GRADE_SCORE_MAP.keySet()) {
            if (line.matches(".*" + gradePattern + ".*")) {
                // 提取实际的等级字符串
                Matcher m = Pattern.compile("(A[+]+)").matcher(line);
                if (m.find()) return m.group(1);
            }
        }
        return null;
    }

    /** 等级 → 评分 */
    private BigDecimal gradeToScore(String grade) {
        return GRADE_SCORE_MAP.entrySet().stream()
                .filter(e -> Pattern.compile(e.getKey()).matcher(grade).matches())
                .map(Map.Entry::getValue)
                .findFirst()
                .orElse(BigDecimal.valueOf(70));
    }

    /** 判断是否可能是医院名 */
    private boolean isHospitalName(String line) {
        if (line.length() < 2 || line.length() > 60) return false;
        // 医院名通常包含"医院"
        return line.contains("医院");
    }

    /** 跳过明显的非数据行 */
    private boolean shouldSkipLine(String line) {
        if (line.startsWith("var ") || line.contains("=") || line.startsWith("&")) return true;
        for (String skip : SKIP_LINES) {
            if (line.contains(skip)) return true;
        }
        return false;
    }

    private BigDecimal parseScore(String text) {
        if (text == null || text.isBlank()) return BigDecimal.ZERO;
        String cleaned = text.replaceAll("[^0-9.]", "");
        if (cleaned.isEmpty()) return BigDecimal.ZERO;
        try {
            return new BigDecimal(cleaned);
        } catch (NumberFormatException e) {
            return BigDecimal.ZERO;
        }
    }
}
