package carcassonne.view.main;

import java.awt.Component;
import java.awt.Rectangle;
import java.util.function.IntConsumer;
import java.util.stream.Stream;

import javax.swing.JLayeredPane;
import javax.swing.JScrollPane;
import javax.swing.OverlayLayout;

/**
 * {@link JScrollPane} that depicts the layers of a {@link JLayeredPane}. It is just a scroll pane that manages its own
 * layered pane.
 * @author Timur Saglam
 */
public class LayeredScrollPane extends JScrollPane {
    private static final long serialVersionUID = 7863596860273426396L;
    private static final int SCROLL_SPEED = 15;
    private final JLayeredPane layeredPane;

    /**
     * Creates a layered scroll pane and centers it for a certain grid size.
     */
    public LayeredScrollPane() {
        layeredPane = new JLayeredPane();
        layeredPane.setLayout(new OverlayLayout(layeredPane));
        setViewportView(layeredPane);
        getVerticalScrollBar().setUnitIncrement(SCROLL_SPEED);
        getHorizontalScrollBar().setUnitIncrement(SCROLL_SPEED);
    }

    /**
     * Adds any number of components as layers in the given order.
     * @param components the components to add as layers.
     */
    public void addLayers(Component... components) {
        for (int i = 0; i < components.length; i++) {
            layeredPane.add(components[i], i);
        }
    }

    /**
     * Adds a zoom listener that listens to the mouse wheel and then calls a zoom function.
     * @param zoom is the function to zoom by a number of pixels, which is negative for zooming out.
     */
    public void addZoomListener(IntConsumer zoom) {
        layeredPane.addMouseWheelListener(new MouseWheelZoomListener(zoom, layeredPane.getParent()));
    }

    /**
     * Removes any number of layers if they are part of this scroll pane.
     * @param components are the components and therefore layers to remove.
     */
    public void removeLayers(Component... components) {
        Stream.of(components).forEach(layeredPane::remove);
    }

    /**
     * Repaint the layered pane and its layers.
     */
    public void repaintLayers() {
        layeredPane.repaint();
    }

    /**
     * Centers the scroll pane view to show the center of the grid. Since this method revalidates the viewport it can be
     * expensive if the scroll pane contains complex content (e.g. a very large grid).
     */
    public void validateAndCenter() { // TODO (HIGH) [ZOOMING] zoom based on view center and not grid center?
        validate(); // IMPORTANT: required to allow proper centering
        centerScrollBars(getHorizontalScrollBar().getMaximum(), getVerticalScrollBar().getMaximum());
    }

    /**
     * Centers the scroll bars by using the grid dimensions.
     * @param width is the width of the tile grid in pixels.
     * @param height is the height of the tile grid in pixels.
     */
    private void centerScrollBars(int width, int height) {
        Rectangle view = getViewport().getViewRect();
        getHorizontalScrollBar().setValue(Math.max(0, (width - view.width) / 2));
        getVerticalScrollBar().setValue(Math.max(0, (height - view.height) / 2));
    }
}
