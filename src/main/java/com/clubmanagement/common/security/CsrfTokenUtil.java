
package com.clubmanagement.common.security;

import java.security.SecureRandom;
import java.util.Base64;

import jakarta.servlet.http.HttpSession;

public final class CsrfTokenUtil {

    private static final SecureRandom RANDOM =
            new SecureRandom();

    private static final String TOKEN_KEY = "csrfToken";

    private CsrfTokenUtil() {
    }

    public static String getOrCreateToken(
            HttpSession session) {

        Object existing = session.getAttribute(TOKEN_KEY);

        if (existing instanceof String token) {
            return token;
        }

        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);

        String token = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(bytes);

        session.setAttribute(TOKEN_KEY, token);
        return token;
    }

    public static boolean isValid(
            HttpSession session, String submittedToken) {

        if (session == null || submittedToken == null) {
            return false;
        }

        Object expected = session.getAttribute(TOKEN_KEY);

        if (!(expected instanceof String token)) {
            return false;
        }

        return java.security.MessageDigest.isEqual(
                token.getBytes(java.nio.charset.StandardCharsets.UTF_8),
                submittedToken.getBytes(
                        java.nio.charset.StandardCharsets.UTF_8));
    }
}
