package carcassonne.view.main;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assumptions.assumeFalse;
import static org.mockito.Mockito.mock;

import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.lang.reflect.InvocationTargetException;

import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import carcassonne.control.ControllerFacade;
import carcassonne.model.Player;
import carcassonne.model.grid.GridDirection;
import carcassonne.model.terrain.TerrainType;
import carcassonne.settings.GameSettings;
import carcassonne.view.util.ZoomConfig;

/**
 * Tests how the {@link MeepleLayer} is aligned with the {@link TileLayer}.
 */
class MeepleLayerTest {
    private static final int GRID_SIZE = 3;
    private static final int VIEW_WIDTH = 1500;
    private static final int VIEW_HEIGHT = 900;

    @BeforeAll
    static void requireHeadfulAwt() {
        assumeFalse(GraphicsEnvironment.isHeadless(), "Requires headful AWT to run.");
    }

    @Test
    @DisplayName("Meeples are exactly on their tiles at every zoom level")
    void testMeeplesAreOnTiles() throws InterruptedException, InvocationTargetException {
        SwingUtilities.invokeAndWait(this::zoomThroughAllLevels); // Swing updates the layout only on this thread directly
    }

    private void zoomThroughAllLevels() {
        // Setup:
        int initialLevel = ZoomConfig.DEFAULT_LEVEL.pixels();
        ControllerFacade controller = mock(ControllerFacade.class);
        TileLayer tileLayer = new TileLayer(controller, GRID_SIZE, GRID_SIZE, initialLevel);
        MeepleLayer meepleLayer = new MeepleLayer(controller, GRID_SIZE, GRID_SIZE, initialLevel);
        LayeredScrollPane scrollPane = new LayeredScrollPane();
        scrollPane.addLayers(meepleLayer, tileLayer);
        scrollPane.setSize(VIEW_WIDTH, VIEW_HEIGHT);
        scrollPane.addNotify(); // allows layouting without a window
        Player player = new Player(0, new GameSettings());
        for (int x = 0; x < GRID_SIZE; x++) {
            for (int y = 0; y < GRID_SIZE; y++) {
                meepleLayer.placeMeeple(x, y, TerrainType.MONASTERY, GridDirection.CENTER, player);
            }
        }

        // Zoom through all levels:
        for (int level = ZoomConfig.MIN_LEVEL.pixels(); level <= ZoomConfig.MAX_LEVEL.pixels(); level++) {
            tileLayer.changeZoomLevel(level, true);
            meepleLayer.synchronizeLayerSizes(GRID_SIZE, GRID_SIZE, level);
            meepleLayer.changeZoomLevel(level);
            scrollPane.validateAndCenter();
            for (int index = 0; index < GRID_SIZE * GRID_SIZE; index++) {
                assertEquals(getBounds(tileLayer, index, scrollPane), getBounds(meepleLayer, index, scrollPane),
                        "Meeples should be on their tile at zoom level " + level + "!");
            }
        }
    }

    private static Rectangle getBounds(JPanel layer, int index, LayeredScrollPane scrollPane) {
        return SwingUtilities.convertRectangle(layer, layer.getComponent(index).getBounds(), scrollPane);
    }
}
