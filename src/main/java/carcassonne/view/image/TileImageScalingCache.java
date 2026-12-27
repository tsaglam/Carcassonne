package carcassonne.view.image;

import static carcassonne.settings.GameSettings.TILE_RESOLUTION;

import java.awt.Image;
import java.awt.image.BufferedImage;
import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import carcassonne.model.tile.Tile;
import carcassonne.util.LRUHashMap;

/**
 * Caches scaled images of tiles in a bounded least recently used cache. The original images, from which all scaled
 * images are derived, are kept separately and are never evicted.
 * @author Timur Saglam
 */
public final class TileImageScalingCache {
    private static final int MAXIMUM_SIZE = 8000; // fits all tile images at many different zoom levels!
    private static final Map<Integer, CachedImage> scaledImages = Collections.synchronizedMap(new LRUHashMap<>(MAXIMUM_SIZE));
    private static final Map<Integer, BufferedImage> originalImages = new ConcurrentHashMap<>();

    private TileImageScalingCache() {
        // private constructor ensures non-instantiability!
    }

    /**
     * Retrieves an existing scaled image in this cache. Original images are only found by {@link #getOriginal(Tile)}.
     * @param tile is the tile whose scaled image is requested.
     * @param size is the edge with of the (quadratic) image.
     * @return the cached image record or null if there is none.
     */
    public static CachedImage getCached(Tile tile, int size) {
        return scaledImages.get(createKey(tile, size));
    }

    /**
     * Retrieves the original image of a tile in this cache.
     * @param tile is the tile whose original image is requested.
     * @return the original image or null if there is none.
     */
    public static BufferedImage getOriginal(Tile tile) {
        return originalImages.get(createKey(tile, TILE_RESOLUTION));
    }

    /**
     * Places a scaled image in this cache to enable its reuse. Original images belong in
     * {@link #putOriginal(BufferedImage, Tile)}.
     * @param image is the scaled image.
     * @param tile is the tile whose scaled image is requested.
     * @param size is the edge with of the scaled image.
     * @param preview determines if the image is a preview render or final render.
     */
    public static void putScaledImage(Image image, Tile tile, int size, boolean preview) {
        scaledImages.put(createKey(tile, size), new CachedImage(image, preview));
    }

    /**
     * Places the original image of a tile in this cache, where it is never evicted.
     * @param image is the original image.
     * @param tile is the tile of the original image.
     */
    public static void putOriginal(BufferedImage image, Tile tile) {
        originalImages.put(createKey(tile, TILE_RESOLUTION), image);
    }

    /**
     * Clears the cache, removing all stored tile images, including the original images.
     */
    public static void clear() {
        scaledImages.clear();
        originalImages.clear();
    }

    /**
     * Creates a primitive composite key for a tile type, a size, and an orientation using bit packing.
     */
    private static int createKey(Tile tile, int size) {
        return size | (tile.getType().ordinal() << 9) | (tile.getImageIndex() << 15);
    }
}
