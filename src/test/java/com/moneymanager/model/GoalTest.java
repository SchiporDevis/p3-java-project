package com.moneymanager.model;

import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

class GoalTest {

    @Test
    void createGoal() {
        Goal g = new Goal();
        g.setId(1);
        g.setName("Buy laptop");
        g.setTargetAmount(3000);
        g.setCurrentAmount(500);
        g.setCreatedAt(LocalDate.now());
        g.setDeadline(LocalDate.now().plusMonths(6));

        assertEquals(1, g.getId());
        assertEquals("Buy laptop", g.getName());
        assertEquals(3000, g.getTargetAmount());
        assertEquals(500, g.getCurrentAmount());
        assertNotNull(g.getCreatedAt());
    }
}
