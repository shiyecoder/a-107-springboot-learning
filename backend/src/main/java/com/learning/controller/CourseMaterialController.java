package com.learning.controller;

import com.learning.common.Result;
import com.learning.entity.CourseMaterial;
import com.learning.service.CourseMaterialService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;

@Api(tags = "课程资料管理")
@RestController
@RequestMapping("/course/material")
@RequiredArgsConstructor
public class CourseMaterialController {

    private final CourseMaterialService materialService;

    @Value("${file.upload-path:./upload}")
    private String uploadPath;

    @Value("${file.access-path:/upload}")
    private String accessPath;

    @ApiOperation("获取课程资料列表")
    @GetMapping("/list/{courseId}")
    public Result<List<CourseMaterial>> list(@PathVariable Long courseId) {
        return Result.success(materialService.selectMaterialsByCourseId(courseId));
    }

    @ApiOperation("新增课程资料")
    @PostMapping
    public Result<Void> add(@RequestBody CourseMaterial material) {
        material.setCreateTime(LocalDateTime.now());
        material.setUpdateTime(LocalDateTime.now());
        materialService.insertMaterial(material);
        return Result.success();
    }

    @ApiOperation("删除课程资料")
    @DeleteMapping("/{id}")
    public Result<Void> remove(@PathVariable Long id) {
        materialService.deleteMaterial(id);
        return Result.success();
    }

    @ApiOperation("下载课程资料")
    @GetMapping("/download/{id}")
    public void download(@PathVariable Long id, HttpServletResponse response) throws IOException {
        CourseMaterial material = materialService.getById(id);
        if (material == null || !StringUtils.hasText(material.getFileUrl())) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        Path filePath = resolveLocalPath(material.getFileUrl());
        if (filePath == null || !Files.exists(filePath)) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        String downloadFileName = StringUtils.hasText(material.getFileName())
                ? material.getFileName()
                : filePath.getFileName().toString();
        String encodedName = URLEncoder.encode(downloadFileName, StandardCharsets.UTF_8.name())
                .replaceAll("\\+", "%20");

        String contentType = Files.probeContentType(filePath);
        if (!StringUtils.hasText(contentType)) {
            contentType = MediaType.APPLICATION_OCTET_STREAM_VALUE;
        }

        response.setContentType(contentType);
        response.setHeader(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + encodedName);
        response.setHeader(HttpHeaders.CONTENT_LENGTH, String.valueOf(Files.size(filePath)));

        try (InputStream inputStream = Files.newInputStream(filePath);
             OutputStream outputStream = response.getOutputStream()) {
            byte[] buffer = new byte[8192];
            int len;
            while ((len = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, len);
            }
            outputStream.flush();
            response.flushBuffer();
        }

        materialService.incrementDownloadCount(id);
    }

    private Path resolveLocalPath(String fileUrl) {
        String relativePath = fileUrl;
        if (relativePath.startsWith("http://") || relativePath.startsWith("https://")) {
            return null;
        }
        if (relativePath.startsWith(accessPath)) {
            relativePath = relativePath.substring(accessPath.length());
        }
        if (!relativePath.startsWith("/")) {
            relativePath = "/" + relativePath;
        }
        return Paths.get(uploadPath + relativePath);
    }
}
