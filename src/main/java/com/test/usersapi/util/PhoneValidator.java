package com.test.usersapi.util;

public class PhoneValidator {

    public static boolean isValidAndresFormat(String phone) {
        if (phone == null || phone.isBlank()) return false;

        // Remove country code if present
        String normalized = phone.trim();

        // Match optional country code + exactly 10 digits
        String regex = "^(\\+?[0-9]{1,3}[\\s.\\-]?)?([0-9]{10})$";
        if (!normalized.matches(regex)) return false;

        // Extract only digits
        String digitsOnly = normalized.replaceAll("[^0-9]", "");

        // With country code digits will be > 10, get last 10
        String last10 = digitsOnly.length() >= 10
                ? digitsOnly.substring(digitsOnly.length() - 10)
                : digitsOnly;

        return last10.length() == 10;
    }
}