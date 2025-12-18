package com.gemstone.gemstone_api.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class FileUploadService {

    @Value("${file.upload.category.base:uploads/categories}")
    private String categoryUploadBase;

    @Value("${file.upload.dir:uploads}")
    private String uploadDir;

    /**
     * Upload main image for a category
     * Saves to: category-name/main.{extension}
     */
    public String uploadMainImage(MultipartFile file, String categoryName) throws IOException {
        if (file == null || file.isEmpty()) {
            return null;
        }

        // Sanitize category name for directory name
        String sanitizedCategoryName = sanitizeFileName(categoryName);
        
        // Get file extension
        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }

        // Create directory structure: category-name/
        Path categoryDir = Paths.get(categoryUploadBase, sanitizedCategoryName);
        Files.createDirectories(categoryDir);

        // Save file as: category-name/main.{extension}
        String filename = "main" + extension;
        Path filePath = categoryDir.resolve(filename);

        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        // Return relative path for web access
        return "/" + categoryUploadBase.replace("\\", "/") + "/" + sanitizedCategoryName + "/" + filename;
    }

    /**
     * Upload multiple gallery images for a category
     * Saves to: category-name/image-{index}.{extension}
     */
    public List<String> uploadGalleryImages(MultipartFile[] files, String categoryName) throws IOException {
        List<String> uploadedPaths = new ArrayList<>();

        if (files == null || files.length == 0) {
            return uploadedPaths;
        }

        // Sanitize category name for directory name
        String sanitizedCategoryName = sanitizeFileName(categoryName);

        // Create directory structure: category-name/
        Path categoryDir = Paths.get(categoryUploadBase, sanitizedCategoryName);
        Files.createDirectories(categoryDir);

        int index = 1;
        for (MultipartFile file : files) {
            if (file != null && !file.isEmpty()) {
                // Get file extension
                String originalFilename = file.getOriginalFilename();
                String extension = "";
                if (originalFilename != null && originalFilename.contains(".")) {
                    extension = originalFilename.substring(originalFilename.lastIndexOf("."));
                }

                // Save file as: category-name/image-{index}.{extension}
                String filename = "image-" + index + extension;
                Path filePath = categoryDir.resolve(filename);

                Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

                // Return relative path for web access
                String relativePath = "/" + categoryUploadBase.replace("\\", "/") + "/" + sanitizedCategoryName + "/" + filename;
                uploadedPaths.add(relativePath);

                index++;
            }
        }

        return uploadedPaths;
    }

    /**
     * Sanitize file name to be safe for directory/file names
     */
    private String sanitizeFileName(String fileName) {
        if (fileName == null) {
            return "category-" + UUID.randomUUID().toString().substring(0, 8);
        }
        // Remove or replace invalid characters
        return fileName.replaceAll("[^a-zA-Z0-9-_]", "-")
                      .replaceAll("-+", "-")
                      .toLowerCase()
                      .trim();
    }

    /**
     * Upload a single file to a specified directory
     * Used for immediate image uploads via API
     */
    public String uploadFile(MultipartFile file, String subDirectory, String fileNamePrefix) throws IOException {
        if (file == null || file.isEmpty()) {
            return null;
        }

        // Get file extension
        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }

        // Create directory structure
        Path uploadPath = Paths.get(uploadDir, subDirectory);
        Files.createDirectories(uploadPath);

        // Generate unique filename
        String fileName = fileNamePrefix + "_" + System.currentTimeMillis() + extension;
        Path filePath = uploadPath.resolve(fileName);

        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        // Return relative path for web access
        return "/" + uploadDir.replace("\\", "/") + "/" + subDirectory.replace("\\", "/") + "/" + fileName;
    }

    /**
     * Delete category directory and all its contents
     */
    public void deleteCategoryDirectory(String categoryName) throws IOException {
        String sanitizedCategoryName = sanitizeFileName(categoryName);
        Path categoryDir = Paths.get(categoryUploadBase, sanitizedCategoryName);
        
        if (Files.exists(categoryDir)) {
            Files.walk(categoryDir)
                 .sorted((a, b) -> b.compareTo(a)) // Delete files before directories
                 .forEach(path -> {
                     try {
                         Files.delete(path);
                     } catch (IOException e) {
                         // Log error but continue
                         System.err.println("Error deleting file: " + path + " - " + e.getMessage());
                     }
                 });
        }
    }
}

