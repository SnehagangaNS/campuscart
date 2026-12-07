package com.campuscart.service.impl;

import com.campuscart.dto.CategoryDto;
import com.campuscart.entity.Category;
import com.campuscart.entity.Product;
import com.campuscart.entity.ProductStatus;
import com.campuscart.mapper.EntityMapper;
import com.campuscart.repository.CategoryRepository;
import com.campuscart.repository.ProductRepository;
import com.campuscart.service.CategoryService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final EntityMapper entityMapper;

    public CategoryServiceImpl(
            CategoryRepository categoryRepository,
            ProductRepository productRepository,
            EntityMapper entityMapper) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
        this.entityMapper = entityMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoryDto> getAllCategoriesWithCounts() {
        List<Category> categories = categoryRepository.findAllByOrderByDisplayOrderAscNameAsc();
        List<Product> availableProducts = productRepository.findByStatusOrderByCreatedAtDesc(ProductStatus.AVAILABLE);

        // DSA: HashMap to aggregate available product counts per category in O(N)
        Map<Long, Long> categoryCounts = new HashMap<>();
        for (Product product : availableProducts) {
            Long catId = product.getCategory().getId();
            categoryCounts.put(catId, categoryCounts.getOrDefault(catId, 0L) + 1L);
        }

        // DSA: HashSet to prevent duplicate category IDs and ArrayList for ordered output
        Set<Long> seenCategoryIds = new HashSet<>();
        List<CategoryDto> result = new ArrayList<>();
        for (Category category : categories) {
            if (seenCategoryIds.add(category.getId())) {
                long count = categoryCounts.getOrDefault(category.getId(), 0L);
                result.add(entityMapper.toCategoryDto(category, count));
            }
        }
        return result;
    }
}
