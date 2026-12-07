package com.campuscart.service;

import com.campuscart.dto.WishlistItemDto;
import java.util.List;

public interface WishlistService {
    List<WishlistItemDto> getWishlist(Long studentId);
    WishlistItemDto addToWishlist(Long studentId, Long productId);
    void removeFromWishlist(Long studentId, Long productId);
}
