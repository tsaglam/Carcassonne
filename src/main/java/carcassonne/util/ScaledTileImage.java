package carcassonne.util;

import static carcassonne.settings.GameSettings.TILE_RESOLUTION;

import java.awt.Image;
import java.awt.image.AbstractMultiResolutionImage;
import java.awt.image.ImageObserver;
import java.util.List;

import javax.swing.ImageIcon;

import carcassonne.model.tile.Tile;

/**
 * Multi-resolution image of a tile that is only scaled when it is painted, and only to the size the screen requires.
 * After rotating the tile, a new image is required.
 * @author Timur Saglam
 */
final class ScaledTileImage extends AbstractMultiResolutionImage {
    private final Tile tile;
    private final int size;
    private final boolean fastScaling;

    /**
     * Creates the image without scaling it.
     * @param tile is the tile to depict.
     * @param size is the edge length of the (quadratic) image, regardless of the screen scaling.
     * @param fastScaling specifies whether a fast scaling algorithm should be used.
     */
    ScaledTileImage(Tile tile, int size, boolean fastScaling) {
        this.tile = tile;
        this.size = size;
        this.fastScaling = fastScaling;
    }

    @Override
    public Image getResolutionVariant(double width, double height) {
        int variantSize = Math.clamp(Math.round(width), 1, TILE_RESOLUTION);
        Image image = ConcurrentTileImageScaler.getScaledImage(tile, variantSize, fastScaling);
        return new ImageIcon(image).getImage(); // waits for smooth scaling, unfinished images are not painted!
    }

    @Override
    public List<Image> getResolutionVariants() {
        return List.of(getBaseImage());
    }

    @Override
    protected Image getBaseImage() {
        return getResolutionVariant(size, size);
    }

    @Override
    public int getWidth(ImageObserver observer) {
        return size;
    }

    @Override
    public int getHeight(ImageObserver observer) {
        return size;
    }

    @Override
    public Object getProperty(String name, ImageObserver observer) {
        return UndefinedProperty; // image icons ask for a property, which would scale the base image!
    }
}
