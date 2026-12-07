package com.campuscart.service;

import com.campuscart.dto.CreatePurchaseRequest;
import com.campuscart.dto.PurchaseRequestActionNote;
import com.campuscart.dto.PurchaseRequestDto;

import java.util.List;

public interface PurchaseRequestService {
    PurchaseRequestDto createPurchaseRequest(Long buyerId, CreatePurchaseRequest request);
    List<PurchaseRequestDto> getMySentRequests(Long buyerId);
    List<PurchaseRequestDto> getIncomingSellerRequests(Long sellerId);
    PurchaseRequestDto acceptPurchaseRequest(Long sellerId, Long requestId, PurchaseRequestActionNote note);
    PurchaseRequestDto rejectPurchaseRequest(Long sellerId, Long requestId, PurchaseRequestActionNote note);
    PurchaseRequestDto cancelPurchaseRequest(Long studentId, Long requestId, PurchaseRequestActionNote note);
}
