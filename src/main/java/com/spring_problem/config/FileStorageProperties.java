package com.spring_problem.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;

@ConfigurationProperties(prefix = "app.file-storage")
@Data
@Component
public class FileStorageProperties {
    private String basePath;
    private List<String> allowedExtensions;
    private long maxFileSize;

}
