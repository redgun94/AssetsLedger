package com.avocadotech.assetsledger.common.exception;

/**
 * Stable, machine-readable error codes sent as the {@code code} property of a ProblemDetail.
 * Clients branch on these instead of parsing {@code detail}, which is free text and may change.
 */
public enum ErrorCode {
    EMAIL_TAKEN,
    USER_ALREADY_DELETED,
    NMLS_TAKEN,
    PROFILE_ALREADY_COMPLETED,
    COMPANY_ALREADY_EXISTS,
    CLIENT_EMAIL_TAKEN
}
