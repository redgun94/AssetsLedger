package com.avocadotech.assetsledger.company.dto;

import com.avocadotech.assetsledger.common.address.AddressDto;
import com.avocadotech.assetsledger.company.CompanyType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CompanyRequestDto(
       @NotBlank @Size(max = 20) String nmls,
       @NotBlank @Size(max = 64) String companyName,
       @NotNull CompanyType companyType,
       @Valid AddressDto address
) {
}
