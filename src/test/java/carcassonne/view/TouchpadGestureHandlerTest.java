package carcassonne.view;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.lang.reflect.InvocationTargetException;

import javax.swing.SwingUtilities;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import carcassonne.view.main.MainView;
import carcassonne.view.secondary.TileView;

/**
 * Test class for the {@link TouchpadGestureHandler}.
 */
class TouchpadGestureHandlerTest {
    private final MainView mainView = mock(MainView.class);
    private final TileView tileView = mock(TileView.class);
    private final TouchpadGestureHandler gestures = new TouchpadGestureHandler(mainView, tileView);

    @Test
    @DisplayName("Twisting does not zoom until the gesture ends")
    void testTwistingWithoutZooming() throws InterruptedException, InvocationTargetException {
        when(mainView.getZoom()).thenReturn(100);
        SwingUtilities.invokeAndWait(() -> { // the timers cannot interrupt this thread!
            gestures.rotate(11);
            gestures.magnify(-0.05);
            gestures.finishGesture();
            verify(mainView, never()).zoomAroundPointer(anyInt());

            // Pinching is possible again with the next gesture:
            gestures.magnify(-0.05);
            gestures.finishGesture();
        });
        verify(mainView).zoomAroundPointer(-5);
    }
}
