package com.example.aispringboot.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

// 知识文章切块及其Embedding向量
@Data
@TableName("knowledge_article_chunk")
public class KnowledgeArticleChunk {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String articleId;

    private Integer chunkIndex;

    private String content;

    // 浮点数组以JSON文本形式保存在MySQL，避免额外依赖向量数据库
    private String embedding;

    private String embeddingModel;
}
