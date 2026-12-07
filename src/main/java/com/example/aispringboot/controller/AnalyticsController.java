package com.example.aispringboot.controller;

import com.example.aispringboot.common.Result;
import com.example.aispringboot.service.AnalyticsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/data-analytics")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    // 获取后台统计总览和最近7天趋势
    @GetMapping("/overview")
    public Result<?> overview() {
        return Result.ok(analyticsService.overview());
    }
}
