package com.onclass.ms_tecnology.domain.exception;

public enum ErrorCode {

    TECHNOLOGY_ALREADY_EXISTS("SE_001", "Technology name already exists", 409),
    BODY_IS_REQUIRED("SE_002", "Request body is required", 400),
    VALIDATION_ERROR("SE_003", "Validation error", 400),
    INTERNAL_SERVER_ERROR("SE_004", "Unexpected internal server error", 500),
    TECHNOLOGY_NOT_FOUND("SE_005", "One or more technologies do not exist", 409);

    private final String code;
    private final String message;
    private final int statusCode;

    ErrorCode(String code, String message, int statusCode) {
        this.code = code;
        this.message = message;
        this.statusCode = statusCode;
    }

    public String getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }

    public int getStatusCode() {
        return statusCode;
    }
}
