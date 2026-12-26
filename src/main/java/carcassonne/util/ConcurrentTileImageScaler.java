package carcassonne.util;

import static carcassonne.settings.GameSettings.TILE_RESOLUTION;

import java.awt.Image;
import java.awt.image.BufferedImage;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.Semaphore;

import carcassonne.model.tile.Tile;
import carcassonne.settings.GameSettings;
import carcassonne.view.PaintShop;

/**
 * Thread-safe tile image scaling. Cache misses acquire a per-key semaphore to prevent duplicate work when many grid
 * positions request the same tile at the same size.
 * @author Timur Saglam
 */
public final class ConcurrentTileImageScaler {
    private static final ConcurrentMap<Integer, Semaphore> scalingMutexes = new ConcurrentHashMap<>();
    private static final ConcurrentMap<Integer, Semaphore> loadingMutexes = new ConcurrentHashMap<>();
    private static final int SINGLE_PERMIT = 1;

    private ConcurrentTileImageScaler() {
        // private constructor ensures non-instantiability!
    }

    /**
     * Returns the scaled image of a tile.
     * @param tile is the tile whose image is required.
     * @param targetSize is the edge length of the (quadratic) image in pixels.
     * @param fastScaling specifies whether a fast scaling algorithm should be used.
     * @return the scaled {@link Image}.
     */
    public static Image getScaledImage(Tile tile, int targetSize, boolean fastScaling) {
        if (targetSize == TILE_RESOLUTION) {
            return getOriginalImage(tile); // never replace the original with a scaled copy
        }
        CachedImage cached = TileImageScalingCache.getCached(tile, targetSize);
        if (cached != null && (fastScaling || !cached.isPreview())) {
            return cached.image();
        }
        return getScaledImageLocked(tile, targetSize, fastScaling);
    }

    /**
     * Returns a scaled multi-resolution image of a tile supporting HighDPI displays (e.g., Retina). The image is scaled
     * when it is painted, to the size the display requires. It always depicts the current rotation of the tile, even if the
     * tile is rotated later.
     * @param tile the tile whose image is required
     * @param targetSize the edge length of the quadratic image in pixels
     * @param fastScaling whether to use a fast scaling algorithm
     * @return the scaled multi-resolution {@link Image}
     */
    public static Image getScaledMultiResolutionImage(Tile tile, int targetSize, boolean fastScaling) {
        return new MultiResolutionTileImage(targetSize, size -> getScaledImage(tile, size, fastScaling));
    }

    private static Image getScaledImageLocked(Tile tile, int targetSize, boolean fastScaling) {
        int lockKey = TileImageScalingCache.createKey(tile, targetSize);
        Semaphore lock = scalingMutexes.computeIfAbsent(lockKey, _ -> new Semaphore(SINGLE_PERMIT));
        lock.acquireUninterruptibly();
        try {
            return getScaledImageUnsafe(tile, targetSize, fastScaling);
        } finally {
            lock.release();
        }
    }

    private static Image getScaledImageUnsafe(Tile tile, int targetSize, boolean fastScaling) {
        CachedImage cached = TileImageScalingCache.getCached(tile, targetSize);
        if (cached != null && (fastScaling || !cached.isPreview())) {
            return cached.image();
        }
        Image largerImage = getOriginalImage(tile);
        Image scaledImage = FastImageScaler.scale(largerImage, targetSize, fastScaling);
        TileImageScalingCache.putScaledImage(scaledImage, tile, targetSize, fastScaling);
        return scaledImage;
    }

    private static Image getOriginalImage(Tile tile) {
        CachedImage cached = TileImageScalingCache.getOriginal(tile);
        if (cached != null && !cached.isPreview()) {
            return cached.image();
        }
        int lockKey = TileImageScalingCache.createKey(tile, TILE_RESOLUTION);
        Semaphore lock = loadingMutexes.computeIfAbsent(lockKey, _ -> new Semaphore(SINGLE_PERMIT));
        lock.acquireUninterruptibly();
        try {
            cached = TileImageScalingCache.getOriginal(tile);
            if (cached != null && !cached.isPreview()) {
                return cached.image();
            }
            String imagePath = GameSettings.TILE_FOLDER_PATH + tile.getType().name() + tile.getImageIndex() + GameSettings.TILE_FILE_TYPE;
            Image image;
            if (tile.hasEmblem()) {
                BufferedImage loaded = ImageLoadingUtil.createBufferedImage(imagePath);
                image = PaintShop.addEmblem(loaded);
            } else {
                image = ImageLoadingUtil.createBufferedImage(imagePath);
            }
            TileImageScalingCache.putOriginal(image, tile);
            return image;
        } finally {
            lock.release();
        }
    }
}
