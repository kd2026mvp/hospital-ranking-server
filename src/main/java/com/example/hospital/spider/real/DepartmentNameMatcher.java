package com.example.hospital.spider.real;

import com.example.hospital.entity.Department;
import com.example.hospital.mapper.DepartmentMapper;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 科室名称匹配器：将复旦专科名映射到数据库中的科室名
 * 复旦排名使用 ~40 个专科名，本系统有 25 个科室，需要做名称映射
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DepartmentNameMatcher {

    private final DepartmentMapper departmentMapper;
    private final Map<String, String> specialtyToDept = new LinkedHashMap<>();

    @PostConstruct
    void init() {
        // 复旦专科名 → 数据库科室名
        specialtyToDept.put("心血管病学", "心血管内科");
        specialtyToDept.put("呼吸病学", "呼吸内科");
        specialtyToDept.put("消化病学", "消化内科");
        specialtyToDept.put("神经病学", "神经内科");
        specialtyToDept.put("内分泌学", "内分泌科");
        specialtyToDept.put("风湿病学与自体免疫病学", "风湿免疫科");
        specialtyToDept.put("肾脏病学", "肾脏内科");
        specialtyToDept.put("血液病学", "血液科");
        specialtyToDept.put("传染病学", "感染科");
        specialtyToDept.put("普通外科学", "普通外科");
        specialtyToDept.put("骨外科学", "骨科");
        specialtyToDept.put("泌尿外科学", "泌尿外科");
        specialtyToDept.put("神经外科学", "神经外科");
        specialtyToDept.put("心血管外科学", "心脏外科");
        specialtyToDept.put("胸外科学", "胸外科");
        specialtyToDept.put("整形外科学", "整形外科");
        specialtyToDept.put("妇产科学", "妇产科");
        specialtyToDept.put("儿科学", "儿科");
        specialtyToDept.put("眼科学", "眼科");
        specialtyToDept.put("耳鼻咽喉科学", "耳鼻喉科");
        specialtyToDept.put("口腔医学", "口腔科");
        specialtyToDept.put("皮肤病学", "皮肤科");
        specialtyToDept.put("肿瘤学", "肿瘤科");
        specialtyToDept.put("中医病学", "中医科");
        specialtyToDept.put("急诊医学", "急诊科");
        specialtyToDept.put("康复医学", "康复医学科");
        specialtyToDept.put("老年医学", "老年医学科");
        specialtyToDept.put("麻醉学", "麻醉科");
        specialtyToDept.put("放射学", "放射科");
    }

    /**
     * 将爬取到的专科名匹配到数据库科室
     * @return 匹配到的 Department，失败返回 null
     */
    public Department match(String specialtyName) {
        if (specialtyName == null || specialtyName.isBlank()) return null;
        String name = specialtyName.trim();

        // 1. 映射表精确匹配
        String mapped = specialtyToDept.get(name);
        if (mapped != null) {
            Department d = findByDeptName(mapped);
            if (d != null) return d;
        }

        // 2. 映射表键的部分匹配
        for (Map.Entry<String, String> entry : specialtyToDept.entrySet()) {
            if (name.contains(entry.getKey()) || entry.getKey().contains(name)) {
                Department d = findByDeptName(entry.getValue());
                if (d != null) return d;
            }
        }

        // 3. 直接匹配数据库科室名
        Department d = findByDeptName(name);
        if (d != null) return d;

        // 4. 关键字部分匹配回退
        List<Department> all = departmentMapper.selectList(null);
        for (Department dept : all) {
            if (dept.getName().contains(name) || name.contains(dept.getName())) {
                log.info("科室关键字匹配: '{}' -> '{}'", name, dept.getName());
                return dept;
            }
        }

        log.warn("未匹配到科室的爬取名: '{}'", name);
        return null;
    }

    private Department findByDeptName(String name) {
        List<Department> all = departmentMapper.selectList(null);
        return all.stream()
                .filter(d -> d.getName().equals(name))
                .findFirst().orElse(null);
    }
}
