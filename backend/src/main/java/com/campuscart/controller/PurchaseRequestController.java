package com.campuscart.controller;

import com.campuscart.dto.CreatePurchaseRequest;
import com.campuscart.dto.PurchaseRequestActionNote;
import com.campuscart.dto.PurchaseRequestDto;
import com.campuscart.security.SecurityUtils;
import com.campuscart.service.PurchaseRequestService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/purchase-requests")
public class PurchaseRequestController {

    private final PurchaseRequestService purchaseRequestService;

    public PurchaseRequestController(PurchaseRequestService purchaseRequestService) {
        this.purchaseRequestService = purchaseRequestService;
    }

    @PostMapping
    public ResponseEntity<PurchaseRequestDto> createRequest(@Valid @RequestBody CreatePurchaseRequest request) {
        Long buyerId = SecurityUtils.getCurrentStudentId();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(purchaseRequestService.createPurchaseRequest(buyerId, request));
    }

    @GetMapping
    public ResponseEntity<List<PurchaseRequestDto>> getRequests(
            @RequestParam(defaultValue = "sent") String type) {
        Long studentId = SecurityUtils.getCurrentStudentId();
        if ("received".equalsIgnoreCase(type)) {
            return ResponseEntity.ok(purchaseRequestService.getIncomingSellerRequests(studentId));
        }
        return ResponseEntity.ok(purchaseRequestService.getMySentRequests(studentId));
    }

    @PutMapping("/{id}/accept")
    public ResponseEntity<PurchaseRequestDto> acceptRequest(
            @PathVariable Long id,
            @Valid @RequestBody(required = false) PurchaseRequestActionNote note) {
        Long sellerId = SecurityUtils.getCurrentStudentId();
        return ResponseEntity.ok(purchaseRequestService.acceptPurchaseRequest(sellerId, id, note));
    }

    @PutMapping("/{id}/reject")
    public ResponseEntity<PurchaseRequestDto> rejectRequest(
            @PathVariable Long id,
            @Valid @RequestBody(required = false) PurchaseRequestActionNote note) {
        Long sellerId = SecurityUtils.getCurrentStudentId();
        return ResponseEntity.ok(purchaseRequestService.rejectPurchaseRequest(sellerId, id, note));
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<PurchaseRequestDto> cancelRequest(
            @PathVariable Long id,
            @Valid @RequestBody(required = false) PurchaseRequestActionNote note) {
        Long studentId = SecurityUtils.getCurrentStudentId();
        return ResponseEntity.ok(purchaseRequestService.cancelPurchaseRequest(studentId, id, note));
    }
}
