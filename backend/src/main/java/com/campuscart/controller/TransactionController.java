package com.campuscart.controller;

import com.campuscart.dto.TransactionDto;
import com.campuscart.security.SecurityUtils;
import com.campuscart.service.TransactionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @GetMapping
    public ResponseEntity<List<TransactionDto>> getMyTransactions() {
        Long studentId = SecurityUtils.getCurrentStudentId();
        return ResponseEntity.ok(transactionService.getMyTransactions(studentId));
    }

    @PutMapping("/{id}/confirm")
    public ResponseEntity<TransactionDto> confirmTransaction(@PathVariable Long id) {
        Long studentId = SecurityUtils.getCurrentStudentId();
        return ResponseEntity.ok(transactionService.confirmTransaction(studentId, id));
    }
}
