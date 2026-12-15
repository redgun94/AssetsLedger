package com.avocadotech.assetsledger.auth.dto;

import com.avocadotech.assetsledger.user.AccountStatus;

public record AuthResponseDto(
        String accessToken,
        String tokenType,
        long expiresIn,
        AccountStatus accountStatus
) {
}
