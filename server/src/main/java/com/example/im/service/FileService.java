package com.example.im.service;

import com.example.im.entity.FileRecord;
import com.example.im.mapper.FileRecordMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class FileService {

    private final FileRecordMapper fileRecordMapper;

    @Autowired
    public FileService(FileRecordMapper fileRecordMapper) {
        this.fileRecordMapper = fileRecordMapper;
    }

    public FileRecord saveFile(String sender, String receiver, MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IOException("上传文件为空");
        }
        String originalName = file.getOriginalFilename();
        if (!StringUtils.hasText(originalName)) {
            originalName = "unknown.dat";
        }
        Path uploadDir = Paths.get("upload");
        Files.createDirectories(uploadDir);

        String savedName = UUID.randomUUID() + "_" + originalName;
        Path target = uploadDir.resolve(savedName);
        Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

        FileRecord record = new FileRecord();
        record.setSender(sender);
        record.setReceiver(receiver);
        record.setOriginalName(originalName);
        record.setSavedName(savedName);
        record.setFileSize(file.getSize());
        record.setFilePath(target.toAbsolutePath().toString());
        fileRecordMapper.insert(record);
        return record;
    }

    public FileRecord findById(Long id) {
        return fileRecordMapper.selectById(id);
    }
}
