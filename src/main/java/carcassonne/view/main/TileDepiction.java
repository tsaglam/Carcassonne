package carcassonne.view.main;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;

import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;

import carcassonne.control.ControllerFacade;
import carcassonne.model.Player;
import carcassonne.model.tile.Tile;
import carcassonne.model.tile.TileType;
import carcassonne.view.PaintShop;
import carcassonne.view.util.TiltingLabel;

/**
 * Is a simple class derived form JLabel, which stores (additionally to the JLabel functions) the coordinates of the
 * label on the label grid.
 * @author Timur Saglam
 */
public class TileDepiction {
    private Tile tile;
    private final Tile defaultTile;
    private final Tile highlightTile;
    private final TiltingLabel label;
    private ImageIcon coloredHighlight;
    private BufferedImage coloredTile;
    private int tileSize;
    private Player recentlyPlaced;
    private boolean isHovered;

    /**
     * Simple constructor calling the <codeJLabel>JLabel(ImageIcon image)</code> constructor.
     * @param tileSize is the initial edge length of the tile according to the zoom level.
     * @param defaultTile is the tile that determines the default look.
     * @param highlightTile is the tile that determines the highlight look.
     * @param controller is the controller of the view.
     * @param x sets the x coordinate.
     * @param y sets the y coordinate.
     */
    public TileDepiction(int tileSize, Tile defaultTile, Tile highlightTile, ControllerFacade controller, int x, int y) {
        this.defaultTile = defaultTile;
        this.highlightTile = highlightTile;
        this.tileSize = tileSize;
        label = new TiltingLabel(null);
        reset();
        label.addMouseListener(new MouseAdapter() {
            /**
             * Method for processing mouse clicks on the label of the class. notifies the <code>MainController</code> of the class
             * when the mouse is released over the label. Reacts on release instead of click, because Swing drops the click when the
             * mouse moves between press and release.
             * @param event is the <code>MouseEvent</code> of the release.
             */
            @Override
            public void mouseReleased(MouseEvent event) {
                if (SwingUtilities.isLeftMouseButton(event) && label.contains(event.getPoint())) {
                    controller.requestTilePlacement(x, y);
                }
            }

            @Override
            public void mouseEntered(MouseEvent event) {
                isHovered = true;
                showColoredHighlight();
            }

            @Override
            public void mouseExited(MouseEvent event) {
                isHovered = false;
                if (highlightTile.equals(tile)) {
                    setTile(highlightTile);
                }
            }
        });
    }

    /**
     * Shows a {@link Tile} image on this label.
     * @param tile is the {@link Tile} that provides the image.
     */
    public final void setTile(Tile tile) {
        this.tile = tile;
        coloredTile = recentlyPlaced == null ? null : PaintShop.getColoredTile(tile, recentlyPlaced);
        setTileSize(tileSize, false);
        label.straighten();
    }

    /**
     * Adapts the size of the tile to make the tile label larger or smaller.
     * @param tileSize is the new tile size in pixels.
     * @param preview determines if the size adjustment is part of the preview or final.
     */
    public final void setTileSize(int tileSize, boolean preview) {
        this.tileSize = tileSize;
        if (recentlyPlaced == null) {
            label.setIcon(tile.getScaledIcon(tileSize, preview));
        } else {
            label.setIcon(PaintShop.getScaledIcon(coloredTile, tileSize, preview));
        }
        showColoredHighlight();
    }

    /**
     * Sets a colored mouseover highlight, which is immediately visible if the mouse is over this tile.
     * @param coloredHighlight is the {@link ImageIcon} depicting the highlight.
     */
    public void setColoredHighlight(ImageIcon coloredHighlight) {
        this.coloredHighlight = coloredHighlight;
        showColoredHighlight();
    }

    /**
     * If the mouse is over this possible placement spot, tilts the highlight.
     * @param degrees is the angle, which is positive for tilting to the left.
     */
    public void tiltHighlight(double degrees) {
        if (isColoredHighlightVisible()) {
            label.tilt(degrees);
        }
    }

    /**
     * If the mouse is over this possible placement spot, lets the highlight glide to the upright position.
     * @param degrees is the angle to start from, which is added to the current one and positive for the left.
     */
    public void glideHighlightFrom(double degrees) {
        if (isColoredHighlightVisible()) {
            label.glideFrom(degrees);
        }
    }

    /**
     * Enables the colored mouseover highlight.
     */
    public void highlightSelection() {
        setTile(highlightTile);
    }

    /**
     * Enables the colored highlight that indicated the recent placement.
     * @param player is this player that placed the tile.
     */
    public void highlightPlacement(Player player) {
        recentlyPlaced = player;
        setTile(tile);
    }

    /**
     * Resets the colored highlight that indicated the recent placement.
     */
    public void resetPlacementHighlight() {
        recentlyPlaced = null;
        setTile(tile);
    }

    /**
     * Disables the colored mouseover highlight and sets this tile to the default tile.
     */
    public final void refresh() {
        setTile(tile);
    }

    /**
     * Disables the colored mouseover highlight and sets this tile to the default tile.
     */
    public final void reset() {
        if (tile != defaultTile) {
            recentlyPlaced = null;
            setTile(defaultTile);
        }
    }

    /**
     * Grants access to the {@link JLabel} of this label.
     * @return the tile {@link JLabel}.
     */
    public JLabel getLabel() {
        return label;
    }

    /**
     * Returns the currently depicted tile.
     * @return the tile, which can be of {@link TileType#Null}.
     */
    public Tile getTile() {
        return tile;
    }

    private void showColoredHighlight() {
        if (isColoredHighlightVisible()) {
            label.setIcon(coloredHighlight);
            label.setBackdrop(highlightTile.getScaledIcon(tileSize));
        }
    }

    private boolean isColoredHighlightVisible() {
        return isHovered && highlightTile.equals(tile) && coloredHighlight != null;
    }
}
