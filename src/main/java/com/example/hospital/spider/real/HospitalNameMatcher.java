package com.example.hospital.spider.real;

import com.example.hospital.entity.Hospital;
import com.example.hospital.mapper.HospitalMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 医院名称匹配器：将爬取到的医院名称匹配到数据库记录
 * 三层策略：别名映射 → 全称/短名精确匹配 → Levenshtein 模糊匹配
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class HospitalNameMatcher {

    private final HospitalMapper hospitalMapper;
    private final SpiderProperties spiderProperties;

    /**
     * 将爬取到的医院名匹配到数据库中的医院记录
     * @return 匹配到的 Hospital，失败返回 null
     */
    public Hospital match(String crawledName) {
        if (crawledName == null || crawledName.isBlank()) return null;
        String name = crawledName.trim();

        // 1. 手动别名映射（配置驱动，优先级最高）
        for (SpiderProperties.HospitalAlias alias : spiderProperties.getHospitalAliases()) {
            if (name.contains(alias.getCrawledName())
                    || alias.getCrawledName().contains(name)) {
                Hospital h = findByShortName(alias.getDbShortName());
                if (h != null) {
                    log.info("别名匹配: '{}' -> '{}'", name, h.getName());
                    return h;
                }
            }
        }

        // 2. 全名精确匹配
        Hospital h = findByFullName(name);
        if (h != null) {
            log.info("全名匹配: '{}' -> '{}'", name, h.getName());
            return h;
        }

        // 3. 短名精确匹配
        h = findByShortName(name);
        if (h != null) {
            log.info("短名匹配: '{}' -> '{}'", name, h.getName());
            return h;
        }

        // 4. Levenshtein 模糊匹配
        h = fuzzyMatch(name);
        if (h != null) return h;

        log.warn("未匹配到医院的爬取名: '{}'", name);
        return null;
    }

    private Hospital findByFullName(String name) {
        List<Hospital> all = hospitalMapper.selectList(null);
        return all.stream()
                .filter(h -> h.getName().equals(name) || name.contains(h.getName()))
                .findFirst().orElse(null);
    }

    private Hospital findByShortName(String shortName) {
        List<Hospital> all = hospitalMapper.selectList(null);
        return all.stream()
                .filter(h -> h.getShortName() != null
                        && h.getShortName().equals(shortName))
                .findFirst().orElse(null);
    }

    private Hospital fuzzyMatch(String name) {
        List<Hospital> all = hospitalMapper.selectList(null);
        Hospital best = null;
        int bestDist = Integer.MAX_VALUE;

        for (Hospital h : all) {
            int dist = levenshtein(name, h.getName());
            if (dist < bestDist) { bestDist = dist; best = h; }
            if (h.getShortName() != null) {
                dist = levenshtein(name, h.getShortName());
                if (dist < bestDist) { bestDist = dist; best = h; }
            }
        }

        if (best != null && bestDist <= spiderProperties.getNameMatchThreshold()) {
            log.info("模糊匹配: '{}' -> '{}' (编辑距离={})", name, best.getName(), bestDist);
            return best;
        }
        return null;
    }

    /**
     * 计算两个字符串之间的 Levenshtein 编辑距离
     */
    private int levenshtein(String a, String b) {
        int[][] dp = new int[a.length() + 1][b.length() + 1];
        for (int i = 0; i <= a.length(); i++) dp[i][0] = i;
        for (int j = 0; j <= b.length(); j++) dp[0][j] = j;
        for (int i = 1; i <= a.length(); i++) {
            for (int j = 1; j <= b.length(); j++) {
                int cost = a.charAt(i - 1) == b.charAt(j - 1) ? 0 : 1;
                dp[i][j] = Math.min(
                        Math.min(dp[i - 1][j] + 1, dp[i][j - 1] + 1),
                        dp[i - 1][j - 1] + cost);
            }
        }
        return dp[a.length()][b.length()];
    }
}
