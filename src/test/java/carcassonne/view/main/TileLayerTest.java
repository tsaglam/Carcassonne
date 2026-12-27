package carcassonne.view.main;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assumptions.assumeFalse;
import static org.mockito.Mockito.mock;

import java.awt.GraphicsEnvironment;

import javax.swing.Icon;
import javax.swing.JLabel;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import carcassonne.control.ControllerFacade;
import carcassonne.model.Player;
import carcassonne.model.tile.Tile;
import carcassonne.model.tile.TileType;
import carcassonne.settings.GameSettings;

/**
 * Tests how the {@link TileLayer} highlights the placed tiles of computer-controlled players.
 */
class TileLayerTest {
    private static final int TILE_SIZE = 64;

    @BeforeAll
    static void requireHeadfulAwt() {
        assumeFalse(GraphicsEnvironment.isHeadless(), "Requires headful AWT to run.");
    }

    @Test
    @DisplayName("Highlights of the last game do not affect the next game")
    void testHighlightsAfterReset() {
        // Setup:
        GameSettings settings = new GameSettings();
        Player firstPlayer = new Player(0, settings);
        Player secondPlayer = new Player(1, settings);
        TileLayer tileLayer = new TileLayer(mock(ControllerFacade.class), 1, 1, TILE_SIZE);

        // The second player places the tile in the first game:
        tileLayer.placeTile(new Tile(TileType.Monastery), 0, 0);
        tileLayer.highlightTile(0, 0, secondPlayer);
        tileLayer.resetLayer();

        // The first player places a tile on the same spot in the next game:
        tileLayer.placeTile(new Tile(TileType.Monastery), 0, 0);
        tileLayer.highlightTile(0, 0, firstPlayer);
        Icon highlightedTile = getIcon(tileLayer);
        tileLayer.resetPlacementHighlightFor(secondPlayer);
        assertSame(highlightedTile, getIcon(tileLayer), "Highlight of the first player should stay!");
    }

    private static Icon getIcon(TileLayer tileLayer) {
        return ((JLabel) tileLayer.getComponent(0)).getIcon();
    }
}
