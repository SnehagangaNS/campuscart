package com.campuscart.dto;

import com.campuscart.entity.ProductCondition;
import com.campuscart.entity.ProductStatus;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public class ProductUpdateRequest {

    @NotBlank(message = "Product name is required")
    @Size(min = 3, max = 160)
    private String title;

    @NotBlank(message = "Description is required")
    @Size(min = 10, max = 3000)
    private String description;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "1.00", message = "Price must be at least ₹1")
    @DecimalMax(value = "500000.00")
    private BigDecimal price;

    @DecimalMin(value = "1.00")
    private BigDecimal originalPrice;

    @NotNull(message = "Condition is required")
    private ProductCondition condition;

    @NotNull(message = "Category is required")
    private Long categoryId;

    private ProductStatus status;

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public BigDecimal getOriginalPrice() { return originalPrice; }
    public void setOriginalPrice(BigDecimal originalPrice) { this.originalPrice = originalPrice; }

    public ProductCondition getCondition() { return condition; }
    public void setCondition(ProductCondition condition) { this.condition = condition; }

    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }

    public ProductStatus getStatus() { return status; }
    public void setStatus(ProductStatus status) { this.status = status; }
}
