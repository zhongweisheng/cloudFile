package com.example.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLConnection;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/api/files")
@Api(tags = "文件管理")
public class FileDownloadController {

    private static final List<String> ALLOWED_DOMAINS = Arrays.asList(
        "cdn.example.com",
        "files.example.com"
    );

    @ApiOperation("下载文件（支持本地和HTTP路径）")
    @GetMapping("/download/{fileLogicIdentity}")
    public ResponseEntity<Resource> download(@PathVariable String fileLogicIdentity) {
        try {
            String filePath = resolveFilePath(fileLogicIdentity);
            validateFilePath(filePath);
            
            Resource resource = new UrlResource(filePath);
            if (!resource.exists()) {
                return ResponseEntity.notFound().build();
            }

            // 修复：使用正确的 MIME 类型检测
            String contentType = detectContentType(resource);
            String fileName = getFileName(resource);
            
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CONTENT_DISPOSITION, 
                            "attachment; filename=\"" + fileName + "\"")
                    .body(resource);

        } catch (Exception ex) {
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 检测 MIME 类型（修复版）
     */
    private String detectContentType(Resource resource) throws IOException {
        URL url = resource.getURL();
        String protocol = url.getProtocol();
        
        // HTTP/HTTPS 资源使用默认二进制流
        if (protocol.startsWith("http")) {
            return MediaType.APPLICATION_OCTET_STREAM_VALUE;
        }
        
        // 本地文件：优先使用 Java NIO 检测
        try {
            Path path = Paths.get(url.toURI());
            String mimeType = Files.probeContentType(path);
            if (mimeType != null) {
                return mimeType;
            }
        } catch (Exception e) {
            // 降级到文件名检测
        }
        
        // 兜底方案：根据文件名猜测
        String fileName = resource.getFilename();
        if (fileName != null) {
            String guessed = URLConnection.guessContentTypeFromName(fileName);
            if (guessed != null) {
                return guessed;
            }
        }
        
        return MediaType.APPLICATION_OCTET_STREAM_VALUE;
    }

    /**
     * 从 Resource 中提取文件名
     */
    private String getFileName(Resource resource) {
        String fileName = resource.getFilename();
        if (fileName != null) {
            return fileName;
        }
        
        // 对于URL资源，从路径中提取
        try {
            String path = resource.getURL().getPath();
            int lastSlash = path.lastIndexOf('/');
            return lastSlash >= 0 ? path.substring(lastSlash + 1) : "download.bin";
        } catch (IOException e) {
            return "download.bin";
        }
    }

    // ... resolveFilePath 和 validateFilePath 方法保持不变 ...
    private String resolveFilePath(String fileLogicIdentity) {
        if (fileLogicIdentity.startsWith("http://") || fileLogicIdentity.startsWith("https://")) {
            return fileLogicIdentity;
        }
        return Paths.get("uploads", fileLogicIdentity).toAbsolutePath().normalize().toString();
    }

    private void validateFilePath(String filePath) throws MalformedURLException {
        URL url = new URL(filePath);
        String protocol = url.getProtocol();
        
        if (!Arrays.asList("file", "http", "https").contains(protocol)) {
            throw new SecurityException("不支持的协议: " + protocol);
        }

        if (protocol.startsWith("http")) {
            String host = url.getHost();
            if (!ALLOWED_DOMAINS.contains(host)) {
                throw new SecurityException("禁止访问的域名: " + host);
            }
            if (isInternalIp(host)) {
                throw new SecurityException("禁止访问内网地址");
            }
        }
    }

    private boolean isInternalIp(String host) {
        return host.equals("localhost") || host.startsWith("127.") || 
               host.startsWith("192.168.") || host.startsWith("10.") ||
               host.startsWith("172.");
    }
}