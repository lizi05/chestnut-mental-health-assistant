package com.example.aispringboot.DTO.response;

import lombok.Data;

// 向量检索时需要的文章标题和切块内容
@Data
public class KnowledgeChunkCandidate {

    private String articleId;
    private String articleTitle;
    private String content;
    private String embedding;
}
