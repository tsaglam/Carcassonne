package carcassonne;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.function.Consumer;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.TestInfo;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import carcassonne.control.state.StateGameOver;
import carcassonne.control.state.StateIdle;
import carcassonne.model.terrain.TerrainType;
import carcassonne.settings.GameSettings;
import carcassonne.testutils.TestGame;

/**
 * Test for the computer-controlled player.
 */
public class AiPlayerTest extends CarcassonneTest {

    @BeforeEach
    @Override
    void setUp(TestInfo testInfo) {
        System.out.println("Starting Test: " + testInfo.getDisplayName());
        game = new TestGame(true);
        settings = game.getSettings();
        settings.setPlayerComputerControlled(true, 0);
    }

    @ParameterizedTest
    @MethodSource("gameScenarios")
    @DisplayName("AI completes various game scenarios")
    void testVariousGameScenarios(GameScenario scenario) {
        scenario.configuration.accept(settings);
        game.checkRulesOnEveryStateChange();
        game.newRound(scenario.players, scenario.width, scenario.height);
        game.checkRules();
        assertState(StateGameOver.class);

        game.skipPostGameStatistics();
        assertState(StateIdle.class);

        verifyAllPlayersScored(scenario.players);
    }

    private static Stream<Arguments> gameScenarios() {
        return Stream.of(Arguments.of(new GameScenario("tiny grid", 2, 3, 3, it -> {
        })), //
                Arguments.of(new GameScenario("small grid, hand of tiles", 3, 4, 4, it -> it.setTilesPerPlayer(3))), //
                Arguments.of(new GameScenario("many players", 5, 5, 5, it -> {
                })), //
                Arguments.of(new GameScenario("no field meeples", 2, 4, 4, it -> it.toggleMeepleRule(TerrainType.FIELDS))));
    }

    private void verifyAllPlayersScored(int numberOfPlayers) {
        for (int i = 0; i < numberOfPlayers; i++) {
            int playerIndex = i;
            assertTrue(game.getRound().getPlayer(playerIndex).getScore() > 0, () -> "Player " + playerIndex + " should have scored points");
        }
    }

    record GameScenario(String name, int players, int width, int height, Consumer<GameSettings> configuration) {
        @Override
        public String toString() {
            return name + " (" + players + " players, " + width + "x" + height + ")";
        }
    }
}
