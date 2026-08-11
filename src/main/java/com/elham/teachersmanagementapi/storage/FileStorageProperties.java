package com.elham.teachersmanagementapi.storage;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.storage")
public record FileStorageProperties(
        /** Absolute or relative directory where files are written on disk. */
        String rootDir,
        /** URL path prefix used to serve files (must match the resource handler). */
        String publicPathPrefix,
        /** Allowed MIME types for image uploads (comma-separated in properties as a list). */
        java.util.List<String> allowedContentTypes,
        /** Max upload size in bytes (defense in depth; also set servlet multipart limits). */
        long maxFileSizeBytes) {

    public FileStorageProperties {
        if (rootDir == null || rootDir.isBlank()) {
            rootDir = "uploads";
        }
        if (publicPathPrefix == null || publicPathPrefix.isBlank()) {
            publicPathPrefix = "/media";
        }
        if (allowedContentTypes == null || allowedContentTypes.isEmpty()) {
            allowedContentTypes = java.util.List.of("image/jpeg", "image/png", "image/webp", "image/gif");
        }
        if (maxFileSizeBytes <= 0) {
            maxFileSizeBytes = 5 * 1024 * 1024L;
        }
    }
}
