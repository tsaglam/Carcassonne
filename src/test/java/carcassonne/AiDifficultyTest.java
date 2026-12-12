package carcassonne;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import carcassonne.model.Player;
import carcassonne.model.ai.AbstractCarcassonneMove;
import carcassonne.model.ai.Difficulty;
import carcassonne.model.ai.RuleBasedAI;
import carcassonne.model.grid.GridDirection;
import carcassonne.model.tile.Tile;
import carcassonne.model.tile.TileRotation;
import carcassonne.model.tile.TileType;

/**
 * Tests for the difficulty levels of the computer-controlled player.
 */
class AiDifficultyTest extends CarcassonneTest {
    private static final int MOVE_CALCULATIONS = 50;
    private static final int TILES_LEFT = 45; // puts the farmer between the required field values of hard and moderate!

    @Test
    @DisplayName("Easy AI sometimes plays its second best move")
    void testEasyPlaysSecondBestMove() {
        Player player = setUpOwnRoad();
        // The best move places a monk on the monastery, the second best places no meeple:
        assertTrue(calculateMoves(Difficulty.MODERATE, TileType.MonasteryRoad, player).allMatch(AbstractCarcassonneMove::involvesMeeplePlacement),
                "Moderate AI should always place the monk!");
        assertTrue(calculateMoves(Difficulty.EASY, TileType.MonasteryRoad, player).anyMatch(it -> !it.involvesMeeplePlacement()),
                "Easy AI should sometimes play the move without the monk!");
    }

    @Test
    @DisplayName("Hard AI places farmers earlier")
    void testHardPlacesFarmersEarlier() {
        Player player = setUpOwnRoad();
        while (game.getTileStack().getSize() > TILES_LEFT) {
            game.getTileStack().drawTile();
        }
        // The farmer next to the completed mini castle is worth more than the knight in it:
        assertTrue(calculateMoves(Difficulty.MODERATE, TileType.CastleMini, player).noneMatch(AbstractCarcassonneMove::isFieldMove),
                "Moderate AI should not place the farmer yet!");
        assertTrue(calculateMoves(Difficulty.HARD, TileType.CastleMini, player).allMatch(AbstractCarcassonneMove::isFieldMove),
                "Hard AI should place the farmer!");
    }

    private Player setUpOwnRoad() {
        game.newRound(2, 3, 1);
        game.placeTileAndMeeple(TileType.RoadEnd, TileRotation.TILTED_LEFT, 0, 0, GridDirection.EAST); // own road west of the starting tile!
        return game.getRound().getPlayer(0);
    }

    private Stream<AbstractCarcassonneMove> calculateMoves(Difficulty difficulty, TileType type, Player player) {
        settings.setDifficulty(difficulty, player.getNumber());
        RuleBasedAI ai = new RuleBasedAI(settings);
        return Stream.generate(() -> ai.calculateBestMoveFor(List.of(new Tile(type)), player, game.getGrid(), game.getTileStack()).orElseThrow())
                .limit(MOVE_CALCULATIONS);
    }
}
