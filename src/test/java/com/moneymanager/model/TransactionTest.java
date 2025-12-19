package com.moneymanager.model;

import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

class TransactionTest {
	
    @Test
    void createTransaction() {
        Transaction t = new Transaction();
        t.setId(1);
        t.setAccountId(2);
        t.setCategoryId(3);
        t.setAmount(150);
        t.setDate(LocalDate.now());
        t.setDescription("Groceries");
        t.setType(Transaction.TransactionType.EXPENSE);
        t.setTransfer(false);

        assertEquals(1, t.getId());
        assertEquals(2, t.getAccountId());
        assertEquals(3, t.getCategoryId());
        assertEquals(150, t.getAmount());
        assertEquals(Transaction.TransactionType.EXPENSE, t.getType());
        assertFalse(t.isTransfer());
        assertNotNull(t.getDate());
    }
}
