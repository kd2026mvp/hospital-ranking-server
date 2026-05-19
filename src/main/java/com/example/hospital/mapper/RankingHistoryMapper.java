package com.example.hospital.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.hospital.entity.RankingHistory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface RankingHistoryMapper extends BaseMapper<RankingHistory> {

    @Select("SELECT * FROM t_ranking_history WHERE entity_type = #{entityType} AND entity_id = #{entityId} " +
            "AND ranking_date >= DATE_SUB(NOW(), INTERVAL #{days} DAY) ORDER BY ranking_date DESC")
    List<RankingHistory> findHistory(@Param("entityType") String entityType,
                                      @Param("entityId") Long entityId,
                                      @Param("days") int days);
}
