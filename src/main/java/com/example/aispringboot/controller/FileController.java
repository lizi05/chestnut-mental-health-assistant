package com.example.aispringboot.controller;

import com.example.aispringboot.common.Result;
import com.example.aispringboot.service.CurrentUser;
import com.example.aispringboot.service.FileStorageService;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api/file")
public class FileController {

    private final FileStorageService fileStorageService;
    private final CurrentUser currentUser;

    public FileController(FileStorageService fileStorageService, CurrentUser currentUser) {
        this.fileStorageService = fileStorageService;
        this.currentUser = currentUser;
    }

    // 管理员上传文章图片
    @PostMapping("/upload")
    public Result<?> upload(@RequestParam("file") MultipartFile file) throws IOException {
        currentUser.requireAdmin();
        return Result.ok(fileStorageService.store(file));
    }

    // 根据文件名读取图片并设置响应类型
    @GetMapping("/content/{name}")
    public ResponseEntity<Resource> content(@PathVariable String name) throws IOException {
        Resource resource = fileStorageService.load(name);
        String contentType =
                name.endsWith("png")
                        ? "image/png"
                        : name.endsWith("gif") ? "image/gif" : "image/jpeg";
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header("X-Content-Type-Options", "nosniff")
                .body(resource);
    }
}
