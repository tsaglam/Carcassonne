package carcassonne.view.main;

import static carcassonne.view.main.ZoomMode.FAST;
import static carcassonne.view.main.ZoomMode.SMOOTH;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Frame;
import java.awt.Point;
import java.awt.Toolkit;
import java.awt.image.BufferedImage;
import java.util.Objects;

import javax.swing.ActionMap;
import javax.swing.InputMap;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.WindowConstants;

import carcassonne.control.ControllerFacade;
import carcassonne.model.Player;
import carcassonne.model.grid.GridDirection;
import carcassonne.model.grid.GridSpot;
import carcassonne.model.tile.Tile;
import carcassonne.model.tile.TileType;
import carcassonne.view.GlobalKeyBindingManager;
import carcassonne.view.NotifiableView;
import carcassonne.view.PaintShop;
import carcassonne.view.menubar.MainMenuBar;
import carcassonne.view.menubar.Scoreboard;
import carcassonne.view.util.LookAndFeelUtil;
import carcassonne.view.util.ZoomConfig;

/**
 * The main user interface, showing the grid and the menu bar.
 * @author Timur Saglam
 */
public class MainView extends JFrame implements NotifiableView {
    private static final long serialVersionUID = 5684446992452298030L; // generated UID

    // UI CONSTANTS:
    private static final Dimension MINIMAL_WINDOW_SIZE = new Dimension(640, 480);
    public static final double DEFAULT_SIZE_RATIO = 0.7;

    // FIELDS:
    private final ControllerFacade controller;
    private Player currentPlayer;
    private transient Tile previewedTile;
    private boolean isTilePreviewEnabled;
    private transient BufferedImage coloredHighlight;
    private int gridHeight;
    private int gridWidth;
    private MeepleLayer meepleLayer;
    private TileLayer tileLayer;
    private MainMenuBar menu;
    private LayeredScrollPane scrollPane;
    private int zoomLevel;

    /**
     * Constructor of the main view. creates the view, menu bar, and scoreboard.
     * @param controller sets the connection to the game controller.
     */
    public MainView(ControllerFacade controller) {
        this.controller = controller;
        gridWidth = controller.getSettings().getGridWidth();
        gridHeight = controller.getSettings().getGridHeight();
        zoomLevel = ZoomConfig.DEFAULT_LEVEL.pixels();
        previewedTile = new Tile(TileType.Null);
        isTilePreviewEnabled = true;
        buildFrame();
    }

    /**
     * Adds the global key bindings to this UI.
     * @param keyBindings are the global key bindings.
     */
    public void addKeyBindings(GlobalKeyBindingManager keyBindings) {
        InputMap inputMap = scrollPane.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap actionMap = scrollPane.getActionMap();
        keyBindings.addKeyBindingsToMaps(inputMap, actionMap);
    }

    /**
     * Resets the tile grid and the meeple grid to return to the initial state.
     */
    public void resetGrid() {
        meepleLayer.resetLayer();
        tileLayer.resetLayer();
        currentPlayer = null; // centers the view when the next round starts!
        validate(); // might not be required all the time but is fast so it does not matter
        scrollPane.repaintLayers(); // IMPORTANT: Prevents removed tiles from staying visible.
    }

    /**
     * Rebuilds the grid to adapt it to a changed grid size. Therefore, the grid size is updated before rebuilding.
     */
    public void rebuildGrid() {
        gridWidth = controller.getSettings().getGridWidth();
        gridHeight = controller.getSettings().getGridHeight();
        scrollPane.removeLayers(meepleLayer, tileLayer);
        tileLayer = new TileLayer(controller, gridHeight, gridWidth, zoomLevel);
        meepleLayer = new MeepleLayer(controller, gridWidth, gridHeight, zoomLevel);
        scrollPane.addLayers(meepleLayer, tileLayer);
        scrollPane.validateAndCenter();
    }

    /**
     * Removes meeple on a tile on the grid.
     */
    public void removeMeeple(int x, int y) {
        checkCoordinates(x, y);
        meepleLayer.resetPanel(x, y);
    }

    /**
     * Resets the meeple preview on one specific {@link Tile}.
     * @param spot is the grid spot where the tile is placed.
     */
    public void resetMeeplePreview(GridSpot spot) {
        checkParameters(spot);
        checkCoordinates(spot.getX(), spot.getY());
        meepleLayer.resetPanel(spot.getX(), spot.getY());
    }

    /**
     * Resets the state of the menu to allows restarting.
     */
    public void resetMenuState() {
        menu.enableStart(); // TODO (MEDIUM) [UI] Find better solution.
    }

    /**
     * Shows the UI and centers the scroll pane view.
     */
    public void showUI() {
        setVisible(true);
        scrollPane.validateAndCenter();
    }

    /**
     * Returns the controller with which this UI is communicating.
     * @return the controller instance.
     */
    public ControllerFacade getController() {
        return controller;
    }

