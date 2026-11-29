package carcassonne;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import carcassonne.control.state.StateGameOver;
import carcassonne.control.state.StatePlacing;
import carcassonne.model.Player;
import carcassonne.model.grid.GridDirection;
import carcassonne.model.tile.TileRotation;
import carcassonne.model.tile.TileType;
import carcassonne.settings.GameSettings;

/**
 * Tests related to the score calculation of grid patterns.
 */
public class ScoreTest extends CarcassonneTest {

    @Test
    @DisplayName("Completion of a monastery")
    void testMonasteryScoring() {
        game.newRound(2, 5, 4);

        game.placeTileAndMeeple(TileType.Monastery, 2, 2, GridDirection.CENTER);
        game.placeTileWithoutMeeple(TileType.RoadCurve, TileRotation.TILTED_LEFT, 1, 1);
        game.placeTileWithoutMeeple(TileType.RoadCurve, 3, 1);
        game.placeTileWithoutMeeple(TileType.Road, 1, 2);
        game.placeTileWithoutMeeple(TileType.Road, 3, 2);
        game.placeTileWithoutMeeple(TileType.RoadCurve, TileRotation.UPSIDE_DOWN, 1, 3);
        game.placeTileWithoutMeeple(TileType.Road, TileRotation.TILTED_LEFT, 2, 3);
        game.placeTileWithoutMeeple(TileType.RoadCurve, TileRotation.TILTED_RIGHT, 3, 3);
        assertState(StatePlacing.class);

        assertEquals(9, game.getRound().getPlayer(0).getScore());
    }

