package com.moneymanager;
import java.sql.Connection;
import java.sql.SQLException;

import com.moneymanager.dao.*;
import com.moneymanager.model.Account;

public class Main {
    public static void main(String[] args) throws SQLException {
    	
    	DatabaseManager.configure(
    		    "com.mysql.cj.jdbc.Driver",
    		    "jdbc:mysql://localhost:3306/moneymanager?useSSL=false&serverTimezone=UTC",
    		    "root",         
    		    "12345678"       
    		);

    	try (Connection c = DatabaseManager.getConnection()) {
    	    System.out.println("Connected");
    	}

    }
}