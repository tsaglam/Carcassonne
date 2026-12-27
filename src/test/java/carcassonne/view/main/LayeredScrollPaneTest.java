package carcassonne.view.main;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

import java.awt.Dimension;
import java.awt.GraphicsEnvironment;
import java.awt.Point;
import java.lang.reflect.InvocationTargetException;

import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import carcassonne.view.util.ZoomConfig;

/**
 * Tests how the {@link LayeredScrollPane} moves its view when the size of its layers changes.
 */
class LayeredScrollPaneTest {
    private static final int GRID_SIZE = 40;
    private static final int VIEW_WIDTH = 1000;
    private static final int VIEW_HEIGHT = 700;
    private static final Point POINTER = new Point(310, 170);
    private final JPanel layer = new JPanel();
    private final LayeredScrollPane scrollPane = new LayeredScrollPane();
    private int zoomLevel;

    @BeforeAll
    static void requireHeadfulAwt() {
        assumeFalse(GraphicsEnvironment.isHeadless(), "Requires headful AWT to run.");
    }

    @Test
    @DisplayName("The spot under the pointer stays there at every zoom level")
    void testSpotStaysUnderPointer() throws InterruptedException, InvocationTargetException {
        SwingUtilities.invokeAndWait(() -> {
            showCentered(ZoomConfig.DEFAULT_LEVEL.pixels());
            double expectedX = getSpotX(POINTER.x);
            double expectedY = getSpotY(POINTER.y);
            for (int level = zoomLevel; level <= ZoomConfig.MAX_LEVEL.pixels(); level++) {
                zoom(level, POINTER);
                assertEquals(expectedX, getSpotX(POINTER.x), 1.0 / level, "Spot should stay under the pointer at level " + level + "!");
                assertEquals(expectedY, getSpotY(POINTER.y), 1.0 / level, "Spot should stay under the pointer at level " + level + "!");
            }
        });
    }

    @Test
    @DisplayName("Without a pointer the center of the view stays in place")
    void testCenterStaysInPlace() throws InterruptedException, InvocationTargetException {
        SwingUtilities.invokeAndWait(() -> {
            showCentered(ZoomConfig.DEFAULT_LEVEL.pixels());
            scrollPane.getHorizontalScrollBar().setValue(1234);
            int center = scrollPane.getViewport().getWidth() / 2;
            double expectedX = getSpotX(center);
            zoom(ZoomConfig.MAX_LEVEL.pixels(), null);
            assertEquals(expectedX, getSpotX(center), 1.0 / zoomLevel, "Center of the view should stay in place!");
        });
    }

    @Test
    @DisplayName("Centering forgets the position from before")
    void testCenteringAfterZoomingOut() throws InterruptedException, InvocationTargetException {
        SwingUtilities.invokeAndWait(() -> {
            showCentered(ZoomConfig.DEFAULT_LEVEL.pixels());
            Point center = scrollPane.getViewport().getViewPosition();
            scrollPane.getHorizontalScrollBar().setValue(600);
            zoom(ZoomConfig.MIN_LEVEL.pixels(), null); // smaller than the view, so centering does not move it!
            scrollPane.validateAndCenter();
            zoom(ZoomConfig.DEFAULT_LEVEL.pixels(), null);
            assertEquals(center.x, scrollPane.getViewport().getViewPosition().x, 10, "View should be centered!");
        });
    }

    @Test
    @DisplayName("Zooming through all levels and back ends at the same position")
    void testZoomingBackAndForth() throws InterruptedException, InvocationTargetException {
        SwingUtilities.invokeAndWait(() -> {
            for (Point anchor : new Point[] {POINTER, null}) {
                showCentered(ZoomConfig.DEFAULT_LEVEL.pixels());
                scrollPane.getHorizontalScrollBar().setValue(1234);
                Point position = scrollPane.getViewport().getViewPosition();
                for (int level = zoomLevel; level >= ZoomConfig.MIN_LEVEL.pixels(); level--) {
                    zoom(level, anchor); // the smallest levels are smaller than the view!
                }
                for (int level = zoomLevel; level <= ZoomConfig.DEFAULT_LEVEL.pixels(); level++) {
                    zoom(level, anchor);
                }
                assertEquals(position, scrollPane.getViewport().getViewPosition(), "View should be back at its position!");
            }
        });
    }

    @Test
    @DisplayName("Scrolling between two zoom steps is respected")
    void testScrollingBetweenZoomSteps() throws InterruptedException, InvocationTargetException {
        SwingUtilities.invokeAndWait(() -> {
            showCentered(ZoomConfig.DEFAULT_LEVEL.pixels());
            zoom(zoomLevel + 1, POINTER);
            scrollPane.getHorizontalScrollBar().setValue(500);
            double expectedX = getSpotX(POINTER.x);
            zoom(zoomLevel + 1, POINTER);
            assertEquals(expectedX, getSpotX(POINTER.x), 1.0 / zoomLevel, "Spot under the pointer after scrolling should stay there!");
        });
    }

    private void showCentered(int level) {
        resizeLayer(level);
        scrollPane.addLayers(layer);
        scrollPane.setSize(VIEW_WIDTH, VIEW_HEIGHT);
        scrollPane.addNotify(); // allows a layout without a window!
        scrollPane.validateAndCenter();
    }

    private void zoom(int level, Point anchor) {
        double factor = (double) level / zoomLevel;
        scrollPane.anchorView(anchor);
        resizeLayer(level);
        scrollPane.validate();
        scrollPane.restoreAnchoredView(factor);
    }

    private void resizeLayer(int level) {
        zoomLevel = level;
        layer.setPreferredSize(new Dimension(GRID_SIZE * level, GRID_SIZE * level));
        layer.revalidate();
    }

    private double getSpotX(int x) {
        return (double) (scrollPane.getViewport().getViewPosition().x + x) / zoomLevel;
    }

    private double getSpotY(int y) {
        return (double) (scrollPane.getViewport().getViewPosition().y + y) / zoomLevel;
    }
}
