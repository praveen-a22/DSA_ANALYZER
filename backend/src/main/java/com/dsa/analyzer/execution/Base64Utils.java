package com.dsa.analyzer.execution;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

public final class Base64Utils {

    private Base64Utils() {
    }

    public static String encode(String text) {
        if (text == null) return null;
        return Base64.getEncoder().encodeToString(text.getBytes(StandardCharsets.UTF_8));
    }

    public static String decode(String base64) {
        if (base64 == null) return null;
        try {
            byte[] decoded = Base64.getDecoder().decode(base64.trim());
            return new String(decoded, StandardCharsets.UTF_8);
        } catch (IllegalArgumentException e) {
            // If text was not valid base64, return original as fallback
            return base64;
        }
    }
}
