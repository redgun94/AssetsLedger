package com.avocadotech.assetsledger.common.phone;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class UsPhoneValidator implements ConstraintValidator<UsPhone, String> {

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        // Null is left to @NotBlank / @NotNull.
        return value == null || PhoneNumbers.normalize(value).isPresent();
    }
}
