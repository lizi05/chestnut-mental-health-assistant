package com.example.aispringboot.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

import java.time.LocalDateTime;

// 知识文章，对应 knowledge_article 表
@Data
@TableName("knowledge_article")
public class KnowledgeArticle {

    @TableId(type = IdType.INPUT)
    private String id;

    // 文章标题
    private String title;

    // 正文内容
    private String content;

    // 分类ID
    private Long categoryId;

    // 文章摘要
    private String summary;

    // 逗号分隔的标签
    private String tags;

    // 封面图片路径
    private String coverImage;

    // 作者ID
    private Long authorId;

    // 状态：0草稿、1已发布、2已下线
    private Integer status;

    // 阅读次数
    private Long readCount;

    // 发布时间
    private LocalDateTime publishedAt;

    // 创建时间
    private LocalDateTime createdAt;

    // 更新时间
    private LocalDateTime updatedAt;
}
