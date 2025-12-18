package com.gemstone.gemstone_api.controller;

import com.gemstone.gemstone_api.service.FileUploadService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/upload")
public class ImageUploadController {

    @Autowired
    private FileUploadService fileUploadService;

    @PostMapping("/images")
    public ResponseEntity<Map<String, Object>> uploadImages(
            @RequestParam("images") MultipartFile[] files,
            @RequestParam(value = "targetPath", required = false, defaultValue = "categories") String targetPath) {
        
        Map<String, Object> response = new HashMap<>();
        List<Map<String, String>> uploadedFiles = new ArrayList<>();

        try {
            if (files == null || files.length == 0) {
                response.put("error", Map.of("message", "No files provided"));
                return ResponseEntity.badRequest().body(response);
            }

            for (MultipartFile file : files) {
                if (!file.isEmpty()) {
                    try {
                        // Generate a unique filename prefix
                        String fileNamePrefix = "img_" + System.currentTimeMillis() + "_" + (uploadedFiles.size() + 1);
                        String filePath = fileUploadService.uploadFile(file, targetPath, fileNamePrefix);
                        
                        if (filePath != null) {
                            Map<String, String> fileInfo = new HashMap<>();
                            fileInfo.put("url", filePath);
                            fileInfo.put("path", filePath);
                            fileInfo.put("name", file.getOriginalFilename());
                            uploadedFiles.add(fileInfo);
                        }
                    } catch (Exception e) {
                        // Log error but continue with other files
                        System.err.println("Error uploading file: " + file.getOriginalFilename() + " - " + e.getMessage());
                    }
                }
            }

            if (uploadedFiles.isEmpty()) {
                response.put("error", Map.of("message", "No files were uploaded successfully"));
                return ResponseEntity.badRequest().body(response);
            }

            Map<String, Object> data = new HashMap<>();
            data.put("files", uploadedFiles);
            response.put("data", data);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("error", Map.of("message", "An error occurred while uploading files. Please contact the administrator."));
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
}

