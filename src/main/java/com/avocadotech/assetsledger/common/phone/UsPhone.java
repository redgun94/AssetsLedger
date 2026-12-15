package com.avocadotech.assetsledger.common.phone;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** The value must reduce to a 10-digit US number (see {@link PhoneNumbers#normalize}). Null is valid. */
@Documented
@Constraint(validatedBy = UsPhoneValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT})
@Retention(RetentionPolicy.RUNTIME)
public @interface UsPhone {
    String message() default "Must be a 10-digit US phone number";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
