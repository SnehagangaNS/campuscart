package com.campuscart.controller;

import com.campuscart.dto.CreateReportRequest;
import com.campuscart.dto.ReportDto;
import com.campuscart.security.SecurityUtils;
import com.campuscart.service.ReportService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @PostMapping
    public ResponseEntity<ReportDto> submitReport(@Valid @RequestBody CreateReportRequest request) {
        Long reporterId = SecurityUtils.getCurrentStudentId();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reportService.submitReport(reporterId, request));
    }
}
