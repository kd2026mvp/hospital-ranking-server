-- ============================================
-- 1. 医院表
-- ============================================
CREATE TABLE IF NOT EXISTS t_hospital (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    name            VARCHAR(128)  NOT NULL COMMENT '医院名称',
    short_name      VARCHAR(64)   COMMENT '简称',
    address         VARCHAR(256)  COMMENT '地址',
    phone           VARCHAR(32)   COMMENT '联系电话',
    website         VARCHAR(128)  COMMENT '官网',
    description     TEXT          COMMENT '医院简介',
    level           VARCHAR(32)   NOT NULL DEFAULT '三甲' COMMENT '医院等级',
    type            VARCHAR(32)   COMMENT '医院类型: 综合/专科/中医',
    established_year INT          COMMENT '建院年份',
    rating_score    DECIMAL(5,2)  DEFAULT 0 COMMENT '综合评分(0-100)',
    rank_national   INT           COMMENT '全国排名',
    rank_beijing    INT           COMMENT '北京排名',
    img_url         VARCHAR(256)  COMMENT '图片URL',
    created_at      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted         TINYINT       NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    INDEX idx_type (type),
    INDEX idx_rating (rating_score DESC),
    INDEX idx_rank_beijing (rank_beijing)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='医院表';

-- ============================================
-- 2. 科室表
-- ============================================
CREATE TABLE IF NOT EXISTS t_department (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    name            VARCHAR(64) NOT NULL COMMENT '科室名称',
    category        VARCHAR(32) COMMENT '分类: 内科/外科/妇产/儿科/五官/医技/中医/其他',
    description     VARCHAR(512) COMMENT '科室描述',
    sort_order      INT DEFAULT 0 COMMENT '排序权重',
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted         TINYINT  NOT NULL DEFAULT 0,
    UNIQUE KEY uk_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='科室字典表';

-- ============================================
-- 3. 医生表
-- ============================================
CREATE TABLE IF NOT EXISTS t_doctor (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    name            VARCHAR(64)    NOT NULL COMMENT '医生姓名',
    title           VARCHAR(32)    COMMENT '职称: 主任医师/副主任医师/主治医师/住院医师',
    hospital_id     BIGINT         NOT NULL COMMENT '所属医院',
    department_id   BIGINT         NOT NULL COMMENT '所属科室',
    specialty       VARCHAR(256)   COMMENT '擅长领域',
    experience_years INT           DEFAULT 0 COMMENT '从业年限',
    rating_score    DECIMAL(5,2)   DEFAULT 0 COMMENT '医生评分(0-100)',
    patient_count   INT            DEFAULT 0 COMMENT '就诊患者数',
    education       VARCHAR(64)    COMMENT '学历: 博士/硕士/本科',
    avatar_url      VARCHAR(256)   COMMENT '头像URL',
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted         TINYINT  NOT NULL DEFAULT 0,
    INDEX idx_hospital (hospital_id),
    INDEX idx_department (department_id),
    INDEX idx_rating (rating_score DESC),
    CONSTRAINT fk_doctor_hospital FOREIGN KEY (hospital_id) REFERENCES t_hospital(id),
    CONSTRAINT fk_doctor_department FOREIGN KEY (department_id) REFERENCES t_department(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='医生表';

-- ============================================
-- 4. 医院-科室关联表
-- ============================================
CREATE TABLE IF NOT EXISTS t_hospital_department (
    id                BIGINT AUTO_INCREMENT PRIMARY KEY,
    hospital_id       BIGINT        NOT NULL COMMENT '医院ID',
    department_id     BIGINT        NOT NULL COMMENT '科室ID',
    rating_score      DECIMAL(5,2)  DEFAULT 0 COMMENT '该医院该科室评分(0-100)',
    bed_count         INT           DEFAULT 0 COMMENT '床位数',
    daily_outpatient  INT           DEFAULT 0 COMMENT '日均门诊量',
    is_strongest      TINYINT       DEFAULT 0 COMMENT '是否最强科室(0/1)',
    rank_in_hospital  INT           COMMENT '院内科室排名序号',
    rank_in_beijing   INT           COMMENT '北京市该科室排名',
    created_at        DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at        DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_hosp_dept (hospital_id, department_id),
    INDEX idx_dept_score (department_id, rating_score DESC),
    INDEX idx_hosp_strong (hospital_id, is_strongest),
    CONSTRAINT fk_hd_hospital FOREIGN KEY (hospital_id) REFERENCES t_hospital(id),
    CONSTRAINT fk_hd_department FOREIGN KEY (department_id) REFERENCES t_department(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='医院科室关联表';

-- ============================================
-- 5. 排名历史表
-- ============================================
CREATE TABLE IF NOT EXISTS t_ranking_history (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    entity_type     VARCHAR(16) NOT NULL COMMENT '实体类型: HOSPITAL/DEPARTMENT/DOCTOR',
    entity_id       BIGINT      NOT NULL COMMENT '实体ID',
    sub_entity_id   BIGINT      COMMENT '子实体ID',
    score           DECIMAL(5,2) COMMENT '评分',
    `rank`          INT         COMMENT '排名序号',
    ranking_date    DATETIME    NOT NULL COMMENT '排名日期',
    created_at      DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_type_date (entity_type, ranking_date),
    INDEX idx_entity_date (entity_id, ranking_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='排名历史表';

-- ============================================
-- 6. 数据来源记录表
-- ============================================
CREATE TABLE IF NOT EXISTS t_data_source_record (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    source_type     VARCHAR(16) NOT NULL COMMENT '来源: MOCK/CRAWLER',
    executed_at     DATETIME    NOT NULL COMMENT '执行时间',
    status          VARCHAR(16) NOT NULL DEFAULT 'SUCCESS' COMMENT '状态: RUNNING/SUCCESS/FAIL',
    record_count    INT         DEFAULT 0 COMMENT '更新记录数',
    error_msg       TEXT        COMMENT '错误信息',
    duration_ms     BIGINT      COMMENT '耗时毫秒',
    created_at      DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_source_time (source_type, executed_at DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='数据来源记录表';
