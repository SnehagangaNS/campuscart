package com.campuscart.service;

import com.campuscart.dto.TransactionDto;

import java.util.List;

public interface TransactionService {
    List<TransactionDto> getMyTransactions(Long studentId);
    TransactionDto confirmTransaction(Long studentId, Long transactionId);
}
