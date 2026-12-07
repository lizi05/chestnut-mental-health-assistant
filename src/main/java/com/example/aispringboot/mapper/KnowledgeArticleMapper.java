package com.example.aispringboot.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.aispringboot.entity.KnowledgeArticle;

import org.apache.ibatis.annotations.Param;

import java.util.List;

// 常规增删改查由 MyBatis-Plus 提供
public interface KnowledgeArticleMapper extends BaseMapper<KnowledgeArticle> {

    List<KnowledgeArticle> selectPublishedWithoutEmbedding(@Param("modelName") String modelName);
}
