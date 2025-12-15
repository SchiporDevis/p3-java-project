package com.moneymanager.dao;

import java.sql.*;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public final class DatabaseManager {
	
	private static String url;
	private static String user;
	private static String pass;
	private static String driver;
	
	private DatabaseManager() {}
	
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
		
	public static Connection getConnection() throws SQLException {
			return DriverManager.getConnection(url, user, pass);
	}
	
	
}
