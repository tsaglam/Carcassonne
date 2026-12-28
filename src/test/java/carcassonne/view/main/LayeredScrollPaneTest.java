package carcassonne.view.main;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

import java.awt.Dimension;
import java.awt.GraphicsEnvironment;
import java.awt.Point;
import java.lang.reflect.InvocationTargetException;

import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Test class for the {@link LayeredScrollPane}.
 */
class LayeredScrollPaneTest {
    private static final Point POINTER = new Point(310, 170);
    private final JPanel layer = new JPanel();
    private final LayeredScrollPane scrollPane = new LayeredScrollPane();

    @Test
    @DisplayName("The point under the pointer stays there after many zoom steps")
    void testPointStaysUnderPointer() throws InterruptedException, InvocationTargetException {
        assumeFalse(GraphicsEnvironment.isHeadless(), "Requires headful AWT to run.");
        SwingUtilities.invokeAndWait(() -> {
            resizeLayer(100);
            scrollPane.addLayers(layer);
            scrollPane.setSize(1000, 700);
            scrollPane.addNotify(); // allows a layout without a window!
            scrollPane.validateAndCenter();
            Point start = scrollPane.getViewport().getViewPosition();
            for (int level = 101; level <= 200; level++) {
                scrollPane.anchorView(POINTER);
                resizeLayer(level);
                scrollPane.validate();
                scrollPane.restoreAnchoredView(level / (level - 1.0));
            }
            Point end = scrollPane.getViewport().getViewPosition();
            assertEquals(2.0 * (start.x + POINTER.x), end.x + POINTER.x, 1, "Horizontal position should stay under the pointer!");
            assertEquals(2.0 * (start.y + POINTER.y), end.y + POINTER.y, 1, "Vertical position should stay under the pointer!");
        });
    }

    private void resizeLayer(int level) {
        layer.setPreferredSize(new Dimension(40 * level, 40 * level));
        layer.revalidate();
    }
}
