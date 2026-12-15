package com.avocadotech.assetsledger.loanofficer.exception;

import com.avocadotech.assetsledger.common.exception.ConflictException;
import com.avocadotech.assetsledger.common.exception.ErrorCode;

import java.util.UUID;

public class ProfileAlreadyCompletedException extends ConflictException {
    public ProfileAlreadyCompletedException(UUID message) {
        super(ErrorCode.PROFILE_ALREADY_COMPLETED, "User : "+message);
    }
}
