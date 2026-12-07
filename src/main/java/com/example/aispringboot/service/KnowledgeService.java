package com.example.aispringboot.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.aispringboot.DTO.command.ArticleCommand;
import com.example.aispringboot.DTO.response.KnowledgeArticleResponseDTO;
import com.example.aispringboot.DTO.response.KnowledgeCategoryResponseDTO;
import com.example.aispringboot.common.PageQuery;
import com.example.aispringboot.entity.KnowledgeArticle;
import com.example.aispringboot.entity.KnowledgeCategory;
import com.example.aispringboot.entity.User;
import com.example.aispringboot.exception.BusinessException;
import com.example.aispringboot.mapper.KnowledgeArticleMapper;
import com.example.aispringboot.mapper.KnowledgeCategoryMapper;
import com.example.aispringboot.mapper.UserMapper;
import com.example.aispringboot.service.convert.KnowledgeArticleConvert;
import com.example.aispringboot.service.convert.KnowledgeCategoryConvert;

import org.jsoup.Jsoup;
import org.jsoup.safety.Safelist;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
public class KnowledgeService {

    private final KnowledgeArticleMapper articleMapper;
    private final KnowledgeCategoryMapper categoryMapper;
    private final UserMapper userMapper;
    private final CurrentUser currentUser;
    private final KnowledgeRagService knowledgeRagService;

    public KnowledgeService(
            KnowledgeArticleMapper articleMapper,
            KnowledgeCategoryMapper categoryMapper,
            UserMapper userMapper,
            CurrentUser currentUser,
            KnowledgeRagService knowledgeRagService) {
        this.articleMapper = articleMapper;
        this.categoryMapper = categoryMapper;
        this.userMapper = userMapper;
        this.currentUser = currentUser;
        this.knowledgeRagService = knowledgeRagService;
    }

    // 查询分类，再按父子关系组装树；查询条件直接引用实体字段
    public List<KnowledgeCategoryResponseDTO> categories() {
        LambdaQueryWrapper<KnowledgeCategory> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByAsc(KnowledgeCategory::getSortOrder, KnowledgeCategory::getId);
        List<KnowledgeCategory> categories = categoryMapper.selectList(queryWrapper);

        Map<Long, KnowledgeCategoryResponseDTO> categoryMap = new LinkedHashMap<>();
        for (KnowledgeCategory category : categories) {
            KnowledgeCategoryResponseDTO response = KnowledgeCategoryConvert.toResponse(category);
            response.setChildren(new ArrayList<>());
            categoryMap.put(response.getId(), response);
        }

        List<KnowledgeCategoryResponseDTO> roots = new ArrayList<>();
        for (KnowledgeCategoryResponseDTO category : categoryMap.values()) {
            KnowledgeCategoryResponseDTO parent = categoryMap.get(category.getParentId());
            if (parent == null) {
                roots.add(category);
            } else {
                parent.getChildren().add(category);
            }
        }
        return roots;
    }

    // 分页条件交给Wrapper，总数和分页SQL交给MyBatis-Plus
    public Map<String, Object> page(Map<String, String> params) {
        PageQuery pageQuery = PageQuery.from(params);
        LambdaQueryWrapper<KnowledgeArticle> queryWrapper = new LambdaQueryWrapper<>();
        if (!currentUser.isAdmin()) {
            queryWrapper.eq(KnowledgeArticle::getStatus, 1);
        } else if (hasValue(params, "status")) {
            queryWrapper.eq(KnowledgeArticle::getStatus, params.get("status"));
        }
        if (hasValue(params, "title")) {
            queryWrapper.like(KnowledgeArticle::getTitle, params.get("title"));
        }
        if (hasValue(params, "categoryId")) {
            queryWrapper.eq(KnowledgeArticle::getCategoryId, params.get("categoryId"));
        }
        addSortCondition(queryWrapper, params);

        Page<KnowledgeArticle> page = new Page<>(pageQuery.current(), pageQuery.size());
        articleMapper.selectPage(page, queryWrapper);
        return pageQuery.result(toResponses(page.getRecords()), page.getTotal());
    }

