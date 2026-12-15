package com.avocadotech.assetsledger.common.phone;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

class PhoneNumbersTest {

    @ParameterizedTest
    @ValueSource(strings = {"5550000000", "555-000-0000", "(555) 000-0000", "+1 (555) 000-0000", "15550000000", " 555.000.0000 "})
    void normalize_reducesToTenDigits(String raw) {
        assertThat(PhoneNumbers.normalize(raw)).contains("5550000000");
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "555000000", "25550000000", "+44 20 7946 0958", "abc"})
    void normalize_rejectsNonUsNumbers(String raw) {
        assertThat(PhoneNumbers.normalize(raw)).isEmpty();
    }

    @Test
    void normalize_rejectsNull() {
        assertThat(PhoneNumbers.normalize(null)).isEmpty();
    }

    @Test
    void validator_acceptsNullAndValidNumbers_rejectsInvalid() {
        UsPhoneValidator validator = new UsPhoneValidator();
        assertThat(validator.isValid(null, null)).isTrue();
        assertThat(validator.isValid("+1 (555) 000-0000", null)).isTrue();
        assertThat(validator.isValid("25550000000", null)).isFalse();
    }
}
