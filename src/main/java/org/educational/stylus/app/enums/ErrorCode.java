package org.educational.stylus.app.enums;

import com.fasterxml.jackson.annotation.JsonValue;

public enum ErrorCode {
    SUCCESS(0),
    VALIDATION_ERROR(2000),
    INTERNAL_SERVER_ERROR(5000),

    BAD_REQUEST(4000),
    NOT_FOUND(4004),
    UNAUTHORIZED(4001),
    FORBIDDEN(4003),

    DOCUMENT_PROCESSING_FAILED(4100),
    OCR_FAILED(4101),
    FILE_NOT_SUPPORTED(4102);

    private final int code;

    ErrorCode(int code) {
        this.code = code;
    }

    @JsonValue
    public int getCode() {
        return code;
    }
}