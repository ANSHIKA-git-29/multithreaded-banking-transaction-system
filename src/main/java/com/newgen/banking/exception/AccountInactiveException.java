package com.newgen.banking.exception;

public class AccountInactiveException extends BankingException {

    public AccountInactiveException(String message) {
        super(message);
    }
}