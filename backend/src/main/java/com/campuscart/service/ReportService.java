package com.campuscart.service;

import com.campuscart.dto.CreateReportRequest;
import com.campuscart.dto.ReportDto;

public interface ReportService {
    ReportDto submitReport(Long reporterId, CreateReportRequest request);
}
