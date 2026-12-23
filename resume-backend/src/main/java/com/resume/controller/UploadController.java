package com.resume.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin")
public class UploadController {

    private static final String UPLOAD_DIR = "uploads/images/";
    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
        "image/jpeg", "image/png", "image/gif", "image/webp"
    );
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(
        ".jpg", ".jpeg", ".png", ".gif", ".webp"
    );
    private static final long MAX_FILE_SIZE = 2 * 1024 * 1024;

    @PostMapping("/upload")
    public Map<String, String> uploadImage(@RequestParam("file") MultipartFile file) {
        Map<String, String> result = new HashMap<>();

        if (file.isEmpty()) {
            result.put("error", "文件为空");
            return result;
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            result.put("error", "文件大小不能超过2MB");
            return result;
        }

        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType)) {
            result.put("error", "仅支持上传 JPG/PNG/GIF/WebP 格式图片");
            return result;
        }

        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !originalFilename.contains(".")) {
            result.put("error", "无效的文件名");
            return result;
        }
        String extension = originalFilename.substring(originalFilename.lastIndexOf(".")).toLowerCase();
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            result.put("error", "仅支持上传 JPG/PNG/GIF/WebP 格式图片");
            return result;
        }

        String safeName = new File(originalFilename).getName();
        if (!originalFilename.equals(safeName)) {
            result.put("error", "无效的文件名");
            return result;
        }

        try {
            File uploadDir = new File(UPLOAD_DIR);
            if (!uploadDir.exists()) {
                uploadDir.mkdirs();
            }
            String newFilename = UUID.randomUUID().toString() + extension;
            Path filePath = Paths.get(UPLOAD_DIR, newFilename);
            Files.write(filePath, file.getBytes());
            result.put("url", "/uploads/images/" + newFilename);
        } catch (IOException e) {
            result.put("error", "上传失败，请稍后重试");
        }
        return result;
    }
}
