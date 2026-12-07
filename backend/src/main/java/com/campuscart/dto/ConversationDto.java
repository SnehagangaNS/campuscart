package com.campuscart.dto;

import java.time.LocalDateTime;

public class ConversationDto {
    private Long id;
    private Long productId;
    private String productTitle;
    private String productImageUrl;
    private Long otherStudentId;
    private String otherStudentName;
    private String otherStudentDepartment;
    private String lastMessage;
    private LocalDateTime lastMessageAt;
    private long unreadCount;
    private LocalDateTime updatedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }

    public String getProductTitle() { return productTitle; }
    public void setProductTitle(String productTitle) { this.productTitle = productTitle; }

    public String getProductImageUrl() { return productImageUrl; }
    public void setProductImageUrl(String productImageUrl) { this.productImageUrl = productImageUrl; }

    public Long getOtherStudentId() { return otherStudentId; }
    public void setOtherStudentId(Long otherStudentId) { this.otherStudentId = otherStudentId; }

    public String getOtherStudentName() { return otherStudentName; }
    public void setOtherStudentName(String otherStudentName) { this.otherStudentName = otherStudentName; }

    public String getOtherStudentDepartment() { return otherStudentDepartment; }
    public void setOtherStudentDepartment(String otherStudentDepartment) { this.otherStudentDepartment = otherStudentDepartment; }

    public String getLastMessage() { return lastMessage; }
    public void setLastMessage(String lastMessage) { this.lastMessage = lastMessage; }

    public LocalDateTime getLastMessageAt() { return lastMessageAt; }
    public void setLastMessageAt(LocalDateTime lastMessageAt) { this.lastMessageAt = lastMessageAt; }

    public long getUnreadCount() { return unreadCount; }
    public void setUnreadCount(long unreadCount) { this.unreadCount = unreadCount; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
