package carcassonne.control.state;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import carcassonne.model.terrain.RotationDirection;
import carcassonne.model.tile.Tile;

/**
 * The tile a human player chose from their hand, and its rotation. Owned by the game logic, so that the user interface
 * only displays the choice and requests changes to it.
 */
public class TileSelection {
    private final List<Tile> tiles;
    private int selectedIndex;

    /**
     * Creates an empty selection.
     */
    TileSelection() {
        tiles = new ArrayList<>();
    }

    /**
     * Starts a new choice between some tiles and selects the first one.
     * @param handOfTiles are the tiles to choose from.
     */
    void reset(Collection<Tile> handOfTiles) {
        tiles.clear();
        tiles.addAll(handOfTiles);
        selectedIndex = 0;
    }

    /**
     * Replaces the choice with a single tile, e.g. to script a game in tests.
     * @param tile is the only tile to choose.
     */
    void selectOnly(Tile tile) {
        tiles.clear();
        tiles.add(tile);
        selectedIndex = 0;
    }

    /**
     * Selects a tile.
     * @param index is the index of the tile to select.
     * @return true if the selection changed, false if the index is invalid or already selected.
     */
    boolean select(int index) {
        if (index < 0 || index >= tiles.size() || index == selectedIndex) {
            return false;
        }
        selectedIndex = index;
        return true;
    }

    /**
     * Rotates the selected tile.
     * @param direction is the direction to rotate in.
     * @return true if a tile was rotated, false if nothing is selected.
     */
    boolean rotate(RotationDirection direction) {
        if (tiles.isEmpty()) {
            return false;
        }
        Tile tile = getSelected();
        if (direction == RotationDirection.LEFT) {
            tile.rotateLeft();
        } else {
            tile.rotateRight();
        }
        return true;
    }

    /**
     * Returns the selected tile.
     * @return the selected tile.
     * @throws IllegalStateException if there is no tile to select.
     */
    Tile getSelected() {
        if (tiles.isEmpty()) {
            throw new IllegalStateException("There is no tile to select.");
        }
        return tiles.get(selectedIndex);
    }

    /**
     * Returns the index of the selected tile.
     * @return the index in {@link #getTiles()}.
     */
    int getSelectedIndex() {
        return selectedIndex;
    }

    /**
     * Returns the tiles to choose from.
     * @return an unmodifiable copy of the tiles, in display order.
     */
    List<Tile> getTiles() {
        return List.copyOf(tiles);
    }
}