    /**
     * Grants access to the scoreboard.
     * @return the scoreboard.
     */
    public Scoreboard getScoreboard() {
        return menu.getScoreboard(); // TODO (MEDIUM) [UI] Find better solution.
    }

    /**
     * Grants access to the current zoom level of the UI.
     * @return the zoom level.
     */
    public int getZoom() {
        return zoomLevel;
    }

    /**
     * Zooms in around the mouse pointer if the maximum zoom level has not been reached.
     */
    public void zoomIn() {
        zoomBy(ZoomConfig.STEP.pixels(), SMOOTH);
    }

    /**
     * Zooms out around the mouse pointer if the minimum zoom level has not been reached.
     */
    public void zoomOut() {
        zoomBy(-ZoomConfig.STEP.pixels(), SMOOTH);
    }

    /**
     * Zooms with previews while keeping the point under the mouse pointer in place. Uses the center of the visible area if
     * the mouse pointer is somewhere else.
     * @param pixels is the number of pixels to zoom by, which is negative for zooming out.
     */
    public void zoomAroundPointer(int pixels) {
        zoomBy(pixels, FAST);
    }

    /**
     * Updates the zoom level while keeping the center of the visible area in place.
     * @param level is the zoom level, which has to be between the minimum and maximum level.
     * @param mode determines the zoom mode, which affects image quality and performance.
     */
    public void setZoom(int level, ZoomMode mode) {
        setZoom(level, mode, null);
    }

    /**
     * Updates the view to a changed zoom level.
     * @param mode determines the zoom mode, which affects image quality and performance.
     */
    public void updateToChangedZoomLevel(ZoomMode mode) {
        if (currentPlayer != null) { // only update highlights when there is an active round
            tileLayer.refreshHighlight(PaintShop.getScaledIcon(coloredHighlight, zoomLevel, mode == FAST));
        }
        tileLayer.changeZoomLevel(zoomLevel, mode == FAST);
        meepleLayer.synchronizeLayerSizes(gridWidth, gridHeight, zoomLevel); // IMPORTANT: Ensures that the meeples are on the tiles.
        meepleLayer.changeZoomLevel(zoomLevel);
        scrollPane.validate();
        scrollPane.repaintLayers(); // IMPORTANT: Prevents meeples from disappearing.
    }

    /**
     * Notifies the main view about a (new) current player. This allows the UI to adapt color schemes to the player.
     * @param currentPlayer is the current {@link Player}.
     */
    public void setCurrentPlayer(Player currentPlayer) {
        if (this.currentPlayer == null) {
            scrollPane.validateAndCenter(); // ensures centered view on game start for heterogeneous multi-monitor setups
        }
        this.currentPlayer = currentPlayer;
        refreshHighlight();
    }

    /**
     * Shows a tile as mouseover preview on the possible placement spots.
     * @param tile is the tile to preview.
     */
    public void setTilePreview(Tile tile) {
        checkParameters(tile);
        previewedTile = tile;
        refreshHighlight();
    }

    /**
     * Tilts the mouseover preview, if it shows the tile.
     * @param degrees is the angle, which is positive for tilting to the left.
     */
    public void tiltTilePreview(double degrees) {
        if (isTilePreviewEnabled) {
            tileLayer.tiltHighlight(degrees);
        }
    }

    /**
     * Lets the mouseover preview glide to the upright position, if it shows the tile.
     * @param degrees is the angle to start from, which is added to the current one and positive for the left.
     */
    public void glideTilePreviewFrom(double degrees) {
        if (isTilePreviewEnabled) {
            tileLayer.glideHighlightFrom(degrees);
        }
    }

    /**
     * Removes the tile from the mouseover preview, which then only shows the color of the current player.
     */
    public void resetTilePreview() {
        setTilePreview(new Tile(TileType.Null));
    }

    /**
     * Enables or disables the mouseover preview of the tile. If disabled, only the color of the current player is shown.
     * @param isTilePreviewEnabled determines whether the tile is previewed.
     */
    public void setTilePreviewEnabled(boolean isTilePreviewEnabled) {
        this.isTilePreviewEnabled = isTilePreviewEnabled;
        if (currentPlayer != null) { // only update highlights when there is an active round
            refreshHighlight();
        }
    }

    /**
     * Highlights a position on the grid to indicate that the tile is a possible placement spot.
     * @param x is the x coordinate.
     * @param y is the y coordinate.
     */
    public void setSelectionHighlight(int x, int y) {
        checkCoordinates(x, y);
        tileLayer.highlightTile(x, y);
    }

    /**
     * Highlights a position on the grid to indicate that an AI player recently placed the tile.
     * @param x is the x coordinate.
     * @param y is the y coordinate.
     */
    public void setPlacementHighlight(int x, int y) {
        checkCoordinates(x, y);
        tileLayer.highlightTile(x, y, currentPlayer);
        scrollPane.repaintLayers();
    }

