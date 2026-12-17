package com.avocadotech.assetsledger.client.dto;

import com.avocadotech.assetsledger.common.address.AddressDto;
import com.avocadotech.assetsledger.common.phone.UsPhone;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ClientRequestDto(
        @NotBlank @Email @Size(max = 150) String email,
        @NotBlank @Size(max = 120) String firstName,
        @NotBlank @Size(max = 150) String lastName,
        @NotBlank @UsPhone String phone,
        @NotNull @Pattern(regexp = "[0-9]{4}", message = "must be the last 4 digits of the SSN") String ssnLast4,
        @NotNull @Valid AddressDto address,
        @Size(max = 50) String loanNumber,
        @Size(max = 150) String lender
) {
}
