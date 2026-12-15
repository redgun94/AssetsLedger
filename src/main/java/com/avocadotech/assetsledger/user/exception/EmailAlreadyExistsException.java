package com.avocadotech.assetsledger.user.exception;

import com.avocadotech.assetsledger.common.exception.ConflictException;
import com.avocadotech.assetsledger.common.exception.ErrorCode;

public class EmailAlreadyExistsException extends ConflictException {
    public EmailAlreadyExistsException(String email) {

        super(ErrorCode.EMAIL_TAKEN, "The email already has been registered previously" + email);
    }
}