    // 先判断可见性，再增加阅读量；管理员查看不计入阅读量
    public KnowledgeArticleResponseDTO detail(String id) {
        LambdaQueryWrapper<KnowledgeArticle> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(KnowledgeArticle::getId, id);
        if (!currentUser.isAdmin()) {
            queryWrapper.eq(KnowledgeArticle::getStatus, 1);
        }
        KnowledgeArticle article = articleMapper.selectOne(queryWrapper);
        if (article == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "文章不存在或未发布");
        }
        article.setContent(Jsoup.clean(article.getContent(), Safelist.relaxed()));
        if (!currentUser.isAdmin()) {
            // 数据库原子自增，避免并发请求先读后写导致阅读量丢失
            LambdaUpdateWrapper<KnowledgeArticle> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(KnowledgeArticle::getId, id);
            updateWrapper.setIncrBy(KnowledgeArticle::getReadCount, 1);
            articleMapper.update(null, updateWrapper);
            article.setReadCount(article.getReadCount() + 1);
        }
        return toResponses(List.of(article)).get(0);
    }

    // 新建文章默认为草稿，ID沿用原接口的UUID格式
    public KnowledgeArticleResponseDTO create(ArticleCommand commandDTO) {
        currentUser.requireAdmin();
        String content = validateAndCleanContent(commandDTO);
        LocalDateTime now = LocalDateTime.now();
        KnowledgeArticle article = new KnowledgeArticle();
        article.setId(UUID.randomUUID().toString());
        article.setTitle(commandDTO.title());
        article.setContent(content);
        article.setCategoryId(commandDTO.categoryId());
        article.setSummary(commandDTO.summary());
        article.setTags(commandDTO.tags());
        article.setCoverImage(commandDTO.coverImage());
        article.setAuthorId(currentUser.id());
        article.setStatus(0);
        article.setReadCount(0L);
        article.setCreatedAt(now);
        article.setUpdatedAt(now);
        articleMapper.insert(article);
        return detail(article.getId());
    }

    // 显式set允许把可选字段清空；不覆盖发布状态、作者和阅读量
    public KnowledgeArticleResponseDTO update(String id, ArticleCommand commandDTO) {
        currentUser.requireAdmin();
        String content = validateAndCleanContent(commandDTO);
        LambdaUpdateWrapper<KnowledgeArticle> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(KnowledgeArticle::getId, id);
        updateWrapper.set(KnowledgeArticle::getTitle, commandDTO.title());
        updateWrapper.set(KnowledgeArticle::getContent, content);
        updateWrapper.set(KnowledgeArticle::getCategoryId, commandDTO.categoryId());
        updateWrapper.set(KnowledgeArticle::getSummary, commandDTO.summary());
        updateWrapper.set(KnowledgeArticle::getTags, commandDTO.tags());
        updateWrapper.set(KnowledgeArticle::getCoverImage, commandDTO.coverImage());
        updateWrapper.set(KnowledgeArticle::getUpdatedAt, LocalDateTime.now());
        if (articleMapper.update(null, updateWrapper) == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "文章不存在");
        }
        KnowledgeArticle updatedArticle = articleMapper.selectById(id);
        if (Integer.valueOf(1).equals(updatedArticle.getStatus())) {
            knowledgeRagService.indexArticle(updatedArticle);
        }
        return detail(id);
    }

    // 发布时更新发布时间，下线或恢复草稿时保留原发布时间
    public void status(String id, int status) {
        currentUser.requireAdmin();
        if (status < 0 || status > 2) {
            throw new BusinessException("文章状态无效");
        }
        LocalDateTime now = LocalDateTime.now();
        LambdaUpdateWrapper<KnowledgeArticle> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(KnowledgeArticle::getId, id);
        updateWrapper.set(KnowledgeArticle::getStatus, status);
        updateWrapper.set(KnowledgeArticle::getUpdatedAt, now);
        if (status == 1) {
            updateWrapper.set(KnowledgeArticle::getPublishedAt, now);
        }
        if (articleMapper.update(null, updateWrapper) == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "文章不存在");
        }
        if (status == 1) {
            knowledgeRagService.indexArticle(articleMapper.selectById(id));
        } else {
            knowledgeRagService.removeArticleIndex(id);
        }
    }

    public void delete(String id) {
        currentUser.requireAdmin();
        if (articleMapper.deleteById(id) == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "文章不存在");
        }
        knowledgeRagService.removeArticleIndex(id);
    }

    // 排序使用实体字段白名单，不接受前端传来的SQL片段
    private void addSortCondition(
            LambdaQueryWrapper<KnowledgeArticle> queryWrapper, Map<String, String> params) {
        boolean ascending = "asc".equalsIgnoreCase(params.get("sortDirection"));
        switch (params.getOrDefault("sortField", "createdAt")) {
            case "readCount" ->
                    queryWrapper.orderBy(true, ascending, KnowledgeArticle::getReadCount);
            case "publishedAt" ->
                    queryWrapper.orderBy(true, ascending, KnowledgeArticle::getPublishedAt);
            default -> queryWrapper.orderBy(true, ascending, KnowledgeArticle::getCreatedAt);
        }
        queryWrapper.orderByDesc(KnowledgeArticle::getId);
    }

    // 一页文章只批量查询一次分类、一次作者，避免每条记录重复查库
    private List<KnowledgeArticleResponseDTO> toResponses(List<KnowledgeArticle> articles) {
        if (articles.isEmpty()) {
            return List.of();
        }
        Set<Long> categoryIds = new HashSet<>();
        Set<Long> authorIds = new HashSet<>();
        for (KnowledgeArticle article : articles) {
            categoryIds.add(article.getCategoryId());
            authorIds.add(article.getAuthorId());
        }
        Map<Long, KnowledgeCategory> categories = new LinkedHashMap<>();
        for (KnowledgeCategory category : categoryMapper.selectByIds(categoryIds)) {
            categories.put(category.getId(), category);
        }
        Map<Long, User> authors = new LinkedHashMap<>();
        for (User author : userMapper.selectByIds(authorIds)) {
            authors.put(author.getId(), author);
        }

        List<KnowledgeArticleResponseDTO> responses = new ArrayList<>();
        for (KnowledgeArticle article : articles) {
            KnowledgeArticleResponseDTO response = KnowledgeArticleConvert.toResponse(article);
            KnowledgeCategory category = categories.get(article.getCategoryId());
            if (category != null) {
                response.setCategoryName(category.getCategoryName());
            }
            User author = authors.get(article.getAuthorId());
            if (author != null) {
                String name =
                        author.getNickname() == null ? author.getUsername() : author.getNickname();
                response.setAuthorName(name);
                response.setAuthor(name);
            }
            response.setTagArray(parseTags(article.getTags()));
            response.setStatusDesc(
                    switch (article.getStatus()) {
                        case 1 -> "已发布";
                        case 2 -> "已下线";
                        default -> "草稿";
                    });
            responses.add(response);
        }
        return responses;
    }

    private List<String> parseTags(String tags) {
        if (tags == null || tags.isBlank()) {
            return List.of();
        }
        return Arrays.stream(tags.split(","))
                .map(String::trim)
                .filter(tag -> !tag.isBlank())
                .toList();
    }

    private boolean hasValue(Map<String, String> params, String key) {
        return params.get(key) != null && !params.get(key).isBlank();
    }

    // 校验分类和封面路径，并清理富文本中的不安全标签
    private String validateAndCleanContent(ArticleCommand commandDTO) {
        if (categoryMapper.selectById(commandDTO.categoryId()) == null) {
            throw new BusinessException("分类不存在");
        }
        String coverImage = commandDTO.coverImage();
        if (coverImage != null
                && !coverImage.isBlank()
                && !coverImage.matches("/api/file/content/[0-9a-f-]{36}[.](png|jpg|gif)")) {
            throw new BusinessException("封面路径无效，请先上传图片");
        }
        String content = Jsoup.clean(commandDTO.content(), Safelist.relaxed());
        if (Jsoup.parse(content).text().isBlank()) {
            throw new BusinessException("文章内容不能为空");
        }
        return content;
    }
}
