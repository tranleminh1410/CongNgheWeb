
package com.clubmanagement.common.session;

public class SessionUserTest {

    public static void main(String[] args) {

        System.out.println("=== KIEM THU SESSION USER ===");

        SessionUser admin = new SessionUser(
                1, "admin@example.com", "Admin");

        SessionUser member = new SessionUser(
                2, "member@example.com", "Member");

        check("Admin role",
                admin.isAdmin() && !admin.isMember());

        check("Member role",
                member.isMember() && !member.isAdmin());

        check("User ID",
                admin.getUserId() == 1);

        check("Email",
                "member@example.com".equals(member.getEmail()));

        check("Session key",
                "loginUser".equals(SessionUser.SESSION_KEY));

        boolean invalidRoleRejected = false;

        try {
            new SessionUser(3, "test@example.com", "Guest");
        } catch (IllegalArgumentException e) {
            invalidRoleRejected = true;
        }

        check("Invalid role rejected", invalidRoleRejected);
    }

    private static void check(String testName, boolean passed) {
        System.out.println(
                testName + ": " + (passed ? "PASS" : "FAIL"));
    }
}
