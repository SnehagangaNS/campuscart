package com.campuscart.service.impl;

import com.campuscart.dto.WishlistItemDto;
import com.campuscart.entity.Product;
import com.campuscart.entity.ProductStatus;
import com.campuscart.entity.Student;
import com.campuscart.entity.Wishlist;
import com.campuscart.exception.BadRequestException;
import com.campuscart.exception.ConflictException;
import com.campuscart.exception.ResourceNotFoundException;
import com.campuscart.mapper.EntityMapper;
import com.campuscart.repository.ProductRepository;
import com.campuscart.repository.StudentRepository;
import com.campuscart.repository.WishlistRepository;
import com.campuscart.service.WishlistService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class WishlistServiceImpl implements WishlistService {

    private final WishlistRepository wishlistRepository;
    private final StudentRepository studentRepository;
    private final ProductRepository productRepository;
    private final EntityMapper entityMapper;

    public WishlistServiceImpl(
            WishlistRepository wishlistRepository,
            StudentRepository studentRepository,
            ProductRepository productRepository,
            EntityMapper entityMapper) {
        this.wishlistRepository = wishlistRepository;
        this.studentRepository = studentRepository;
        this.productRepository = productRepository;
        this.entityMapper = entityMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<WishlistItemDto> getWishlist(Long studentId) {
        List<Wishlist> items = wishlistRepository.findByStudentIdWithProduct(studentId);
        List<WishlistItemDto> result = new ArrayList<>();
        for (Wishlist item : items) {
            WishlistItemDto dto = new WishlistItemDto();
            dto.setId(item.getId());
            dto.setProduct(entityMapper.toProductDto(item.getProduct(), true));
            dto.setAddedAt(item.getCreatedAt());
            result.add(dto);
        }
        return result;
    }

    @Override
    @Transactional
    public WishlistItemDto addToWishlist(Long studentId, Long productId) {
        if (wishlistRepository.existsByStudentIdAndProductId(studentId, productId)) {
            throw new ConflictException("This product is already in your wishlist.");
        }

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student account not found."));
        Product product = productRepository.findByIdWithDetails(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found."));

        if (product.getStatus() == ProductStatus.REMOVED) {
            throw new BadRequestException("This product is no longer available.");
        }

        Wishlist wishlist = new Wishlist();
        wishlist.setStudent(student);
        wishlist.setProduct(product);
        Wishlist saved = wishlistRepository.save(wishlist);

        WishlistItemDto dto = new WishlistItemDto();
        dto.setId(saved.getId());
        dto.setProduct(entityMapper.toProductDto(product, true));
        dto.setAddedAt(saved.getCreatedAt());
        return dto;
    }

    @Override
    @Transactional
    public void removeFromWishlist(Long studentId, Long productId) {
        if (!wishlistRepository.existsByStudentIdAndProductId(studentId, productId)) {
            throw new ResourceNotFoundException("Product not found in your wishlist.");
        }
        wishlistRepository.deleteByStudentIdAndProductId(studentId, productId);
    }
}
