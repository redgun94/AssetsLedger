package com.avocadotech.assetsledger.common.exception;

public abstract class ConflictException extends RuntimeException {
    private final ErrorCode code;

    protected ConflictException(ErrorCode code, String message) {
        super(message);
        this.code = code;
    }

    public ErrorCode getCode() {
        return code;
    }
}