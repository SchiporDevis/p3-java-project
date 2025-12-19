package com.moneymanager.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CategoryTest {
	
    @Test
    void createCategory() {
        Category c = new Category();
        c.setId(1);
        c.setName("Food");
        c.setType(Category.TransactionType.EXPENSE);

        assertEquals(1, c.getId());
        assertEquals("Food", c.getName());
        assertEquals(Category.TransactionType.EXPENSE, c.getType());
    }
}
