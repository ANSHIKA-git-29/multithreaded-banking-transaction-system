
package com.newgen.banking.controller;

import com.newgen.banking.config.DBConnection;
import com.newgen.banking.dao.AccountDAO;
import com.newgen.banking.model.Account;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.sql.Connection;
import java.sql.SQLException;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountDAO accountDAO = new AccountDAO();

    @GetMapping("/{accountId}")
    public ResponseEntity<?> getAccount(
            @PathVariable("accountId") long accountId) throws SQLException {

        try (Connection connection = DBConnection.getConnection()) {

            Account account =
                    accountDAO.getAccountById(connection, accountId);

            if (account == null) {
                return ResponseEntity
                        .status(HttpStatus.NOT_FOUND)
                        .body("Account not found.");
            }

            return ResponseEntity.ok(account);
        }
    }
}
