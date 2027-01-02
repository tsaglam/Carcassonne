package carcassonne.view.main;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.swing.ImageIcon;
import javax.swing.JPanel;

import carcassonne.control.ControllerFacade;
import carcassonne.model.Player;
import carcassonne.model.tile.Tile;
import carcassonne.model.tile.TileType;
import carcassonne.settings.GameSettings;

/**
 * A UI component that contains multiple tile panels.
 * @author Timur Saglam
 */
public class TileLayer extends JPanel {
    private static final long serialVersionUID = 1503933201337556131L;
    private final transient Map<Integer, TileDepiction> placementHighlights;
    private final transient List<TileDepiction> tileLabels;
    private final transient TileDepiction[][] tileDepictionGrid;
    private boolean preview;

    /**
     * Creates the tile layer.
     * @param controller is the main controller.
     * @param gridWidth is the width of the grid in tiles.
     * @param gridHeight is the height of the grid in tile.
     * @param zoomLevel is the zoom level, and therefore the tile size.
     */
    public TileLayer(ControllerFacade controller, int gridHeight, int gridWidth, int zoomLevel) {
        setBackground(GameSettings.UI_COLOR);
        setLayout(new GridBagLayout());
        GridBagConstraints constraints = new GridBagConstraints();
        tileLabels = new ArrayList<>();
        placementHighlights = new HashMap<>();
        tileDepictionGrid = new TileDepiction[gridWidth][gridHeight]; // build array of labels.
        Tile defaultTile = new Tile(TileType.Null);
        Tile highlightTile = new Tile(TileType.Null);
        defaultTile.rotateRight();
        for (int x = 0; x < gridWidth; x++) {
            for (int y = 0; y < gridHeight; y++) {
                tileDepictionGrid[x][y] = new TileDepiction(zoomLevel, defaultTile, highlightTile, controller, x, y);
                tileLabels.add(tileDepictionGrid[x][y]);
                constraints.gridx = x;
                constraints.gridy = y;
                add(tileDepictionGrid[x][y].getLabel(), constraints); // add label with constraints
            }
        }
    }

    /**
     * Adapts the layer to a new zoom level.
     * @param zoomLevel is the zoom level, and therefore also the tile size.
     * @param preview determines if the tiles are rendered in preview mode (fast but ugly).
     */
    public void changeZoomLevel(int zoomLevel, boolean preview) {
        this.preview = preview;
        tileLabels.forEach(it -> it.setTileSize(zoomLevel, preview));
    }

    @Override
    protected void paintChildren(Graphics graphics) {
        if (preview) { // previews can be larger than their label and get scaled while painting!
            ((Graphics2D) graphics).setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        }
        super.paintChildren(graphics);
    }

    /**
     * Highlights a specific tile.
     * @param x is the x-coordinate of that tile.
     * @param y is the y-coordinate of that tile.
     */
    public void highlightTile(int x, int y) {
        tileDepictionGrid[x][y].highlightSelection();
    }

    /**
     * Highlights a specific tile.
     * @param x is the x-coordinate of that tile.
     * @param y is the y-coordinate of that tile.
     */
    public void highlightTile(int x, int y, Player player) {
        placementHighlights.put(player.getNumber(), tileDepictionGrid[x][y]);
        tileDepictionGrid[x][y].highlightPlacement(player);
    }

    /**
     * Places a tile, updating the correlating tile label.
     * @param tile is the tile to place.
     * @param x is the x-coordinate of that tile.
     * @param y is the y-coordinate of that tile.
     */
    public void placeTile(Tile tile, int x, int y) {
        tileDepictionGrid[x][y].setTile(tile);
    }

    /**
     * Refreshes the highlight image.
     * @param newHighlight is the new image.
     */
    public void refreshHighlight(ImageIcon newHighlight) {
        tileLabels.forEach(it -> it.setColoredHighlight(newHighlight));
    }

    /**
     * Tilts the highlight under the mouse.
     * @param degrees is the angle, which is positive for tilting to the left.
     */
    public void tiltHighlight(double degrees) {
        tileLabels.forEach(it -> it.tiltHighlight(degrees));
    }

    /**
     * Lets the highlight under the mouse glide to the upright position.
     * @param degrees is the angle to start from, which is added to the current one and positive for the left.
     */
    public void glideHighlightFrom(double degrees) {
        tileLabels.forEach(it -> it.glideHighlightFrom(degrees));
    }

    /**
     * Refreshes the placement highlights.
     */
    public void refreshPlacementHighlights() {
        placementHighlights.values().forEach(TileDepiction::refresh);
    }

    /**
     * Resets the tile placement highlight for one computer-controlled player.
     * @param player is that computer-controlled player.
     */
    public void resetPlacementHighlightFor(Player player) {
        TileDepiction highlightedTile = placementHighlights.remove(player.getNumber());
        if (highlightedTile != null) {
            highlightedTile.resetPlacementHighlight();
        }
    }

    /**
     * Resets every tile label in this layer.
     */
    public void resetLayer() {
        tileLabels.forEach(TileDepiction::reset);
        placementHighlights.clear();
    }
}
