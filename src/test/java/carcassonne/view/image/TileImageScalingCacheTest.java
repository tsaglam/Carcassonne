package carcassonne.view.image;

import static carcassonne.settings.GameSettings.TILE_RESOLUTION;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.awt.Image;
import java.awt.image.BufferedImage;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import carcassonne.model.tile.Tile;
import carcassonne.model.tile.TileType;

/**
 * JUnit 5 test for {@link TileImageScalingCache}. Tests the bounded eviction and that original images are never
 * evicted.
 */
class TileImageScalingCacheTest {
    private static final int MAXIMUM_SIZE = 8000; // same as the cache limit!
    private static final Image IMAGE = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);

    private List<Tile> tiles;

    @BeforeEach
    void setUp() {
        TileImageScalingCache.clear();
        tiles = TileType.validTiles().stream().map(Tile::new).toList();
    }

    @AfterEach
    void tearDown() {
        TileImageScalingCache.clear();
    }

    @Test
    @DisplayName("The cache keeps at most the maximum number of scaled images.")
    void testSizeIsBoundedAtMaximum() {
        fillWithScaledImages();
        assertEquals(MAXIMUM_SIZE, countScaledImages());
    }

    @Test
    @DisplayName("Original images are never evicted.")
    void testOriginalsAreNeverEvicted() {
        for (Tile tile : tiles) {
            TileImageScalingCache.putOriginal(IMAGE, tile);
        }
        fillWithScaledImages();
        for (Tile tile : tiles) {
            CachedImage original = TileImageScalingCache.getOriginal(tile);
            assertNotNull(original, "Original image should never be evicted!");
            assertSame(IMAGE, original.image());
        }
    }

    private void fillWithScaledImages() {
        for (int size = 1; size < TILE_RESOLUTION; size++) {
            for (Tile tile : tiles) {
                TileImageScalingCache.putScaledImage(IMAGE, tile, size, false);
            }
        }
    }

    private int countScaledImages() {
        int count = 0;
        for (int size = 1; size < TILE_RESOLUTION; size++) {
            for (Tile tile : tiles) {
                if (TileImageScalingCache.getCached(tile, size) != null) {
                    count++;
                }
            }
        }
        return count;
    }
}
