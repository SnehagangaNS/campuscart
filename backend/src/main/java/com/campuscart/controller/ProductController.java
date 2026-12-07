package com.campuscart.controller;

import com.campuscart.dto.*;
import com.campuscart.entity.ProductCondition;
import com.campuscart.security.SecurityUtils;
import com.campuscart.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public ResponseEntity<PagedResponse<ProductDto>> searchProducts(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) ProductCondition condition,
            @RequestParam(defaultValue = "newest") String sort,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {
        Long currentStudentId = SecurityUtils.getCurrentStudentIdOptional().orElse(null);
        return ResponseEntity.ok(productService.searchProducts(
                keyword, categoryId, minPrice, maxPrice, condition, sort, page, size, currentStudentId));
    }

    @GetMapping("/featured")
    public ResponseEntity<List<ProductDto>> getFeatured() {
        Long currentStudentId = SecurityUtils.getCurrentStudentIdOptional().orElse(null);
        return ResponseEntity.ok(productService.getFeaturedProducts(currentStudentId));
    }

    @GetMapping("/recent")
    public ResponseEntity<List<ProductDto>> getRecent() {
        Long currentStudentId = SecurityUtils.getCurrentStudentIdOptional().orElse(null);
        return ResponseEntity.ok(productService.getRecentProducts(currentStudentId));
    }

    @GetMapping("/recommended")
    public ResponseEntity<List<ProductDto>> getRecommended() {
        Long currentStudentId = SecurityUtils.getCurrentStudentIdOptional().orElse(null);
        return ResponseEntity.ok(productService.getRecommendedProducts(currentStudentId));
    }

    @GetMapping("/my-listings")
    public ResponseEntity<List<ProductDto>> getMyListings() {
        Long studentId = SecurityUtils.getCurrentStudentId();
        return ResponseEntity.ok(productService.getMyListings(studentId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductDto> getProductById(@PathVariable Long id) {
        Long currentStudentId = SecurityUtils.getCurrentStudentIdOptional().orElse(null);
        return ResponseEntity.ok(productService.getProductById(id, currentStudentId));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ProductDto> createProduct(
            @Valid @RequestPart("product") ProductCreateRequest request,
            @RequestPart(value = "images", required = false) List<MultipartFile> images) {
        Long sellerId = SecurityUtils.getCurrentStudentId();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(productService.createProduct(sellerId, request, images));
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ProductDto> updateProduct(
            @PathVariable Long id,
            @Valid @RequestPart("product") ProductUpdateRequest request,
            @RequestPart(value = "images", required = false) List<MultipartFile> images) {
        Long sellerId = SecurityUtils.getCurrentStudentId();
        return ResponseEntity.ok(productService.updateProduct(sellerId, id, request, images));
    }

    @PatchMapping("/{id}/sold")
    public ResponseEntity<ProductDto> markAsSold(@PathVariable Long id) {
        Long sellerId = SecurityUtils.getCurrentStudentId();
        return ResponseEntity.ok(productService.markProductAsSold(sellerId, id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        Long sellerId = SecurityUtils.getCurrentStudentId();
        productService.deleteProduct(sellerId, id);
        return ResponseEntity.noContent().build();
    }
}
