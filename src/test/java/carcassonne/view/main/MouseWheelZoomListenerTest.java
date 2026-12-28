package carcassonne.view.main;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;

import java.awt.event.InputEvent;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.util.function.IntConsumer;

import javax.swing.JScrollBar;
import javax.swing.JScrollPane;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Test class for the {@link MouseWheelZoomListener}.
 */
class MouseWheelZoomListenerTest {
    private final JScrollPane scrollPane = new JScrollPane();
    private final IntConsumer zoom = mock(IntConsumer.class);
    private final MouseWheelZoomListener listener = new MouseWheelZoomListener(zoom, scrollPane);

    @Test
    @DisplayName("Small movements add up and fast movements zoom only once")
    void testZoomingWithDifferentSpeeds() {
        // Small movements:
        scroll(-0.25);
        verifyNoInteractions(zoom);
        scroll(-0.25);
        verify(zoom).accept(1);

        // Fast movement in the other direction:
        scroll(10);
        verify(zoom).accept(-29);
        verifyNoMoreInteractions(zoom);
    }

    @Test
    @DisplayName("Mouse wheels scroll by whole steps and touchpads by the exact distance")
    void testScrolling() {
        JScrollBar scrollBar = scrollPane.getVerticalScrollBar();
        scrollBar.setUnitIncrement(15);
        scrollBar.setValues(500, 10, 0, 1000);
        scroll(0.1, 1, 0);
        assertEquals(515, scrollBar.getValue(), "Mouse wheel should scroll by a whole step!");
        for (int movement = 0; movement < 20; movement++) {
            scroll(0.1, 0, 0);
        }
        scroll(2, 1, 0); // whole step in the same movement
        assertEquals(575, scrollBar.getValue(), "Touchpad should scroll by the exact distance!");
    }

    private void scroll(double rotation) {
        scroll(rotation, (int) rotation, InputEvent.CTRL_DOWN_MASK);
    }

    private void scroll(double preciseRotation, int rotation, int modifiers) {
        listener.mouseWheelMoved(new MouseWheelEvent(scrollPane, MouseEvent.MOUSE_WHEEL, 0, modifiers, 0, 0, 0, 0, 0, false,
                MouseWheelEvent.WHEEL_UNIT_SCROLL, 1, rotation, preciseRotation));
    }
}
