package carcassonne.model.ai;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Random;

import carcassonne.model.Player;
import carcassonne.model.grid.Grid;
import carcassonne.model.tile.Tile;
import carcassonne.model.tile.TileStack;
import carcassonne.settings.GameSettings;

public class RuleBasedAI implements ArtificialIntelligence {
    private static final int UPPER_BOUND = 75; // tiles for max required field value
    private static final int LOWER_BOUND = 25; // tiles for min required field value
    private static final double OFFSET = 0.5;
    private static final double MEEPLE_VALUE_FACTOR = 0.5;
    private static final double LAST_MEEPLE_INCENTIVE = 2.5;
    private static final String EMPTY_COLLECTION = "Cannot choose random element from empty collection!";
    private static final double EPSILON = 0.01;
    private final GameSettings settings;
    private final Random random;
    private Optional<AbstractCarcassonneMove> currentMove;

    public RuleBasedAI(GameSettings settings) {
        this.settings = settings;
        random = new Random();
    }

    @Override
    public Optional<AbstractCarcassonneMove> calculateBestMoveFor(Collection<Tile> tiles, Player player, Grid grid, TileStack stack) {
        currentMove = Optional.empty();
        Collection<AbstractCarcassonneMove> possibleMoves = new ArrayList<>();
        for (Tile tile : tiles) {
            possibleMoves.addAll(grid.getPossibleMoves(tile, player, settings));
        }
        // RULE 1: Only consider move with a positive value:
        List<AbstractCarcassonneMove> consideredMoves = possibleMoves.stream().filter(it -> it.getValue() >= 0).toList();
        // RULE 2: Do not place last meeple on fields (except at the end):
        if (player.getFreeMeeples() == 1 && stack.getSize() > settings.getNumberOfPlayers()) {
            consideredMoves = consideredMoves.stream().filter(it -> !it.isFieldMove()).toList();
        }
        Difficulty difficulty = settings.getDifficulty(player.getNumber());
        // RULE 3: Avoid placing low value fields early in the game:
        consideredMoves = filterEarlyFieldMoves(consideredMoves, stack, player, difficulty);
        // RULE 4: Find best move based on score value and meeple value, easier difficulties pick among the top moves:
        if (!consideredMoves.isEmpty()) {
            currentMove = Optional.of(chooseAmongTopMoves(consideredMoves, stack, grid, difficulty.getNumberOfTopMoves()));
        }
        System.out.println(currentMove); // TODO (HIGH) [AI] remove debug output
        return currentMove;
    }

    @Override
    public Tile chooseTileToDrop(Collection<Tile> tiles) {
        return chooseRandom(tiles); // TODO (HIGH) [AI] find a meaningful heuristic
    }

    @Override
    public Optional<AbstractCarcassonneMove> getCurrentMove() {
        return currentMove;
    }

    private AbstractCarcassonneMove chooseAmongBestMoves(List<AbstractCarcassonneMove> listOfMoves, Grid grid) {
        RuleBasedComparator comparator = new RuleBasedComparator(grid.getFoundation(), settings.getDistanceMeasure());
        AbstractCarcassonneMove maximum = Collections.max(listOfMoves, comparator);
        List<AbstractCarcassonneMove> bestMoves = listOfMoves.stream().filter(it -> comparator.compare(it, maximum) == 0).toList();
        return chooseRandom(bestMoves);
    }

    /**
     * Ranks the moves like the best move choice, by combined value first and then by the rule-based comparator, and picks
     * one of the top moves at random. It repeats the choice instead of sorting, because the comparator rounds distances and
     * is therefore not transitive.
     */
    private AbstractCarcassonneMove chooseAmongTopMoves(List<AbstractCarcassonneMove> moves, TileStack stack, Grid grid, int numberOfTopMoves) {
        List<AbstractCarcassonneMove> remainingMoves = new ArrayList<>(moves);
        List<AbstractCarcassonneMove> topMoves = new ArrayList<>();
        while (topMoves.size() < numberOfTopMoves && !remainingMoves.isEmpty()) {
            double maximumValue = remainingMoves.stream().mapToDouble(it -> combinedValue(it, stack)).max().getAsDouble();
            List<AbstractCarcassonneMove> bestMoves = remainingMoves.stream().filter(it -> combinedValue(it, stack) == maximumValue).toList();
            AbstractCarcassonneMove bestMove = chooseAmongBestMoves(bestMoves, grid);
            topMoves.add(bestMove);
            remainingMoves.removeIf(it -> it == bestMove); // moves with the same value are equal, so remove this exact move!
        }
        return chooseRandom(topMoves);
    }

    private <T> T chooseRandom(Collection<T> elements) {
        Optional<T> randomElement = elements.stream().skip(random.nextInt(elements.size())).findFirst();
        return randomElement.orElseThrow(() -> new IllegalArgumentException(EMPTY_COLLECTION));
    }

    /**
     * Filters field moves if their value is too low. The required value decreases with a shrinking tile stack.
     */
    private List<AbstractCarcassonneMove> filterEarlyFieldMoves(Collection<AbstractCarcassonneMove> moves, TileStack stack, Player player,
            Difficulty difficulty) {
        double tiles = Math.clamp(stack.getSize(), LOWER_BOUND, UPPER_BOUND);
        double variableRequiredValue = difficulty.getRequiredFieldValue() * (tiles / (UPPER_BOUND - LOWER_BOUND) - OFFSET);
        double requiredValue = player.getUnretrievableMeeples() + variableRequiredValue;
        return moves.stream().filter(move -> !move.isFieldMove() || move.getFieldValue() > requiredValue).toList();
    }

    private double combinedValue(AbstractCarcassonneMove move, TileStack stack) {
        double meepleValue = variableMeepleValue(move, stack);
        if (move.getValue() > 0 && move.getValue() + meepleValue <= 0 && move.getActingPlayer().getFreeMeeples() > 1) {
            return EPSILON; // meeple value should only lead to wasted moves if there is only one meeple left
        }
        return move.getValue() + meepleValue;
    }

    /**
     * Calculates the value of the spend and retrieved meeples. Depends on the fill level of the tile stack.
     */
    private double variableMeepleValue(AbstractCarcassonneMove move, TileStack stack) {
        int meepleDifference = move.getGainedMeeples();
        int freeMeeples = move.getActingPlayer().getFreeMeeples();
        if (endIsNear(stack, move.getActingPlayer()) && meepleDifference < 0) {
            return 0;
        }
        double value = 0;
        if (freeMeeples == 0 && meepleDifference > 0 || freeMeeples == 1 && meepleDifference < 0) {
            value += LAST_MEEPLE_INCENTIVE;
        }
        for (int i = 0; i < Math.abs(meepleDifference); i++) {
            value += (GameSettings.MAXIMAL_MEEPLES - freeMeeples) * MEEPLE_VALUE_FACTOR;
        }
        return value * Math.signum((double) meepleDifference);
    }

    /**
     * The end is near if a player has equal or fewer moves left than meeples.
     */
    private boolean endIsNear(TileStack stack, Player player) {
        return stack.getSize() / (double) settings.getNumberOfPlayers() <= player.getFreeMeeples();
    }

}
