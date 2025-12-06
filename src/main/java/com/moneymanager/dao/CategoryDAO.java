package com.moneymanager.dao;

import com.moneymanager.model.Category;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CategoryDAO {
	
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
	
	public void delete(int id) {
        String sql = "DELETE FROM categories WHERE id=?";

        try (Connection conn = DatabaseManager.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
	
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
