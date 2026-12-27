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
    private static final int UNIT_INCREMENT = 15;
    private static final int INITIAL_POSITION = 500;
    private final JScrollPane scrollPane = new JScrollPane();
    private final JScrollBar horizontal = prepare(scrollPane.getHorizontalScrollBar());
    private final JScrollBar vertical = prepare(scrollPane.getVerticalScrollBar());
    private final IntConsumer zoom = mock(IntConsumer.class);
    private final MouseWheelZoomListener listener = new MouseWheelZoomListener(zoom, scrollPane);
    private long time;

    @Test
    @DisplayName("Small movements add up and fast movements zoom only once")
    void testZoomingWithDifferentSpeeds() {
        // Small movements:
        scroll(-0.25, 0, InputEvent.CTRL_DOWN_MASK);
        verifyNoInteractions(zoom);
        scroll(-0.25, 0, InputEvent.CTRL_DOWN_MASK);
        verify(zoom).accept(1);

        // Fast movement in the other direction:
        scroll(10, 10, InputEvent.CTRL_DOWN_MASK);
        verify(zoom).accept(-29);
        verifyNoMoreInteractions(zoom);
    }

    @Test
    @DisplayName("Touchpads scroll by the exact distance and keep the fractions of both directions")
    void testTouchpadScrolling() {
        // Movements of 1.5 pixels, where some events contain a whole step:
        for (int movement = 1; movement <= 20; movement++) {
            scroll(0.1, movement % 10 == 0 ? 1 : 0, 0);
            scroll(-0.1, 0, InputEvent.SHIFT_DOWN_MASK);
        }
        assertEquals(INITIAL_POSITION + 30, vertical.getValue(), "Vertical distance should be exact!");
        assertEquals(INITIAL_POSITION - 30, horizontal.getValue(), "Horizontal distance should be exact!");
    }

    @Test
    @DisplayName("Mouse wheels scroll by whole steps, also after using the touchpad")
    void testMouseWheelScrolling() {
        // Slow movements are reported as fractions, but always with a whole step:
        scroll(0.1, 1, 0);
        assertEquals(INITIAL_POSITION + UNIT_INCREMENT, vertical.getValue(), "Mouse wheel should scroll by a whole step!");
        scroll(-0.1, -1, InputEvent.SHIFT_DOWN_MASK);
        assertEquals(INITIAL_POSITION - UNIT_INCREMENT, horizontal.getValue(), "Mouse wheel should scroll by a whole step!");

        // Back to the mouse wheel after a pause:
        scroll(-0.2, 0, 0);
        int position = vertical.getValue();
        time += 1000;
        scroll(0.1, 1, 0);
        assertEquals(position + UNIT_INCREMENT, vertical.getValue(), "Mouse wheel should scroll by a whole step after a pause!");
    }

    private void scroll(double preciseRotation, int rotation, int modifiers) {
        time++;
        listener.mouseWheelMoved(new MouseWheelEvent(scrollPane, MouseEvent.MOUSE_WHEEL, time, modifiers, 0, 0, 0, 0, 0, false,
                MouseWheelEvent.WHEEL_UNIT_SCROLL, 1, rotation, preciseRotation));
    }

    private static JScrollBar prepare(JScrollBar scrollBar) {
        scrollBar.setUnitIncrement(UNIT_INCREMENT);
        scrollBar.setValues(INITIAL_POSITION, 10, 0, 1000);
        return scrollBar;
    }
}
