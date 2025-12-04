package com.example.mividapp.utils;

import android.util.Patterns;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.regex.Pattern;

public class AuthUtils {

    // Regex: Al menos 1 número, 1 letra, sin espacios, mín 8 caracteres
    private static final Pattern PASSWORD_PATTERN =
            Pattern.compile("^(?=.*[0-9])(?=.*[a-zA-Z])(?=\\S+$).{8,}$");

    public static boolean isValidName(String nombre) {
        return nombre != null && nombre.trim().length() >= 7;
    }

    public static boolean isValidEmail(String email) {
        return email != null && Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }

    public static boolean isValidPassword(String pass) {
        return pass != null && PASSWORD_PATTERN.matcher(pass).matches();
    }

    // Hashing SHA-256 para integridad de contraseñas
    public static String hash(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] b = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte x : b) sb.append(String.format("%02x", x));
            return sb.toString();
        } catch (Exception e) { return input; }
    }
}