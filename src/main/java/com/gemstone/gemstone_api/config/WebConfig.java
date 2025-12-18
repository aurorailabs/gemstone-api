package com.gemstone.gemstone_api.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Paths;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Value("${file.upload.category.base:uploads/categories}")
    private String categoryUploadBase;

    @Value("${file.upload.dir:uploads}")
    private String uploadDir;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Serve uploaded category images
        String categoryPath = Paths.get(categoryUploadBase).toAbsolutePath().toString();
        registry.addResourceHandler("/uploads/categories/**")
                .addResourceLocations("file:" + categoryPath + "/");
        
        // Serve general uploaded images (from API upload endpoint)
        String generalUploadPath = Paths.get(uploadDir).toAbsolutePath().toString();
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:" + generalUploadPath + "/");
    }
}

