package com.campuscart.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "purchase_requests")
public class PurchaseRequest extends BaseAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "buyer_id", nullable = false)
    private Student buyer;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "seller_id", nullable = false)
    private Student seller;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PurchaseRequestStatus status = PurchaseRequestStatus.REQUESTED;

    @Column(name = "buyer_note", length = 500)
    private String buyerNote;

    @Column(name = "seller_response_note", length = 500)
    private String sellerResponseNote;

    @Column(name = "accepted_at")
    private Instant acceptedAt;

    @Column(name = "expires_at")
    private Instant expiresAt;

    @Column(name = "expiry_warning_sent_at")
    private Instant expiryWarningSentAt;

    @Column(name = "promoted_from_queue", nullable = false)
    private boolean promotedFromQueue = false;

    @OneToOne(mappedBy = "purchaseRequest", fetch = FetchType.LAZY)
    private Meetup meetup;

    @OneToOne(mappedBy = "purchaseRequest", fetch = FetchType.LAZY)
    private Transaction transaction;

    public PurchaseRequest() {}

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public Student getBuyer() {
        return buyer;
    }

    public void setBuyer(Student buyer) {
        this.buyer = buyer;
    }

    public Student getSeller() {
        return seller;
    }

    public void setSeller(Student seller) {
        this.seller = seller;
    }

    public PurchaseRequestStatus getStatus() {
        return status;
    }

    public void setStatus(PurchaseRequestStatus status) {
        this.status = status;
    }

    public String getBuyerNote() {
        return buyerNote;
    }

    public void setBuyerNote(String buyerNote) {
        this.buyerNote = buyerNote;
    }

    public String getSellerResponseNote() {
        return sellerResponseNote;
    }

    public void setSellerResponseNote(String sellerResponseNote) {
        this.sellerResponseNote = sellerResponseNote;
    }

    public Instant getAcceptedAt() {
        return acceptedAt;
    }

    public void setAcceptedAt(Instant acceptedAt) {
        this.acceptedAt = acceptedAt;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(Instant expiresAt) {
        this.expiresAt = expiresAt;
    }

    public Instant getExpiryWarningSentAt() {
        return expiryWarningSentAt;
    }

    public void setExpiryWarningSentAt(Instant expiryWarningSentAt) {
        this.expiryWarningSentAt = expiryWarningSentAt;
    }

    public boolean isPromotedFromQueue() {
        return promotedFromQueue;
    }

    public void setPromotedFromQueue(boolean promotedFromQueue) {
        this.promotedFromQueue = promotedFromQueue;
    }

    public Meetup getMeetup() {
        return meetup;
    }

    public void setMeetup(Meetup meetup) {
        this.meetup = meetup;
    }

    public Transaction getTransaction() {
        return transaction;
    }

    public void setTransaction(Transaction transaction) {
        this.transaction = transaction;
    }
}
