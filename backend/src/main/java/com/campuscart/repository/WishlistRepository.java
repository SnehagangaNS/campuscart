package com.campuscart.repository;

import com.campuscart.entity.Wishlist;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface WishlistRepository extends JpaRepository<Wishlist, Long> {

    boolean existsByStudentIdAndProductId(Long studentId, Long productId);

    Optional<Wishlist> findByStudentIdAndProductId(Long studentId, Long productId);

    @Query("""
            SELECT w FROM Wishlist w
            JOIN FETCH w.product p
            JOIN FETCH p.category c
            JOIN FETCH p.seller s
            WHERE w.student.id = :studentId
              AND p.status <> com.campuscart.entity.ProductStatus.REMOVED
            ORDER BY w.createdAt DESC
            """)
    List<Wishlist> findByStudentIdWithProduct(@Param("studentId") Long studentId);

    void deleteByStudentIdAndProductId(Long studentId, Long productId);
}
