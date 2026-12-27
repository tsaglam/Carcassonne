package carcassonne.view.main;

import java.awt.Component;
import java.awt.event.MouseWheelEvent;
import java.awt.event.MouseWheelListener;
import java.util.function.IntConsumer;

/**
 * Extended {@link MouseWheelListener} that calls a zoom function on a mouse wheel event with CTRL or META pressed. All
 * other events are delegated to a dedicated parent component.
 * @author Timur Saglam
 */
public class MouseWheelZoomListener implements MouseWheelListener {
    private static final int PIXELS_PER_SCROLL_UNIT = 3;
    private final IntConsumer zoom;
    private final Component parent;
    private double scrollProgress;

    /**
     * Creates the listener.
     * @param zoom is the function to zoom by a number of pixels, which is negative for zooming out.
     * @param parent is the dedicated parent component where non-zoom events are delegated to.
     */
    public MouseWheelZoomListener(IntConsumer zoom, Component parent) {
        this.zoom = zoom;
        this.parent = parent;
    }

    @Override
    public void mouseWheelMoved(MouseWheelEvent event) { // TODO (HIGH) [PERFORMANCE] block here if busy
        if (event.isControlDown() || event.isMetaDown()) {
            // works for touchpads and mouse wheels, scrolling up zooms in!
            scrollProgress -= event.getPreciseWheelRotation() * event.getScrollAmount() * PIXELS_PER_SCROLL_UNIT;
            int pixels = (int) scrollProgress;
            if (pixels != 0) {
                zoom.accept(pixels);
                scrollProgress -= pixels;
            }
        } else {
            parent.dispatchEvent(event); // delegate event to parent to prevent normal scroll actions.
        }
    }
}
