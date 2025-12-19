package com.moneymanager.service;

import com.moneymanager.dao.DatabaseManager;
import org.junit.jupiter.api.BeforeAll;

public abstract class DatabaseTestBase {

    @BeforeAll
    static void setupDatabase() {
        DatabaseManager.configure(
            "com.mysql.cj.jdbc.Driver",
            "jdbc:mysql://localhost:3306/moneymanager?useSSL=false&serverTimezone=UTC",
            "root",
            "12345678"
        );
    }
}
