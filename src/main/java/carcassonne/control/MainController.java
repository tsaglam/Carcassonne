package carcassonne.control;

import carcassonne.control.state.StateMachine;
import carcassonne.model.ai.ArtificialIntelligence;
import carcassonne.model.ai.RuleBasedAI;
import carcassonne.model.grid.GridDirection;
import carcassonne.model.terrain.RotationDirection;
import carcassonne.settings.GameSettings;

/**
 * Central class of the game logic. Receives requests from a user interface and controls the game through the state
 * machine, which reports back to the user interface through the {@link GameUserInterface}. The controller does not know
 * which user interface is used: it is created first, then a user interface is built around its {@link #getFacade()
 * facade}, and finally that user interface is {@link #connect(GameUserInterface) connected}.
 * @author Timur Saglam
 */
public class MainController implements ControllerFacade {
    private static final String NOT_CONNECTED = "No user interface is connected to the game controller.";
    private final GameSettings settings;
    private final ControllerAdapter facade;
    private StateMachine stateMachine;
    private GameUserInterface userInterface;

    /**
     * Creates the game controller.
     * @param settings are the game settings.
     */
    public MainController(GameSettings settings) {
        this.settings = settings;
        facade = new ControllerAdapter(this, this::reportError);
    }

    /**
     * Connects the user interface that presents the game. Must be called once before any request.
     * @param userInterface is the user interface.
     */
    public void connect(GameUserInterface userInterface) {
        if (this.userInterface != null) {
            throw new IllegalStateException("A user interface is already connected to the game controller.");
        }
        this.userInterface = userInterface;
        ArtificialIntelligence playerAI = new RuleBasedAI(settings);
        stateMachine = new StateMachine(userInterface, playerAI, settings);
    }

    /**
     * Returns the facade for user interfaces. It runs all requests on the game logic thread, so it may be called from any
     * thread, e.g. from the event dispatch thread of a Swing user interface.
     * @return the thread-safe controller facade.
     */
    public ControllerFacade getFacade() {
        return facade;
    }

    /**
     * Getter for the {@link GameSettings}, which grants access to the games settings.
     * @return the {@link GameSettings} instance.
     */
    @Override
    public GameSettings getSettings() {
        return settings;
    }

    /**
     * Requests to abort the round.
     */
    @Override
    public void requestAbortGame() {
        stateMachine().getCurrentState().abortGame();
        stateMachine().setAbortRequested(false);
    }

    /**
     * Signals that an abort request was scheduled. This request wait too long during AI vs. AI gameplay, thus this method
     * requests the state machine to abort on the next state change. This method should not be queued on the state machine
     * thread.
     */
    public void requestAsynchronousAbort() {
        stateMachine().setAbortRequested(true);
    }

    /**
     * Method for the view to call if a user places a meeple on a tile on the grid.
     * @param position is the position the user wants to place on.
     */
    @Override
    public void requestMeeplePlacement(GridDirection position) {
        stateMachine().getCurrentState().placeMeeple(position);
    }

    /**
     * Requests to start a new round with a specific amount of players.
     */
    @Override
    public void requestNewRound() {
        stateMachine().getCurrentState().newRound(settings.getNumberOfPlayers());
    }

    /**
     * Method for the view to call if the user wants to skip a round.
     */
    @Override
    public void requestSkip() {
        stateMachine().getCurrentState().skip();
    }

    /**
     * Method for the view to call if a user places a tile.
     * @param x is the x coordinate.
     * @param y is the y coordinate.
     */
    @Override
    public void requestTilePlacement(int x, int y) {
        stateMachine().getCurrentState().placeTile(x, y);
    }

    /**
     * Method for the view to call if a user selects one of their tiles.
     * @param index is the index of the tile to select.
     */
    @Override
    public void requestTileSelection(int index) {
        stateMachine().getCurrentState().selectTile(index);
    }

    /**
     * Method for the view to call if a user rotates the selected tile.
     * @param direction is the direction to rotate in.
     */
    @Override
    public void requestTileRotation(RotationDirection direction) {
        stateMachine().getCurrentState().rotateTile(direction);
    }

    private StateMachine stateMachine() {
        if (stateMachine == null) {
            throw new IllegalStateException(NOT_CONNECTED);
        }
        return stateMachine;
    }

    private void reportError(String message) {
        if (userInterface == null) {
            System.err.println(message);
        } else {
            userInterface.showMessage(MessageType.ERROR, message);
        }
    }
}
