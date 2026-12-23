package carcassonne.control.state;

import carcassonne.control.GameUserInterface;
import carcassonne.control.MessageType;
import carcassonne.model.ai.ArtificialIntelligence;
import carcassonne.model.grid.GridDirection;
import carcassonne.settings.GameSettings;

/**
 * The specific state if no game is running.
 * @author Timur Saglam
 */
public class StateIdle extends AbstractGameState {

    /**
     * Constructor of the state.
     * @param stateMachine is the state machine managing this state.
     * @param settings are the game settings.
     * @param userInterface is the user interface that presents the game.
     * @param playerAI is the current AI strategy.
     */
    public StateIdle(StateMachine stateMachine, GameSettings settings, GameUserInterface userInterface,
            ArtificialIntelligence playerAI) {
        super(stateMachine, settings, userInterface, playerAI);
    }

    @Override
    public void abortGame() {
        userInterface.showMessage(MessageType.INFO, "There is currently no game running.");
    }

    @Override
    public void newRound(int playerCount) {
        startNewRound(playerCount);
    }

    @Override
    public void placeMeeple(GridDirection position) {
        throw new IllegalStateException("Placing meeples in StateIdle is not allowed.");
    }

    @Override
    public void placeTile(int x, int y) {
        // do nothing.
    }

    @Override
    public void skip() {
        // do nothing.
    }

    @Override
    protected void entry() {
        userInterface.resetGrid();
    }

    @Override
    protected void exit() {
        // No exit functions.
    }
}
