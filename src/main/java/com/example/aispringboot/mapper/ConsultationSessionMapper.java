package com.example.aispringboot.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.aispringboot.DTO.response.SessionSummaryResponseDTO;
import com.example.aispringboot.entity.ConsultationSession;

import org.apache.ibatis.annotations.Param;

public interface ConsultationSessionMapper extends BaseMapper<ConsultationSession> {

    // 关联查询在XML中实现，分页由MyBatis-Plus处理
    Page<SessionSummaryResponseDTO> selectSummaryPage(
            Page<SessionSummaryResponseDTO> page, @Param("userId") String userId);
}
