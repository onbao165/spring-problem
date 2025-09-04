package com.spring_problem.file_storage.service;

import com.spring_problem.config.FileStorageProperties;
import com.spring_problem.exception.FileStorageException;
import com.spring_problem.util.CoreHelper;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

@Service
@RequiredArgsConstructor
@Slf4j
public class FileStorageServiceImpl implements FileStorageService {
    private final FileStorageProperties fileStorageProperties;
    private Path fileStoragePath;

    @PostConstruct
    public void init() {
        // Normalize the file path
        fileStoragePath = Path.of(fileStorageProperties.getBasePath())
                .toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.fileStoragePath);
            log.info("Created directory: {}", fileStoragePath);
        } catch (IOException e) {
            throw new FileStorageException("Could not create the directory where the uploaded files will be stored.", e);
        }
    }

    @Override
    public String storeFile(MultipartFile file, String filePath) throws FileStorageException {
        validateFile(file);

        if (!StringUtils.hasText(filePath)) {
            throw new FileStorageException("File path cannot be empty");
        }

        try {
            // Clean and validate the file path
            String cleanFilePath = CoreHelper.cleanFilePath(filePath);

            // Resolve the full target path
            Path targetPath = this.fileStoragePath.resolve(cleanFilePath).normalize();

            // Security check: ensure the resolved path is still within the storage directory
            if (!targetPath.startsWith(this.fileStoragePath)) {
                throw new FileStorageException("File path is outside the allowed directory: " + filePath);
            }

            // Create parent directories if they don't exist
            Files.createDirectories(targetPath.getParent());

            // Copy file to the target location
            // We already cleaned the file path, so we can safely use it here
            //noinspection JvmTaintAnalysis
            Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);

            log.info("File stored successfully: {}", cleanFilePath);
            return cleanFilePath;

        } catch (IOException ex) {
            throw new FileStorageException("Could not store file at path: " + filePath + ". Please try again!", ex);
        }
    }

    @Override
    public Resource loadFileAsResource(String filePath) throws FileStorageException {
        try {
            String cleanFilePath = CoreHelper.cleanFilePath(filePath);
            Path targetPath = this.fileStoragePath.resolve(cleanFilePath).normalize();

            // Security check
            if (!targetPath.startsWith(this.fileStoragePath)) {
                throw new FileStorageException("File path is outside the allowed directory: " + filePath);
            }

            Resource resource = new UrlResource(targetPath.toUri());
            if (resource.exists()) {
                return resource;
            } else {
                throw new FileStorageException("File not found: " + filePath);
            }
        } catch (MalformedURLException ex) {
            throw new FileStorageException("File not found: " + filePath, ex);
        }
    }

    @Override
    public void deleteFile(String filePath) throws FileStorageException {
        try {
            String cleanFilePath = CoreHelper.cleanFilePath(filePath);
            Path targetPath = this.fileStoragePath.resolve(cleanFilePath).normalize();

            // Security check
            if (!targetPath.startsWith(this.fileStoragePath)) {
                throw new FileStorageException("File path is outside the allowed directory: " + filePath);
            }

            Files.deleteIfExists(targetPath);
            log.info("File deleted successfully: {}", cleanFilePath);
        } catch (IOException ex) {
            throw new FileStorageException("Could not delete file: " + filePath, ex);
        }
    }

    @Override
    public boolean fileExists(String filePath) {
        try {
            String cleanFilePath = CoreHelper.cleanFilePath(filePath);
            Path targetPath = this.fileStoragePath.resolve(cleanFilePath).normalize();

            // Security check
            if (!targetPath.startsWith(this.fileStoragePath)) {
                return false;
            }

            return Files.exists(targetPath);
        } catch (Exception ex) {
            return false;
        }
    }

    /**
     * Validate uploaded file against configured constraints
     */
    private void validateFile(MultipartFile file) throws FileStorageException {
        if (file.isEmpty()) {
            throw new FileStorageException("Failed to store empty file");
        }

        // Check file size
        if (file.getSize() > fileStorageProperties.getMaxFileSize()) {
            throw new FileStorageException("File size exceeds maximum allowed size");
        }

        // Check file extension
        String originalFilename = file.getOriginalFilename();
        if (originalFilename != null) {
            String extension = CoreHelper.getFileExtension(originalFilename).toLowerCase();
            if (!fileStorageProperties.getAllowedExtensions().contains(extension)) {
                throw new FileStorageException("File type not allowed: " + extension);
            }
        }
    }

}
