package com.avocadotech.assetsledger.user.dto;

import com.avocadotech.assetsledger.common.phone.UsPhone;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserRequestDto(
        @NotBlank @Email String email,
        @NotBlank @Size(min = 8) String password,
        @NotBlank String name,
        @NotBlank String lastName,
        @NotBlank @UsPhone String phone
) {}