package com.tanlinh.shopease.services;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FileUploadService {

    @Value("${file.upload-dir}")
    private String uploadDir;

    @Value("${file.upload.max-size}")
    private long maxFileSize;

    @Value("${file.upload.allowed-types}")
    private String allowedTypes;

    public String uploadFile(MultipartFile file, String folder) {
        // Validate file
        if (file.getSize() > maxFileSize) {
            throw new IllegalArgumentException("File size exceeds limit of " + (maxFileSize / 1024 / 1024) + "MB");
        }
        String contentType = file.getContentType();
        if (contentType == null || !Arrays.asList(allowedTypes.split(",")).contains(contentType)) {
            throw new IllegalArgumentException("Invalid file type. Allowed types: " + allowedTypes);
        }

        try {
            // Create folder path: uploads/{folder}
            Path folderPath = Paths.get(uploadDir, folder);
            if (!Files.exists(folderPath)) {
                Files.createDirectories(folderPath);
            }

            // Generate unique file name
            String originalFileName = file.getOriginalFilename();
            String uniqueFileName = UUID.randomUUID() + "_" + originalFileName;
            Path filePath = folderPath.resolve(uniqueFileName);

            // Save file
            Files.copy(file.getInputStream(), filePath);

            // Return file URL
            return "/uploads/" + folder + "/" + uniqueFileName;
        } catch (IOException e) {
            throw new IllegalArgumentException("Failed to store file: " + file.getOriginalFilename());
        }
    }
}