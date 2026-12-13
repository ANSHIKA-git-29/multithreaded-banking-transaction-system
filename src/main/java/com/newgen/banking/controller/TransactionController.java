
package com.newgen.banking.controller;

import com.newgen.banking.config.DBConnection;
import com.newgen.banking.dao.TransactionDAO;
import com.newgen.banking.model.Transaction;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionDAO transactionDAO = new TransactionDAO();

    @GetMapping("/account/{accountId}")
    public ResponseEntity<List<Transaction>> getTransactionHistory(
            @PathVariable("accountId") long accountId)
            throws SQLException {

        try (Connection connection = DBConnection.getConnection()) {

            List<Transaction> transactions =
                    transactionDAO.getTransactionsByAccount(
                            connection, accountId);

            return ResponseEntity.ok(transactions);
        }
    }
}
