package com.example.hospital.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.hospital.entity.Hospital;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface HospitalMapper extends BaseMapper<Hospital> {

    @Select("SELECT * FROM t_hospital WHERE deleted = 0 ORDER BY rating_score DESC")
    List<Hospital> selectAllOrderByScore();
}
