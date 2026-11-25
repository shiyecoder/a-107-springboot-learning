package com.learning.controller;

import com.learning.common.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 文件上传控制器
 */
@Api(tags = "文件管理")
@RestController
@RequestMapping("/file")
public class FileController {

    @Value("${file.upload-path:./upload}")
    private String uploadPath;

    @Value("${file.access-path:/upload}")
    private String accessPath;

    /**
     * 上传图片
     */
    @ApiOperation("上传图片")
    @PostMapping("/upload/image")
    public Result<Map<String, String>> uploadImage(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return Result.error("请选择要上传的文件");
        }

        // 验证文件类型
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            return Result.error("只能上传图片文件");
        }

        // 验证文件大小（最大5MB）
        if (file.getSize() > 5 * 1024 * 1024) {
            return Result.error("图片大小不能超过5MB");
        }

        try {
            // 生成文件名
            String originalFilename = file.getOriginalFilename();
            String ext = originalFilename != null ? 
                originalFilename.substring(originalFilename.lastIndexOf(".")) : ".jpg";
            String fileName = UUID.randomUUID().toString().replace("-", "") + ext;
            
            // 按日期分目录存储
            String dateDir = new SimpleDateFormat("yyyy/MM/dd").format(new Date());
            String relativePath = "/images/" + dateDir + "/" + fileName;
            
            // 创建目录
            Path dirPath = Paths.get(uploadPath + "/images/" + dateDir);
            if (!Files.exists(dirPath)) {
                Files.createDirectories(dirPath);
            }
            
            // 保存文件
            Path filePath = Paths.get(uploadPath + relativePath);
            file.transferTo(filePath.toFile());
            
            // 返回访问路径
            Map<String, String> result = new HashMap<>();
            result.put("url", accessPath + relativePath);
            result.put("fileName", fileName);
            
            return Result.success(result);
        } catch (IOException e) {
            e.printStackTrace();
            return Result.error("文件上传失败：" + e.getMessage());
        }
    }

    /**
     * 上传文件（通用）
     */
    @ApiOperation("上传文件")
    @PostMapping("/upload")
    public Result<Map<String, String>> uploadFile(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return Result.error("请选择要上传的文件");
        }

        // 验证文件大小（最大50MB）
        if (file.getSize() > 50 * 1024 * 1024) {
            return Result.error("文件大小不能超过50MB");
        }

        try {
            // 生成文件名
            String originalFilename = file.getOriginalFilename();
            String ext = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                ext = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            String fileName = UUID.randomUUID().toString().replace("-", "") + ext;
            
            // 按日期分目录存储
            String dateDir = new SimpleDateFormat("yyyy/MM/dd").format(new Date());
            String relativePath = "/files/" + dateDir + "/" + fileName;
            
            // 创建目录
            Path dirPath = Paths.get(uploadPath + "/files/" + dateDir);
            if (!Files.exists(dirPath)) {
                Files.createDirectories(dirPath);
            }
            
            // 保存文件
            Path filePath = Paths.get(uploadPath + relativePath);
            file.transferTo(filePath.toFile());
            
            // 返回结果
            Map<String, String> result = new HashMap<>();
            result.put("url", accessPath + relativePath);
            result.put("fileName", originalFilename);
            result.put("fileSize", String.valueOf(file.getSize()));
            
            return Result.success(result);
        } catch (IOException e) {
            e.printStackTrace();
            return Result.error("文件上传失败：" + e.getMessage());
        }
    }

    /**
     * 访问上传的文件
     */
    @GetMapping("/download/**")
    public void download(HttpServletRequest request, HttpServletResponse response) {
        try {
            String uri = request.getRequestURI();
            String filePath = uri.replace("/file/download", "");
            
            Path path = Paths.get(uploadPath + filePath);
            if (!Files.exists(path)) {
                response.setStatus(404);
                return;
            }
            
            // 设置响应头
            String contentType = Files.probeContentType(path);
            if (contentType != null) {
                response.setContentType(contentType);
            }
            
            // 输出文件
            try (InputStream is = Files.newInputStream(path);
                 OutputStream os = response.getOutputStream()) {
                byte[] buffer = new byte[4096];
                int bytesRead;
                while ((bytesRead = is.read(buffer)) != -1) {
                    os.write(buffer, 0, bytesRead);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
