
package com.clubmanagement.auth.dao;

import java.sql.SQLException;

import com.clubmanagement.auth.bean.AccountStatus;
import com.clubmanagement.common.db.DBConnection;

public class UserDAOTest {

    public static void main(String[] args) {

        System.out.println("=== KIEM THU USER DAO ===");

        UserDAO userDAO = new UserDAO();

        try {
            // Kiem tra UserID khong ton tai
            AccountStatus status =
                    userDAO.findAccountStatusByUserId(
                            Integer.MAX_VALUE);

            if (status == null) {
                System.out.println(
                        "User khong ton tai: PASS");
            } else {
                System.out.println(
                        "User khong ton tai: FAIL");
            }


            // Kiem tra email khong ton tai
            com.clubmanagement.auth.bean.User user =
                    userDAO.findByEmail(
                            "nonexistent-test@example.invalid");

            System.out.println(
                    "Email khong ton tai: "
                    + (user == null ? "PASS" : "FAIL"));

            // Kiem tra email rong
            boolean emptyEmailRejected = false;

            try {
                userDAO.findByEmail("   ");
            } catch (IllegalArgumentException e) {
                emptyEmailRejected = true;
            }

            System.out.println(
                    "Email rong bi tu choi: "
                    + (emptyEmailRejected ? "PASS" : "FAIL"));


            
            // Kiem tra UserID khong hop le
            boolean rejected = false;

            try {
                userDAO.findAccountStatusByUserId(0);
            } catch (IllegalArgumentException e) {
                rejected = true;
            }

            System.out.println(
                    "UserID khong hop le: "
                    + (rejected ? "PASS" : "FAIL"));

        } catch (SQLException e) {
            System.err.println(
                    "LOI TRUY VAN DATABASE");
            e.printStackTrace();

        } finally {
            DBConnection.closePool();
        }
    }
}
