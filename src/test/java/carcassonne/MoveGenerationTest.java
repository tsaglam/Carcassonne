package carcassonne;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Collection;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import carcassonne.model.Player;
import carcassonne.model.ai.AbstractCarcassonneMove;
import carcassonne.model.grid.Grid;
import carcassonne.model.grid.GridDirection;
import carcassonne.model.terrain.TerrainType;
import carcassonne.model.tile.Tile;
import carcassonne.model.tile.TileRotation;
import carcassonne.model.tile.TileType;

/**
 * Tests for the generation of legal moves for computer-controlled players.
 * @author Timur Saglam
 */
public class MoveGenerationTest extends CarcassonneTest {

    @Test
    @DisplayName("Moves are generated for fully symmetric tiles")
    void testMovesForSymmetricTile() {
        game.newRound(2, 3, 3);
        Grid grid = game.getGrid();
        Player player = game.getRound().getActivePlayer();
        Tile tile = new Tile(TileType.CastleCenter);

        // The castle center fits north of the foundation castle:
        assertTrue(grid.getSpot(1, 0).isPlaceable(tile, settings.isAllowingEnclaves()));

        Collection<? extends AbstractCarcassonneMove> moves = grid.getPossibleMoves(tile, player, settings);
        boolean containsMove = moves.stream().anyMatch(it -> it.getX() == 1 && it.getY() == 0);
        assertTrue(containsMove, "No move generated for " + tile.getType() + " although it can be placed on (1|0)");
    }

    @Test
    @DisplayName("Moves are generated for tiles tilted to the left")
    void testMovesForLeftTiltedTile() {
        game.newRound(2, 3, 3);
        Grid grid = game.getGrid();
        Player player = game.getRound().getActivePlayer();

        // A road curve tilted to the left connects east and south and fits west of the foundation road:
        Tile tiltedTile = new Tile(TileType.RoadCurve);
        tiltedTile.rotateTo(TileRotation.TILTED_LEFT);
        assertTrue(grid.getSpot(0, 1).isPlaceable(tiltedTile, settings.isAllowingEnclaves()));

        Collection<? extends AbstractCarcassonneMove> moves = grid.getPossibleMoves(new Tile(TileType.RoadCurve), player, settings);
        boolean containsMove = moves.stream()
                .anyMatch(it -> it.getX() == 0 && it.getY() == 1 && it.getRequiredTileRotation() == TileRotation.TILTED_LEFT);
        assertTrue(containsMove, "Legal move with rotation " + TileRotation.TILTED_LEFT + " on (0|1) is missing");
    }

    @Test
    @DisplayName("Completing a road counts the returned meeple as gained")
    void testGainedMeepleOfCompletedRoad() {
        game.newRound(2, 3, 1);
        Player player = game.getRound().getPlayer(0);
        game.placeTileAndMeeple(TileType.RoadEnd, TileRotation.TILTED_LEFT, 0, 0, GridDirection.EAST); // road west of the starting tile!

        AbstractCarcassonneMove move = findMoveWithoutMeeple(TileType.RoadEnd, TileRotation.TILTED_RIGHT, 2, 0, player);
        assertEquals(1, move.getGainedMeeples(), "Completing the own road should return its meeple!");
    }

    @Test
    @DisplayName("A meeple on an open road counts as employed")
    void testGainedMeepleOfMeepleOnOpenRoad() {
        game.newRound(2, 3, 3);
        Player player = game.getRound().getPlayer(0);

        AbstractCarcassonneMove move = findMove(TileType.Road, TileRotation.TILTED_RIGHT, 2, 1, TerrainType.ROAD, player); // extends the road east!
        assertEquals(-1, move.getGainedMeeples(), "Meeple on the open road should be employed!");
    }

    @Test
    @DisplayName("Completing a castle counts the points of an adjacent field")
    void testValueOfCastleCompletionForAdjacentField() {
        game.newRound(2, 3, 7);
        Player player = game.getRound().getPlayer(0);
        // Field north of the road, which touches the castle of the starting tile and a second castle in the east:
        game.placeTileAndMeeple(TileType.Road, TileRotation.TILTED_RIGHT, 2, 3, GridDirection.NORTH);
        game.placeTileWithoutMeeple(TileType.CastleTube, TileRotation.TILTED_RIGHT, 1, 2); // extends the castle to the north!
        game.placeTileWithoutMeeple(TileType.CastleWall, 2, 2);
        game.placeTileWithoutMeeple(TileType.CastleWall, TileRotation.UPSIDE_DOWN, 2, 1); // completes the second castle!
        game.placeTileWithoutMeeple(TileType.CastleTube, TileRotation.TILTED_RIGHT, 1, 1);

        AbstractCarcassonneMove move = findMoveWithoutMeeple(TileType.CastleWall, TileRotation.UPSIDE_DOWN, 1, 0, player);
        assertEquals(3, move.getValue(), "Completing the castle should add 3 points to the own field next to it!");
    }

    @Test
    @DisplayName("A tile diagonal to a monastery adds one point to the move value")
    void testValueOfTileDiagonalToMonastery() {
        game.newRound(2, 5, 5);
        Player player = game.getRound().getPlayer(0);
        game.placeTileAndMeeple(TileType.Monastery, 2, 3, GridDirection.CENTER); // monastery south of the starting tile!
        // Roads lead to the south-east corner, so a tile fits diagonal to the monastery while the two spots between stay free
        game.placeTileWithoutMeeple(TileType.Road, TileRotation.TILTED_RIGHT, 3, 2);
        game.placeTileWithoutMeeple(TileType.RoadCurve, 4, 2);
        game.placeTileWithoutMeeple(TileType.Road, 4, 3);
        game.placeTileWithoutMeeple(TileType.Road, 4, 4);

        AbstractCarcassonneMove move = findMoveWithoutMeeple(TileType.CastleWall, TileRotation.UP, 3, 4, player);
        assertEquals(1, move.getValue(), "Tile diagonal to the own monastery should add 1 point, not the whole monastery score!");
    }

    private AbstractCarcassonneMove findMoveWithoutMeeple(TileType type, TileRotation rotation, int x, int y, Player player) {
        return findMove(type, rotation, x, y, null, player);
    }

    private AbstractCarcassonneMove findMove(TileType type, TileRotation rotation, int x, int y, TerrainType meepleType, Player player) {
        Collection<? extends AbstractCarcassonneMove> moves = game.getGrid().getPossibleMoves(new Tile(type), player, settings);
        return moves.stream()
                .filter(it -> it.getX() == x && it.getY() == y && it.getRequiredTileRotation() == rotation && it.getMeepleType() == meepleType)
                .findFirst().orElseThrow(
                        () -> new AssertionError("Move with " + type + " in rotation " + rotation + " on (" + x + "|" + y + ") should be possible!"));
    }
}
