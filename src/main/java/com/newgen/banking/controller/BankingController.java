package com.newgen.banking.controller;

import com.newgen.banking.model.TransactionRequest;
import com.newgen.banking.service.BankingService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.sql.SQLException;
import java.util.UUID;

@RestController
@RequestMapping("/api/banking")
public class BankingController {

    private final BankingService bankingService = new BankingService();

    @PostMapping("/deposit")
    public ResponseEntity<?> deposit(
            @RequestBody TransactionRequest request) throws SQLException {

        if (request.getAccountId() <= 0) {
            return ResponseEntity.badRequest().body("Invalid account ID.");
        }

        boolean success;

        if (request.getTransactionId() == null ||
                request.getTransactionId().isBlank()) {
            success = bankingService.deposit(
                    request.getAccountId(), request.getAmount());
        } else {
            success = bankingService.deposit(
                    request.getAccountId(),
                    request.getAmount(),
                    request.getTransactionId());
        }

        return ResponseEntity.ok("Deposit successful.");
    }

    @PostMapping("/withdraw")
    public ResponseEntity<?> withdraw(
            @RequestBody TransactionRequest request) throws SQLException {

        if (request.getAccountId() <= 0) {
            return ResponseEntity.badRequest().body("Invalid account ID.");
        }

        if (request.getTransactionId() == null ||
                request.getTransactionId().isBlank()) {
            bankingService.withdraw(
                    request.getAccountId(), request.getAmount());
        } else {
            bankingService.withdraw(
                    request.getAccountId(),
                    request.getAmount(),
                    request.getTransactionId());
        }

        return ResponseEntity.ok("Withdrawal successful.");
    }

    @PostMapping("/transfer")
    public ResponseEntity<?> transfer(
            @RequestBody TransactionRequest request) throws SQLException {

        if (request.getFromAccountId() <= 0 ||
                request.getToAccountId() <= 0) {
            return ResponseEntity.badRequest().body("Invalid account IDs.");
        }

        if (request.getTransactionId() == null ||
                request.getTransactionId().isBlank()) {
            bankingService.transfer(
                    request.getFromAccountId(),
                    request.getToAccountId(),
                    request.getAmount());
        } else {
            bankingService.transfer(
                    request.getFromAccountId(),
                    request.getToAccountId(),
                    request.getAmount(),
                    request.getTransactionId());
        }

        return ResponseEntity.ok("Transfer successful.");
    }
}
