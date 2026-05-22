package com.notificationmatcher.config;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Slf4j
@Service
public class ImageStorageService {

    @Value("${notification.images.upload-dir}")
    private String uploadDir;

    private Path uploadPath;

    @PostConstruct
    public void init() throws IOException {
        uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
        Files.createDirectories(uploadPath);
        log.info("Image upload directory: {}", uploadPath);
    }

    /**
     * Saves the file to disk under a UUID-based filename and returns that filename.
     * Uses Files.copy with the input stream to avoid Tomcat's transferTo restriction.
     */
    public String save(MultipartFile file) {
        String originalName = file.getOriginalFilename();
        String extension = (originalName != null && originalName.contains("."))
                ? originalName.substring(originalName.lastIndexOf('.'))
                : "";
        String filename = UUID.randomUUID() + extension;

        try {
            Path target = uploadPath.resolve(filename);
            Files.copy(file.getInputStream(), target);
        } catch (IOException e) {
            throw new ImageStorageException("Failed to store image: " + e.getMessage(), e);
        }

        return filename;
    }

    /**
     * Deletes a file from the upload directory by its stored filename.
     */
    public void delete(String filename) {
        if (filename == null) return;
        try {
            Path target = uploadPath.resolve(filename);
            Files.deleteIfExists(target);
        } catch (IOException e) {
            log.warn("Could not delete image file {}: {}", filename, e.getMessage());
        }
    }
}
