package carcassonne.model.ai;

/**
 * Difficulty levels of an AI player. Harder levels place farmers earlier, easier levels now and then miss their best
 * move.
 * @author Timur Saglam
 */
public enum Difficulty {
    EASY("Easy", 12, 2),
    MODERATE("Moderate", 12, 1),
    HARD("Hard", 6, 1);

    private final String name;
    private final double requiredFieldValue;
    private final int topMoves;

    /**
     * Creates a difficulty level.
     * @param name is the readable name of the level.
     * @param requiredFieldValue is the field value a farmer needs early in the game, which drops to zero towards the end.
     * @param topMoves is the number of best moves among which the AI picks its move at random.
     */
    Difficulty(String name, double requiredFieldValue, int topMoves) {
        this.name = name;
        this.requiredFieldValue = requiredFieldValue;
        this.topMoves = topMoves;
    }

    /**
     * Getter for the field value a farmer needs early in the game.
     * @return the required field value.
     */
    double getRequiredFieldValue() {
        return requiredFieldValue;
    }

    /**
     * Getter for the number of best moves among which the AI picks its move at random.
     * @return the number of top moves.
     */
    int getTopMoves() {
        return topMoves;
    }

    @Override
    public String toString() {
        return name;
    }
}
