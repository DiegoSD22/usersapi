package com.test.usersapi.util;

public class RfcValidator {

    public static boolean isValidRfc(String rfc) {
        if (rfc == null || rfc.isBlank()) return false;
        String regex = "^[A-Z&Ñ]{3,4}[0-9]{6}[A-Z0-9]{3}$";
        return rfc.trim().matches(regex);
    }
}