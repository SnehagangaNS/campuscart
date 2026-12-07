package com.campuscart.service.impl;

import com.campuscart.dto.*;
import com.campuscart.entity.*;
import com.campuscart.exception.BadRequestException;
import com.campuscart.exception.ResourceNotFoundException;
import com.campuscart.mapper.EntityMapper;
import com.campuscart.repository.*;
import com.campuscart.service.AdminService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class AdminServiceImpl implements AdminService {

    private final StudentRepository studentRepository;
    private final ProductRepository productRepository;
    private final TransactionRepository transactionRepository;
    private final PurchaseRequestRepository purchaseRequestRepository;
    private final ReportRepository reportRepository;
    private final EntityMapper entityMapper;

    public AdminServiceImpl(
            StudentRepository studentRepository,
            ProductRepository productRepository,
            TransactionRepository transactionRepository,
            PurchaseRequestRepository purchaseRequestRepository,
            ReportRepository reportRepository,
            EntityMapper entityMapper) {
        this.studentRepository = studentRepository;
        this.productRepository = productRepository;
        this.transactionRepository = transactionRepository;
        this.purchaseRequestRepository = purchaseRequestRepository;
        this.reportRepository = reportRepository;
        this.entityMapper = entityMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public AdminDashboardDto getDashboardStats() {
        AdminDashboardDto dto = new AdminDashboardDto();
        dto.setTotalRegisteredStudents(studentRepository.countByRole(Role.STUDENT));
        dto.setTotalActiveListings(productRepository.countByStatus(ProductStatus.AVAILABLE));
        dto.setTotalCompletedTransactions(transactionRepository.countByStatus(TransactionStatus.COMPLETED));
        dto.setTotalPendingPurchaseRequests(purchaseRequestRepository.countByStatus(PurchaseRequestStatus.REQUESTED));
        dto.setTotalOpenReports(reportRepository.countByStatus(ReportStatus.OPEN));
        return dto;
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentDto> getAllStudents() {
        List<Student> students = studentRepository.findAllByOrderByCreatedAtDesc();
        List<StudentDto> result = new ArrayList<>();
        for (Student student : students) {
            result.add(entityMapper.toStudentDto(student));
        }
        return result;
    }

    @Override
    @Transactional
    public StudentDto toggleStudentStatus(Long studentId, boolean enabled) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student account not found."));
        if (student.getRole() == Role.ADMIN) {
            throw new BadRequestException("Admin accounts cannot be disabled via this endpoint.");
        }
        student.setEnabled(enabled);
        return entityMapper.toStudentDto(studentRepository.save(student));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductDto> getAllProducts() {
        List<Product> products = productRepository.findAllByOrderByCreatedAtDesc();
        List<ProductDto> result = new ArrayList<>();
        for (Product product : products) {
            result.add(entityMapper.toProductDto(product, false));
        }
        return result;
    }

    @Override
    @Transactional
    public void removeProduct(Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found."));
        product.setStatus(ProductStatus.REMOVED);
        productRepository.save(product);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReportDto> getAllReports() {
        List<Report> reports = reportRepository.findAllWithDetails();
        List<ReportDto> result = new ArrayList<>();
        for (Report report : reports) {
            result.add(entityMapper.toReportDto(report));
        }
        return result;
    }

    @Override
    @Transactional
    public ReportDto updateReportStatus(Long reportId, UpdateReportStatusRequest request) {
        Report report = reportRepository.findById(reportId)
                .orElseThrow(() -> new ResourceNotFoundException("Report not found."));
        report.setStatus(request.getStatus());
        report.setAdminNotes(request.getAdminNotes() != null ? request.getAdminNotes().trim() : null);

        if (request.getStatus() == ReportStatus.ACTION_TAKEN) {
            Product product = report.getProduct();
            product.setStatus(ProductStatus.REMOVED);
            productRepository.save(product);
        }

        return entityMapper.toReportDto(reportRepository.save(report));
    }
}
