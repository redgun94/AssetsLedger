package com.avocadotech.assetsledger.common.phone;

import java.util.Optional;

/**
 * US phone numbers are stored as their 10 digits only, so lookups such as
 * {@code findByPhone} match regardless of how the number was typed.
 */
public final class PhoneNumbers {

    private PhoneNumbers() {
    }

    /**
     * "+1 (555) 000-0000", "555-000-0000" and "15550000000" all become "5550000000".
     * Empty when the input does not reduce to a 10-digit US number.
     */
    public static Optional<String> normalize(String raw) {
        if (raw == null) {
            return Optional.empty();
        }
        String digits = raw.replaceAll("\\D", "");
        if (digits.length() == 11 && digits.startsWith("1")) {
            digits = digits.substring(1);
        }
        return digits.length() == 10 ? Optional.of(digits) : Optional.empty();
    }

    /** For values already checked by {@link UsPhone}. */
    public static String normalizeOrThrow(String raw) {
        return normalize(raw).orElseThrow(() -> new IllegalArgumentException("Invalid US phone number"));
    }
}
