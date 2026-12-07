package com.campuscart.service.impl;

import com.campuscart.config.AppProperties;
import com.campuscart.dto.*;
import com.campuscart.entity.*;
import com.campuscart.exception.BadRequestException;
import com.campuscart.exception.ConflictException;
import com.campuscart.exception.ForbiddenException;
import com.campuscart.exception.ResourceNotFoundException;
import com.campuscart.mapper.EntityMapper;
import com.campuscart.repository.CategoryRepository;
import com.campuscart.repository.ProductRepository;
import com.campuscart.repository.StudentRepository;
import com.campuscart.repository.WishlistRepository;
import com.campuscart.service.FileStorageService;
import com.campuscart.service.ProductService;
import com.campuscart.util.PaginationUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import jakarta.persistence.criteria.Predicate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.*;

@Service
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final StudentRepository studentRepository;
    private final WishlistRepository wishlistRepository;
    private final FileStorageService fileStorageService;
    private final EntityMapper entityMapper;
    private final AppProperties appProperties;

    public ProductServiceImpl(
            ProductRepository productRepository,
            CategoryRepository categoryRepository,
            StudentRepository studentRepository,
            WishlistRepository wishlistRepository,
            FileStorageService fileStorageService,
            EntityMapper entityMapper,
            AppProperties appProperties) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.studentRepository = studentRepository;
        this.wishlistRepository = wishlistRepository;
        this.fileStorageService = fileStorageService;
        this.entityMapper = entityMapper;
        this.appProperties = appProperties;
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<ProductDto> searchProducts(
            String keyword,
            Long categoryId,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            ProductCondition condition,
            String sortBy,
            int page,
            int size,
            Long currentStudentId) {

        if (minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice) > 0) {
            throw new BadRequestException("Minimum price cannot be greater than maximum price.");
        }

        String normalizedKeyword = StringUtils.hasText(keyword) ? keyword.trim().toLowerCase(Locale.ROOT) : null;
        Pageable pageable = PaginationUtils.buildProductPageable(page, size, sortBy);
        List<ProductStatus> visibleStatuses = List.of(ProductStatus.AVAILABLE, ProductStatus.RESERVED);

        Specification<Product> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(root.get("status").in(visibleStatuses));

            if (normalizedKeyword != null) {
                String pattern = "%" + normalizedKeyword + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("title")), pattern),
                        cb.like(cb.lower(root.get("description")), pattern)
                ));
            }
            if (categoryId != null) {
                predicates.add(cb.equal(root.get("category").get("id"), categoryId));
            }
            if (minPrice != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("price"), minPrice));
            }
            if (maxPrice != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("price"), maxPrice));
            }
            if (condition != null) {
                predicates.add(cb.equal(root.get("condition"), condition));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Page<Product> productPage = productRepository.findAll(spec, pageable);

        Set<Long> wishlistedIds = loadWishlistedProductIds(currentStudentId);
        List<ProductDto> content = new ArrayList<>();
        for (Product product : productPage.getContent()) {
            content.add(entityMapper.toProductDto(product, wishlistedIds.contains(product.getId())));
        }

        return new PagedResponse<>(
                content,
                productPage.getNumber(),
                productPage.getSize(),
                productPage.getTotalElements(),
                productPage.getTotalPages(),
                productPage.isLast()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductDto> getFeaturedProducts(Long currentStudentId) {
        List<Product> products = productRepository.findTop6ByStatusAndFeaturedTrueOrderByCreatedAtDesc(ProductStatus.AVAILABLE);
        if (products.isEmpty()) {
            products = productRepository.findTop8ByStatusOrderByCreatedAtDesc(ProductStatus.AVAILABLE);
        }
        return mapProductList(products, currentStudentId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductDto> getRecentProducts(Long currentStudentId) {
        List<Product> products = productRepository.findTop8ByStatusOrderByCreatedAtDesc(ProductStatus.AVAILABLE);
        return mapProductList(products, currentStudentId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductDto> getRecommendedProducts(Long currentStudentId) {
        List<Product> available = productRepository.findByStatusOrderByCreatedAtDesc(ProductStatus.AVAILABLE);
        if (available.isEmpty()) {
            return List.of();
        }

        Set<Long> wishlistedIds = loadWishlistedProductIds(currentStudentId);
        List<Product> filtered = new ArrayList<>();
        for (Product product : available) {
            if (currentStudentId == null || !product.getSeller().getId().equals(currentStudentId)) {
                filtered.add(product);
            }
            if (filtered.size() >= 6) {
                break;
            }
        }
        return mapProductListWithSet(filtered, wishlistedIds);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductDto getProductById(Long productId, Long currentStudentId) {
        Product product = productRepository.findByIdWithDetails(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found."));

        if (product.getStatus() == ProductStatus.REMOVED) {
            throw new ResourceNotFoundException("This product listing has been removed.");
        }

        boolean inWishlist = currentStudentId != null
                && wishlistRepository.existsByStudentIdAndProductId(currentStudentId, productId);
        return entityMapper.toProductDto(product, inWishlist);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductDto> getMyListings(Long sellerId) {
        List<Product> products = productRepository.findBySellerIdAndStatusNotOrderByCreatedAtDesc(
                sellerId, ProductStatus.REMOVED);
        return mapProductList(products, sellerId);
    }

    @Override
    @Transactional
    public ProductDto createProduct(Long sellerId, ProductCreateRequest request, List<MultipartFile> images) {
        Student seller = studentRepository.findById(sellerId)
                .orElseThrow(() -> new ResourceNotFoundException("Seller account not found."));
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Selected category does not exist."));

        if (request.getOriginalPrice() != null && request.getOriginalPrice().compareTo(request.getPrice()) < 0) {
            throw new BadRequestException("Original price must be greater than or equal to the selling price.");
        }

        List<MultipartFile> validImages = filterNonEmptyImages(images);
        if (validImages.isEmpty()) {
            throw new BadRequestException("Please upload at least one product image.");
        }
        if (validImages.size() > appProperties.getUpload().getMaxImagesPerProduct()) {
            throw new BadRequestException("You can upload at most " + appProperties.getUpload().getMaxImagesPerProduct() + " images per listing.");
        }

        Product product = new Product();
        product.setTitle(request.getTitle().trim());
        product.setDescription(request.getDescription().trim());
        product.setPrice(request.getPrice());
        product.setOriginalPrice(request.getOriginalPrice());
        product.setCondition(request.getCondition());
        product.setStatus(ProductStatus.AVAILABLE);
        product.setSeller(seller);
        product.setCategory(category);

        attachImages(product, validImages, true);
        Product saved = productRepository.save(product);
        return entityMapper.toProductDto(saved, false);
    }

    @Override
    @Transactional
    public ProductDto updateProduct(Long sellerId, Long productId, ProductUpdateRequest request, List<MultipartFile> newImages) {
        Product product = productRepository.findByIdWithDetails(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found."));

        verifyOwnership(product, sellerId);

        if (product.getStatus() == ProductStatus.SOLD) {
            throw new ConflictException("Sold listings cannot be edited.");
        }
        if (request.getOriginalPrice() != null && request.getOriginalPrice().compareTo(request.getPrice()) < 0) {
            throw new BadRequestException("Original price must be greater than or equal to the selling price.");
        }

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Selected category does not exist."));

        product.setTitle(request.getTitle().trim());
        product.setDescription(request.getDescription().trim());
        product.setPrice(request.getPrice());
        product.setOriginalPrice(request.getOriginalPrice());
        product.setCondition(request.getCondition());
        product.setCategory(category);

        List<MultipartFile> validImages = filterNonEmptyImages(newImages);
        if (!validImages.isEmpty()) {
            if (product.getImages().size() + validImages.size() > appProperties.getUpload().getMaxImagesPerProduct()) {
                throw new BadRequestException("Total images per product cannot exceed " + appProperties.getUpload().getMaxImagesPerProduct());
            }
            boolean makeFirstPrimary = product.getImages().isEmpty();
            attachImages(product, validImages, makeFirstPrimary);
        }

        Product updated = productRepository.save(product);
        return entityMapper.toProductDto(updated, false);
    }

    @Override
    @Transactional
    public ProductDto markProductAsSold(Long sellerId, Long productId) {
        Product product = productRepository.findByIdWithDetails(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found."));
        verifyOwnership(product, sellerId);

        product.setStatus(ProductStatus.SOLD);
        Product saved = productRepository.save(product);
        return entityMapper.toProductDto(saved, false);
    }

    @Override
    @Transactional
    public void deleteProduct(Long sellerId, Long productId) {
        Product product = productRepository.findByIdWithDetails(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found."));
        verifyOwnership(product, sellerId);

        if (product.getStatus() == ProductStatus.RESERVED) {
            throw new ConflictException("Cannot delete a product with an accepted purchase request. Cancel the request first.");
        }

        product.setStatus(ProductStatus.REMOVED);
        productRepository.save(product);
    }

    private void verifyOwnership(Product product, Long studentId) {
        if (!product.getSeller().getId().equals(studentId)) {
            throw new ForbiddenException("You can only modify or delete your own product listings.");
        }
    }

    private List<MultipartFile> filterNonEmptyImages(List<MultipartFile> images) {
        List<MultipartFile> result = new ArrayList<>();
        if (images != null) {
            for (MultipartFile file : images) {
                if (file != null && !file.isEmpty()) {
                    result.add(file);
                }
            }
        }
        return result;
    }

    private void attachImages(Product product, List<MultipartFile> files, boolean markFirstPrimary) {
        int startOrder = product.getImages().size();
        for (int i = 0; i < files.size(); i++) {
            FileStorageService.StoredFile stored = fileStorageService.storeProductImage(files.get(i));
            ProductImage img = new ProductImage();
            img.setFileName(stored.fileName());
            img.setImageUrl(stored.imageUrl());
            img.setContentType(stored.contentType());
            img.setFileSize(stored.size());
            img.setPrimary(markFirstPrimary && i == 0);
            img.setSortOrder(startOrder + i);
            product.addImage(img);
        }
    }

    private Set<Long> loadWishlistedProductIds(Long currentStudentId) {
        if (currentStudentId == null) {
            return Collections.emptySet();
        }
        Set<Long> ids = new HashSet<>();
        for (Wishlist item : wishlistRepository.findByStudentIdWithProduct(currentStudentId)) {
            ids.add(item.getProduct().getId());
        }
        return ids;
    }

    private List<ProductDto> mapProductList(List<Product> products, Long currentStudentId) {
        return mapProductListWithSet(products, loadWishlistedProductIds(currentStudentId));
    }

    private List<ProductDto> mapProductListWithSet(List<Product> products, Set<Long> wishlistedIds) {
        List<ProductDto> result = new ArrayList<>();
        for (Product product : products) {
            result.add(entityMapper.toProductDto(product, wishlistedIds.contains(product.getId())));
        }
        return result;
    }
}
