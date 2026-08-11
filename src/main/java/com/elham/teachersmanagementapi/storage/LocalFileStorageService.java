package com.elham.teachersmanagementapi.storage;

import com.elham.teachersmanagementapi.exception.InvalidFileException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

/**
 * Local-disk implementation used for development and simple deployments.
 * Filenames are UUIDs so clients cannot overwrite arbitrary paths (path traversal protection).
 */
@Slf4j
@Service
public class LocalFileStorageService implements StorageService {

    private static final Map<String, String> CONTENT_TYPE_TO_EXTENSION = Map.of(
            "image/jpeg", ".jpg",
            "image/png", ".png",
            "image/webp", ".webp",
            "image/gif", ".gif");

    private final FileStorageProperties properties;
    private final Path rootLocation;

    public LocalFileStorageService(FileStorageProperties properties) {
        this.properties = properties;
        this.rootLocation = Path.of(properties.rootDir()).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.rootLocation);
        } catch (IOException ex) {
            throw new IllegalStateException("Could not create upload root directory: " + this.rootLocation, ex);
        }
    }

    @Override
    public String store(MultipartFile file, String folder) {
        validateFile(file);

        String contentType = normalizeContentType(file.getContentType());
        String extension = CONTENT_TYPE_TO_EXTENSION.get(contentType);
        if (extension == null) {
            throw new InvalidFileException("Unsupported image type: " + contentType);
        }

        String safeFolder = sanitizeFolder(folder);
        String filename = UUID.randomUUID() + extension;
        Path destinationDir = rootLocation.resolve(safeFolder).normalize();
        ensureWithinRoot(destinationDir);

        try {
            Files.createDirectories(destinationDir);
            Path destination = destinationDir.resolve(filename).normalize();
            ensureWithinRoot(destination);

            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(inputStream, destination, StandardCopyOption.REPLACE_EXISTING);
            }

            // Public path Flutter (and browsers) will request
            String prefix = properties.publicPathPrefix().endsWith("/")
                    ? properties.publicPathPrefix().substring(0, properties.publicPathPrefix().length() - 1)
                    : properties.publicPathPrefix();
            return prefix + "/" + safeFolder + "/" + filename;
        } catch (IOException ex) {
            throw new InvalidFileException("Failed to store file", ex);
        }
    }

    @Override
    public void deleteIfExists(String publicRelativePath) {
        if (!StringUtils.hasText(publicRelativePath)) {
            return;
        }

        String prefix = properties.publicPathPrefix();
        if (!publicRelativePath.startsWith(prefix + "/") && !publicRelativePath.equals(prefix)) {
            log.warn("Refusing to delete path outside public prefix: {}", publicRelativePath);
            return;
        }

        String relative = publicRelativePath.substring(prefix.length());
        if (relative.startsWith("/")) {
            relative = relative.substring(1);
        }
        if (!StringUtils.hasText(relative)) {
            return;
        }

        Path target = rootLocation.resolve(relative).normalize();
        try {
            ensureWithinRoot(target);
            Files.deleteIfExists(target);
        } catch (IOException | InvalidFileException ex) {
            log.warn("Could not delete stored file {}: {}", publicRelativePath, ex.getMessage());
        }
    }

    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new InvalidFileException("File is required");
        }
        if (file.getSize() > properties.maxFileSizeBytes()) {
            throw new InvalidFileException(
                    "File exceeds max size of " + properties.maxFileSizeBytes() + " bytes");
        }

        String contentType = normalizeContentType(file.getContentType());
        Set<String> allowed = Set.copyOf(properties.allowedContentTypes().stream()
                .map(this::normalizeContentType)
                .toList());
        if (!allowed.contains(contentType)) {
            throw new InvalidFileException(
                    "Content type not allowed. Allowed: " + properties.allowedContentTypes());
        }

        // Reject path-like original names even though we ignore them for storage
        String original = file.getOriginalFilename();
        if (original != null && (original.contains("..") || original.contains("/") || original.contains("\\"))) {
            throw new InvalidFileException("Invalid original filename");
        }
    }

    private String normalizeContentType(String contentType) {
        if (contentType == null) {
            return "";
        }
        // Some clients send "image/jpeg; charset=..." — take the type only
        int semicolon = contentType.indexOf(';');
        String type = semicolon >= 0 ? contentType.substring(0, semicolon) : contentType;
        return type.trim().toLowerCase(Locale.ROOT);
    }

    private String sanitizeFolder(String folder) {
        if (!StringUtils.hasText(folder)) {
            throw new InvalidFileException("Storage folder is required");
        }
        String cleaned = folder.trim().toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_-]", "");
        if (!StringUtils.hasText(cleaned)) {
            throw new InvalidFileException("Invalid storage folder");
        }
        return cleaned;
    }

    private void ensureWithinRoot(Path path) {
        if (!path.startsWith(rootLocation)) {
            throw new InvalidFileException("Invalid storage path");
        }
    }
}
