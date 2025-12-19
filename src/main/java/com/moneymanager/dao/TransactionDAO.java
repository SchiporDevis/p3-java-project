package com.moneymanager.dao;

import java.sql.Connection;

import com.moneymanager.model.Transaction;
import com.moneymanager.model.Transaction.TransactionType;

import java.sql.*;
import java.util.*;
import java.time.LocalDate;

/**
 * Data Access Object for {@link Transaction}
 * Provides database operations for financial transactions.
 */
public class TransactionDAO {
	
	/**
	 * Inserts a new transaction into the database.
	 * @param t Transaction object
	 */
	public void insert(Transaction t) {
		String sql = "INSERT INTO transactions(account_id, category_id, amount, date, description, type, is_transfer, pair_id) VALUES(?, ?, ?, ?, ?, ?, ?, ?)";
		
		try (Connection conn = DatabaseManager.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
			
			stmt.setInt(1, t.getAccountId());
			stmt.setInt(2, t.getCategoryId());
			stmt.setDouble(3, t.getAmount());
            stmt.setString(4, t.getDate().toString());
            stmt.setString(5, t.getDescription());
            stmt.setString(6, t.getType().name());
            stmt.setBoolean(7, t.isTransfer());
            stmt.setObject(8, t.getTransferPairId());
			
            stmt.executeUpdate();
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}
	
	/**
	 * Returns a list with all transactions for an account.
	 * @param accountId Unique account identifier
	 * @return list with all account transactions
	 */
	public List<Transaction> getByAccount(int accountId) {
		List<Transaction> list = new ArrayList<>();
		String sql = "SELECT * FROM transactions WHERE account_id=?";
		
		try (Connection conn = DatabaseManager.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
			
			stmt.setInt(1, accountId);
			ResultSet rs = stmt.executeQuery();
			
			while(rs.next()) {
				Transaction t = new Transaction();
				 t.setId(rs.getInt("id"));
			     t.setAccountId(rs.getInt("account_id"));
			     t.setCategoryId(rs.getInt("category_id"));
			     t.setAmount(rs.getDouble("amount"));
			     t.setDate(LocalDate.parse(rs.getString("date")));
			     t.setDescription(rs.getString("description"));
			     t.setType(TransactionType.valueOf(rs.getString("type")));
			     t.setTransfer(rs.getBoolean("is_transfer"));
			     t.setTransferPairId((Integer) rs.getObject("pair_id"));
			     list.add(t);
			}
						
		} catch (SQLException e) {
			e.printStackTrace();
		}
		
		return list;
	}
	
	/**
	 * Computes the sum of transaction amounts for an account.
	 * @param accountId Unique account identifier
	 * @return sum of transaction amouns for the account
	 */
	public double getSumForAccount(int accountId) {
		String sql = "SELECT SUM(amount) as total FROM transactions WHERE account_id=?";
		
		try (Connection conn = DatabaseManager.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
			
			stmt.setInt(1, accountId);
			ResultSet rs = stmt.executeQuery();
			
			if(rs.next()) {
				return rs.getDouble("total");
			}
			
		} catch (SQLException e) {
			e.printStackTrace();
		}
		
		return 0;
	}
	
	/**
	 * Computes the sum of transaction amounts for a category
	 * within a given date range.
	 * @param categoryId Unique category identifier
	 * @param startDate Start of date range
	 * @param endDate End of date range
	 * @return sum of transaction amounts for the cateogry in the date range
	 */
	public double sumByCategoryAndDateRange(int categoryId, String startDate, String endDate) {
	    String sql = "SELECT COALESCE(SUM(amount),0) FROM transactions WHERE category_id=? AND date BETWEEN ? AND ?";
	    try (Connection conn = DatabaseManager.getConnection();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {

	        stmt.setInt(1, categoryId);
	        stmt.setString(2, startDate);
	        stmt.setString(3, endDate);

	        ResultSet rs = stmt.executeQuery();
	        return rs.next() ? rs.getDouble(1) : 0;

	    } catch (SQLException e) {
	        throw new RuntimeException(e);
	    }
	}

}
