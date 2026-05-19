package com.example.hospital.mock;

import com.example.hospital.entity.*;
import com.example.hospital.mapper.*;
import com.example.hospital.service.RankingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.*;

/**
 * 应用首次启动时初始化 Mock 数据（仅在数据表为空时执行）
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class MockDataInitializer implements CommandLineRunner {

    private final HospitalMapper hospitalMapper;
    private final DepartmentMapper departmentMapper;
    private final DoctorMapper doctorMapper;
    private final HospitalDepartmentMapper hdMapper;
    private final RankingService rankingService;

    private final Random random = new Random();

    @Override
    public void run(String... args) {
        Long count = hospitalMapper.selectCount(null);
        if (count != null && count > 0) {
            log.info("数据库已有数据，跳过 Mock 数据初始化");
            return;
        }
        log.info("开始初始化 Mock 数据...");

        List<Hospital> hospitals = initHospitals();
        List<Department> departments = initDepartments();
        initHospitalDepartments(hospitals, departments);
        initDoctors(hospitals, departments);

        log.info("Mock 数据初始化完成，开始计算初始排名...");
        rankingService.calculateAllRankings();
        log.info("初始排名计算完成");
    }

    private List<Hospital> initHospitals() {
        List<Hospital> list = Arrays.asList(
                buildHospital("北京协和医院", "协和医院", "东城区东单帅府园1号",
                        "010-69156114", "综合", 1921, "国内综合实力顶尖，风湿免疫科、内分泌科全国第一"),
                buildHospital("中国人民解放军总医院", "301医院", "海淀区复兴路28号",
                        "010-66937114", "综合", 1953, "军队系统顶级医院，老年医学、骨科闻名"),
                buildHospital("北京大学第一医院", "北大医院", "西城区西什库大街8号",
                        "010-83572211", "综合", 1915, "泌尿外科、肾脏内科处于全国领先地位"),
                buildHospital("北京大学人民医院", "人民医院", "西城区西直门南大街11号",
                        "010-88326666", "综合", 1918, "血液科、胸外科实力雄厚"),
                buildHospital("北京积水潭医院", "积水潭", "西城区新街口东街31号",
                        "010-58516688", "专科", 1956, "骨科、烧伤科全国第一，脊柱外科闻名遐迩"),
                buildHospital("中国医学科学院阜外医院", "阜外医院", "西城区北礼士路167号",
                        "010-88398866", "专科", 1956, "心血管病专科医院，心脏外科、心内科全国第一"),
                buildHospital("首都医科大学附属北京同仁医院", "同仁医院", "东城区东交民巷1号",
                        "010-58269911", "综合", 1886, "眼科、耳鼻咽喉科全国顶尖"),
                buildHospital("首都医科大学附属北京天坛医院", "天坛医院", "丰台区南四环西路119号",
                        "010-59976611", "专科", 1956, "神经外科全国第一，脑血管病诊疗中心"),
                buildHospital("首都医科大学附属北京安贞医院", "安贞医院", "朝阳区安贞路2号",
                        "010-64412431", "综合", 1984, "心脏外科、心脏内科、血管外科为特色"),
                buildHospital("首都医科大学附属北京儿童医院", "儿童医院", "西城区南礼士路56号",
                        "010-59616161", "专科", 1942, "全国最大的综合性儿童医院，儿科各专业齐全"),
                buildHospital("北京医院", "北京医院", "东城区东单大华路1号",
                        "010-85132266", "综合", 1905, "老年医学、神经内科为优势学科"),
                buildHospital("中日友好医院", "中日医院", "朝阳区樱花园东街2号",
                        "010-84205566", "综合", 1984, "呼吸与危重症医学科、内分泌科为特色"),
                buildHospital("北京大学第三医院", "北医三院", "海淀区花园北路49号",
                        "010-82266699", "综合", 1958, "运动医学、妇产科（生殖医学）全国领先"),
                buildHospital("中国医学科学院肿瘤医院", "肿瘤医院", "朝阳区潘家园南里17号",
                        "010-67781331", "专科", 1958, "肿瘤专科全国第一，癌症诊疗中心"),
                buildHospital("首都医科大学附属北京朝阳医院", "朝阳医院", "朝阳区工体南路8号",
                        "010-85231000", "综合", 1958, "呼吸与危重症医学科（呼吸病学全国重点）")
        );
        for (Hospital h : list) {
            hospitalMapper.insert(h);
        }
        return list;
    }

    private Hospital buildHospital(String name, String shortName, String address,
                                    String phone, String type, int year, String desc) {
        Hospital h = new Hospital();
        h.setName(name);
        h.setShortName(shortName);
        h.setAddress(address);
        h.setPhone(phone);
        h.setType(type);
        h.setLevel("三甲");
        h.setEstablishedYear(year);
        h.setDescription(desc);
        h.setRatingScore(BigDecimal.ZERO);
        return h;
    }

    private List<Department> initDepartments() {
        List<Department> list = Arrays.asList(
                buildDept("心血管内科", "内科", "诊治冠心病、高血压、心律失常、心力衰竭等心血管疾病", 1),
                buildDept("呼吸内科", "内科", "诊治肺炎、哮喘、慢阻肺、肺癌等呼吸系统疾病", 2),
                buildDept("消化内科", "内科", "诊治胃炎、溃疡、肝炎、胰腺炎等消化系统疾病", 3),
                buildDept("神经内科", "内科", "诊治脑血管病、癫痫、帕金森、痴呆等神经系统疾病", 4),
                buildDept("内分泌科", "内科", "诊治糖尿病、甲状腺疾病、肥胖等内分泌代谢疾病", 5),
                buildDept("风湿免疫科", "内科", "诊治类风湿关节炎、系统性红斑狼疮等自身免疫病", 6),
                buildDept("肾脏内科", "内科", "诊治肾炎、肾衰竭、尿毒症等肾脏疾病", 7),
                buildDept("血液科", "内科", "诊治白血病、淋巴瘤、贫血等血液系统疾病", 8),
                buildDept("普通外科", "外科", "腹部外科手术，包括胃肠、肝胆、甲状腺等", 9),
                buildDept("骨科", "外科", "诊治骨折、关节病、脊柱疾病、运动损伤等", 10),
                buildDept("泌尿外科", "外科", "诊治泌尿系统疾病及男性生殖系统疾病", 11),
                buildDept("神经外科", "外科", "脑肿瘤、脑血管病、颅脑外伤的手术治疗", 12),
                buildDept("心脏外科", "外科", "冠状动脉搭桥、心脏瓣膜置换、先心病手术", 13),
                buildDept("胸外科", "外科", "肺部肿瘤、食管癌、纵隔肿瘤的手术治疗", 14),
                buildDept("妇产科", "妇产", "妇科疾病诊治、产科分娩、生殖医学", 15),
                buildDept("儿科", "儿科", "儿童各类疾病的预防、诊断和治疗", 16),
                buildDept("眼科", "五官", "白内障、青光眼、眼底病、近视矫正等", 17),
                buildDept("耳鼻喉科", "五官", "耳鼻咽喉及头颈部疾病的诊治", 18),
                buildDept("口腔科", "五官", "牙体牙髓、牙周、口腔颌面外科等", 19),
                buildDept("皮肤科", "其他", "诊治各类皮肤病及性传播疾病", 20),
                buildDept("肿瘤科", "其他", "恶性肿瘤的化疗、放疗、靶向治疗等", 21),
                buildDept("中医科", "中医", "运用中医药理论进行疾病诊疗和调理", 22),
                buildDept("急诊科", "其他", "各类急危重症的紧急救治", 23),
                buildDept("康复医学科", "其他", "疾病恢复期的功能康复训练与治疗", 24),
                buildDept("老年医学科", "内科", "老年人多病共存、老年综合征的综合性诊疗", 25)
        );
        for (Department d : list) {
            departmentMapper.insert(d);
        }
        return list;
    }

    private Department buildDept(String name, String category, String desc, int sort) {
        Department d = new Department();
        d.setName(name);
        d.setCategory(category);
        d.setDescription(desc);
        d.setSortOrder(sort);
        return d;
    }

    private void initHospitalDepartments(List<Hospital> hospitals, List<Department> departments) {
        // 各医院的强势科室评分 Map: 医院简称 -> (科室名 -> 基础分)
        Map<String, Map<String, Integer>> strengthMap = new LinkedHashMap<>();

        // 协和医院 - 几乎所有科室都很强
        Map<String, Integer> xiehe = new LinkedHashMap<>();
        xiehe.put("风湿免疫科", 98); xiehe.put("内分泌科", 97); xiehe.put("妇产科", 96);
        xiehe.put("消化内科", 94); xiehe.put("呼吸内科", 93); xiehe.put("神经内科", 94);
        xiehe.put("心血管内科", 92); xiehe.put("肾脏内科", 91); xiehe.put("血液科", 93);
        xiehe.put("普通外科", 95); xiehe.put("骨科", 90); xiehe.put("泌尿外科", 91);
        xiehe.put("皮肤科", 93); xiehe.put("眼科", 88); xiehe.put("耳鼻喉科", 87);
        xiehe.put("肿瘤科", 94); xiehe.put("急诊科", 93); xiehe.put("老年医学科", 92);
        xiehe.put("中医科", 85); xiehe.put("口腔科", 83); xiehe.put("康复医学科", 86);
        strengthMap.put("协和医院", xiehe);

        // 301医院
        Map<String, Integer> jy301 = new LinkedHashMap<>();
        jy301.put("老年医学科", 96); jy301.put("骨科", 95); jy301.put("心血管内科", 92);
        jy301.put("神经外科", 93); jy301.put("肾脏内科", 90); jy301.put("消化内科", 89);
        jy301.put("呼吸内科", 88); jy301.put("普通外科", 91); jy301.put("泌尿外科", 89);
        jy301.put("内分泌科", 87); jy301.put("血液科", 86); jy301.put("急诊科", 94);
        jy301.put("眼科", 85); jy301.put("耳鼻喉科", 86); jy301.put("妇产科", 84);
        jy301.put("肿瘤科", 88); jy301.put("康复医学科", 90);
        strengthMap.put("301医院", jy301);

        // 北大医院
        Map<String, Integer> bdyy = new LinkedHashMap<>();
        bdyy.put("泌尿外科", 97); bdyy.put("肾脏内科", 96); bdyy.put("妇产科", 90);
        bdyy.put("儿科", 91); bdyy.put("心血管内科", 88); bdyy.put("消化内科", 87);
        bdyy.put("神经内科", 89); bdyy.put("皮肤科", 90); bdyy.put("普通外科", 86);
        bdyy.put("眼科", 84); bdyy.put("骨科", 83); bdyy.put("内分泌科", 86);
        strengthMap.put("北大医院", bdyy);

        // 人民医院
        Map<String, Integer> rmyy = new LinkedHashMap<>();
        rmyy.put("血液科", 97); rmyy.put("胸外科", 96); rmyy.put("风湿免疫科", 92);
        rmyy.put("骨科", 90); rmyy.put("妇产科", 89); rmyy.put("心血管内科", 87);
        rmyy.put("消化内科", 85); rmyy.put("泌尿外科", 86); rmyy.put("眼科", 83);
        rmyy.put("皮肤科", 84);
        strengthMap.put("人民医院", rmyy);

        // 积水潭 - 骨科全国第一
        Map<String, Integer> jst = new LinkedHashMap<>();
        jst.put("骨科", 99); jst.put("急诊科", 90); jst.put("康复医学科", 91);
        jst.put("普通外科", 84); jst.put("泌尿外科", 82); jst.put("心血管内科", 80);
        strengthMap.put("积水潭", jst);

        // 阜外 - 心血管全国第一
        Map<String, Integer> fuwai = new LinkedHashMap<>();
        fuwai.put("心血管内科", 99); fuwai.put("心脏外科", 99);
        fuwai.put("急诊科", 88);
        strengthMap.put("阜外医院", fuwai);

        // 同仁 - 眼科、耳鼻喉全国顶尖
        Map<String, Integer> tongren = new LinkedHashMap<>();
        tongren.put("眼科", 99); tongren.put("耳鼻喉科", 98);
        tongren.put("心血管内科", 84); tongren.put("内分泌科", 83); tongren.put("口腔科", 86);
        tongren.put("神经内科", 82);
        strengthMap.put("同仁医院", tongren);

        // 天坛 - 神经外科全国第一
        Map<String, Integer> tiantan = new LinkedHashMap<>();
        tiantan.put("神经外科", 99); tiantan.put("神经内科", 97);
        tiantan.put("急诊科", 90); tiantan.put("康复医学科", 88);
        strengthMap.put("天坛医院", tiantan);

        // 安贞
        Map<String, Integer> anzhen = new LinkedHashMap<>();
        anzhen.put("心血管内科", 96); anzhen.put("心脏外科", 95);
        anzhen.put("呼吸内科", 86); anzhen.put("急诊科", 87);
        anzhen.put("内分泌科", 82); anzhen.put("妇产科", 81);
        strengthMap.put("安贞医院", anzhen);

        // 儿童医院
        Map<String, Integer> ertong = new LinkedHashMap<>();
        ertong.put("儿科", 99); ertong.put("眼科", 85); ertong.put("耳鼻喉科", 84);
        ertong.put("口腔科", 83); ertong.put("皮肤科", 82); ertong.put("急诊科", 90);
        strengthMap.put("儿童医院", ertong);

        // 北京医院
        Map<String, Integer> bjyy = new LinkedHashMap<>();
        bjyy.put("老年医学科", 94); bjyy.put("神经内科", 91); bjyy.put("心血管内科", 88);
        bjyy.put("眼科", 86); bjyy.put("内分泌科", 85); bjyy.put("骨科", 82);
        strengthMap.put("北京医院", bjyy);

        // 中日友好
        Map<String, Integer> zr = new LinkedHashMap<>();
        zr.put("呼吸内科", 96); zr.put("内分泌科", 93); zr.put("风湿免疫科", 91);
        zr.put("骨科", 87); zr.put("心血管内科", 84); zr.put("消化内科", 83);
        zr.put("皮肤科", 85); zr.put("中医科", 90);
        strengthMap.put("中日医院", zr);

        // 北医三院
        Map<String, Integer> bysy = new LinkedHashMap<>();
        bysy.put("妇产科", 97); bysy.put("骨科", 94); bysy.put("眼科", 87);
        bysy.put("心血管内科", 86); bysy.put("消化内科", 84); bysy.put("泌尿外科", 85);
        strengthMap.put("北医三院", bysy);

        // 肿瘤医院
        Map<String, Integer> zlyy = new LinkedHashMap<>();
        zlyy.put("肿瘤科", 99); zlyy.put("胸外科", 94); zlyy.put("普通外科", 85);
        strengthMap.put("肿瘤医院", zlyy);

        // 朝阳医院
        Map<String, Integer> chaoyang = new LinkedHashMap<>();
        chaoyang.put("呼吸内科", 95); chaoyang.put("急诊科", 92);
        chaoyang.put("心血管内科", 86); chaoyang.put("泌尿外科", 84);
        chaoyang.put("骨科", 83); chaoyang.put("消化内科", 82);
        strengthMap.put("朝阳医院", chaoyang);

        // 批量插入
        for (Hospital hospital : hospitals) {
            Map<String, Integer> scores = strengthMap.get(hospital.getShortName());
            if (scores == null) continue;

            for (Department dept : departments) {
                Integer baseScore = scores.get(dept.getName());
                if (baseScore == null) continue;

                HospitalDepartment hd = new HospitalDepartment();
                hd.setHospitalId(hospital.getId());
                hd.setDepartmentId(dept.getId());
                // 在基础分上加 ±2 的随机浮动
                int variation = random.nextInt(5) - 2;
                hd.setRatingScore(BigDecimal.valueOf(Math.min(100, Math.max(60, baseScore + variation))));
                hd.setBedCount(20 + random.nextInt(200));
                hd.setDailyOutpatient(100 + random.nextInt(2000));
                hdMapper.insert(hd);
            }
        }
    }

    private void initDoctors(List<Hospital> hospitals, List<Department> departments) {
        String[] surnames = {"张", "王", "李", "刘", "陈", "杨", "赵", "黄", "周", "吴",
                "徐", "孙", "胡", "朱", "高", "林", "何", "郭", "马", "罗"};
        String[] givenNames = {"伟", "芳", "娜", "敏", "静", "丽", "强", "磊", "军", "洋",
                "勇", "艳", "杰", "涛", "明", "超", "秀英", "华", "慧", "鑫",
                "文", "辉", "玲", "荣", "玉兰", "桂英", "建国", "建华", "志强", "志明",
                "国强", "海燕", "雪梅", "晓红", "丽华", "秀兰", "小龙", "志伟", "永强", "晓明"};

        String[] titles = {"主任医师", "主任医师", "副主任医师", "副主任医师", "副主任医师",
                "主治医师", "主治医师", "主治医师", "主治医师", "住院医师"};
        String[] educations = {"博士", "博士", "博士", "博士", "硕士", "硕士", "硕士", "本科"};
        String[][] specialties = {
                {"冠心病介入治疗", "心律失常射频消融", "心力衰竭综合管理", "高血压精准诊疗"},
                {"哮喘与过敏性疾病", "肺部感染诊治", "睡眠呼吸障碍", "肺癌早期诊断"},
                {"肝病诊疗", "胃肠疾病诊治", "胆胰疾病内镜治疗", "炎症性肠病"},
                {"脑血管病", "帕金森病", "癫痫", "认知障碍与痴呆"},
                {"糖尿病综合管理", "甲状腺疾病", "骨质疏松", "肥胖症"},
                {"类风湿关节炎", "系统性红斑狼疮", "痛风", "强直性脊柱炎"},
                {"肾小球疾病", "血液透析", "腹膜透析", "肾移植术后管理"},
                {"白血病化疗", "淋巴瘤综合治疗", "造血干细胞移植", "贫血诊治"},
                {"胃肠肿瘤手术", "肝胆外科", "甲状腺乳腺外科", "腹壁疝修补"},
                {"脊柱外科", "关节置换", "运动损伤", "创伤骨科"},
                {"泌尿系肿瘤", "泌尿系结石", "前列腺疾病", "男性不育"},
                {"脑肿瘤手术", "脑血管介入", "颅脑外伤", "功能神经外科"},
                {"冠状动脉搭桥", "心脏瓣膜手术", "先天性心脏病", "微创心脏手术"},
                {"肺癌手术", "食管癌手术", "纵隔肿瘤", "胸腔镜微创"},
                {"高危妊娠管理", "妇科肿瘤", "生殖内分泌", "产前诊断"},
                {"儿童呼吸系统疾病", "儿童消化营养", "新生儿疾病", "儿童发育行为"},
                {"白内障手术", "青光眼", "眼底病", "近视屈光手术"},
                {"耳显微外科", "鼻内镜手术", "喉部疾病", "头颈部肿瘤"},
                {"牙体牙髓病", "口腔种植", "口腔正畸", "颌面外科"},
                {"银屑病", "过敏性皮肤病", "皮肤肿瘤", "性传播疾病"},
                {"肿瘤化疗", "肿瘤放疗", "肿瘤靶向治疗", "肿瘤免疫治疗"},
                {"中医内科", "针灸推拿", "中医妇科", "中西医结合"},
                {"急性中毒", "心肺复苏", "创伤急救", "多器官功能衰竭"},
                {"神经康复", "骨关节康复", "心肺康复", "儿童康复"},
                {"老年综合征", "老年心血管病", "老年神经变性疾病", "老年营养管理"}
        };

        int doctorCount = 0;
        for (Hospital hospital : hospitals) {
            // 获取该医院的所有科室关联
            List<HospitalDepartment> hdList = hdMapper.selectList(
                    new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<HospitalDepartment>()
                            .eq(HospitalDepartment::getHospitalId, hospital.getId()));

            for (HospitalDepartment hd : hdList) {
                // 每个科室关联 2-5 位医生
                int doctorNum = 2 + random.nextInt(4);
                // 根据科室评分微调医生数量（高分科室更多医生）
                if (hd.getRatingScore().intValue() >= 95) doctorNum += 2;

                for (int i = 0; i < doctorNum; i++) {
                    Doctor doctor = new Doctor();
                    doctor.setName(surnames[random.nextInt(surnames.length)]
                            + givenNames[random.nextInt(givenNames.length)]);
                    doctor.setTitle(titles[random.nextInt(titles.length)]);
                    doctor.setHospitalId(hospital.getId());
                    doctor.setDepartmentId(hd.getDepartmentId());

                    // 从科室对应的擅长领域中随机选择
                    int deptIdx = departments.indexOf(
                            departmentMapper.selectById(hd.getDepartmentId()));
                    if (deptIdx >= 0 && deptIdx < specialties.length) {
                        String[] deptSpecs = specialties[deptIdx];
                        doctor.setSpecialty(deptSpecs[random.nextInt(deptSpecs.length)]);
                    }

                    doctor.setExperienceYears(3 + random.nextInt(35));
                    doctor.setPatientCount(100 + random.nextInt(5000));

                    // 医生评分基于科室评分
                    int baseScore = hd.getRatingScore().intValue();
                    int docScore = baseScore - 5 + random.nextInt(15);
                    doctor.setRatingScore(BigDecimal.valueOf(Math.min(100, Math.max(60, docScore))));

                    doctor.setEducation(educations[random.nextInt(educations.length)]);
                    doctorMapper.insert(doctor);
                    doctorCount++;
                }
            }
        }
        log.info("共生成 {} 位医生数据", doctorCount);
    }
}
