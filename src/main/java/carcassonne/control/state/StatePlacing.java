package carcassonne.control.state;

import java.util.Collection;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

import carcassonne.model.Player;
import carcassonne.model.ai.AbstractCarcassonneMove;
import carcassonne.model.ai.ArtificialIntelligence;
import carcassonne.model.grid.GridDirection;
import carcassonne.model.grid.GridSpot;
import carcassonne.model.tile.Tile;
import carcassonne.settings.GameSettings;
import carcassonne.view.ViewFacade;
import carcassonne.view.main.MainView;
import carcassonne.view.util.GameMessage;

/**
 * The specific state when a Tile can be placed.
 * @author Timur Saglam
 */
public class StatePlacing extends AbstractGameState {

    private static final String INTERRUPTED_ERROR = "UI update interrupted:";

    /**
     * Constructor of the state.
     * @param stateMachine is the state machine managing this state.
     * @param settings are the game settings.
     * @param views contains the user interfaces.
     * @param playerAI is the current AI strategy.
     */
    public StatePlacing(StateMachine stateMachine, GameSettings settings, ViewFacade views, ArtificialIntelligence playerAI) {
        super(stateMachine, settings, views, playerAI);
    }

    @Override
    public void abortGame() {
        changeState(StateGameOver.class);
    }

    @Override
    public void newRound(int playerCount) {
        views.reroute(() -> GameMessage.showWarning("Abort the current game before starting a new one."));
    }

    @Override
    public void placeMeeple(GridDirection position) {
        throw new IllegalStateException("Placing meeples in StatePlacing is not allowed.");
    }

    @Override
    public void placeTile(int x, int y) {
        if (!round.getActivePlayer().isComputerControlled()) {
            Tile tile = views.getSelectedTile();
            placeTile(tile, x, y, false);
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
        views.onMainView(it -> it.setCurrentPlayer(round.getActivePlayer()));
        changeState(StatePlacing.class);
    }

    private void placeTile(Tile tile, int x, int y, boolean highlightPlacement) {
        if (grid.place(x, y, tile)) {
            round.getActivePlayer().dropTile(tile);
            views.onMainView(it -> it.setTile(tile, x, y));
            if (highlightPlacement) {
                views.onMainView(view -> view.setPlacementHighlight(x, y));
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
        views.onMainView(it -> it.resetPlacementHighlight(player));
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
        return Optional.of(views.getSelectedTile());
    }

    private void waitForUI() {
        try {
            views.waitUntilIdle();
        } catch (InterruptedException exception) {
            exception.printStackTrace();
            Thread.currentThread().interrupt();
            views.reroute(() -> GameMessage.showError(INTERRUPTED_ERROR + System.lineSeparator() + exception.getMessage()));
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
            views.onMainView(it -> it.setCurrentPlayer(round.getActivePlayer()));
            changeState(StatePlacing.class);
        } else if (player.isComputerControlled()) {
            placeTileWithAI(player);
        } else {
            views.onTileView(it -> it.setTiles(player));
        }
    }

    @Override
    protected void exit() {
        views.onTileView(it -> it.setVisible(false));
        views.onMainView(MainView::resetTilePreview);
    }

}
