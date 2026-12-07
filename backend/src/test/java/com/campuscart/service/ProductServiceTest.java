package com.campuscart.service;

import com.campuscart.config.AppProperties;
import com.campuscart.dto.ProductUpdateRequest;
import com.campuscart.entity.*;
import com.campuscart.exception.ForbiddenException;
import com.campuscart.mapper.EntityMapper;
import com.campuscart.repository.CategoryRepository;
import com.campuscart.repository.ProductRepository;
import com.campuscart.repository.StudentRepository;
import com.campuscart.repository.WishlistRepository;
import com.campuscart.service.impl.ProductServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock private ProductRepository productRepository;
    @Mock private CategoryRepository categoryRepository;
    @Mock private StudentRepository studentRepository;
    @Mock private WishlistRepository wishlistRepository;
    @Mock private FileStorageService fileStorageService;

    private ProductServiceImpl productService;

    @BeforeEach
    void setUp() {
        productService = new ProductServiceImpl(
                productRepository,
                categoryRepository,
                studentRepository,
                wishlistRepository,
                fileStorageService,
                new EntityMapper(),
                new AppProperties()
        );
    }

    @Test
    void updateProductByNonOwnerThrowsForbidden() {
        Student seller = new Student();
        seller.setId(10L);
        Product product = new Product();
        product.setId(100L);
        product.setSeller(seller);
        product.setStatus(ProductStatus.AVAILABLE);

        when(productRepository.findByIdWithDetails(100L)).thenReturn(Optional.of(product));

        ProductUpdateRequest req = new ProductUpdateRequest();
        req.setTitle("Updated Book");
        req.setDescription("Updated description for textbook.");
        req.setPrice(new BigDecimal("180.00"));
        req.setCondition(ProductCondition.GOOD);
        req.setCategoryId(1L);

        assertThrows(ForbiddenException.class, () -> productService.updateProduct(99L, 100L, req, null));
        verify(productRepository, never()).save(any());
    }

    @Test
    void deleteProductByNonOwnerThrowsForbidden() {
        Student seller = new Student();
        seller.setId(10L);
        Product product = new Product();
        product.setId(100L);
        product.setSeller(seller);
        product.setStatus(ProductStatus.AVAILABLE);

        when(productRepository.findByIdWithDetails(100L)).thenReturn(Optional.of(product));

        assertThrows(ForbiddenException.class, () -> productService.deleteProduct(99L, 100L));
        verify(productRepository, never()).save(any());
    }
}
