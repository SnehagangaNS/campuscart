package com.campuscart.service;

import com.campuscart.dto.*;
import com.campuscart.entity.ProductCondition;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;

public interface ProductService {

    PagedResponse<ProductDto> searchProducts(
            String keyword,
            Long categoryId,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            ProductCondition condition,
            String sortBy,
            int page,
            int size,
            Long currentStudentId
    );

    List<ProductDto> getFeaturedProducts(Long currentStudentId);

    List<ProductDto> getRecentProducts(Long currentStudentId);

    List<ProductDto> getRecommendedProducts(Long currentStudentId);

    ProductDto getProductById(Long productId, Long currentStudentId);

    List<ProductDto> getMyListings(Long sellerId);

    ProductDto createProduct(Long sellerId, ProductCreateRequest request, List<MultipartFile> images);

    ProductDto updateProduct(Long sellerId, Long productId, ProductUpdateRequest request, List<MultipartFile> newImages);

    ProductDto markProductAsSold(Long sellerId, Long productId);

    void deleteProduct(Long sellerId, Long productId);
}
