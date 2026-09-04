package com.example.portfolio.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class FileStorageService {

    @Value("${upload.dir}")
    private String uploadDir;

    public String storeFile(MultipartFile file, String folderName) throws IOException {
        Path uploadPath = Paths.get(uploadDir, folderName);
        Files.createDirectories(uploadPath);

        String originalName = file.getOriginalFilename();
        String fileName = UUID.randomUUID() + "_" + (originalName != null ? originalName.replaceAll("\\s+", "_") : "file");
        Path targetPath = uploadPath.resolve(fileName);
        Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);
        return "/uploads/" + folderName + "/" + fileName;
    }

    public void deleteFile(String filePath) throws IOException {
        if (filePath == null || filePath.isBlank()) {
            return;
        }
        String relative = filePath.replaceFirst("/uploads/", "");
        Path path = Paths.get(uploadDir, relative);
        Files.deleteIfExists(path);
    }
}
