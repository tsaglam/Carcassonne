package carcassonne.view.util;

import java.awt.Color;

import carcassonne.settings.PlayerColor;

/**
 * Converts the toolkit-independent {@link PlayerColor} into Swing colors and holds the colors of the Swing user
 * interface.
 * @author Timur Saglam
 */
public final class SwingColors {
    /**
     * The background color of the grid.
     */
    public static final Color UI_COLOR = new Color(190, 190, 190);
    private static final int HUE = 0;
    private static final int SATURATION = 1;
    private static final int BRIGHTNESS = 2;
    private static final float BRIGHTEN_FACTOR = 0.75f;
    private static final float DESATURATION_FACTOR = 0.6f;

    private static final float TEXT_DARKEN_FACTOR = 0.8f;

    private SwingColors() {
        // private constructor ensures non-instantiability!
    }

    /**
     * Returns the Swing color of a player color.
     * @param color is the player color.
     * @return the opaque Swing color.
     */
    public static Color of(PlayerColor color) {
        return new Color(color.red(), color.green(), color.blue());
    }

    /**
     * Returns the player color of a Swing color, dropping its transparency.
     * @param color is the Swing color.
     * @return the player color.
     */
    public static PlayerColor toPlayerColor(Color color) {
        return new PlayerColor(color.getRed(), color.getGreen(), color.getBlue());
    }

    /**
     * Returns the lighter and desaturated version of a player color, used for backgrounds.
     * @param color is the player color.
     * @return the light Swing color.
     */
    public static Color light(PlayerColor color) {
        float[] hsb = Color.RGBtoHSB(color.red(), color.green(), color.blue(), null);
        hsb[SATURATION] *= DESATURATION_FACTOR; // reduce saturation
        hsb[BRIGHTNESS] = 1 - (1 - hsb[BRIGHTNESS]) * BRIGHTEN_FACTOR; // increase brightness
        return new Color(Color.HSBtoRGB(hsb[HUE], hsb[SATURATION], hsb[BRIGHTNESS])); // convert to RGB color
    }

    /**
     * Returns the darker version of a player color for text.
     * @param color is the player color.
     * @return the dark Swing color.
     */
    public static Color text(PlayerColor color) {
        float[] hsb = Color.RGBtoHSB(color.red(), color.green(), color.blue(), null);
        hsb[BRIGHTNESS] *= TEXT_DARKEN_FACTOR;
        return new Color(Color.HSBtoRGB(hsb[HUE], hsb[SATURATION], hsb[BRIGHTNESS]));
    }
}
