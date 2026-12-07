package com.campuscart.repository;

import com.campuscart.entity.Report;
import com.campuscart.entity.ReportStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ReportRepository extends JpaRepository<Report, Long> {

    @Query("""
            SELECT r FROM Report r
            JOIN FETCH r.product p
            JOIN FETCH p.seller s
            JOIN FETCH r.reporter rep
            ORDER BY r.createdAt DESC
            """)
    List<Report> findAllWithDetails();

    long countByStatus(ReportStatus status);
}
