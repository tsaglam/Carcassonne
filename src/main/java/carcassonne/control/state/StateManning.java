package carcassonne.control.state;

import carcassonne.control.GameUserInterface;
import carcassonne.control.MessageType;
import carcassonne.model.Meeple;
import carcassonne.model.Player;
import carcassonne.model.ai.AbstractCarcassonneMove;
import carcassonne.model.ai.ArtificialIntelligence;
import carcassonne.model.grid.GridDirection;
import carcassonne.model.grid.GridPattern;
import carcassonne.model.grid.GridSpot;
import carcassonne.model.tile.Tile;
import carcassonne.settings.GameSettings;

/**
 * The specific state when a Meeple can be placed.
 * @author Timur Saglam
 */
public class StateManning extends AbstractGameState {
    private final boolean[] noMeeplesNotification;

    /**
     * Constructor of the state.
     * @param stateMachine is the state machine managing this state.
     * @param settings are the game settings.
     * @param userInterface is the user interface that presents the game.
     * @param playerAI is the current AI strategy.
     */
    public StateManning(StateMachine stateMachine, GameSettings settings, GameUserInterface userInterface,
            ArtificialIntelligence playerAI) {
        super(stateMachine, settings, userInterface, playerAI);
        noMeeplesNotification = new boolean[GameSettings.MAXIMAL_PLAYERS]; // stores whether a player was already notified about a lack of meeples
    }

    @Override
    public void abortGame() {
        processGridPatterns();
        changeState(StateGameOver.class);
    }

    @Override
    public void newRound(int playerCount) {
        userInterface.showMessage(MessageType.WARNING, "Abort the current game before starting a new one.");
    }

    @Override
    public void placeMeeple(GridDirection position) {
        if (!round.getActivePlayer().isComputerControlled()) {
            Tile tile = getTileSelection().getSelected();
            userInterface.resetMeeplePreview(tile.getGridSpot());
            placeMeeple(position, tile);
        }
    }

    @Override
    public void placeTile(int x, int y) {
        // do nothing.
    }

    @Override
    public void skip() {
        if (!round.getActivePlayer().isComputerControlled()) {
            skipPlacingMeeple();
        }
    }

    private void placeMeeple(GridDirection position, Tile tile) {
        Player player = round.getActivePlayer();
        if (player.hasFreeMeeples() && tile.allowsPlacingMeeple(position, player, settings)) {
            tile.placeMeeple(player, position, settings);
            userInterface.showMeeple(tile, position, player);
            updateScores();

            startNextTurn();
        } else {
            userInterface.showMessage(MessageType.WARNING, "You can't place meeple directly on an occupied Castle or Road!");
        }
    }

    private void skipPlacingMeeple() {
        if (!round.getActivePlayer().isComputerControlled()) {
            Tile tile = getTileSelection().getSelected();
            userInterface.resetMeeplePreview(tile.getGridSpot());
        }
        startNextTurn();
    }

    // gives the players the points they earned.
    private void processGridPatterns() {
        Tile tile = getSelectedTile();
        for (GridPattern pattern : grid.getModifiedPatterns(tile.getGridSpot())) {
            if (pattern.isComplete()) {
                for (Meeple meeple : pattern.getMeepleList()) {
                    GridSpot spot = meeple.getLocation();
                    userInterface.removeMeeple(spot.getX(), spot.getY());
                }
                pattern.disburse(settings.getSplitPatternScore());
                updateScores();
            }
        }
    }

    // starts the next turn and changes the state to state placing.
    private void startNextTurn() {
        processGridPatterns();
        if (round.isOver()) {
            changeState(StateGameOver.class);
        } else {
            round.nextTurn();
            userInterface.setActivePlayer(round.getActivePlayer());
            changeState(StatePlacing.class);
        }
    }

    private void placeMeepleWithAI() {
        AbstractCarcassonneMove move = playerAI.getCurrentMove().orElseThrow(() -> new IllegalStateException(NO_MOVE));
        if (move.involvesMeeplePlacement()) {
            placeMeeple(move.getMeeplePosition(), move.getOriginalTile());
        } else {
            skipPlacingMeeple();
        }
    }

    @Override
    protected void entry() {
        Player player = round.getActivePlayer();
        Tile selectedTile = getSelectedTile();
        if (player.hasFreeMeeples()) {
            noMeeplesNotification[player.getNumber()] = false; // resets out of meeple message!
            if (player.isComputerControlled()) {
                placeMeepleWithAI();
            } else {
                userInterface.showMeeplePreview(selectedTile, player);
                userInterface.showMeepleSelection(selectedTile, player);
            }
        } else {
            if (!noMeeplesNotification[player.getNumber()] && !player.isComputerControlled()) { // Only warn player once until he regains meeples
                userInterface.showMessage(MessageType.INFO,
                        "You have no Meeples left. Regain Meeples by completing patterns to place Meeples again.");
                noMeeplesNotification[player.getNumber()] = true;
            }
            startNextTurn();
        }
    }

    @Override
    protected void exit() {
        userInterface.hideMeepleSelection();
    }
}
