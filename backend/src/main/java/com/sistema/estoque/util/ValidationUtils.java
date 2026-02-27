package com.sistema.estoque.util;

import java.math.BigDecimal;

public class ValidationUtils {

    private ValidationUtils() {
        // Utility class
    }

    public static boolean isValidCode(String code) {
        return code != null && !code.trim().isEmpty() && code.trim().length() <= 50;
    }

    public static boolean isValidName(String name) {
        return name != null && !name.trim().isEmpty() && name.trim().length() <= 100;
    }

    public static boolean isValidQuantity(BigDecimal quantity) {
        return quantity != null && quantity.compareTo(BigDecimal.ZERO) > 0;
    }

    public static boolean isValidValue(BigDecimal value) {
        return value != null && value.compareTo(BigDecimal.ZERO) > 0;
    }

    public static String sanitizeString(String input) {
        return input != null ? input.trim() : null;
    }

    public static boolean isValidId(Long id) {
        return id != null && id > 0;
    }
}
