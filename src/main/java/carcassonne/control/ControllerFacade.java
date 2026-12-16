package carcassonne.control;

import carcassonne.model.grid.GridDirection;
import carcassonne.model.terrain.RotationDirection;
import carcassonne.settings.GameSettings;

/**
 * Facade for the game controller. Allows user interfaces or potentially external services to make requests regarding
 * the game flow.
 * @author Timur Saglam
 */
public interface ControllerFacade {

    /**
     * Requests to abort the round.
     */
    void requestAbortGame();

    /**
     * Requests to place a meeple on the current selected tile.
     * @param position is the position on the tile where the meeple is to be placed.
     */
    void requestMeeplePlacement(GridDirection position);

    /**
     * Requests to start a new round.
     */
    void requestNewRound();

    /**
     * Requests to skip either the current tile placement or the current meeple placement.
     */
    void requestSkip();

    /**
     * Requests to place a tile on the grid.
     * @param x is the x coordinate of the grid spot to place the tile.
     * @param y is the y coordinate of the grid spot to place the tile.
     */
    void requestTilePlacement(int x, int y);

    /**
     * Requests to select one of the tiles offered by {@link GameUserInterface#showTileSelection}.
     * @param index is the index of the tile to select.
     */
    void requestTileSelection(int index);

    /**
     * Requests to rotate the selected tile.
     * @param direction is the direction to rotate in.
     */
    void requestTileRotation(RotationDirection direction);

    /**
     * Getter for the global game settings.
     * @return the settings.
     */
    GameSettings getSettings();

}