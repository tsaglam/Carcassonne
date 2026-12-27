package carcassonne.view;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.after;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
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
    @DisplayName("A quarter turn rotates the tile only once, but a second twist after a short pause rotates it again")
    void testTwisting() throws InterruptedException, InvocationTargetException {
        SwingUtilities.invokeAndWait(() -> rotate(90));
        verify(tileView, after(350)).rotateLeft(); // shorter than the end of a gesture!
        SwingUtilities.invokeAndWait(() -> rotate(41)); // waits for the timer of the pause!
        verify(tileView, times(2)).rotateLeft();
    }

    @Test
    @DisplayName("Twisting does not zoom until the gesture ends")
    void testTwistingWithoutZooming() throws InterruptedException, InvocationTargetException {
        when(mainView.getZoom()).thenReturn(100);
        SwingUtilities.invokeAndWait(() -> { // the timers cannot interrupt this thread!
            rotate(11);
            gestures.magnify(-0.05);
            gestures.finishGesture();
            verify(mainView, never()).zoomAroundPointer(anyInt());

            // Pinching is possible again with the next gesture:
            gestures.magnify(-0.05);
            gestures.finishGesture();
        });
        verify(mainView).zoomAroundPointer(-5);
    }

    private void rotate(int degrees) {
        for (int degree = 0; degree < degrees; degree++) {
            gestures.rotate(1);
        }
    }
}
