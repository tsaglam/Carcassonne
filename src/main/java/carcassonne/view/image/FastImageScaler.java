package carcassonne.view.image;

import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

/**
 * Utility class for scaling down quadratic images extremely fast. This class enable faster scaling than
 * {@link Image#getScaledInstance(int, int, int)} (5x faster with {@link Image#SCALE_FAST} and 10x faster with
 * {@link Image#SCALE_SMOOTH}). Additionally, the resulting images look better as images generated with
 * {@link Image#SCALE_FAST}. This class is heavily based on an article by Dr. Franz Graf.
 * @see <a href=" https://www.locked.de/fast-image-scaling-in-java/">locked.de/fast-image-scaling-in-java</a>
 * @author Timur Saglam
 */
public final class FastImageScaler {

    private FastImageScaler() {
        // private constructor ensures non-instantiability!
    }

    /**
     * Scales down a quadratic image to a given size. First halves the size with nearest neighbor interpolation while it is
     * larger than twice the target size, then scales to the target size with bilinear interpolation.
     * @param image is the original image.
     * @param targetSize is the desired edge length of the scaled image.
     * @return the scaled image.
     */
    public static Image scaleDown(Image image, int targetSize) {
        float size = (float) image.getWidth(null); // exact halves, as rounding too early changes the result!
        while (size / 2 > targetSize) {
            size /= 2;
        }
        Image halvedImage = scale(image, (int) size, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        return scale(halvedImage, targetSize, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
    }

    private static Image scale(Image image, int size, Object interpolation) {
        BufferedImage scaled = new BufferedImage(size, size, BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = scaled.createGraphics();
        graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, interpolation);
        graphics.drawImage(image, 0, 0, size, size, null);
        graphics.dispose();
        return scaled;
    }
}