    @Test
    @DisplayName("Completion of starting tile castle")
    void testCastleCompletion() {
        // Setup:
        game.newRound(2, 3, 3);
        assertState(StatePlacing.class);

        // Complete castle with placed and starting tile:
        game.placeTileAndMeeple(TileType.CastleWall, TileRotation.UPSIDE_DOWN, 1, 0, GridDirection.SOUTH);
        assertState(StatePlacing.class);  // after meeple placement, state returns to Placing

        // Check score:
        assertEquals(0, game.getRound().getActivePlayer().getScore());
        assertEquals(4, game.getRound().getPlayer(0).getScore());

    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    @DisplayName("2 players complete castle together")
    void testSharedCastleScoring(boolean splitScore) {
        int expectedScore = splitScore ? 3 : 6;
        settings.setSplitPatternScore(splitScore);

        // Setup:
        game.newRound(2, 3, 2);
        game.placeTileWithoutMeeple(TileType.Road, TileRotation.TILTED_RIGHT, 0, 0);
        game.placeTileWithoutMeeple(TileType.Road, TileRotation.TILTED_RIGHT, 2, 0);

        // Player 1 places left castle:
        game.placeTileAndMeeple(TileType.CastleWall, TileRotation.TILTED_RIGHT, 0, 1, GridDirection.EAST);

        // Player 2 places right castle:
        game.placeTileAndMeeple(TileType.CastleWall, TileRotation.TILTED_LEFT, 2, 1, GridDirection.WEST);

        // Player 1 connects:
        game.placeTileWithoutMeeple(TileType.CastleTube, 1, 1);
        assertState(StateGameOver.class);

        assertEquals(expectedScore, game.getRound().getPlayer(0).getScore());
        assertEquals(expectedScore, game.getRound().getPlayer(1).getScore());
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    @DisplayName("2 players share an unfinished castle at game end")
    void testSharedUnfinishedCastleScoring(boolean splitScore) {
        int castleTiles = 3;
        int unfinishedCastleScore = castleTiles; // 1 per tile, no emblems
        int expectedScore = splitScore ? (int) Math.ceil(unfinishedCastleScore / 2.0) : unfinishedCastleScore;
        settings.setSplitPatternScore(splitScore);

        // Setup (the starting tile is at 1,0):
        game.newRound(2, 3, 2);
        game.placeTileWithoutMeeple(TileType.Road, TileRotation.TILTED_RIGHT, 0, 0);
        game.placeTileWithoutMeeple(TileType.Road, TileRotation.TILTED_RIGHT, 2, 0);

        // Player 1 places the closed left end of the castle:
        game.placeTileAndMeeple(TileType.CastleWall, TileRotation.TILTED_RIGHT, 0, 1, GridDirection.EAST);

        // Player 2 places the right part, which is open towards the grid edge:
        game.placeTileAndMeeple(TileType.CastleTube, 2, 1, GridDirection.WEST);

        // Player 1 connects, the grid is full after this tile and the game ends with an unfinished castle:
        game.placeTileWithoutMeeple(TileType.CastleTube, 1, 1);
        assertState(StateGameOver.class);

        assertEquals(expectedScore, game.getRound().getPlayer(0).getScore());
        assertEquals(expectedScore, game.getRound().getPlayer(1).getScore());
    }

    @Test
    @DisplayName("Player with more meeples takes a shared castle")
    void testMajorityTakesSharedCastle() {
        // Setup (the starting tile is at 1,1):
        game.newRound(2, 4, 3);

        // Player 1 places the lower castle part:
        game.placeTileAndMeeple(TileType.CastleWallRoad, 2, 1, GridDirection.NORTH);

        // Player 2 places the road below the right castle part:
        game.placeTileWithoutMeeple(TileType.Road, TileRotation.TILTED_RIGHT, 3, 1);

        // Player 1 places the left castle part, which is connected to the starting tile:
        game.placeTileAndMeeple(TileType.CastleEdge, TileRotation.TILTED_RIGHT, 1, 0, GridDirection.EAST);

        // Player 2 places the right castle part:
        game.placeTileAndMeeple(TileType.CastleWall, TileRotation.TILTED_LEFT, 3, 0, GridDirection.WEST);

        // Player 1 connects all three parts, the castle has 5 tiles and 1 emblem:
        game.placeTileWithoutMeeple(TileType.CastleCenterSide, TileRotation.UPSIDE_DOWN, 2, 0);

        Player majority = game.getRound().getPlayer(0);
        Player minority = game.getRound().getPlayer(1);
        assertEquals(12, majority.getScore(), "The player with two meeples should score the completed castle!");
        assertEquals(0, minority.getScore(), "The player with one meeple should not score the castle!");
        assertEquals(GameSettings.MAXIMAL_MEEPLES, majority.getFreeMeeples(), "The meeples should be returned!");
        assertEquals(GameSettings.MAXIMAL_MEEPLES, minority.getFreeMeeples(), "The meeple should be returned!");
    }

    @Test
    @DisplayName("Completion of a road returns the meeple")
    void testRoadCompletion() {
        // Setup:
        game.newRound(2, 3, 1);
        Player player = game.getRound().getPlayer(0);
        // Player 1 starts the road west of the starting tile:
        game.placeTileAndMeeple(TileType.RoadEnd, TileRotation.TILTED_LEFT, 0, 0, GridDirection.EAST);
        assertEquals(GameSettings.MAXIMAL_MEEPLES - 1, player.getFreeMeeples());
        // Player 2 closes the road east of the starting tile:
        game.placeTileWithoutMeeple(TileType.RoadEnd, TileRotation.TILTED_RIGHT, 2, 0);
        assertEquals(3, player.getScore());
        assertEquals(GameSettings.MAXIMAL_MEEPLES, player.getFreeMeeples(), "Meeple should be returned after the road is completed!");
    }

    @Test
    @DisplayName("Completion of a castle with emblem")
    void testCastleWithEmblemCompletion() {
        // Setup:
        game.newRound(2, 3, 3);
        game.placeTileAndMeeple(TileType.CastleCenterSide, TileRotation.UPSIDE_DOWN, 1, 0, GridDirection.CENTER);
        // Close the castle on both sides:
        game.placeTileWithoutMeeple(TileType.CastleWall, TileRotation.TILTED_LEFT, 2, 0);
        game.placeTileWithoutMeeple(TileType.CastleWall, TileRotation.TILTED_RIGHT, 0, 0);
        assertState(StatePlacing.class);
        assertEquals(10, game.getRound().getPlayer(0).getScore(), "Completed castle should score 2 per tile and 2 per emblem!");
    }

    @Test
    @DisplayName("Unfinished castle with emblem at game end")
    void testUnfinishedCastleWithEmblemScoring() {
        game.newRound(2, 1, 3);
        game.placeTileAndMeeple(TileType.CastleCenterSide, TileRotation.UPSIDE_DOWN, 0, 0, GridDirection.CENTER);
        assertEquals(0, game.getRound().getPlayer(0).getScore());
        game.abort();
        assertState(StateGameOver.class);
        assertEquals(3, game.getRound().getPlayer(0).getScore(), "Unfinished castle should score 1 per tile and 1 per emblem!");
    }

    @Test
    @DisplayName("Unfinished road at game end decides the winner")
    void testUnfinishedRoadScoring() {
        game.newRound(2, 2, 1);
        game.placeTileAndMeeple(TileType.Road, TileRotation.TILTED_LEFT, 1, 0, GridDirection.CENTER); // the grid is full after this tile!
        assertState(StateGameOver.class);
        assertEquals(2, game.getRound().getPlayer(0).getScore(), "Unfinished road should score 1 per tile!");
        assertEquals(game.getRound().getPlayer(0).getName(), game.getRound().winningPlayers(), "Player with the highest score should win!");
    }

    @Test
    @DisplayName("Unfinished monastery at game end")
    void testUnfinishedMonasteryScoring() {
        game.newRound(2, 1, 2);
        game.placeTileAndMeeple(TileType.Monastery, 0, 1, GridDirection.CENTER); // the grid is full after this tile!
        assertState(StateGameOver.class);
        assertEquals(2, game.getRound().getPlayer(0).getScore(), "Unfinished monastery should score 1 plus 1 per surrounding tile!");
    }

    @Test
    @DisplayName("Fields next to a completed castle at game end")
    void testFieldsScoring() {
        game.newRound(2, 1, 3);
        game.placeTileAndMeeple(TileType.CastleWall, TileRotation.UPSIDE_DOWN, 0, 0, GridDirection.NORTH); // closes the castle of the starting tile!
        assertEquals(0, game.getRound().getPlayer(0).getScore(), "Fields should not be scored during the game!");
        game.abort();
        assertState(StateGameOver.class);
        assertEquals(3, game.getRound().getPlayer(0).getScore(), "Fields should score 3 per adjacent completed castle!");
    }

    @Test
    @DisplayName("Fields next to an unfinished castle at game end")
    void testFieldsNextToUnfinishedCastleScoring() {
        game.newRound(2, 2, 1);
        // the field north of the road touches the open castle of the starting tile, and the grid is full after this tile:
        game.placeTileAndMeeple(TileType.Road, TileRotation.TILTED_LEFT, 1, 0, GridDirection.NORTH);
        assertState(StateGameOver.class);
        assertEquals(0, game.getRound().getPlayer(0).getScore(), "Fields should not score for unfinished castles!");
    }

}
