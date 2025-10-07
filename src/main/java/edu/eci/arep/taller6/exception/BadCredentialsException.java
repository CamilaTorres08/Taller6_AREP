package edu.eci.arep.taller6.exception;

import edu.eci.arep.taller6.model.ErrorCode;

public class BadCredentialsException extends AppException {
    public BadCredentialsException(String message) {
        super(ErrorCode.BAD_CREDENTIAL,message);
    }
}
