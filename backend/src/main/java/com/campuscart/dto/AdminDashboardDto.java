package com.campuscart.dto;

public class AdminDashboardDto {
    private long totalRegisteredStudents;
    private long totalActiveListings;
    private long totalCompletedTransactions;
    private long totalPendingPurchaseRequests;
    private long totalOpenReports;

    public long getTotalRegisteredStudents() { return totalRegisteredStudents; }
    public void setTotalRegisteredStudents(long totalRegisteredStudents) { this.totalRegisteredStudents = totalRegisteredStudents; }

    public long getTotalActiveListings() { return totalActiveListings; }
    public void setTotalActiveListings(long totalActiveListings) { this.totalActiveListings = totalActiveListings; }

    public long getTotalCompletedTransactions() { return totalCompletedTransactions; }
    public void setTotalCompletedTransactions(long totalCompletedTransactions) { this.totalCompletedTransactions = totalCompletedTransactions; }

    public long getTotalPendingPurchaseRequests() { return totalPendingPurchaseRequests; }
    public void setTotalPendingPurchaseRequests(long totalPendingPurchaseRequests) { this.totalPendingPurchaseRequests = totalPendingPurchaseRequests; }

    public long getTotalOpenReports() { return totalOpenReports; }
    public void setTotalOpenReports(long totalOpenReports) { this.totalOpenReports = totalOpenReports; }
}
