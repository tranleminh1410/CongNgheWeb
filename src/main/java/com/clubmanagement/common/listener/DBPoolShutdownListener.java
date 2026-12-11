package com.clubmanagement.common.listener;

import com.clubmanagement.common.db.DBConnection;
import com.mysql.cj.jdbc.AbandonedConnectionCleanupThread;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Enumeration;

@WebListener
public class DBPoolShutdownListener implements ServletContextListener {

    @Override
    public void contextDestroyed(ServletContextEvent event) {
        ServletContext context = event.getServletContext();
        closeConnectionPool(context);
        shutdownMySqlCleanupThread(context);
        deregisterJdbcDrivers(context);
    }

    private void closeConnectionPool(ServletContext context) {
        try {
            DBConnection.closePool();
            context.log("ClubManagementPool da duoc dong.");
        } catch (Exception e) {
            context.log("Loi khi dong HikariCP.", e);
        }
    }

    private void shutdownMySqlCleanupThread(ServletContext context) {
        try {
            AbandonedConnectionCleanupThread.checkedShutdown();
            context.log("MySQL cleanup thread da duoc dung.");
        } catch (Exception e) {
            context.log("Loi khi dung MySQL cleanup thread.", e);
        }
    }

    private void deregisterJdbcDrivers(ServletContext context) {
        ClassLoader appClassLoader = DBPoolShutdownListener.class.getClassLoader();
        Enumeration<Driver> drivers = DriverManager.getDrivers();

        while (drivers.hasMoreElements()) {
            Driver driver = drivers.nextElement();
            if (driver.getClass().getClassLoader() == appClassLoader) {
                try {
                    DriverManager.deregisterDriver(driver);
                    context.log("Da huy dang ky JDBC Driver: " + driver.getClass().getName());
                } catch (SQLException e) {
                    context.log("Khong the huy dang ky JDBC Driver.", e);
                }
            }
        }
    }
}