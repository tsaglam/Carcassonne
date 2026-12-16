package carcassonne.control.state;

import carcassonne.control.GameUserInterface;
import carcassonne.model.ai.ArtificialIntelligence;
import carcassonne.model.grid.GridDirection;
import carcassonne.model.grid.GridPattern;
import carcassonne.settings.GameSettings;

/**
 * The specific state where the statistics are shown can be placed.
 * @author Timur Saglam
 */
public class StateGameOver extends AbstractGameState {

    /**
     * Constructor of the state.
     * @param stateMachine is the state machine managing this state.
     * @param settings are the game settings.
     * @param userInterface is the user interface that presents the game.
     * @param playerAI is the current AI strategy.
     */
    public StateGameOver(StateMachine stateMachine, GameSettings settings, GameUserInterface userInterface,
            ArtificialIntelligence playerAI) {
        super(stateMachine, settings, userInterface, playerAI);
    }

    @Override
    public void abortGame() {
        // Do nothing, round is already aborted.
    }

    @Override
    public void newRound(int playerCount) {
        exit();
        changeState(StateIdle.class);
        startNewRound(playerCount);
    }

    @Override
    public void placeMeeple(GridDirection position) {
        throw new IllegalStateException("Placing meeples in StateGameOver is not allowed.");
    }

    @Override
    public void placeTile(int x, int y) {
        // do nothing.
    }

    @Override
    public void skip() {
        userInterface.disableScoreboard();
        exit();
        changeState(StateIdle.class);
    }

    @Override
    protected void entry() {
        System.out.println("FINAL PATTERNS:"); // TODO (LOW) [PRINT] remove debug output
        for (GridPattern pattern : grid.getAllPatterns()) {
            System.out.println(pattern); // TODO (LOW) [PRINT] remove debug output
            pattern.forceDisburse(settings.getSplitPatternScore());
        }
        updateScores();
        updateStackSize();
        userInterface.showGameOver(round);
    }

    @Override
    protected void exit() {
        userInterface.closeGameOver();
    }
}