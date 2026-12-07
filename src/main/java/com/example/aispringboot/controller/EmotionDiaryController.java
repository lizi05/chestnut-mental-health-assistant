package com.example.aispringboot.controller;

import com.example.aispringboot.DTO.command.EmotionDiaryCommand;
import com.example.aispringboot.common.Result;
import com.example.aispringboot.service.EmotionDiaryService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/emotion-diary")
public class EmotionDiaryController {

    private final EmotionDiaryService emotionDiaryService;

    public EmotionDiaryController(EmotionDiaryService emotionDiaryService) {
        this.emotionDiaryService = emotionDiaryService;
    }

    // 提交情绪日记
    @PostMapping
    public Result<?> create(@Valid @RequestBody EmotionDiaryCommand commandDTO) {
        return Result.ok(emotionDiaryService.create(commandDTO));
    }

    // 分页查询当前用户的日记
    @GetMapping("/page")
    public Result<?> mine(@RequestParam Map<String, String> params) {
        return Result.ok(emotionDiaryService.page(params, false));
    }

    // 管理员按条件查询日记
    @GetMapping("/admin/page")
    public Result<?> page(@RequestParam Map<String, String> params) {
        return Result.ok(emotionDiaryService.page(params, true));
    }

    // 管理员删除日记
    @DeleteMapping("/admin/{id}")
    public Result<?> delete(@PathVariable long id) {
        emotionDiaryService.delete(id);
        return Result.ok();
    }
}
