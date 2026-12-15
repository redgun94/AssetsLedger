package com.avocadotech.assetsledger.common.exception;

import com.avocadotech.assetsledger.loanofficer.exception.NmlsAlreadyExistsException;
import com.avocadotech.assetsledger.loanofficer.exception.ProfileAlreadyCompletedException;
import org.junit.jupiter.api.Test;
import org.springframework.http.ProblemDetail;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void conflict_exposesNmlsTakenCode() {
        ProblemDetail pd = handler.handleConflict(new NmlsAlreadyExistsException("123456"));

        assertThat(pd.getStatus()).isEqualTo(409);
        assertThat(pd.getProperties()).containsEntry("code", "NMLS_TAKEN");
    }

    @Test
    void conflict_exposesProfileAlreadyCompletedCode() {
        ProblemDetail pd = handler.handleConflict(new ProfileAlreadyCompletedException(UUID.randomUUID()));

        assertThat(pd.getProperties()).containsEntry("code", "PROFILE_ALREADY_COMPLETED");
    }
}
