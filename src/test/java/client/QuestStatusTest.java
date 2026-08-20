package client;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class QuestStatusTest {

    @Test
    void questMobProgressMultiplierIsCappedAtRequirement() {
        assertEquals(1, QuestStatus.getProgressIncrement(29, 30, 2));
    }

    @Test
    void originalMultiplierAddsOneKill() {
        assertEquals(1, QuestStatus.getProgressIncrement(10, 30, 1));
    }

    @Test
    void nonPositiveMultiplierFallsBackToOne() {
        assertEquals(1, QuestStatus.getProgressIncrement(10, 30, 0));
        assertEquals(1, QuestStatus.getProgressIncrement(10, 30, -2));
    }
}
