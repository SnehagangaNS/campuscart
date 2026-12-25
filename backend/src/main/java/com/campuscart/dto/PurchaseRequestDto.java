package com.campuscart.dto;

import com.campuscart.entity.PurchaseRequestStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;

public class PurchaseRequestDto {
    private Long id;
    private Long productId;
    private String productTitle;
    private BigDecimal productPrice;
    private String productStatus;
    private String productImageUrl;
    private Long buyerId;
    private String buyerName;
    private String buyerDepartment;
    private String buyerPhone;
    private Long sellerId;
    private String sellerName;
    private String sellerDepartment;
    private String sellerPhone;
    private PurchaseRequestStatus status;
    private String reservationStatus;
    private Integer queuePosition;
    private Integer queueLength;
    private boolean promotedFromQueue;
    private Instant acceptedAt;
    private Instant expiresAt;
    private String buyerNote;
    private String sellerResponseNote;
    private MeetupDto meetup;
    private TransactionDto transaction;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }

    public String getProductTitle() { return productTitle; }
    public void setProductTitle(String productTitle) { this.productTitle = productTitle; }

    public BigDecimal getProductPrice() { return productPrice; }
    public void setProductPrice(BigDecimal productPrice) { this.productPrice = productPrice; }

    public String getProductStatus() { return productStatus; }
    public void setProductStatus(String productStatus) { this.productStatus = productStatus; }

    public String getProductImageUrl() { return productImageUrl; }
    public void setProductImageUrl(String productImageUrl) { this.productImageUrl = productImageUrl; }

    public Long getBuyerId() { return buyerId; }
    public void setBuyerId(Long buyerId) { this.buyerId = buyerId; }

    public String getBuyerName() { return buyerName; }
    public void setBuyerName(String buyerName) { this.buyerName = buyerName; }

    public String getBuyerDepartment() { return buyerDepartment; }
    public void setBuyerDepartment(String buyerDepartment) { this.buyerDepartment = buyerDepartment; }

    public String getBuyerPhone() { return buyerPhone; }
    public void setBuyerPhone(String buyerPhone) { this.buyerPhone = buyerPhone; }

    public Long getSellerId() { return sellerId; }
    public void setSellerId(Long sellerId) { this.sellerId = sellerId; }

    public String getSellerName() { return sellerName; }
    public void setSellerName(String sellerName) { this.sellerName = sellerName; }

    public String getSellerDepartment() { return sellerDepartment; }
    public void setSellerDepartment(String sellerDepartment) { this.sellerDepartment = sellerDepartment; }

    public String getSellerPhone() { return sellerPhone; }
    public void setSellerPhone(String sellerPhone) { this.sellerPhone = sellerPhone; }

    public PurchaseRequestStatus getStatus() { return status; }
    public void setStatus(PurchaseRequestStatus status) { this.status = status; }

    public String getReservationStatus() { return reservationStatus; }
    public void setReservationStatus(String reservationStatus) { this.reservationStatus = reservationStatus; }

    public Integer getQueuePosition() { return queuePosition; }
    public void setQueuePosition(Integer queuePosition) { this.queuePosition = queuePosition; }

    public Integer getQueueLength() { return queueLength; }
    public void setQueueLength(Integer queueLength) { this.queueLength = queueLength; }

    public boolean isPromotedFromQueue() { return promotedFromQueue; }
    public void setPromotedFromQueue(boolean promotedFromQueue) { this.promotedFromQueue = promotedFromQueue; }

    public Instant getAcceptedAt() { return acceptedAt; }
    public void setAcceptedAt(Instant acceptedAt) { this.acceptedAt = acceptedAt; }

    public Instant getExpiresAt() { return expiresAt; }
    public void setExpiresAt(Instant expiresAt) { this.expiresAt = expiresAt; }

    public String getBuyerNote() { return buyerNote; }
    public void setBuyerNote(String buyerNote) { this.buyerNote = buyerNote; }

    public String getSellerResponseNote() { return sellerResponseNote; }
    public void setSellerResponseNote(String sellerResponseNote) { this.sellerResponseNote = sellerResponseNote; }

    public MeetupDto getMeetup() { return meetup; }
    public void setMeetup(MeetupDto meetup) { this.meetup = meetup; }

    public TransactionDto getTransaction() { return transaction; }
    public void setTransaction(TransactionDto transaction) { this.transaction = transaction; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
