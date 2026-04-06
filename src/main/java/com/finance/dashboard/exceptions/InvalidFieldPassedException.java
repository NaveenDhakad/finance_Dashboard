package com.finance.dashboard.exceptions;

public class InvalidFieldPassedException extends RuntimeException {

    public InvalidFieldPassedException(String msg) {
        super(msg);
    }
}
