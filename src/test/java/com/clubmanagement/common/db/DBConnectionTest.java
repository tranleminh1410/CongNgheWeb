package com.clubmanagement.common.db;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.SQLException;

public class DBConnectionTest {

    public static void main(String[] args) {

        System.out.println("=== KIEM TRA KET NOI MYSQL ===");

        try (Connection connection = DBConnection.getConnection()) {

            if (connection.isValid(5)) {
                DatabaseMetaData meta = connection.getMetaData();

                System.out.println("KET NOI THANH CONG!");
                System.out.println("Database: " + connection.getCatalog());
                System.out.println("DB Product: " + meta.getDatabaseProductName());
                System.out.println("DB Version: " + meta.getDatabaseProductVersion());
                System.out.println("JDBC Driver: " + meta.getDriverName());

            } else {
                System.out.println("KET NOI KHONG HOP LE!");
            }

        } catch (SQLException | RuntimeException e) {
            System.err.println("KET NOI THAT BAI!");
            e.printStackTrace();

        } finally {
            DBConnection.closePool();
        }
    }
}
