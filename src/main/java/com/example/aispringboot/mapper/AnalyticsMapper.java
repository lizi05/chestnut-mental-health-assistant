package com.example.aispringboot.mapper;

import com.example.aispringboot.DTO.response.SessionDurationDTO;

import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

// DISTINCT、AVG和跨表聚合集中在XML中，常规计数使用各实体的Mapper
public interface AnalyticsMapper {

    List<Long> selectActiveDiaryUserIds(
            @Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    List<Long> selectActiveConsultationUserIds(
            @Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    Double selectAverageMood(@Param("date") LocalDate date);

    List<SessionDurationDTO> selectSessionDurations();
}
