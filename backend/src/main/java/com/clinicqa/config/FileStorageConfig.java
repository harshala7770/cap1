package com.clinicqa.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;
import java.nio.file.Paths;

@Configuration
public class FileStorageConfig implements WebMvcConfigurer {

    @Value("${app.upload.directory:./uploads}")
    private String uploadDirectory;

    public String getUploadDirectory() {
        return uploadDirectory;
    }

    public Path getUploadPath() {
        return Paths.get(uploadDirectory).toAbsolutePath().normalize();
    }
}
