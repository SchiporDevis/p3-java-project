package com.moneymanager.dao;

import com.moneymanager.model.Category;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for {@link Category}.
 * Provides database operations for transaction categories.
 */
public class CategoryDAO {
	
	/**
	 * Inserts a new category into the database.
	 * @param c Category object
	 */
	public void insert(Category c) {
		String sql = "INSERT INTO categories(name, type) VALUES(?, ?)";
		
		try (Connection conn = DatabaseManager.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
			
			stmt.setString(1, c.getName());
			stmt.setString(2, c.getType().name());
			
			stmt.executeUpdate();
			
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}
	
	/**
	 * Updates an existing category from the database.
	 * @param c Category object
	 */
	public void update(Category c) {
		String sql = "UPDATE categories SET name=?, type=? WHERE id=?";
		
		try (Connection conn = DatabaseManager.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
			
			stmt.setString(1, c.getName());
			stmt.setString(2, c.getType().name());
			stmt.setInt(3, c.getId());
			
			stmt.executeUpdate();
			
		} catch(SQLException e) {
			e.printStackTrace();
		} 
	}
	
	/**
	 * Deletes a category from the database by its identifier.
	 * @param id Unique category identifier
	 */
	public void delete(int id) {
        String sql = "DELETE FROM categories WHERE id=?";

        try (Connection conn = DatabaseManager.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
	
	/**
	 * Returns a category by its identifier.
	 * @param id Unique category identifier
	 * @return the category by its identifier
	 */
	public Category getById(int id) {
		String sql = "SELECT * FROM categories WHERE id=?";
		Category c = null;
        try (Connection conn = DatabaseManager.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
        	
        	stmt.setInt(1, id);
        	ResultSet rs = stmt.executeQuery();
        	
        	if(rs.next()) {
        		c = new Category();
        		c.setId(rs.getInt("id"));
                c.setName(rs.getString("name"));
                c.setType(Category.TransactionType.valueOf(rs.getString("type")));
        	}
        	
        } catch (SQLException e) {
        	e.printStackTrace();
        }
        
        return c;
	}
	
	/**
	 * Returns a list with all categories.
	 * @return list of all categories
	 */
	public List<Category> getAll() {
		List<Category> list = new ArrayList<>();
		String sql = "SELECT * FROM categories";
		
		try (Connection conn = DatabaseManager.getConnection();
	             PreparedStatement stmt = conn.prepareStatement(sql);
	             ResultSet rs = stmt.executeQuery()) {
			
			while (rs.next()) {
				Category c = new Category();
				
				c.setId(rs.getInt("id"));
				c.setName(rs.getString("name"));
				c.setType(Category.TransactionType.valueOf(rs.getString("type")));
				
				list.add(c);
			}
			
		} catch (SQLException e) {
			e.printStackTrace();
		}
		
		return list;
	}
	
	/**
	 * Checks whether a category exists.
	 * @param id Unique category identifier
	 * @return true if exists or false
	 */
	public boolean exists(int id) {
	    String sql = "SELECT 1 FROM categories WHERE id=?";
	    try (Connection conn = DatabaseManager.getConnection();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {

	        stmt.setInt(1, id);
	        ResultSet rs = stmt.executeQuery();
	        return rs.next();

	    } catch (SQLException e) {
	        throw new RuntimeException(e);
	    }
	}

	/**
	 * Checks whether a category is an expense
	 * @param id Unique category identifier
	 * @return true if expense or false
	 */
	public boolean isExpense(int id) {
	    String sql = "SELECT type FROM categories WHERE id=?";
	    try (Connection conn = DatabaseManager.getConnection();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {

	        stmt.setInt(1, id);
	        ResultSet rs = stmt.executeQuery();

	        if (!rs.next()) return false;
	        return rs.getString("type").equals("EXPENSE"); // presupui enum EXPENSE/INCOME

	    } catch (SQLException e) {
	        throw new RuntimeException(e);
	    }
	}

	
}
