package com.example.aispringboot.common;

import com.example.aispringboot.exception.BusinessException;

import java.util.List;
import java.util.Map;

public record PageQuery(int current, int size) {

    // 兼容前端不同分页参数名，并校验页码和每页数量
    public static PageQuery from(Map<String, String> params) {
        try {
            int current =
                    Integer.parseInt(
                            params.getOrDefault(
                                    "pageNum", params.getOrDefault(
                                            "currentPage", params.getOrDefault("current", "1"))));
            int size =
                    Integer.parseInt(
                            params.getOrDefault("pageSize", params.getOrDefault("size", "10")));
            if (current < 1 || current > 1000000 || size < 1 || size > 100) {
                throw new NumberFormatException();
            }
            return new PageQuery(current, size);
        } catch (NumberFormatException ex) {
            throw new BusinessException("分页参数无效，页码必须大于0，每页1至100条");
        }
    }

    // 计算SQL分页偏移量
    public int offset() {
        return (current - 1) * size;
    }

    // 组装前端分页表格需要的响应结构
    public Map<String, Object> result(List<?> records, long total) {
        return Map.of(
                "records", records,
                "total", total,
                "current", current,
                "size", size,
                "pages", (total + size - 1) / size);
    }
}
