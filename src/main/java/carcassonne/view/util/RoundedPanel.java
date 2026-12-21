package carcassonne.view.util;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.JPanel;

/**
 * Panel that paints its background as a rectangle with rounded corners.
 * @author Timur Saglam
 */
public class RoundedPanel extends JPanel {
    private static final long serialVersionUID = 4102753826410573092L;
    private static final int CORNER_DIAMETER = 14;

    /**
     * The default background color of a rounded panel.
     */
    public static final Color DEFAULT_BACKGROUND = new Color(238, 238, 238);

    /**
     * Creates a rounded panel with the default background, which is not opaque so that its corners show the background
     * behind it.
     */
    public RoundedPanel() {
        setOpaque(false);
        setBackground(DEFAULT_BACKGROUND);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D graphics2D = (Graphics2D) graphics.create();
        graphics2D.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        graphics2D.setColor(getBackground());
        graphics2D.fillRoundRect(0, 0, getWidth(), getHeight(), CORNER_DIAMETER, CORNER_DIAMETER);
        graphics2D.dispose();
    }
}
