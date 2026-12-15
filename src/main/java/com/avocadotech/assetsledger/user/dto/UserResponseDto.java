package com.avocadotech.assetsledger.user.dto;


import java.util.UUID;
import com.avocadotech.assetsledger.user.AccountStatus;

public record UserResponseDto(
        UUID id,
        String name,
        String lastName,
        String email,
        AccountStatus accountStatus
) {}
