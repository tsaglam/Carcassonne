package carcassonne.view.util;

import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;

import javax.swing.SwingUtilities;

/**
 * Utility interface that allows declaring functional mouse click listeners. By providing default methods for the other
 * method signatures defined by {@link MouseListener}, this becomes a functional interface. This interface can be used
 * like this: <code>addMouseListener((MouseClickListener)(e)->doSomething())</code>. A click is a left mouse button
 * release over the component, so pressing and dragging away before releasing cancels it. It does not rely on the Swing
 * click, because Swing drops the click when the mouse moves between press and release.
 * @author Timur Saglam
 */
public interface MouseClickListener extends MouseListener {

    /**
     * Processes a click on the component.
     * @param event is the <code>MouseEvent</code> of the release.
     */
    void clicked(MouseEvent event);

    @Override
    default void mouseReleased(MouseEvent event) {
        if (SwingUtilities.isLeftMouseButton(event) && event.getComponent().contains(event.getPoint())) {
            clicked(event);
        }
    }

    @Override
    default void mousePressed(MouseEvent event) {
        // do nothing as only clicks are listened to.
    }

    @Override
    default void mouseClicked(MouseEvent event) {
        // do nothing as only clicks are listened to.
    }

    @Override
    default void mouseEntered(MouseEvent event) {
        // do nothing as only clicks are listened to.
    }

    @Override
    default void mouseExited(MouseEvent event) {
        // do nothing as only clicks are listened to.
    }
}
