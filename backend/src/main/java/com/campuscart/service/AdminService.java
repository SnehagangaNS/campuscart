package com.campuscart.service;

import com.campuscart.dto.*;

import java.util.List;

public interface AdminService {
    AdminDashboardDto getDashboardStats();
    List<StudentDto> getAllStudents();
    StudentDto toggleStudentStatus(Long studentId, boolean enabled);
    List<ProductDto> getAllProducts();
    void removeProduct(Long productId);
    List<ReportDto> getAllReports();
    ReportDto updateReportStatus(Long reportId, UpdateReportStatusRequest request);
}
