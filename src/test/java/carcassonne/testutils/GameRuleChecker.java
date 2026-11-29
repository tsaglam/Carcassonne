package carcassonne.testutils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import carcassonne.model.Meeple;
import carcassonne.model.Player;
import carcassonne.model.Round;
import carcassonne.model.grid.Grid;
import carcassonne.model.grid.GridDirection;
import carcassonne.model.grid.GridSpot;
import carcassonne.model.terrain.TerrainType;
import carcassonne.model.tile.Tile;
import carcassonne.model.tile.TileStack;
import carcassonne.settings.GameSettings;

/**
 * Asserts the invariants of the game rules on a game state. The checker remembers the scores of the previous check, so
 * it can also assert that scores never decrease.
 */
public class GameRuleChecker {
    private final GameSettings settings;
    private final Map<Integer, Integer> lastScores = new HashMap<>();
    private Round lastRound;

    /**
     * Creates a checker for games with the given settings.
     * @param settings are the settings of the checked game.
     */
    public GameRuleChecker(GameSettings settings) {
        this.settings = settings;
    }

    /**
     * Checks all rules for the current state of the game.
     * @param round is the current round.
     * @param grid is the current grid.
     * @param tileStack is the current tile stack.
     */
    public void check(Round round, Grid grid, TileStack tileStack) {
        if (round != lastRound) {
            lastScores.clear(); // a new round resets the scores!
            lastRound = round;
        }
        checkMeepleConservation(round, grid);
        checkScoresNeverDecrease(round);
        checkPlacedTilesFit(grid);
        checkTileConservation(round, grid, tileStack);
        checkMeepleRules(grid);
    }

    private void checkMeepleConservation(Round round, Grid grid) {
        Map<Player, Integer> placedMeeples = new HashMap<>();
        for (GridSpot spot : placedSpots(grid)) {
            Tile tile = spot.getTile();
            if (tile.hasMeeple()) {
                placedMeeples.merge(tile.getMeeple().getOwner(), 1, Integer::sum);
            }
        }
        for (int number = 0; number < round.getPlayerCount(); number++) {
            Player player = round.getPlayer(number);
            int total = player.getFreeMeeples() + placedMeeples.getOrDefault(player, 0);
            assertEquals(GameSettings.MAXIMAL_MEEPLES, total, "Free and placed meeples of player " + number + " should add up to the maximum!");
        }
    }

    private void checkScoresNeverDecrease(Round round) {
        for (int number = 0; number < round.getPlayerCount(); number++) {
            int score = round.getPlayer(number).getScore();
            int lastScore = lastScores.getOrDefault(number, 0);
            assertTrue(score >= lastScore, "Score of player " + number + " should not decrease from " + lastScore + " to " + score + "!");
            lastScores.put(number, score);
        }
    }

    private void checkPlacedTilesFit(Grid grid) {
        for (GridSpot spot : placedSpots(grid)) {
            for (GridDirection direction : GridDirection.directNeighbors()) {
                GridSpot neighbor = grid.getNeighbor(spot, direction);
                if (neighbor != null && neighbor.isOccupied()) {
                    assertTrue(spot.getTile().canConnectTo(direction, neighbor.getTile()),
                            "Tile at " + describe(spot) + " should fit to its " + direction + " neighbor at " + describe(neighbor) + "!");
                }
            }
        }
    }

    private void checkTileConservation(Round round, Grid grid, TileStack tileStack) {
        int tilesInHands = 0;
        for (int number = 0; number < round.getPlayerCount(); number++) {
            tilesInHands += round.getPlayer(number).getHandOfTiles().size();
        }
        int placedTiles = placedSpots(grid).size() - 1; // the foundation tile is not part of the stack!
        int total = tileStack.getSize() + tilesInHands + placedTiles;
        assertTrue(total <= tileStack.getInitialSize(),
                "Tiles on stack, in hands and on grid should never exceed the initial stack size, but are " + total + "!");
    }

    private void checkMeepleRules(Grid grid) {
        for (GridSpot spot : placedSpots(grid)) {
            Tile tile = spot.getTile();
            if (tile.hasMeeple()) {
                Meeple meeple = tile.getMeeple();
                TerrainType terrain = tile.getTerrain(meeple.getPosition());
                assertTrue(settings.getMeepleRule(terrain), "Meeple at " + describe(spot) + " should not stand on disabled terrain " + terrain + "!");
            }
        }
    }

    private List<GridSpot> placedSpots(Grid grid) {
        List<GridSpot> spots = new ArrayList<>();
        for (int x = 0; x < grid.getWidth(); x++) {
            for (int y = 0; y < grid.getHeight(); y++) {
                if (grid.getSpot(x, y).isOccupied()) {
                    spots.add(grid.getSpot(x, y));
                }
            }
        }
        return spots;
    }

    private String describe(GridSpot spot) {
        return "(" + spot.getX() + ", " + spot.getY() + ")";
    }
}
