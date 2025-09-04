package com.spring_problem.file_storage.service;

import com.spring_problem.exception.FileStorageException;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

public interface FileStorageService {
    /**
     * Store a file in the file system.
     *
     * @param file     The file to store
     * @param filePath The path to store the file
     * @return The path where the file was stored
     * @throws FileStorageException If the file could not be stored
     */
    String storeFile(MultipartFile file, String filePath) throws FileStorageException;

    /**
     * Load a file as a resource.
     * Refer to <a href="https://docs.spring.io/spring-framework/docs/current/javadoc-api/org/springframework/core/io/Resource.html">...</a>
     *
     * @param filePath The path of the file to load
     * @return The resource
     * @throws FileStorageException If the file could not be loaded
     */
    Resource loadFileAsResource(String filePath) throws FileStorageException;

    /**
     * Delete a file.
     *
     * @param filePath The path of the file to delete
     * @throws FileStorageException If the file could not be deleted
     */
    void deleteFile(String filePath) throws FileStorageException;

    boolean fileExists(String filePath);
}