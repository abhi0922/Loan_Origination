package com.lending.util;

public class ValidationUtil {

    public static boolean isValidMobile(String mobile) {
        return mobile != null && mobile.matches("^[0-9]{10}$");
    }

    public static boolean isValidEmail(String email) {
        return email != null &&
                email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");
    }

    public static boolean isNotEmpty(String value) {
        return value != null && !value.trim().isEmpty();
    }
}