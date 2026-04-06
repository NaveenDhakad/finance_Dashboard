package com.finance.dashboard.exceptions;

public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String msg) {
        super(msg);
    }
}
