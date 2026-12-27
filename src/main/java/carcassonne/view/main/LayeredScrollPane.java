package carcassonne.view.main;

import java.awt.Component;
import java.awt.Point;
import java.awt.Rectangle;
import java.util.Objects;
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
    private Point anchor;
    private Rectangle anchoredView;
    private double anchorOffsetX;
    private double anchorOffsetY;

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
    public void validateAndCenter() {
        validate(); // IMPORTANT: required to allow proper centering
        centerScrollBars(getHorizontalScrollBar().getMaximum(), getVerticalScrollBar().getMaximum());
        anchoredView = null; // forgets the remembered spot!
    }

    /**
     * Remembers which spot of the grid is at a certain position of the visible area. Has to be called before the layers
     * change their size. While neither the position nor the view changes, the remembered spot is kept, as calculating it
     * again would add a rounding error for every zoom step.
     * @param position is the position in the visible area, or null for its center.
     */
    public void anchorView(Point position) {
        Rectangle view = getViewport().getViewRect();
        if (!Objects.equals(position, anchor) || !view.equals(anchoredView)) {
            anchor = position;
            // relative to the grid center, as grids smaller than the visible area are centered in the layered pane!
            anchorOffsetX = view.x + getAnchorX() - layeredPane.getWidth() / 2.0;
            anchorOffsetY = view.y + getAnchorY() - layeredPane.getHeight() / 2.0;
        }
    }

    /**
     * Scrolls the remembered spot of the grid back to its position in the visible area. Has to be called after the layers
     * changed their size and were validated.
     * @param factor is the factor by which the size of the layers changed.
     */
    public void restoreAnchoredView(double factor) {
        anchorOffsetX *= factor;
        anchorOffsetY *= factor;
        getHorizontalScrollBar().setValue((int) Math.round(layeredPane.getWidth() / 2.0 + anchorOffsetX - getAnchorX()));
        getVerticalScrollBar().setValue((int) Math.round(layeredPane.getHeight() / 2.0 + anchorOffsetY - getAnchorY()));
        anchoredView = getViewport().getViewRect();
    }

    private double getAnchorX() {
        return anchor == null ? getViewport().getWidth() / 2.0 : anchor.x;
    }

    private double getAnchorY() {
        return anchor == null ? getViewport().getHeight() / 2.0 : anchor.y;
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
