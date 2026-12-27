package carcassonne.control;

/**
 * Severity of a message that the game logic asks the user interface to show.
 */
public enum MessageType {
    /**
     * Neutral information, e.g. that no game is running.
     */
    INFO,
    /**
     * A user request that was rejected, e.g. an invalid meeple placement.
     */
    WARNING,
    /**
     * An unexpected failure.
     */
    ERROR
}
