package com.example.epp.common.controller;

import com.example.epp.common.result.Result;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 文件上传 Controller
 */
@RestController
@RequestMapping("/common")
@CrossOrigin(originPatterns = {"http://localhost:*", "http://127.0.0.1:*"}, allowCredentials = "true")
public class FileUploadController {

    @Value("${file.upload.path:./uploads}")
    private String uploadPath;

    @Value("${file.upload.max-size:10485760}")
    private long maxFileSize;

    @Value("${server.url:http://localhost:8080}")
    private String serverUrl;

    /**
     * 单文件上传
     */
    @PostMapping("/upload")
    public Result<Map<String, Object>> uploadFile(@RequestParam("file") MultipartFile file) {
        try {
            // 1. 验证文件
            if (file.isEmpty()) {
                return Result.error(400, "文件不能为空");
            }

            // 2. 验证文件大小
            if (file.getSize() > maxFileSize) {
                return Result.error(400, "文件大小不能超过 10MB");
            }

            // 3. 验证文件类型
            String contentType = file.getContentType();
            if (!isValidFileType(contentType)) {
                return Result.error(400, "不支持的文件类型");
            }

            // 4. 生成文件名
            String originalFilename = file.getOriginalFilename();
            String extension = getFileExtension(originalFilename);
            String filename = UUID.randomUUID().toString().replace("-", "") + extension;

            // 5. 创建上传目录（按日期分类）
            String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
            Path uploadDir = Paths.get(uploadPath, datePath);
            Files.createDirectories(uploadDir);

            // 6. 保存文件
            Path filePath = uploadDir.resolve(filename);
            file.transferTo(filePath);

            // 7. 生成访问 URL
            String fileUrl = serverUrl + "/uploads/" + datePath + "/" + filename;

            Map<String, Object> result = new HashMap<>();
            result.put("url", fileUrl);
            result.put("filename", originalFilename);
            result.put("size", file.getSize());
            result.put("type", contentType);

            return Result.success(result);
        } catch (IOException e) {
            return Result.error(500, "文件上传失败：" + e.getMessage());
        }
    }

    /**
     * 多文件上传
     */
    @PostMapping("/upload/batch")
    public Result<Map<String, Object>> uploadFiles(@RequestParam("files") MultipartFile[] files) {
        try {
            if (files == null || files.length == 0) {
                return Result.error(400, "文件不能为空");
            }

            java.util.List<Map<String, Object>> uploadedFiles = new java.util.ArrayList<>();
            int successCount = 0;
            int failCount = 0;

            for (MultipartFile file : files) {
                if (file.isEmpty()) {
                    failCount++;
                    continue;
                }

                try {
                    // 验证文件大小
                    if (file.getSize() > maxFileSize) {
                        failCount++;
                        continue;
                    }

                    // 验证文件类型
                    if (!isValidFileType(file.getContentType())) {
                        failCount++;
                        continue;
                    }

                    // 生成文件名
                    String originalFilename = file.getOriginalFilename();
                    String extension = getFileExtension(originalFilename);
                    String filename = UUID.randomUUID().toString().replace("-", "") + extension;

                    // 创建上传目录
                    String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
                    Path uploadDir = Paths.get(uploadPath, datePath);
                    Files.createDirectories(uploadDir);

                    // 保存文件
                    Path filePath = uploadDir.resolve(filename);
                    file.transferTo(filePath);

                    // 生成访问 URL
                    String fileUrl = serverUrl + "/uploads/" + datePath + "/" + filename;

                    Map<String, Object> fileInfo = new HashMap<>();
                    fileInfo.put("url", fileUrl);
                    fileInfo.put("filename", originalFilename);
                    fileInfo.put("size", file.getSize());
                    uploadedFiles.add(fileInfo);
                    successCount++;
                } catch (Exception e) {
                    failCount++;
                }
            }

            Map<String, Object> result = new HashMap<>();
            result.put("files", uploadedFiles);
            result.put("successCount", successCount);
            result.put("failCount", failCount);

            return Result.success(result);
        } catch (Exception e) {
            return Result.error(500, "文件上传失败：" + e.getMessage());
        }
    }

    /**
     * 验证文件类型
     */
    private boolean isValidFileType(String contentType) {
        if (contentType == null) {
            return false;
        }
        return contentType.startsWith("image/") ||
                contentType.equals("application/pdf") ||
                contentType.equals("application/msword") ||
                contentType.equals("application/vnd.openxmlformats-officedocument.wordprocessingml.document") ||
                contentType.startsWith("text/");
    }

    /**
     * 获取文件扩展名
     */
    private String getFileExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            return "";
        }
        return filename.substring(filename.lastIndexOf(".")).toLowerCase();
    }
}

