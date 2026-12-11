
package com.clubmanagement.auth.bootstrap;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import com.clubmanagement.common.db.DBConnection;
import com.clubmanagement.common.security.PasswordUtil;

public class AdminBootstrap {

    public static void main(String[] args) {

        String email = System.getenv("CLUB_ADMIN_EMAIL");
        String password = System.getenv("CLUB_ADMIN_PASSWORD");

        if (email == null || email.isBlank()
                || password == null || password.length() < 12) {
            System.err.println(
                    "Can cau hinh CLUB_ADMIN_EMAIL va "
                    + "CLUB_ADMIN_PASSWORD (toi thieu 12 ky tu).");
            return;
        }

        try (Connection connection =
                     DBConnection.getConnection()) {

            // Xac nhan RoleID 1 thuc su la Admin
            String roleSql = """
                    SELECT RoleName
                    FROM Roles
                    WHERE RoleID = 1
                    """;

            try (PreparedStatement statement =
                         connection.prepareStatement(roleSql);
                 ResultSet rs = statement.executeQuery()) {

                if (!rs.next()
                        || !"Admin".equals(rs.getString("RoleName"))) {
                    throw new IllegalStateException(
                            "RoleID 1 khong phai Admin");
                }
            }

            // Khong tao trung email
            String checkSql = """
                    SELECT UserID
                    FROM Users
                    WHERE Email = ?
                    """;

            try (PreparedStatement statement =
                         connection.prepareStatement(checkSql)) {

                statement.setString(1, email.trim());

                try (ResultSet rs = statement.executeQuery()) {
                    if (rs.next()) {
                        System.out.println(
                                "Email da ton tai. Khong tao tai khoan.");
                        return;
                    }
                }
            }

            String insertSql = """
                    INSERT INTO Users
                        (RoleID, Email, PasswordHash, IsActive)
                    VALUES (1, ?, ?, 1)
                    """;

            try (PreparedStatement statement =
                         connection.prepareStatement(insertSql)) {

                statement.setString(1, email.trim());
                statement.setString(
                        2, PasswordUtil.hashPassword(password));

                int rows = statement.executeUpdate();

                if (rows == 1) {
                    System.out.println(
                            "TAO TAI KHOAN ADMIN THANH CONG!");
                }
            }

        } catch (Exception e) {
            System.err.println("TAO ADMIN THAT BAI!");
            e.printStackTrace();
        } finally {
            DBConnection.closePool();
        }
    }
}
