package carcassonne.view.util;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.concurrent.TimeUnit;

import javax.swing.Icon;
import javax.swing.JLabel;
import javax.swing.Timer;

/**
 * Label that can be tilted for a moment and then glides back.
 * @author Timur Saglam
 */
public class TiltingLabel extends JLabel {
    private static final long serialVersionUID = 2784610953317450826L;

    private static final int FRAME_INTERVAL_IN_MILLISECONDS = 8;
    private static final int GLIDE_DURATION_IN_MILLISECONDS = 200;
    private static final int GLIDE_DELAY_IN_MILLISECONDS = GLIDE_DURATION_IN_MILLISECONDS; // a shorter delay would restart a running glide!

    private final Timer glideTimer;
    private final Timer glideDelay;
    private transient Icon backdrop;
    private double tilt;
    private double glideAngle;
    private double initialGlideAngle;
    private long glideStart;

    /**
     * Creates the label.
     * @param icon is the icon to show.
     */
    public TiltingLabel(Icon icon) {
        super(icon);
        glideTimer = new Timer(FRAME_INTERVAL_IN_MILLISECONDS, _ -> glide());
        glideTimer.setInitialDelay(0);

        glideDelay = new Timer(GLIDE_DELAY_IN_MILLISECONDS, _ -> glideFrom(0));
        glideDelay.setRepeats(false);
    }

    /**
     * Sets the icon that is visible behind the corners of the tilted label.
     * @param backdrop is the icon.
     */
    public void setBackdrop(Icon backdrop) {
        this.backdrop = backdrop;
    }

    /**
     * Returns to the upright position without gliding.
     */
    public void straighten() {
        glideTimer.stop();
        glideDelay.stop();
        glideAngle = 0;
        tilt = 0;
        repaint();
    }

    /**
     * Tilts the label until there are no further calls for a moment. The angle is added to the one of a running glide.
     * @param degrees is the angle, which is positive for tilting to the left.
     */
    public void tilt(double degrees) {
        tilt = degrees;
        glideDelay.restart();
        repaint();
    }

    /**
     * Glides back to the upright position. The given angle is added to the current one.
     * @param degrees is the angle to start from, which is positive for the left.
     */
    public void glideFrom(double degrees) {
        glideAngle += tilt + degrees;
        tilt = 0;
        initialGlideAngle = glideAngle;
        glideStart = System.nanoTime();
        glideTimer.restart();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D tilted = (Graphics2D) graphics.create();
        if (tilt + glideAngle != 0) {
            if (backdrop != null) {
                backdrop.paintIcon(this, graphics, 0, 0);
            }
            double angle = -Math.toRadians(tilt + glideAngle);
            double scale = 1 / (Math.abs(Math.cos(angle)) + Math.abs(Math.sin(angle))); // keeps the corners visible!
            tilted.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            tilted.translate(getWidth() / 2.0, getHeight() / 2.0);
            tilted.rotate(angle);
            tilted.scale(scale, scale);
            tilted.translate(-getWidth() / 2.0, -getHeight() / 2.0);
        }
        super.paintComponent(tilted);
        tilted.dispose();
    }

    private void glide() {
        double progress = Math.min(1, TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - glideStart) / (double) GLIDE_DURATION_IN_MILLISECONDS);
        glideAngle = initialGlideAngle * (1 - progress) * (1 - progress); // starts fast and ends slowly
        if (progress == 1) {
            glideTimer.stop();
        }
        repaint();
    }
}
