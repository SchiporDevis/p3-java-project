package com.moneymanager.dao;

import com.moneymanager.model.Account;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for {@link Account}
 * Provides database operations for financial accounts.
 */

public class AccountDAO {
	
	/**
	 * Inserts a new account into the database.
	 * @param a Account object
	 */
	public void insert(Account a) {
		String sql = "INSERT INTO accounts(name, initial_balance) VALUES(?, ?)";
		
		try (Connection conn = DatabaseManager.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
			
			stmt.setString(1, a.getName());
			stmt.setDouble(2, a.getInitialBalance());
			stmt.executeUpdate();
			
		} catch (SQLException e) {
			e.printStackTrace();
		}
		
	}
	
	/**
	 * Updates an existing account from the database.
	 * @param c Account object
	 */
	public void update(Account a) {
		String sql = "UPDATE accounts SET name=?, initial_balance=? WHERE id=?";
		
		try (Connection conn = DatabaseManager.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
			
			stmt.setString(1, a.getName());
			stmt.setDouble(2, a.getInitialBalance());
			stmt.setInt(3, a.getId());
			stmt.executeUpdate();
			
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}
	
	/**
	 * Deletes an account from the database by its identifier.
	 * @param id Unique account identifier
	 */
	public void delete(int id) {
		String sql = "DELETE FROM accounts WHERE id=?";
		
		try (Connection conn = DatabaseManager.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
			
			stmt.setInt(1, id);
			stmt.executeUpdate();
			
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}
	
	/**
	 * Returns an account by its identifier.
	 * @param id Unique account identifier
	 * @return the account by its identifier
	 */
	public Account getById(int id) {
		String sql = "SELECT * FROM accounts WHERE id=?";
		Account a = null;
		
		try (Connection conn = DatabaseManager.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
			
			stmt.setInt(1, id);
			
			ResultSet rs = stmt.executeQuery();
			if(rs.next()) {
				a = new Account();
				a.setId(rs.getInt("id"));
				a.setName(rs.getString("name"));
				a.setInitialBalance(rs.getDouble("initial_balance"));
			}
		} catch(SQLException e) {
			e.printStackTrace();
		} 
		
		return a;
	}
	
	/**
	 * Returns a list with all accounts.
	 * @return list of all accounts
	 */
	public List<Account> getAll() {
		List<Account> list = new ArrayList<>();
		String sql = "SELECT * FROM accounts";
		
		try (Connection conn = DatabaseManager.getConnection();
	             PreparedStatement stmt = conn.prepareStatement(sql);
	             ResultSet rs = stmt.executeQuery()) {
			
			while(rs.next()) {
				Account a = new Account();
				a.setId(rs.getInt("id"));
				a.setName(rs.getString("name"));
				a.setInitialBalance(rs.getDouble("initial_balance"));
				list.add(a);
			}
			
		} catch (SQLException e) {
			e.printStackTrace();
		}
		
		return list;
		
	}
}
