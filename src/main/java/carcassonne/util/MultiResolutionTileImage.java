package carcassonne.util;

import static carcassonne.settings.GameSettings.TILE_RESOLUTION;

import java.awt.Image;
import java.awt.image.AbstractMultiResolutionImage;
import java.awt.image.ImageObserver;
import java.util.List;
import java.util.function.IntFunction;

import javax.swing.ImageIcon;

/**
 * Multi-resolution image of a tile that is only scaled when it is painted, depending on the size the screen requires.
 * @author Timur Saglam
 */
public final class MultiResolutionTileImage extends AbstractMultiResolutionImage {
    private final int size;
    private final IntFunction<Image> scaling;

    /**
     * Creates the image without scaling it.
     * @param size is the edge length of the (quadratic) image, regardless of the screen scaling.
     * @param scaling is the function that provides an image with at least the given edge length in pixels. It is called for
     * every painting.
     */
    public MultiResolutionTileImage(int size, IntFunction<Image> scaling) {
        this.size = size;
        this.scaling = scaling;
    }

    @Override
    public Image getResolutionVariant(double width, double height) {
        int variantSize = Math.clamp(Math.round(width), 1, TILE_RESOLUTION);
        return new ImageIcon(scaling.apply(variantSize)).getImage(); // waits for smooth scaling, unfinished images are not painted!
    }

    @Override
    public List<Image> getResolutionVariants() {
        return List.of(getBaseImage()); // other sizes are only created on demand!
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
