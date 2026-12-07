package com.campuscart.service.impl;

import com.campuscart.dto.CreateReportRequest;
import com.campuscart.dto.ReportDto;
import com.campuscart.entity.Product;
import com.campuscart.entity.Report;
import com.campuscart.entity.ReportStatus;
import com.campuscart.entity.Student;
import com.campuscart.exception.BadRequestException;
import com.campuscart.exception.ResourceNotFoundException;
import com.campuscart.mapper.EntityMapper;
import com.campuscart.repository.ProductRepository;
import com.campuscart.repository.ReportRepository;
import com.campuscart.repository.StudentRepository;
import com.campuscart.service.ReportService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReportServiceImpl implements ReportService {

    private final ReportRepository reportRepository;
    private final ProductRepository productRepository;
    private final StudentRepository studentRepository;
    private final EntityMapper entityMapper;

    public ReportServiceImpl(
            ReportRepository reportRepository,
            ProductRepository productRepository,
            StudentRepository studentRepository,
            EntityMapper entityMapper) {
        this.reportRepository = reportRepository;
        this.productRepository = productRepository;
        this.studentRepository = studentRepository;
        this.entityMapper = entityMapper;
    }

    @Override
    @Transactional
    public ReportDto submitReport(Long reporterId, CreateReportRequest request) {
        Student reporter = studentRepository.findById(reporterId)
                .orElseThrow(() -> new ResourceNotFoundException("Student account not found."));
        Product product = productRepository.findByIdWithDetails(request.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found."));

        if (product.getSeller().getId().equals(reporterId)) {
            throw new BadRequestException("You cannot report your own listing.");
        }

        Report report = new Report();
        report.setProduct(product);
        report.setReporter(reporter);
        report.setReason(request.getReason().trim());
        report.setDetails(request.getDetails() != null ? request.getDetails().trim() : null);
        report.setStatus(ReportStatus.OPEN);

        return entityMapper.toReportDto(reportRepository.save(report));
    }
}
