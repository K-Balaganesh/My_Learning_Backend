package com.example.samplepage.service;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.*;

@Service
public class FileStorageService {

    @Value("${file.upload-dir}")
    private String uploadDir;

    private Path fileStorageLocation;

    /**
     * Initialize the storage directory
     */
    @PostConstruct
    public void init() {
        try {
            // Resolve the path and create directories if not exist
            fileStorageLocation = Paths.get(uploadDir).toAbsolutePath().normalize();
            Files.createDirectories(fileStorageLocation);
        } catch (Exception e) {
            throw new RuntimeException("Could not initialize storage directory: " + uploadDir, e);
        }
    }

    /**
     * Store a file in the upload directory
     * @param file MultipartFile uploaded from frontend
     * @return stored filename
     */
    public String storeFile(MultipartFile file) {
        try {
            // Clean filename
            String fileName = StringUtils.cleanPath(file.getOriginalFilename());

            // Prevent path traversal attack
            if (fileName.contains("..")) {
                throw new RuntimeException("Invalid filename: " + fileName);
            }

            Path targetLocation = fileStorageLocation.resolve(fileName);
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);
            return fileName;
        } catch (Exception e) {
            throw new RuntimeException("Could not store file: " + file.getOriginalFilename(), e);
        }
    }

    /**
     * Load a file as Resource for download
     * @param fileName name of the file to load
     * @return Resource for download
     */
    public Resource loadFileAsResource(String fileName) {
        try {
            Path filePath = fileStorageLocation.resolve(fileName).normalize();
            if (!Files.exists(filePath)) {
                throw new RuntimeException("File not found: " + fileName);
            }
            return new UrlResource(filePath.toUri());
        } catch (Exception e) {
            throw new RuntimeException("File not found: " + fileName, e);
        }
    }

    /**
     * Get the absolute path of the storage directory
     */
    public Path getFileStorageLocation() {
        return fileStorageLocation;
    }
}
