package com.example.aispringboot.service;

import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONUtil;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.aispringboot.DTO.response.KnowledgeChunkCandidate;
import com.example.aispringboot.entity.KnowledgeArticle;
import com.example.aispringboot.entity.KnowledgeArticleChunk;
import com.example.aispringboot.mapper.KnowledgeArticleChunkMapper;
import com.example.aispringboot.mapper.KnowledgeArticleMapper;

import org.jsoup.Jsoup;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class KnowledgeRagService {

    private static final Logger log = LoggerFactory.getLogger(KnowledgeRagService.class);
    private static final int CHUNK_SIZE = 100;
    private static final int CHUNK_OVERLAP = 20;
    private static final int TOP_K = 3;

    private final KnowledgeArticleMapper articleMapper;
    private final KnowledgeArticleChunkMapper chunkMapper;
    private final EmbeddingModel embeddingModel;
    private final String embeddingModelName;

    public KnowledgeRagService(
            KnowledgeArticleMapper articleMapper,
            KnowledgeArticleChunkMapper chunkMapper,
            EmbeddingModel embeddingModel,
            @Value("${spring.ai.openai.embedding.model}") String embeddingModelName) {
        this.articleMapper = articleMapper;
        this.chunkMapper = chunkMapper;
        this.embeddingModel = embeddingModel;
        this.embeddingModelName = embeddingModelName;
    }

    // 发布文章时预先建立索引，供后续聊天检索
    public synchronized void indexArticle(KnowledgeArticle article) {
        List<String> chunks = splitArticle(article);
        if (chunks.isEmpty()) {
            removeArticleIndex(article.getId());
            return;
        }

        try {
            List<float[]> embeddings = embeddingModel.embed(chunks);
            if (embeddings == null || embeddings.size() != chunks.size()) {
                throw new IllegalStateException("Embedding服务返回的向量数量不正确");
            }

            List<KnowledgeArticleChunk> rows = new ArrayList<>();
            for (int i = 0; i < chunks.size(); i++) {
                KnowledgeArticleChunk row = new KnowledgeArticleChunk();
                row.setArticleId(article.getId());
                row.setChunkIndex(i);
                row.setContent(chunks.get(i));
                row.setEmbedding(JSONUtil.toJsonStr(embeddings.get(i)));
                row.setEmbeddingModel(embeddingModelName);
                rows.add(row);
            }

            removeArticleIndex(article.getId());
            chunkMapper.insertBatch(rows);
        } catch (RuntimeException exception) {
            removeArticleIndex(article.getId());
            log.warn("Could not update the RAG index for knowledge article {}", article.getId(), exception);
        }
    }

    // 召回相似度最高的已发布文章片段，并整理为模型可读的参考资料
    public String retrieveContext(String question) {
        if (question == null || question.isBlank()) {
            return "";
        }

        ensurePublishedArticlesIndexed();
        List<KnowledgeChunkCandidate> candidates =
                chunkMapper.selectPublishedCandidates(embeddingModelName);
        if (candidates.isEmpty()) {
            return "";
        }

        try {
            float[] questionVector = embeddingModel.embed(question);
            return candidates.stream()
                    .map(candidate -> new ScoredCandidate(
                            candidate, cosineSimilarity(questionVector, parseVector(candidate.getEmbedding()))))
                    .filter(candidate -> candidate.score() > 0)
                    .sorted(Comparator.comparingDouble(ScoredCandidate::score).reversed())
                    .limit(TOP_K)
                    .map(this::formatReference)
                    .reduce((left, right) -> left + "\n\n" + right)
                    .orElse("");
        } catch (RuntimeException exception) {
            log.warn("Knowledge embedding retrieval failed; continuing without knowledge context", exception);
            return "";
        }
    }

    public synchronized void removeArticleIndex(String articleId) {
        LambdaQueryWrapper<KnowledgeArticleChunk> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(KnowledgeArticleChunk::getArticleId, articleId);
        chunkMapper.delete(queryWrapper);
    }

    private synchronized void ensurePublishedArticlesIndexed() {
        List<KnowledgeArticle> articles =
                articleMapper.selectPublishedWithoutEmbedding(embeddingModelName);
        for (KnowledgeArticle article : articles) {
            try {
                indexArticle(article);
            } catch (RuntimeException exception) {
                log.warn("Could not index published knowledge article {}", article.getId(), exception);
            }
        }
    }

    private List<String> splitArticle(KnowledgeArticle article) {
        StringBuilder source = new StringBuilder();
        source.append("标题：").append(article.getTitle()).append('\n');
        if (article.getSummary() != null && !article.getSummary().isBlank()) {
            source.append("摘要：").append(article.getSummary()).append('\n');
        }
        if (article.getTags() != null && !article.getTags().isBlank()) {
            source.append("标签：").append(article.getTags()).append('\n');
        }
        source.append("正文：").append(Jsoup.parse(article.getContent()).text());

        String text = source.toString().trim();
        List<String> chunks = new ArrayList<>();
        int start = 0;
        while (start < text.length()) {
            int end = Math.min(start + CHUNK_SIZE, text.length());
            if (end < text.length() && Character.isHighSurrogate(text.charAt(end - 1))) {
                end--;
            }
            String chunk = text.substring(start, end).trim();
            if (!chunk.isEmpty()) {
                chunks.add(chunk);
            }
            if (end == text.length()) {
                break;
            }
            start = Math.max(start + 1, end - CHUNK_OVERLAP);
        }
        return chunks;
    }

    private float[] parseVector(String json) {
        JSONArray values = JSONUtil.parseArray(json);
        float[] vector = new float[values.size()];
        for (int i = 0; i < values.size(); i++) {
            Number value = values.get(i, Number.class);
            vector[i] = value.floatValue();
        }
        return vector;
    }

    private double cosineSimilarity(float[] left, float[] right) {
        if (left == null || right == null || left.length == 0 || left.length != right.length) {
            return 0;
        }
        double dot = 0;
        double leftMagnitude = 0;
        double rightMagnitude = 0;
        for (int i = 0; i < left.length; i++) {
            dot += left[i] * right[i];
            leftMagnitude += left[i] * left[i];
            rightMagnitude += right[i] * right[i];
        }
        if (leftMagnitude == 0 || rightMagnitude == 0) {
            return 0;
        }
        return dot / (Math.sqrt(leftMagnitude) * Math.sqrt(rightMagnitude));
    }

    private String formatReference(ScoredCandidate scored) {
        KnowledgeChunkCandidate candidate = scored.candidate();
        return "[知识文章：" + candidate.getArticleTitle() + "，相似度："
                + String.format("%.3f", scored.score()) + "]\n"
                + candidate.getContent();
    }
    //record 是 Java 用来简洁定义“数据载体”的语法。
    private record ScoredCandidate(KnowledgeChunkCandidate candidate, double score) {}
}
