package com.moneymanager.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AccountTest {
	
    @Test
    void createAccount() {
        Account a = new Account();
        a.setId(1);
        a.setName("Test account");
        a.setInitialBalance(1000);

        assertEquals(1, a.getId());
        assertEquals("Test account", a.getName());
        assertEquals(1000, a.getInitialBalance());
    }
}
