package com.campuscart.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class CreateConversationRequest {

    @NotNull(message = "Product ID is required")
    private Long productId;

    @Size(max = 1000, message = "Initial message cannot exceed 1000 characters")
    private String initialMessage;

    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }

    public String getInitialMessage() { return initialMessage; }
    public void setInitialMessage(String initialMessage) { this.initialMessage = initialMessage; }
}
