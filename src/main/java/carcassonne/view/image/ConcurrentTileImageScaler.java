package carcassonne.view.image;

import static carcassonne.settings.GameSettings.TILE_RESOLUTION;

import java.awt.Image;
import java.awt.image.BufferedImage;

import carcassonne.model.tile.Tile;
import carcassonne.settings.GameSettings;
import carcassonne.view.PaintShop;

/**
 * Thread-safe tile image scaling. Scaled images are cached, as many grid positions request the same tile at the same
 * size.
 * @author Timur Saglam
 */
public final class ConcurrentTileImageScaler {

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
        Image scaledImage;
        if (fastScaling) {
            scaledImage = FastImageScaler.scaleDown(getOriginalImage(tile), targetSize);
        } else {
            scaledImage = getOriginalImage(tile).getScaledInstance(targetSize, targetSize, Image.SCALE_SMOOTH);
        }
        TileImageScalingCache.putScaledImage(scaledImage, tile, targetSize, fastScaling);
        return scaledImage;
    }

    /**
     * Returns a scaled multi-resolution image of a tile supporting HighDPI displays (e.g., Retina). It always depicts the
     * current rotation of the tile, even if the tile is rotated later.
     * @param tile the tile whose image is required
     * @param targetSize the edge length of the quadratic image in pixels
     * @param fastScaling whether to use a fast scaling algorithm
     * @return the scaled multi-resolution {@link Image}
     */
    public static Image getScaledMultiResolutionImage(Tile tile, int targetSize, boolean fastScaling) {
        if (fastScaling) {
            return new MultiResolutionTileImage(targetSize, size -> getScaledImage(tile, getPreviewSize(size), true));
        }
        return new MultiResolutionTileImage(targetSize, size -> getScaledImage(tile, size, false));
    }

    // previews are only scaled to repeatedly halved sizes, so they are reused for all sizes in between!
    private static int getPreviewSize(int requiredSize) {
        int size = TILE_RESOLUTION;
        while (size / 2 >= requiredSize) {
            size /= 2;
        }
        return size;
    }

    /**
     * Returns the original image of a tile, from which all scaled images are derived.
     * @param tile is the tile whose image is required.
     * @return the image in its original resolution, including the emblem.
     */
    public static BufferedImage getOriginalImage(Tile tile) {
        BufferedImage cached = TileImageScalingCache.getOriginal(tile);
        if (cached != null) {
            return cached;
        }
        String imagePath = GameSettings.TILE_FOLDER_PATH + tile.getType().name() + tile.getImageIndex() + GameSettings.TILE_FILE_TYPE;
        BufferedImage image = ImageLoadingUtil.createBufferedImage(imagePath);
        if (tile.hasEmblem()) {
            image = PaintShop.addEmblem(image);
        }
        TileImageScalingCache.putOriginal(image, tile);
        return image;
    }
}
