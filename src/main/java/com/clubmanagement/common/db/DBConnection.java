package com.clubmanagement.common.db;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

public final class DBConnection {

	private static final HikariDataSource dataSource = createDataSource();

	private DBConnection() {
	}

	private static HikariDataSource createDataSource() {
		Properties properties = new Properties();

		try (InputStream input = DBConnection.class.getClassLoader().getResourceAsStream("database.properties")) {

			if (input == null) {
				throw new IllegalStateException("Khong tim thay database.properties");
			}

			properties.load(input);

		} catch (IOException e) {
			throw new IllegalStateException("Khong the doc database.properties", e);
		}

		HikariConfig config = new HikariConfig();

		config.setDriverClassName("com.mysql.cj.jdbc.Driver");
		
		config.setJdbcUrl(properties.getProperty("db.url"));
		config.setUsername(properties.getProperty("db.username"));
		config.setPassword(properties.getProperty("db.password", ""));

		config.setMaximumPoolSize(Integer.parseInt(properties.getProperty("db.pool.maximumPoolSize", "10")));

		config.setMinimumIdle(Integer.parseInt(properties.getProperty("db.pool.minimumIdle", "2")));

		config.setConnectionTimeout(Long.parseLong(properties.getProperty("db.pool.connectionTimeout", "30000")));

		config.setPoolName("ClubManagementPool");

		return new HikariDataSource(config);
	}

	public static Connection getConnection() throws SQLException {
		return dataSource.getConnection();
	}

	public static void closePool() {
		if (!dataSource.isClosed()) {
			dataSource.close();
		}
	}
}
