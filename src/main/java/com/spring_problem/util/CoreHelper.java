package com.spring_problem.util;

import com.spring_problem.exception.FileStorageException;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.BeanWrapper;
import org.springframework.beans.BeanWrapperImpl;
import org.springframework.util.StringUtils;

import java.beans.PropertyDescriptor;
import java.util.HashSet;
import java.util.Set;

public class CoreHelper {
    public static void copyNonNullProperties(Object source, Object target) {
        BeanUtils.copyProperties(source, target, getNullPropertyNames(source));
    }

    private static String[] getNullPropertyNames(Object source) {
        final BeanWrapper src = new BeanWrapperImpl(source);
        PropertyDescriptor[] pds = src.getPropertyDescriptors();

        Set<String> emptyNames = new HashSet<>();
        for (PropertyDescriptor pd : pds) {
            Object srcValue = src.getPropertyValue(pd.getName());
            if (srcValue == null) emptyNames.add(pd.getName());
        }
        return emptyNames.toArray(new String[0]);
    }

    public static boolean isValidEmail(String identifier) {
        return identifier != null && identifier.contains("@") &&
                identifier.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    }

    public static String cleanFilePath(String filePath) {
        if (!StringUtils.hasText(filePath)) {
            throw new FileStorageException("File path cannot be empty");
        }

        // Normalize path separators and remove dangerous sequences
        String cleaned = filePath
                .replace("\\", "/")        // Normalize to forward slashes
                .replaceAll("/+", "/")     // Replace multiple slashes with single
                .replaceAll("\\.\\./", "") // Remove parent directory references
                .replaceAll("^\\.\\./", "") // Remove leading parent directory references
                .replaceAll("/\\.\\./?$", "") // Remove trailing parent directory references
                .trim();

        // Remove leading slash if present
        if (cleaned.startsWith("/")) {
            cleaned = cleaned.substring(1);
        }

        if (cleaned.isEmpty()) {
            throw new FileStorageException("File path is invalid after cleaning");
        }

        return cleaned;
    }

    public static String getFileExtension(String fileName) {
        if (!StringUtils.hasText(fileName)) {
            throw new FileStorageException("File name cannot be empty");
        }
        int lastDotIndex = fileName.lastIndexOf('.');
        return lastDotIndex > 0 ? fileName.substring(lastDotIndex + 1) : "";
    }

    @SuppressWarnings("BooleanMethodIsAlwaysInverted")
    public static boolean isNullOrEmpty(String str) {
        return str == null || str.trim().isEmpty();
    }
}
