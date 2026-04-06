package com.finance.dashboard.exceptions;

public class UnauthorizedAccessException extends RuntimeException {

    public UnauthorizedAccessException(String msg) {
        super(msg);
    }
}
