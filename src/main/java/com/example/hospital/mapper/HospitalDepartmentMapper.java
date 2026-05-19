package com.example.hospital.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.hospital.entity.HospitalDepartment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.math.BigDecimal;

@Mapper
public interface HospitalDepartmentMapper extends BaseMapper<HospitalDepartment> {

    @Select("SELECT AVG(rating_score) FROM t_hospital_department WHERE hospital_id = #{hospitalId}")
    BigDecimal avgScoreByHospital(@Param("hospitalId") Long hospitalId);

    @Update("UPDATE t_hospital_department SET is_strongest = 0")
    void resetStrongest();

    @Update("UPDATE t_hospital_department SET is_strongest = 1 WHERE rating_score >= #{threshold}")
    void markStrongest(@Param("threshold") int threshold);
}
