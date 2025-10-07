package edu.eci.arep.taller6.model;

/**
 * Error code model
 */
public enum ErrorCode {
    NOT_FOUND(404),
    BAD_REQUEST(400),
    CONFLICT(409),
    BAD_CREDENTIAL(401),
    INTERNAL_ERROR(500);

    private final int httpStatus;
    ErrorCode(int httpStatus) { this.httpStatus = httpStatus; }
    public int getHttpStatus() { return httpStatus; }
}
