package com.avocadotech.assetsledger.loanofficer.exception;

import com.avocadotech.assetsledger.common.exception.ConflictException;
import com.avocadotech.assetsledger.common.exception.ErrorCode;

public class NmlsAlreadyExistsException extends ConflictException {
    public NmlsAlreadyExistsException(String message) {
        super(ErrorCode.NMLS_TAKEN, message);
    }
}