    /**
     * Removes the highlight for the last tile placement of a specific (computer-controlled) player.
     * @param player the player for which to remove the highlight.
     */
    public void resetPlacementHighlight(Player player) {
        tileLayer.resetPlacementHighlightFor(player);
        scrollPane.repaintLayers();
    }

    /**
     * Draws meeple on a tile on the grid.
     * @param tile is the tile where the meeple gets drawn.
     * @param position is the position on the tile where the meeple gets drawn.
     * @param owner is the player that owns the meeple.
     */
    public void setMeeple(Tile tile, GridDirection position, Player owner) {
        checkParameters(tile, position, owner);
        int x = tile.getGridSpot().getX();
        int y = tile.getGridSpot().getY();
        checkCoordinates(x, y);
        meepleLayer.placeMeeple(x, y, tile.getTerrain(position), position, owner);
        scrollPane.repaintLayers(); // This is required!
    }

    /**
     * Enables the meeple preview on one specific {@link Tile}.
     * @param tile is the specific {@link Tile}.
     * @param currentPlayer determines the color of the preview.
     */
    public void setMeeplePreview(Tile tile, Player currentPlayer) {
        checkParameters(tile, currentPlayer);
        int x = tile.getGridSpot().getX();
        int y = tile.getGridSpot().getY();
        checkCoordinates(x, y);
        meepleLayer.enableMeeplePreview(x, y, tile, currentPlayer);
        scrollPane.repaintLayers(); // This is required! Removing this will paint black background.
    }

    /**
     * Draws the tile on a specific position on the view.
     * @param tile is the tile.
     * @param x is the x coordinate.
     * @param y is the y coordinate.
     */
    public void setTile(Tile tile, int x, int y) {
        checkParameters(tile);
        checkCoordinates(x, y);
        tileLayer.placeTile(tile, x, y);
    }

    /**
     * Refreshes the meeple labels to get the new colors.
     */
    @Override
    public void notifyChange() {
        if (currentPlayer != null) {
            setCurrentPlayer(currentPlayer);
            tileLayer.refreshPlacementHighlights();
        }
        meepleLayer.refreshLayer();
    }

    private void buildFrame() {
        tileLayer = new TileLayer(controller, gridHeight, gridWidth, zoomLevel);
        meepleLayer = new MeepleLayer(controller, gridWidth, gridHeight, zoomLevel);
        menu = new MainMenuBar(controller, this);
        setJMenuBar(menu);
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        scrollPane = LookAndFeelUtil.createModifiedScrollPane();
        scrollPane.addLayers(meepleLayer, tileLayer);
        scrollPane.addZoomListener(this::zoomAroundPointer);
        add(scrollPane, BorderLayout.CENTER);
        setMinimumSize(MINIMAL_WINDOW_SIZE);
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int width = (int) Math.max(screenSize.width * DEFAULT_SIZE_RATIO, MINIMAL_WINDOW_SIZE.getWidth());
        int height = (int) Math.max(screenSize.height * DEFAULT_SIZE_RATIO, MINIMAL_WINDOW_SIZE.getHeight());
        setExtendedState(getExtendedState() | Frame.MAXIMIZED_BOTH);
        setPreferredSize(new Dimension(width, height));
        addWindowListener(new WindowMaximizationAdapter(this)); // fix for Windows
        pack();
    }

    private void setZoom(int level, ZoomMode mode, Point anchor) {
        double factor = (double) level / zoomLevel;
        zoomLevel = level;
        scrollPane.anchorView(anchor);
        updateToChangedZoomLevel(mode);
        scrollPane.restoreAnchoredView(factor);
    }

    private void zoomBy(int pixels, ZoomMode mode) {
        // long avoids an integer overflow for huge scroll amounts!
        int newLevel = Math.clamp((long) zoomLevel + pixels, ZoomConfig.MIN_LEVEL.pixels(), ZoomConfig.MAX_LEVEL.pixels());
        if (newLevel != zoomLevel) {
            setZoom(newLevel, mode, scrollPane.getViewport().getMousePosition(true));
            menu.getZoomSlider().setValue(zoomLevel); // also moves the slider when zooming without it!
        }
    }

    private void refreshHighlight() {
        Tile tile = isTilePreviewEnabled ? previewedTile : new Tile(TileType.Null);
        coloredHighlight = PaintShop.getColoredTilePreview(tile, currentPlayer);
        tileLayer.refreshHighlight(PaintShop.getScaledIcon(coloredHighlight, zoomLevel, false));
    }

    private void checkCoordinates(int x, int y) {
        if (x < 0 && x >= gridWidth || y < 0 && y >= gridHeight) {
            throw new IllegalArgumentException("Invalid label grid position (" + x + ", " + y + ")");
        }
    }

    private void checkParameters(Object... parameters) {
        for (Object parameter : parameters) {
            Objects.requireNonNull(parameter, "Parameters such as Tile, Meeple, and Player cannot be null!");
        }
    }
}