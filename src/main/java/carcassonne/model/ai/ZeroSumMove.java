package carcassonne.model.ai;

import static carcassonne.model.terrain.TerrainType.FIELDS;

import java.util.Collection;

import carcassonne.model.Player;
import carcassonne.model.grid.GridDirection;
import carcassonne.model.grid.GridPattern;
import carcassonne.model.grid.GridSpot;
import carcassonne.settings.GameSettings;

/**
 * Represents a single move of a player which is valued according to the immediate value of the single move when
 * modeling the Carcassonne move as a zero-sum game.
 * @author Timur Saglam
 */
public class ZeroSumMove extends AbstractCarcassonneMove {

    private final Collection<GridPattern> freeSpotPatterns;

    /**
     * Creates the move. Does not check if the move is legal.
     * @param tile is the tile placed in the move. Needs to be assigned to a {@link GridSpot}.
     * @param meeplePosition is the position on which the meeple is placed on the tile.
     * @param actingPlayer is the player that is executing the move.
     * @param settings are the game settings.
     * @param freeSpotPatterns are the local patterns of the spot before the tile was placed.
     */
    public ZeroSumMove(TemporaryTile tile, GridDirection meeplePosition, Player actingPlayer, GameSettings settings,
            Collection<GridPattern> freeSpotPatterns) {
        this.freeSpotPatterns = freeSpotPatterns; // the super constructor already calculates the value with them!
        super(tile, meeplePosition, actingPlayer, settings);
    }

    /**
     * Creates the move without a meeple placement. Does not check if the move is legal.
     * @param tile is the tile placed in the move. Needs to be assigned to a {@link GridSpot}.
     * @param actingPlayer is the player that is executing the move.
     * @param settings are the game settings.
     * @param freeSpotPatterns are the local patterns of the spot before the tile was placed.
     */
    public ZeroSumMove(TemporaryTile tile, Player actingPlayer, GameSettings settings, Collection<GridPattern> freeSpotPatterns) {
        this(tile, null, actingPlayer, settings, freeSpotPatterns);
    }

    @Override
    protected double calculateValue() {
        double scoreBefore = freeSpotPatterns.stream().mapToInt(this::zeroSumScore).sum();
        double fieldScoreBefore = freeSpotPatterns.stream().filter(it -> it.getType() == FIELDS).mapToInt(this::zeroSumScore).sum();
        gainedMeeples = calculateEmployedMeeples(freeSpotPatterns);
        if (involvesMeeplePlacement()) {
            tile.placeMeeple(actingPlayer, meeplePosition, new TemporaryMeeple(actingPlayer), settings);
        }
        Collection<GridPattern> patterns = gridSpot.getGrid().getLocalPatterns(gridSpot);
        double scoreAfter = patterns.stream().mapToInt(this::zeroSumScore).sum();
        double fieldScoreAfter = patterns.stream().filter(it -> it.getType() == FIELDS).mapToInt(this::zeroSumScore).sum();
        gainedMeeples -= calculateEmployedMeeples(patterns);
        tile.removeMeeple();
        fieldValue = fieldScoreAfter - fieldScoreBefore;
        return scoreAfter - scoreBefore;
    }

    private int zeroSumScore(GridPattern pattern) {
        int score = pattern.getScoreFor(actingPlayer); // acting players gain
        for (Player dominantPlayer : pattern.getDominantPlayers()) {
            if (dominantPlayer != actingPlayer) {
                score -= pattern.getScoreFor(dominantPlayer); // other players gain = acting players loss
            }
        }
        return score;
    }
}
