package carcassonne.view.main;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;

import java.awt.Component;
import java.awt.event.InputEvent;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.util.function.IntConsumer;

import javax.swing.JPanel;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Test class for the {@link MouseWheelZoomListener}.
 */
class MouseWheelZoomListenerTest {
    private final Component component = new JPanel();
    private final IntConsumer zoom = mock(IntConsumer.class);
    private final MouseWheelZoomListener listener = new MouseWheelZoomListener(zoom, component);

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

    private void scroll(double rotation) {
        listener.mouseWheelMoved(new MouseWheelEvent(component, MouseEvent.MOUSE_WHEEL, 0, InputEvent.CTRL_DOWN_MASK, 0, 0, 0, 0, 0, false,
                MouseWheelEvent.WHEEL_UNIT_SCROLL, 1, (int) rotation, rotation));
    }
}
