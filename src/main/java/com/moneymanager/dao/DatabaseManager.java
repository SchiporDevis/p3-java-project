package com.moneymanager.dao;

import java.sql.*;

/**
 * Utility class responsible for managing JDBC database connections.
 * The database engine and connection parameters are configured at 
 * application startup and remain constant during runtime.
 */
public final class DatabaseManager {
	
	private static String url;
	private static String user;
	private static String pass;
	private static String driver;
	
	/**
	 * Prevents instantiation of this utility class
	 */
	private DatabaseManager() {}
	
	/**
	 * Configures the database connection parameters and loads the JDBC driver.
	 * This method must be called once at application startup before any database action.
	 * @param driverClass JDBC driver class name
	 * @param dbUrl JDBC connection URL
	 * @param dbUser database username
	 * @param dbPass database password
	 * @throws RuntimeException if the JDBC driver cannot be loaded
	 */
	public static void configure(String driverClass, String dbUrl, String dbUser, String dbPass) { 
		driver = driverClass;
		url = dbUrl;
		user = dbUser;
		pass = dbPass;
		
		try {
			Class.forName(driver);
		} catch (Exception e) {
			throw new RuntimeException("Cannot load JDBC driver: " + driver, e);
		}
	}
		
	/**
     * Returns a new database connection using the configured parameters.
     *
     * @return active JDBC {@link Connection}
     * @throws SQLException if a database access error occurs
     */
	public static Connection getConnection() throws SQLException {
			return DriverManager.getConnection(url, user, pass);
	}
	
	/**
	 * Closes the database connection.
	 * @throws SQLException if a database access error occurs
	 */
	public static void closeConnection() throws SQLException {
		// Note: Individual connections should be closed in their try-with-resources blocks.
		// This method is a placeholder for any global cleanup if needed.
	}
	
}
