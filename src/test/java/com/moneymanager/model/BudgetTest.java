package com.moneymanager.model;

import org.junit.jupiter.api.Test;
import java.time.YearMonth;
import static org.junit.jupiter.api.Assertions.*;

class BudgetTest {

    @Test
    void createBudget() {
        Budget b = new Budget();
        b.setId(1);
        b.setCategoryId(10);
        b.setLimitAmount(500);
        b.setPeriod(YearMonth.of(2025, 1));

        assertEquals(1, b.getId());
        assertEquals(10, b.getCategoryId());
        assertEquals(500, b.getLimitAmount());
        assertEquals(YearMonth.of(2025, 1), b.getPeriod());
    }
}
