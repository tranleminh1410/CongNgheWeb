package com.clubmanagement.common.db;

import java.sql.Connection;
import java.sql.SQLException;

public final class TransactionTemplate {

    public interface Work<T> {
        T run(Connection conn) throws SQLException;
    }

    private TransactionTemplate() {
    }

    public static <T> T execute(Work<T> work) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            boolean originalAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);

            try {
                T result = work.run(conn);
                conn.commit();
                return result;
            } catch (SQLException | RuntimeException e) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }
                throw e;
            } finally {
                try {
                    conn.setAutoCommit(originalAutoCommit);
                } catch (SQLException ignored) {
                }
            }
        }
    }
}
