package com.example.mividapp.utils;

import android.util.Patterns;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

public class AuthUtils {
    public static boolean isValidName(String nombre) {
        return nombre != null && nombre.trim().length() >= 7;
    }

    public static boolean isValidEmail(String email) {
        return email != null && Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }

    public static boolean isValidPassword(String pass) {
        return pass != null && pass.length() >= 8 && pass.matches(".*[A-Za-z].*") && pass.matches(".*\\d.*");
    }

    public static String hash(String input) {
        // Simplificado (mejor usar BCrypt). Ejemplo SHA-256:
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] b = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte x : b) sb.append(String.format("%02x", x));
            return sb.toString();
        } catch (Exception e) { return input; }
    }
}
