package edu.eci.arep.taller6.exception;

import edu.eci.arep.taller6.model.ErrorCode;

public class ConflictException extends AppException{
    public ConflictException(String message) {super(ErrorCode.CONFLICT, message);}
}
