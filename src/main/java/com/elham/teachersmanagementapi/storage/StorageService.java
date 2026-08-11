package com.elham.teachersmanagementapi.storage;

/**
 * Abstraction over file persistence so the domain/API layer does not depend on local disk.
 * In production this is often swapped for S3/GCS without changing controllers.
 */
public interface StorageService {

    /**
     * Stores an uploaded file under {@code folder} (e.g. {@code students}) and returns a
     * public-relative path suitable for saving in {@code photo_url} (e.g. {@code /media/students/uuid.jpg}).
     */
    String store(org.springframework.web.multipart.MultipartFile file, String folder);

    /** Deletes a previously stored file by its public-relative path. No-op if missing/blank. */
    void deleteIfExists(String publicRelativePath);
}
