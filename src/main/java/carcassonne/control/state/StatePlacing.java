package carcassonne.control.state;

import java.util.Collection;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

import carcassonne.control.GameUserInterface;
import carcassonne.control.MessageType;
import carcassonne.model.Player;
import carcassonne.model.ai.AbstractCarcassonneMove;
import carcassonne.model.ai.ArtificialIntelligence;
import carcassonne.model.grid.GridDirection;
import carcassonne.model.grid.GridSpot;
import carcassonne.model.terrain.RotationDirection;
import carcassonne.model.tile.Tile;
import carcassonne.settings.GameSettings;

/**
 * The specific state when a Tile can be placed.
 * @author Timur Saglam
 */
public class StatePlacing extends AbstractGameState {

    private static final String INTERRUPTED_ERROR = "Waiting for the user interface was interrupted:";

    /**
     * Constructor of the state.
     * @param stateMachine is the state machine managing this state.
     * @param settings are the game settings.
     * @param userInterface is the user interface that presents the game.
     * @param playerAI is the current AI strategy.
     */
    public StatePlacing(StateMachine stateMachine, GameSettings settings, GameUserInterface userInterface,
            ArtificialIntelligence playerAI) {
        super(stateMachine, settings, userInterface, playerAI);
    }

    @Override
    public void abortGame() {
        changeState(StateGameOver.class);
    }

    @Override
    public void newRound(int playerCount) {
        userInterface.showMessage(MessageType.WARNING, "Abort the current game before starting a new one.");
    }

    @Override
    public void placeMeeple(GridDirection position) {
        throw new IllegalStateException("Placing meeples in StatePlacing is not allowed.");
    }

    @Override
    public void placeTile(int x, int y) {
        if (!round.getActivePlayer().isComputerControlled()) {
            Tile tile = getTileSelection().getSelected();
            placeTile(tile, x, y, false);
        }
    }

    @Override
    public void selectTile(int index) {
        if (!round.getActivePlayer().isComputerControlled() && getTileSelection().select(index)) {
            userInterface.updateTileSelection(getTileSelection().getSelectedIndex());
        }
    }

    @Override
    public void rotateTile(RotationDirection direction) {
        if (!round.getActivePlayer().isComputerControlled() && getTileSelection().rotate(direction)) {
            userInterface.updateTileSelection(getTileSelection().getSelectedIndex());
        }
    }

    @Override
    public void skip() {
        if (!round.getActivePlayer().isComputerControlled()) {
            skipPlacingTile();
        }
    }

    private void skipPlacingTile() {
        getTileToDrop().ifPresent(it -> {
            tileStack.putBack(it);
            if (!round.getActivePlayer().dropTile(it)) {
                throw new IllegalStateException("Cannot drop tile " + it + "from player " + round.getActivePlayer());
            }
        });
        round.nextTurn();
        userInterface.setActivePlayer(round.getActivePlayer());
        changeState(StatePlacing.class);
    }

    private void placeTile(Tile tile, int x, int y, boolean highlightPlacement) {
        if (grid.place(x, y, tile)) {
            round.getActivePlayer().dropTile(tile);
            userInterface.showTile(tile, x, y);
            if (highlightPlacement) {
                userInterface.highlightPlacement(x, y);
            }
            GridSpot spot = grid.getSpot(x, y);
            highlightSurroundings(spot);
            changeState(StateManning.class);
        }
    }

    private void placeTileWithAI(Player player) {
        long startTime = System.nanoTime();
        Optional<AbstractCarcassonneMove> bestMove = playerAI.calculateBestMoveFor(player.getHandOfTiles(), player, grid, tileStack);
        waitForUI();
        waitForRemainingMoveDelay(startTime);
        userInterface.resetPlacementHighlights(player);
        bestMove.ifPresentOrElse(it -> {
            Tile tile = it.getOriginalTile();
            tile.rotateTo(it.getRequiredTileRotation());
            placeTile(tile, it.getX(), it.getY(), round.hasHumanPlayers());
        }, this::skipPlacingTile);
    }

    private void waitForRemainingMoveDelay(long startTime) {
        long remainingDelay = settings.getAIMoveDelay() - TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startTime);
        if (remainingDelay > 0) {
            try {
                Thread.sleep(remainingDelay);
            } catch (InterruptedException _) {
                Thread.currentThread().interrupt();
            }
        }
    }

    private Optional<Tile> getTileToDrop() {
        if (round.getActivePlayer().isComputerControlled()) {
            Collection<Tile> handOfTiles = round.getActivePlayer().getHandOfTiles();
            if (handOfTiles.isEmpty()) {
                return Optional.empty();
            }
            return Optional.of(playerAI.chooseTileToDrop(handOfTiles));
        }
        return Optional.of(getTileSelection().getSelected());
    }

    private void waitForUI() {
        try {
            userInterface.awaitPresentation();
        } catch (InterruptedException exception) {
            exception.printStackTrace();
            Thread.currentThread().interrupt();
            userInterface.showMessage(MessageType.ERROR, INTERRUPTED_ERROR + System.lineSeparator() + exception.getMessage());
        }
    }

    @Override
    protected void entry() {
        Player player = round.getActivePlayer();
        if (player.hasSpaceInHand() && !tileStack.isEmpty()) {
            player.addTile(tileStack.drawTile());
        }
        updateStackSize();
        if (round.isOver()) {
            changeState(StateGameOver.class);
        } else if (player.hasEmptyHand()) {
            round.nextTurn(); // players without tiles are skipped
            userInterface.setActivePlayer(round.getActivePlayer());
            changeState(StatePlacing.class);
        } else if (player.isComputerControlled()) {
            placeTileWithAI(player);
        } else {
            getTileSelection().reset(player.getHandOfTiles());
            userInterface.showTileSelection(player, getTileSelection().getTiles(), getTileSelection().getSelectedIndex());
        }
    }

    @Override
    protected void exit() {
        userInterface.hideTileSelection();
    }

}
