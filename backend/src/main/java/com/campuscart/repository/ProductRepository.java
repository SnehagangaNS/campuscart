package com.campuscart.repository;

import com.campuscart.entity.Product;
import com.campuscart.entity.ProductCondition;
import com.campuscart.entity.ProductStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Product p WHERE p.id = :id")
    Optional<Product> findByIdWithLock(@Param("id") Long id);

    @Query("""
            SELECT p FROM Product p
            JOIN FETCH p.seller s
            JOIN FETCH p.category c
            WHERE p.id = :id
            """)
    Optional<Product> findByIdWithDetails(@Param("id") Long id);

    List<Product> findBySellerIdAndStatusNotOrderByCreatedAtDesc(Long sellerId, ProductStatus excludedStatus);

    List<Product> findTop8ByStatusOrderByCreatedAtDesc(ProductStatus status);

    List<Product> findTop6ByStatusAndFeaturedTrueOrderByCreatedAtDesc(ProductStatus status);

    List<Product> findByStatusOrderByCreatedAtDesc(ProductStatus status);

    long countByStatus(ProductStatus status);

    List<Product> findAllByOrderByCreatedAtDesc();
}
