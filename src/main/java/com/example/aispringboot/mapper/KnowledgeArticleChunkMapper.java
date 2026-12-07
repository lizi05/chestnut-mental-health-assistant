package com.example.aispringboot.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.aispringboot.DTO.response.KnowledgeChunkCandidate;
import com.example.aispringboot.entity.KnowledgeArticleChunk;

import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface KnowledgeArticleChunkMapper extends BaseMapper<KnowledgeArticleChunk> {

    List<KnowledgeChunkCandidate> selectPublishedCandidates(@Param("modelName") String modelName);

    int insertBatch(@Param("chunks") List<KnowledgeArticleChunk> chunks);
}
