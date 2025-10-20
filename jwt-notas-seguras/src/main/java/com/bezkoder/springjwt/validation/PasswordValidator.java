package com.bezkoder.springjwt.validation;

import java.util.regex.Pattern;

public class PasswordValidator {

    private static final int MIN_LENGTH = 10;
    private static final Pattern UPPERCASE_PATTERN = Pattern.compile("[A-Z]");
    private static final Pattern LOWERCASE_PATTERN = Pattern.compile("[a-z]");
    private static final Pattern DIGIT_PATTERN = Pattern.compile("[0-9]");

    public static boolean isValid(String password) {
        if (password == null || password.length() < MIN_LENGTH) {
            return false;
        }

        if (!UPPERCASE_PATTERN.matcher(password).find()) {
            return false;
        }

        if (!LOWERCASE_PATTERN.matcher(password).find()) {
            return false;
        }

        if (!DIGIT_PATTERN.matcher(password).find()) {
            return false;
        }

        return true;
    }

    public static String getPasswordRequirements() {
        return "La contraseña debe tener al menos " + MIN_LENGTH +
                " caracteres, incluyendo al menos una letra mayúscula, " +
                "una letra minúscula y un dígito.";
    }
}