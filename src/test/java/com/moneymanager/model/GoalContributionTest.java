package com.moneymanager.model;

import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

class GoalContributionTest {

    @Test
    void createGoalContribution() {
        GoalContribution gc = new GoalContribution();
        gc.setId(1);
        gc.setGoalId(2);
        gc.setAccountId(3);
        gc.setAmount(200);
        gc.setDate(LocalDate.now());

        assertEquals(1, gc.getId());
        assertEquals(2, gc.getGoalId());
        assertEquals(3, gc.getAccountId());
        assertEquals(200, gc.getAmount());
        assertNotNull(gc.getDate());
    }
}
