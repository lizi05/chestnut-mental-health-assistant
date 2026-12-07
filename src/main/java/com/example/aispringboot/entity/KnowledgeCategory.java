package com.example.aispringboot.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

import java.time.LocalDateTime;

// 知识分类，对应 knowledge_category 表
@Data
@TableName("knowledge_category")
public class KnowledgeCategory {

    @TableId(type = IdType.AUTO)
    private Long id;

    // 分类名称
    private String categoryName;

    // 父分类ID
    private Long parentId;

    // 排序值
    private Integer sortOrder;

    // 分类编码
    private String categoryCode;

    // 分类描述
    private String description;

    // 分类状态
    private Integer status;

    // 创建时间
    private LocalDateTime createdAt;

    // 更新时间
    private LocalDateTime updatedAt;
}
