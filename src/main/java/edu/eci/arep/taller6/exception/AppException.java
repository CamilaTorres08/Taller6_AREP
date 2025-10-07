package edu.eci.arep.taller6.exception;

import edu.eci.arep.taller6.model.ErrorCode;

public class AppException extends RuntimeException{
    private final ErrorCode errorCode;
    protected AppException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }
    public ErrorCode getErrorCode() {
        return errorCode;
    }
    public int getHttpStatus() {
        return errorCode.getHttpStatus();
    }

}
