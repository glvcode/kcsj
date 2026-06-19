package com.example.im.controller;

import com.example.im.dto.ApiResponse;
import com.example.im.dto.WsMessage;
import com.example.im.entity.FileRecord;
import com.example.im.service.FileService;
import com.example.im.service.OnlineUserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/api/files")
public class FileController {

    private final FileService fileService;
    private final OnlineUserService onlineUserService;
    private final ObjectMapper objectMapper;

    @Autowired
    public FileController(FileService fileService,
                          OnlineUserService onlineUserService,
                          ObjectMapper objectMapper) {
        this.fileService = fileService;
        this.onlineUserService = onlineUserService;
        this.objectMapper = objectMapper;
    }

    @PostMapping("/upload")
    public ApiResponse<FileRecord> upload(@RequestParam String sender,
                                          @RequestParam String receiver,
                                          @RequestParam("file") MultipartFile file) {
        try {
            FileRecord record = fileService.saveFile(sender, receiver, file);
            if (onlineUserService.isOnline(receiver)) {
                WsMessage notice = new WsMessage();
                notice.setType("FILE_NOTICE");
                notice.setSender(sender);
                notice.setReceiver(receiver);
                notice.setContent(sender + " 给你发送了文件 " + record.getOriginalName());
                notice.setFileId(record.getId());
                notice.setFileName(record.getOriginalName());
                onlineUserService.sendToUser(receiver, objectMapper.writeValueAsString(notice));
            }
            return ApiResponse.success("文件上传成功", record);
        } catch (Exception e) {
            return ApiResponse.fail("文件上传失败: " + e.getMessage());
        }
    }

    @GetMapping("/download/{id}")
    public ResponseEntity<Resource> download(@PathVariable Long id) {
        FileRecord record = fileService.findById(id);
        if (record == null || !StringUtils.hasText(record.getFilePath())) {
            return ResponseEntity.notFound().build();
        }
        File file = new File(record.getFilePath());
        if (!file.exists()) {
            return ResponseEntity.notFound().build();
        }
        String fileName = URLEncoder.encode(record.getOriginalName(), StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + fileName)
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .contentLength(file.length())
                .body(new FileSystemResource(file));
    }
}
