package com.avocadotech.assetsledger.user.dto;

import com.avocadotech.assetsledger.common.phone.UsPhone;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserUpdateRequestDto(
        @NotBlank @Size(min = 2, max = 64) String name,
        @NotBlank @Size(min = 2, max = 64) String lastName,
        @NotBlank @UsPhone String phone
) {
}
