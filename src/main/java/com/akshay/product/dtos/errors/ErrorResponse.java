package com.akshay.product.dtos.errors;

import java.util.List;

public class ErrorResponse {

    private String errorCode;
    private String message;
    private List<String> details;

    public ErrorResponse(String errorCode, String message, List<String> details) {
        this.errorCode = errorCode;
        this.message = message;
        this.details = details;
    }
}
