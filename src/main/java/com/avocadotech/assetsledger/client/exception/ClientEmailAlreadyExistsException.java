package com.avocadotech.assetsledger.client.exception;

import com.avocadotech.assetsledger.common.exception.ConflictException;
import com.avocadotech.assetsledger.common.exception.ErrorCode;

public class ClientEmailAlreadyExistsException extends ConflictException {
    public ClientEmailAlreadyExistsException(String email) {
        super(ErrorCode.CLIENT_EMAIL_TAKEN, "A client with email " + email + " already exists");
    }
}
