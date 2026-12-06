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
import carcassonne.model.ai.Difficulty;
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
        assertState(StateGameOver.class);

        game.skipPostGameStatistics();
        assertState(StateIdle.class);

        verifyAllPlayersScored(scenario.players);
    }

    private static Stream<Arguments> gameScenarios() {
        return Stream.of(scenario("tiny grid", 2, 3, 3), //
                scenario("empty stack, hand of tiles", 3, 10, 10, it -> it.setTilesPerPlayer(3)), //
                scenario("many players", 5, 5, 5), //
                scenario("no field meeples", 2, 4, 4, it -> it.toggleMeepleRule(TerrainType.FIELDS)), //
                scenario("easy against hard", 2, 5, 5, it -> {
                    it.setDifficulty(Difficulty.EASY, 0);
                    it.setDifficulty(Difficulty.HARD, 1);
                }));
    }

    private static Arguments scenario(String name, int players, int width, int height) {
        return scenario(name, players, width, height, it -> {
        }); // default settings!
    }

    private static Arguments scenario(String name, int players, int width, int height, Consumer<GameSettings> configuration) {
        return Arguments.of(new GameScenario(name, players, width, height, configuration));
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
