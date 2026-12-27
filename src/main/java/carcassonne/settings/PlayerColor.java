package carcassonne.settings;

/**
 * The color of a player as plain RGB values, independent of any user interface toolkit. User interfaces derive their
 * own shades from it, e.g. a lighter background color.
 * @param red is the red component between 0 and 255.
 * @param green is the green component between 0 and 255.
 * @param blue is the blue component between 0 and 255.
 * @author Timur Saglam
 */
public record PlayerColor(int red, int green, int blue) {
    private static final int MAXIMUM = 255;

    /**
     * Creates a player color and checks the component range.
     */
    public PlayerColor {
        if (isOutOfRange(red) || isOutOfRange(green) || isOutOfRange(blue)) {
            throw new IllegalArgumentException("Color components must be between 0 and 255: " + red + ", " + green + ", " + blue);
        }
    }

    private static boolean isOutOfRange(int component) {
        return component < 0 || component > MAXIMUM;
    }
}
