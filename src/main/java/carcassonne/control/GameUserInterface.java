package carcassonne.control;

import java.util.List;

import carcassonne.model.Player;
import carcassonne.model.Round;
import carcassonne.model.grid.GridDirection;
import carcassonne.model.grid.GridSpot;
import carcassonne.model.tile.Tile;

/**
 * Everything the game logic tells a user interface. The game states only talk to the user interface through this
 * interface, so it can be implemented by the Swing user interface, by a test double, or by a bridge to a native user
 * interface. All methods are called from the game logic thread; implementations are responsible for moving the work to
 * their own UI thread. Except for {@link #showMessage(MessageType, String)} and {@link #awaitPresentation()}, no method
 * may block the caller.
 */
public interface GameUserInterface {

    /**
     * Clears the grid, e.g. when no game is running.
     */
    void resetGrid();

    /**
     * Recreates the grid after its size changed in the settings.
     */
    void rebuildGrid();

    /**
     * Shows a tile that was placed on the grid.
     * @param tile is the placed tile, including its rotation.
     * @param x is the x coordinate of the grid spot.
     * @param y is the y coordinate of the grid spot.
     */
    void showTile(Tile tile, int x, int y);

    /**
     * Highlights a free grid spot where a tile could be placed.
     * @param x is the x coordinate of the grid spot.
     * @param y is the y coordinate of the grid spot.
     */
    void highlightFreeSpot(int x, int y);

    /**
     * Highlights the spot of the latest tile placement, e.g. of a computer player.
     * @param x is the x coordinate of the grid spot.
     * @param y is the y coordinate of the grid spot.
     */
    void highlightPlacement(int x, int y);

    /**
     * Removes the placement highlights of a player.
     * @param player is the player whose highlights are removed.
     */
    void resetPlacementHighlights(Player player);

    /**
     * Shows a meeple that was placed on a tile.
     * @param tile is the tile on which the meeple was placed.
     * @param position is the position of the meeple on the tile.
     * @param owner is the owner of the meeple.
     */
    void showMeeple(Tile tile, GridDirection position, Player owner);

    /**
     * Removes the meeple shown on a grid spot.
     * @param x is the x coordinate of the grid spot.
     * @param y is the y coordinate of the grid spot.
     */
    void removeMeeple(int x, int y);

    /**
     * Shows where a player may place a meeple on the placed tile, directly on the grid.
     * @param tile is the placed tile.
     * @param player is the active player.
     */
    void showMeeplePreview(Tile tile, Player player);

    /**
     * Removes the meeple placement preview from a grid spot.
     * @param spot is the grid spot of the preview.
     */
    void resetMeeplePreview(GridSpot spot);

    /**
     * Shows which player is active.
     * @param player is the active player.
     */
    void setActivePlayer(Player player);

    /**
     * Recreates the scoreboard for a new round.
     * @param playerCount is the number of players in the round.
     */
    void rebuildScoreboard(int playerCount);

    /**
     * Updates the score of a player.
     * @param player is the player whose score changed.
     */
    void updateScore(Player player);

    /**
     * Updates the number of tiles left on the stack.
     * @param stackSize is the number of tiles left.
     */
    void updateStackSize(int stackSize);

    /**
     * Hides the scoreboard after a finished game was closed.
     */
    void disableScoreboard();

    /**
     * Lets a human player choose and rotate one of their tiles. The choice is made by calling
     * {@link ControllerFacade#requestTileSelection(int)} and {@link ControllerFacade#requestTileRotation}.
     * @param player is the active player.
     * @param tiles are the tiles the player can choose from, in display order.
     * @param selectedIndex is the index of the initially selected tile.
     */
    void showTileSelection(Player player, List<Tile> tiles, int selectedIndex);

    /**
     * Updates the tile choice after the selection or the rotation of the selected tile changed.
     * @param selectedIndex is the index of the selected tile in the list given to
     * {@link #showTileSelection(Player, List, int)}.
     */
    void updateTileSelection(int selectedIndex);

    /**
     * Hides the tile choice.
     */
    void hideTileSelection();

    /**
     * Lets a human player choose where to place a meeple on the placed tile.
     * @param tile is the placed tile.
     * @param player is the active player.
     */
    void showMeepleSelection(Tile tile, Player player);

    /**
     * Hides the meeple choice.
     */
    void hideMeepleSelection();

    /**
     * Shows that the game is over, including the winners and the game statistics.
     * @param round is the finished round.
     */
    void showGameOver(Round round);

    /**
     * Closes what {@link #showGameOver(Round)} opened.
     */
    void closeGameOver();

    /**
     * Shows a message to the user. May block until the user dismissed it.
     * @param type is the severity of the message.
     * @param text is the message text.
     */
    void showMessage(MessageType type, String text);

    /**
     * Blocks until the user interface has presented all previous calls. The game logic calls this before computer players
     * move, so that fast computer-only games do not run ahead of the user interface. The default does not wait.
     * @throws InterruptedException if the waiting thread is interrupted.
     */
    default void awaitPresentation() throws InterruptedException {
        // nothing to wait for by default
    }
}
