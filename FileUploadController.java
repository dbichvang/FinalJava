package com.tanlinh.shopease.controllers;

import com.tanlinh.shopease.services.FileUploadService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/upload")
@RequiredArgsConstructor
public class FileUploadController {

    private final FileUploadService fileUploadService;

    @PostMapping("/{folder}")
    public ResponseEntity<String> uploadFile(
            @RequestParam(value = "file", required = false) MultipartFile file,
            @PathVariable String folder) {
        // Kiểm tra nếu không có file
        if (file == null || file.isEmpty()) {
            // Nếu không có file, API vẫn hoạt động bình thường
            return ResponseEntity.ok("No file uploaded. Proceeding without file.");
        }
        String fileUrl = fileUploadService.uploadFile(file, folder);
        return ResponseEntity.ok(fileUrl);
    }
}