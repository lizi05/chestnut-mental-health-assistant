package com.example.aispringboot.service;

import com.example.aispringboot.exception.BusinessException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;

@Service
public class FileStorageService {

    private final Path uploadDirectory;

    public FileStorageService(@Value("${app.storage.upload-dir:./uploads}") String directory) {
        uploadDirectory = Path.of(directory).toAbsolutePath().normalize();
    }

    // 校验图片大小和实际格式，再保存到配置的目录
    public Map<String, Object> store(MultipartFile file) throws IOException {
        if (file.isEmpty() || file.getSize() > 5 * 1024 * 1024) {
            throw new BusinessException("图片大小必须在1字节至5MB之间");
        }
        String imageFormat;
        try (ImageInputStream stream = ImageIO.createImageInputStream(file.getInputStream())) {
            Iterator<ImageReader> readers = ImageIO.getImageReaders(stream);
            if (!readers.hasNext()) {
                throw new BusinessException("请选择PNG、JPEG或GIF图片");
            }
            ImageReader reader = readers.next();
            try {
                reader.setInput(stream);
                imageFormat = reader.getFormatName().toLowerCase();
                if (!Set.of("png", "jpeg", "gif").contains(imageFormat)
                        || (long) reader.getWidth(0) * reader.getHeight(0) > 25000000L) {
                    throw new BusinessException("图片格式或尺寸不支持");
                }
            } finally {
                reader.dispose();
            }
        }
        String fileName =
                UUID.randomUUID() + "." + (imageFormat.equals("jpeg") ? "jpg" : imageFormat);
        Files.createDirectories(uploadDirectory);
        Path filePath = uploadDirectory.resolve(fileName);
        try (InputStream input = file.getInputStream()) {
            Files.copy(input, filePath);
        }
        return Map.of(
                "fileName", fileName,
                "filePath", "/api/file/content/" + fileName,
                "fileSize", file.getSize());
    }

    // 校验文件名和路径，禁止访问上传目录之外的文件
    public Resource load(String fileName) throws IOException {
        if (!fileName.matches("[0-9a-f-]{36}[.](png|jpg|gif)")) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "文件不存在");
        }
        Path filePath = uploadDirectory.resolve(fileName).normalize();
        if (!filePath.startsWith(uploadDirectory)
                || !Files.isRegularFile(filePath, LinkOption.NOFOLLOW_LINKS)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "文件不存在");
        }
        return new UrlResource(filePath.toUri());
    }
}
