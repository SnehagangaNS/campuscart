package com.campuscart.service;

import com.campuscart.dto.CategoryDto;
import java.util.List;

public interface CategoryService {
    List<CategoryDto> getAllCategoriesWithCounts();
}
