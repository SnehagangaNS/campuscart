package com.campuscart.service.impl;

import com.campuscart.config.AppProperties;
import com.campuscart.exception.BadRequestException;
import com.campuscart.exception.FileStorageException;
import com.campuscart.service.FileStorageService;
import com.campuscart.validation.ValidationPatterns;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.UUID;

@Service
public class LocalFileStorageService implements FileStorageService {

    private final Path uploadRoot;
    private final long maxImageSizeBytes;

    public LocalFileStorageService(AppProperties appProperties) {
        this.uploadRoot = Paths.get(appProperties.getUpload().getDir()).toAbsolutePath().normalize();
        this.maxImageSizeBytes = appProperties.getUpload().getMaxImageSizeBytes();
    }

    @PostConstruct
    public void init() {
        try {
            Files.createDirectories(uploadRoot.resolve("products"));
            Files.createDirectories(uploadRoot.resolve("seed"));
        } catch (IOException ex) {
            throw new FileStorageException("Could not initialize upload directories.", ex);
        }
    }

    @Override
    public StoredFile storeProductImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Uploaded image file cannot be empty.");
        }

        if (file.getSize() > maxImageSizeBytes) {
            throw new BadRequestException("Each image must be 5 MB or smaller.");
        }

        String contentType = file.getContentType() != null
                ? file.getContentType().toLowerCase(Locale.ROOT)
                : "";
        if (!ValidationPatterns.ALLOWED_IMAGE_CONTENT_TYPES.contains(contentType)) {
            throw new BadRequestException("Only JPG, JPEG, PNG, and WEBP image formats are supported.");
        }

        String originalName = StringUtils.cleanPath(
                file.getOriginalFilename() != null ? file.getOriginalFilename() : "image.jpg");
        String extension = extractExtension(originalName);
        if (!ValidationPatterns.ALLOWED_IMAGE_EXTENSIONS.contains(extension)) {
            throw new BadRequestException("Invalid image file extension. Allowed: .jpg, .jpeg, .png, .webp");
        }

        String storedFileName = UUID.randomUUID() + extension;
        Path targetDir = uploadRoot.resolve("products").normalize();
        Path targetPath = targetDir.resolve(storedFileName).normalize();

        if (!targetPath.startsWith(targetDir)) {
            throw new FileStorageException("Invalid file destination path.");
        }

        try (InputStream inputStream = file.getInputStream()) {
            Files.copy(inputStream, targetPath, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ex) {
            throw new FileStorageException("Failed to store uploaded image.", ex);
        }

        return new StoredFile(
                storedFileName,
                "/uploads/products/" + storedFileName,
                contentType,
                file.getSize()
        );
    }

    @Override
    public void deleteByUrl(String imageUrl) {
        if (!StringUtils.hasText(imageUrl) || !imageUrl.startsWith("/uploads/products/")) {
            return;
        }
        String fileName = imageUrl.substring("/uploads/products/".length());
        Path target = uploadRoot.resolve("products").resolve(fileName).normalize();
        if (target.startsWith(uploadRoot.resolve("products"))) {
            try {
                Files.deleteIfExists(target);
            } catch (IOException ignored) {
                // Best-effort cleanup
            }
        }
    }

    private String extractExtension(String filename) {
        int idx = filename.lastIndexOf('.');
        if (idx < 0) {
            return "";
        }
        return filename.substring(idx).toLowerCase(Locale.ROOT);
    }
}
