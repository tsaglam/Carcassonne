package carcassonne.settings;

import java.awt.Color;

/**
 * Supplies the color scheme for a specific color.
 * @author Timur Saglam
 */
public class PlayerColor extends Color {
    private static final long serialVersionUID = 7146171711123557361L;
    private static final int HUE = 0;
    private static final int SATURATION = 1;
    private static final int BRIGHTNESS = 2;
    private static final float BRIGHTEN_FACTOR = 0.75f;
    private static final float DESATURATION_FACTOR = 0.6f;
    private static final float TEXT_DARKEN_FACTOR = 0.8f;

    /** The default color of the first player. */
    public static final PlayerColor BLUE = new PlayerColor(12, 84, 160);
    /** The default color of the second player. */
    public static final PlayerColor RED = new PlayerColor(151, 37, 39);
    /** The default color of the third player. */
    public static final PlayerColor GREEN = new PlayerColor(53, 108, 56);
    /** The default color of the fourth player. */
    public static final PlayerColor ORANGE = new PlayerColor(165, 85, 6);
    /** The default color of the fifth player. */
    public static final PlayerColor PURPLE = new PlayerColor(112, 48, 108);

    /**
     * Creates a new player color with RGB values between 0 and 255.
     * @see Color#Color(int, int, int)
     */
    public PlayerColor(int red, int green, int blue) {
        super(red, green, blue);
    }

    /**
     * Creates a new player color based on an existing {@link Color}.
     * @param color is the existing {@link Color}.
     */
    public PlayerColor(Color color) {
        this(color.getRed(), color.getGreen(), color.getBlue());
    }

    /**
     * Returns the lighter and desaturated version of the player color.
     * @return the light {@link Color}.
     */
    public Color lightColor() {
        float[] hsb = Color.RGBtoHSB(getRed(), getGreen(), getBlue(), null);
        hsb[SATURATION] *= DESATURATION_FACTOR; // reduce saturation
        hsb[BRIGHTNESS] = 1 - (1 - hsb[BRIGHTNESS]) * BRIGHTEN_FACTOR; // increase brightness
        return new Color(Color.HSBtoRGB(hsb[HUE], hsb[SATURATION], hsb[BRIGHTNESS])); // convert to RGB color
    }

    /**
     * Returns the darker, no-alpha version of the player color, which stays readable as text on light backgrounds.
     * @return the text {@link Color}.
     */
    public Color textColor() {
        float[] hsb = Color.RGBtoHSB(getRed(), getGreen(), getBlue(), null);
        hsb[BRIGHTNESS] *= TEXT_DARKEN_FACTOR; // darken for readable text
        return new Color(Color.HSBtoRGB(hsb[HUE], hsb[SATURATION], hsb[BRIGHTNESS])); // convert to RGB color
    }
}
