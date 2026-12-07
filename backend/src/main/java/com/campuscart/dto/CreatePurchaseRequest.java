package com.campuscart.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class CreatePurchaseRequest {

    @NotNull(message = "Product ID is required")
    private Long productId;

    @Size(max = 500, message = "Note cannot exceed 500 characters")
    private String buyerNote;

    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }

    public String getBuyerNote() { return buyerNote; }
    public void setBuyerNote(String buyerNote) { this.buyerNote = buyerNote; }
}
