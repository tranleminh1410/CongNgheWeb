
package com.clubmanagement.common.security;

public class PasswordUtilTest {

    public static void main(String[] args) {

        String password = "15082005";
        String wrongPassword = "123456";

        System.out.println("=== KIEM THU BCRYPT ===");

        String hash = PasswordUtil.hashPassword(password);

        boolean correct = PasswordUtil.verifyPassword(
                password, hash);

        boolean incorrect = PasswordUtil.verifyPassword(
                wrongPassword, hash);

        System.out.println(
                "Mat khau dung: " + (correct ? "PASS" : "FAIL"));

        System.out.println(
                "Mat khau sai bi tu choi: "
                + (!incorrect ? "PASS" : "FAIL"));

        if (correct && !incorrect) {
            System.out.println("KET QUA: TAT CA KIEM THU DAT");
        } else {
            System.out.println("KET QUA: KIEM THU THAT BAI");
        }
    }
}
