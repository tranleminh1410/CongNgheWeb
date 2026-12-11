
package com.clubmanagement.common.security;

import org.mindrot.jbcrypt.BCrypt;

public final class PasswordUtil {

    private static final int BCRYPT_ROUNDS = 12;

    private PasswordUtil() {
    }

    /**
     * Bam mat khau bang BCrypt.
     *
     * @param password Mat khau goc
     * @return Chuoi BCrypt hash
     */
    public static String hashPassword(String password) {
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException(
                    "Mat khau khong duoc de trong");
        }

        return BCrypt.hashpw(
                password,
                BCrypt.gensalt(BCRYPT_ROUNDS));
    }

    /**
     * Xac minh mat khau voi BCrypt hash.
     *
     * @param password Mat khau nguoi dung nhap
     * @param hash BCrypt hash luu trong database
     * @return true neu mat khau chinh xac
     */
    public static boolean verifyPassword(
            String password, String hash) {

        if (password == null || hash == null
                || password.isEmpty() || hash.isEmpty()) {
            return false;
        }

        try {
            return BCrypt.checkpw(password, hash);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
