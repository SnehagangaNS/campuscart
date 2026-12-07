package com.campuscart.controller;

import com.campuscart.dto.WishlistItemDto;
import com.campuscart.security.SecurityUtils;
import com.campuscart.service.WishlistService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/wishlist")
public class WishlistController {

    private final WishlistService wishlistService;

    public WishlistController(WishlistService wishlistService) {
        this.wishlistService = wishlistService;
    }

    @GetMapping
    public ResponseEntity<List<WishlistItemDto>> getWishlist() {
        Long studentId = SecurityUtils.getCurrentStudentId();
        return ResponseEntity.ok(wishlistService.getWishlist(studentId));
    }

    @PostMapping("/{productId}")
    public ResponseEntity<WishlistItemDto> addToWishlist(@PathVariable Long productId) {
        Long studentId = SecurityUtils.getCurrentStudentId();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(wishlistService.addToWishlist(studentId, productId));
    }

    @DeleteMapping("/{productId}")
    public ResponseEntity<Void> removeFromWishlist(@PathVariable Long productId) {
        Long studentId = SecurityUtils.getCurrentStudentId();
        wishlistService.removeFromWishlist(studentId, productId);
        return ResponseEntity.noContent().build();
    }
}
