package com.moneymanager.dao;

import java.sql.*;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public class DatabaseManager {
	private static final String URL = "jdbc:sqlite:money_manager.db";
	
	public static Connection getConnection() throws SQLException {
		return DriverManager.getConnection(URL);
	}
	
	public static void initializeDatabase() {
		try (Connection conn = getConnection()) {
			
			InputStream is = DatabaseManager.class.getResourceAsStream("/db/schema.sql");
			if (is == null) {
				throw new RuntimeException("schema.sql not found in resources/db/");
			}
			
			String sql = new String(is.readAllBytes(), StandardCharsets.UTF_8);
			
			Statement stmt = conn.createStatement();
			stmt.executeUpdate(sql);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
}
