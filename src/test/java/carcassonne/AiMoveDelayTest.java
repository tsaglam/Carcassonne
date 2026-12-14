package carcassonne;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import carcassonne.control.state.StatePlacing;

/**
 * Tests for the minimal duration of moves of computer-controlled players.
 */
class AiMoveDelayTest extends CarcassonneTest {

    private static final int DELAY_IN_MILLISECONDS = 300;

    @Test
    @DisplayName("AI move takes at least the configured delay")
    void testMoveTakesAtLeastDelay() {
        // Setup:
        settings.setPlayerComputerControlled(true, 0);
        settings.setAIMoveDelay(DELAY_IN_MILLISECONDS);

        // Execution:
        long startTime = System.currentTimeMillis();
        game.newRound(2, 3, 3);
        long duration = System.currentTimeMillis() - startTime;

        // Assertion:
        assertState(StatePlacing.class);
        assertTrue(duration >= DELAY_IN_MILLISECONDS, "AI move should take at least " + DELAY_IN_MILLISECONDS + " ms, but took " + duration + " ms!");
    }
}
