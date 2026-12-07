package com.example.aispringboot.controller;

import com.example.aispringboot.DTO.command.ArticleCommand;
import com.example.aispringboot.common.Result;
import com.example.aispringboot.service.KnowledgeService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/knowledge")
public class KnowledgeController {

    private final KnowledgeService knowledgeService;

    public KnowledgeController(KnowledgeService knowledgeService) {
        this.knowledgeService = knowledgeService;
    }

    // 获取知识分类树
    @GetMapping("/category/tree")
    public Result<?> categories() {
        return Result.ok(knowledgeService.categories());
    }

    // 分页查询文章
    @GetMapping("/article/page")
    public Result<?> page(@RequestParam Map<String, String> params) {
        return Result.ok(knowledgeService.page(params));
    }

    // 获取文章详情
    @GetMapping("/article/{id}")
    public Result<?> detail(@PathVariable String id) {
        return Result.ok(knowledgeService.detail(id));
    }

    // 创建文章草稿
    @PostMapping("/article")
    public Result<?> create(@Valid @RequestBody ArticleCommand commandDTO) {
        return Result.ok(knowledgeService.create(commandDTO));
    }

    // 修改文章内容
    @PutMapping("/article/{id}")
    public Result<?> update(
            @PathVariable String id, @Valid @RequestBody ArticleCommand commandDTO) {
        return Result.ok(knowledgeService.update(id, commandDTO));
    }

    public record StatusCommand(@NotNull @Min(0) @Max(2) Integer status) {}

    // 发布、下线或恢复草稿状态
    @PutMapping("/article/{id}/status")
    public Result<?> status(@PathVariable String id, @Valid @RequestBody StatusCommand commandDTO) {
        knowledgeService.status(id, commandDTO.status());
        return Result.ok();
    }

    // 删除文章
    @DeleteMapping("/article/{id}")
    public Result<?> delete(@PathVariable String id) {
        knowledgeService.delete(id);
        return Result.ok();
    }
}
