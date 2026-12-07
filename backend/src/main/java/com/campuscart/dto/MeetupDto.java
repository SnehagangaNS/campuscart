package com.campuscart.dto;

import com.campuscart.entity.MeetupStatus;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class MeetupDto {
    private Long id;
    private Long purchaseRequestId;
    private Long productId;
    private String productTitle;
    private Long proposedById;
    private String proposedByName;
    private String location;
    private LocalDate meetupDate;
    private LocalTime meetupTime;
    private String notes;
    private boolean buyerConfirmed;
    private boolean sellerConfirmed;
    private MeetupStatus status;
    private LocalDateTime updatedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getPurchaseRequestId() { return purchaseRequestId; }
    public void setPurchaseRequestId(Long purchaseRequestId) { this.purchaseRequestId = purchaseRequestId; }

    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }

    public String getProductTitle() { return productTitle; }
    public void setProductTitle(String productTitle) { this.productTitle = productTitle; }

    public Long getProposedById() { return proposedById; }
    public void setProposedById(Long proposedById) { this.proposedById = proposedById; }

    public String getProposedByName() { return proposedByName; }
    public void setProposedByName(String proposedByName) { this.proposedByName = proposedByName; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public LocalDate getMeetupDate() { return meetupDate; }
    public void setMeetupDate(LocalDate meetupDate) { this.meetupDate = meetupDate; }

    public LocalTime getMeetupTime() { return meetupTime; }
    public void setMeetupTime(LocalTime meetupTime) { this.meetupTime = meetupTime; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public boolean isBuyerConfirmed() { return buyerConfirmed; }
    public void setBuyerConfirmed(boolean buyerConfirmed) { this.buyerConfirmed = buyerConfirmed; }

    public boolean isSellerConfirmed() { return sellerConfirmed; }
    public void setSellerConfirmed(boolean sellerConfirmed) { this.sellerConfirmed = sellerConfirmed; }

    public MeetupStatus getStatus() { return status; }
    public void setStatus(MeetupStatus status) { this.status = status; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
