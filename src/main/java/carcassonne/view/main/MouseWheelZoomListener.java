package carcassonne.view.main;

import java.awt.event.MouseWheelEvent;
import java.awt.event.MouseWheelListener;
import java.util.function.IntConsumer;

import javax.swing.JScrollBar;
import javax.swing.JScrollPane;

/**
 * Extended {@link MouseWheelListener} that calls a zoom function on a mouse wheel event with CTRL or META pressed.
 * Without these keys, touchpads scroll by the exact distance, and the events of normal mouse wheels are delegated to
 * the scroll pane.
 * @author Timur Saglam
 */
public class MouseWheelZoomListener implements MouseWheelListener {
    private static final int PIXELS_PER_SCROLL_UNIT = 3;
    private static final int TOUCHPAD_PAUSE_IN_MILLISECONDS = 500;
    private final IntConsumer zoom;
    private final JScrollPane scrollPane;
    private double scrollProgress;
    private double horizontalRemainder;
    private double verticalRemainder;
    private boolean touchpad;
    private long lastScrollTime;

    /**
     * Creates the listener.
     * @param zoom is the function to zoom by a number of pixels, which is negative for zooming out.
     * @param scrollPane is the scroll pane that is scrolled by all other events.
     */
    public MouseWheelZoomListener(IntConsumer zoom, JScrollPane scrollPane) {
        this.zoom = zoom;
        this.scrollPane = scrollPane;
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
        } else if (isFromTouchpad(event)) {
            scrollPrecisely(event);
        } else {
            scrollPane.dispatchEvent(event);
        }
    }

    /**
     * Checks whether an event belongs to a touchpad movement. Only touchpads report movements that are too small for a
     * whole step, while normal mouse wheels always report at least one. Later events of the same movement can contain whole
     * steps.
     */
    private boolean isFromTouchpad(MouseWheelEvent event) {
        if (event.getWhen() - lastScrollTime > TOUCHPAD_PAUSE_IN_MILLISECONDS) {
            touchpad = false;
            horizontalRemainder = 0;
            verticalRemainder = 0;
        }
        lastScrollTime = event.getWhen();
        touchpad |= event.getScrollType() == MouseWheelEvent.WHEEL_UNIT_SCROLL && event.getWheelRotation() == 0;
        return touchpad;
    }

    /**
     * Scrolls at the same speed as the scroll pane, but by single pixels. The remaining fraction is kept for the next
     * event.
     */
    private void scrollPrecisely(MouseWheelEvent event) {
        boolean horizontal = event.isShiftDown(); // also set by macOS for horizontal touchpad movements!
        JScrollBar scrollBar = horizontal ? scrollPane.getHorizontalScrollBar() : scrollPane.getVerticalScrollBar();
        double distance = event.getPreciseWheelRotation() * event.getScrollAmount() * scrollBar.getUnitIncrement();
        distance += horizontal ? horizontalRemainder : verticalRemainder;
        int pixels = (int) distance;
        if (horizontal) {
            horizontalRemainder = distance - pixels;
        } else {
            verticalRemainder = distance - pixels;
        }
        scrollBar.setValue(scrollBar.getValue() + pixels);
    }
}
