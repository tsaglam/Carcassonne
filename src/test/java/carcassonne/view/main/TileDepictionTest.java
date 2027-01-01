package carcassonne.view.main;

import static carcassonne.settings.GameSettings.TILE_RESOLUTION;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assumptions.assumeFalse;
import static org.mockito.Mockito.mock;

import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.Image;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.awt.image.MultiResolutionImage;
import java.util.Arrays;

import javax.swing.ImageIcon;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import carcassonne.control.ControllerFacade;
import carcassonne.model.Player;
import carcassonne.model.tile.Tile;
import carcassonne.model.tile.TileType;
import carcassonne.settings.GameSettings;

/**
 * Tests how a {@link TileDepiction} shows highlighted tiles while zooming and hovering.
 */
class TileDepictionTest {
    private static final int TILE_SIZE = 64;
    private static final int LARGER_TILE_SIZE = 96;
    private static final double TILT_IN_DEGREES = 30;

    @BeforeAll
    static void requireHeadfulAwt() {
        assumeFalse(GraphicsEnvironment.isHeadless(), "Requires headful AWT to run.");
    }

    @Test
    @DisplayName("Highlighted tiles are only colored once while zooming")
    void testZoomingHighlightedTile() {
        // Setup:
        Tile emptyTile = new Tile(TileType.Null);
        TileDepiction depiction = new TileDepiction(TILE_SIZE, emptyTile, emptyTile, mock(ControllerFacade.class), 0, 0);
        depiction.setTile(new Tile(TileType.Monastery));
        depiction.highlightPlacement(new Player(0, new GameSettings()));

        // Zoom with previews:
        depiction.setTileSize(TILE_SIZE, true);
        Image coloredPreview = getPaintedImage(depiction, TILE_SIZE);
        depiction.setTileSize(LARGER_TILE_SIZE, true);
        assertSame(coloredPreview, getPaintedImage(depiction, LARGER_TILE_SIZE), "Tile should not be colored again while zooming!");

        // Finish zooming:
        depiction.setTileSize(LARGER_TILE_SIZE, false);
        Image coloredTile = getPaintedImage(depiction, LARGER_TILE_SIZE);
        assertEquals(LARGER_TILE_SIZE, coloredTile.getWidth(null), "Final image should have the exact size!");

        // Compare with the same images without a highlight:
        depiction.resetPlacementHighlight();
        assertNotEquals(getCenterColor(getPaintedImage(depiction, LARGER_TILE_SIZE)), getCenterColor(coloredTile), "Final image should be colored!");
        depiction.setTileSize(TILE_RESOLUTION, true);
        assertNotEquals(getCenterColor(getPaintedImage(depiction, TILE_RESOLUTION)), getCenterColor(coloredPreview), "Preview should be colored!");
    }

    @Test
    @DisplayName("Hovered placement spots always show the latest preview")
    void testHoveringPlacementSpot() {
        // Setup:
        Tile highlightTile = new Tile(TileType.Null);
        TileDepiction depiction = new TileDepiction(TILE_SIZE, new Tile(TileType.Null), highlightTile, mock(ControllerFacade.class), 0, 0);
        depiction.highlightSelection();
        ImageIcon tilePreview = new ImageIcon();
        ImageIcon rotatedTilePreview = new ImageIcon();
        depiction.setColoredHighlight(tilePreview);
        assertNotSame(tilePreview, depiction.getLabel().getIcon(), "Preview should only be visible while hovering!");

        // Change the preview and zoom while hovering:
        moveMouse(depiction, MouseEvent.MOUSE_ENTERED);
        assertSame(tilePreview, depiction.getLabel().getIcon(), "Preview should be visible while hovering!");
        depiction.setColoredHighlight(rotatedTilePreview);
        assertSame(rotatedTilePreview, depiction.getLabel().getIcon(), "Preview should be up to date!");
        depiction.setTileSize(LARGER_TILE_SIZE, true);
        assertSame(rotatedTilePreview, depiction.getLabel().getIcon(), "Preview should stay visible while zooming!");

        // Stop hovering:
        moveMouse(depiction, MouseEvent.MOUSE_EXITED);
        assertNotSame(rotatedTilePreview, depiction.getLabel().getIcon(), "Preview should disappear!");
    }

    @Test
    @DisplayName("Only the hovered preview can be tilted")
    void testTiltingPreview() {
        TileDepiction depiction = new TileDepiction(TILE_SIZE, new Tile(TileType.Null), new Tile(TileType.Null), mock(ControllerFacade.class), 0, 0);
        depiction.getLabel().setSize(TILE_SIZE, TILE_SIZE);
        depiction.highlightSelection();
        depiction.setColoredHighlight(new Tile(TileType.Monastery).getScaledIcon(TILE_SIZE));
        int[] emptySpot = paintLabel(depiction);
        depiction.tiltHighlight(TILT_IN_DEGREES);
        assertArrayEquals(emptySpot, paintLabel(depiction), "Empty spot should not be tilted!");

        moveMouse(depiction, MouseEvent.MOUSE_ENTERED);
        int[] uprightPreview = paintLabel(depiction);
        depiction.tiltHighlight(TILT_IN_DEGREES);
        assertFalse(Arrays.equals(uprightPreview, paintLabel(depiction)), "Preview should be tilted!");
        assertEquals(emptySpot[0], paintLabel(depiction)[0], "Empty spot should be visible behind the preview!");

        moveMouse(depiction, MouseEvent.MOUSE_EXITED);
        assertArrayEquals(emptySpot, paintLabel(depiction), "Empty spot should be upright again!");
    }

    private static int[] paintLabel(TileDepiction depiction) {
        BufferedImage image = new BufferedImage(TILE_SIZE, TILE_SIZE, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        depiction.getLabel().paint(graphics);
        graphics.dispose();
        return image.getRGB(0, 0, TILE_SIZE, TILE_SIZE, null, 0, TILE_SIZE);
    }

    private static void moveMouse(TileDepiction depiction, int eventType) {
        depiction.getLabel().dispatchEvent(new MouseEvent(depiction.getLabel(), eventType, 0, 0, 0, 0, 0, false));
    }

    private static Image getPaintedImage(TileDepiction depiction, int size) {
        Image image = ((ImageIcon) depiction.getLabel().getIcon()).getImage();
        return ((MultiResolutionImage) image).getResolutionVariant(size, size);
    }

    private static int getCenterColor(Image image) {
        BufferedImage center = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = center.createGraphics();
        graphics.drawImage(image, -image.getWidth(null) / 2, -image.getHeight(null) / 2, null);
        graphics.dispose();
        return center.getRGB(0, 0);
    }
}
