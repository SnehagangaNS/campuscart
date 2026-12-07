package com.campuscart.service;

import org.springframework.web.multipart.MultipartFile;

public interface FileStorageService {
    StoredFile storeProductImage(MultipartFile file);
    void deleteByUrl(String imageUrl);

    record StoredFile(String fileName, String imageUrl, String contentType, long size) {}
}
