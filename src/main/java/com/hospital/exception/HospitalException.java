package com.hospital.exception;

import com.hospital.enums.ErrorCode;

public class HospitalException extends RuntimeException {
    private final ErrorCode errorCode;

    public HospitalException(ErrorCode errorCode) {
        super(errorCode.name());
        this.errorCode = errorCode;
    }

    public HospitalException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public ErrorCode getErrorCode() {
        return errorCode;
    }

    public String getErrorMessage() {
        return errorCode.name();
    }
}
