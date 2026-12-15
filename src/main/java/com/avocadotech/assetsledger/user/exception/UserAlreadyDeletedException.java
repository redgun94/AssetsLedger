package com.avocadotech.assetsledger.user.exception;

import com.avocadotech.assetsledger.common.exception.ConflictException;
import com.avocadotech.assetsledger.common.exception.ErrorCode;

import java.util.UUID;

public class UserAlreadyDeletedException extends ConflictException {
    public UserAlreadyDeletedException(UUID id) {
        super(ErrorCode.USER_ALREADY_DELETED, "User " + id + " is already deleted.");
    }
}
