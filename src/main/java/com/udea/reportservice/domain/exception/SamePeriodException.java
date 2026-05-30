package com.udea.reportservice.domain.exception;

public class SamePeriodException extends RuntimeException {
    public SamePeriodException(String message) {
        super(message);
    }
}
