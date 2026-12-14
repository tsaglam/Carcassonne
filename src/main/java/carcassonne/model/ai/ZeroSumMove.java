package carcassonne.model.ai;

import static carcassonne.model.terrain.TerrainType.FIELDS;

import java.util.Collection;
import java.util.List;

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
    private final Collection<GridPattern> placedTilePatterns;
    private final GridPattern joinedPattern;

    /**
     * Creates the move. Does not check if the move is legal.
     * @param tile is the tile placed in the move. Needs to be assigned to a {@link GridSpot}.
     * @param meeplePosition is the position on which the meeple is placed on the tile.
     * @param joinedPattern is the pattern the meeple joins, without the meeple, or null if no meeple is placed.
     * @param actingPlayer is the player that is executing the move.
     * @param settings are the game settings.
     * @param freeSpotPatterns are the local patterns of the spot before the tile was placed.
     * @param placedTilePatterns are the local patterns of the spot after the tile was placed, without a meeple.
     */
    public ZeroSumMove(TemporaryTile tile, GridDirection meeplePosition, GridPattern joinedPattern, Player actingPlayer, GameSettings settings,
            Collection<GridPattern> freeSpotPatterns, Collection<GridPattern> placedTilePatterns) {
        this.freeSpotPatterns = freeSpotPatterns;
        this.placedTilePatterns = placedTilePatterns;
        this.joinedPattern = joinedPattern;
        super(tile, meeplePosition, actingPlayer, settings); // calculates the value, so the fields are assigned first!
    }

    /**
     * Creates the move without a meeple placement. Does not check if the move is legal.
     * @param tile is the tile placed in the move. Needs to be assigned to a {@link GridSpot}.
     * @param actingPlayer is the player that is executing the move.
     * @param settings are the game settings.
     * @param freeSpotPatterns are the local patterns of the spot before the tile was placed.
     * @param placedTilePatterns are the local patterns of the spot after the tile was placed, without a meeple.
     */
    public ZeroSumMove(TemporaryTile tile, Player actingPlayer, GameSettings settings, Collection<GridPattern> freeSpotPatterns,
            Collection<GridPattern> placedTilePatterns) {
        this(tile, null, null, actingPlayer, settings, freeSpotPatterns, placedTilePatterns);
    }

    @Override
    protected double calculateValue() {
        double value = score(placedTilePatterns) - score(freeSpotPatterns);
        fieldValue = fieldScore(placedTilePatterns) - fieldScore(freeSpotPatterns);
        gainedMeeples = calculateEmployedMeeples(freeSpotPatterns) - calculateEmployedMeeples(placedTilePatterns);
        if (involvesMeeplePlacement()) { // the meeple only changes the pattern it joins!
            List<GridPattern> patternWithoutMeeple = List.of(joinedPattern);
            tile.placeMeeple(actingPlayer, meeplePosition, new TemporaryMeeple(actingPlayer), settings);
            List<GridPattern> patternWithMeeple = List.of(gridSpot.createPattern(meeplePosition));
            tile.removeMeeple();
            value += score(patternWithMeeple) - score(patternWithoutMeeple);
            fieldValue += fieldScore(patternWithMeeple) - fieldScore(patternWithoutMeeple);
            gainedMeeples -= calculateEmployedMeeples(patternWithMeeple) - calculateEmployedMeeples(patternWithoutMeeple);
        }
        return value;
    }

    private double score(Collection<GridPattern> patterns) {
        return patterns.stream().mapToInt(this::zeroSumScore).sum();
    }

    private double fieldScore(Collection<GridPattern> patterns) {
        return patterns.stream().filter(it -> it.getType() == FIELDS).mapToInt(this::zeroSumScore).sum();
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
