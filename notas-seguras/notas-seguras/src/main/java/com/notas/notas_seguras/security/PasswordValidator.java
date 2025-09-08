package com.notas.notas_seguras.security;

import java.util.regex.Pattern;

public class PasswordValidator {

    // Regex: al menos 1 minúscula, 1 mayúscula, 1 dígito, mínimo 10 caracteres
    private static final String PASSWORD_PATTERN =
            "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).{10,}$";

    private static final Pattern pattern = Pattern.compile(PASSWORD_PATTERN);

    public static boolean isValid(String password) {
        return password != null && pattern.matcher(password).matches();
    }
}
