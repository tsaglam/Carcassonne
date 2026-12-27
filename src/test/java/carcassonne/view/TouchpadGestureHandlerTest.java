package carcassonne.view;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.lang.reflect.InvocationTargetException;

import javax.swing.SwingUtilities;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import carcassonne.view.main.MainView;
import carcassonne.view.main.ZoomMode;
import carcassonne.view.secondary.TileView;

/**
 * Test class for the {@link TouchpadGestureHandler}.
 */
class TouchpadGestureHandlerTest {
    private final MainView mainView = mock(MainView.class);
    private final TileView tileView = mock(TileView.class);
    private final TouchpadGestureHandler gestures = new TouchpadGestureHandler(mainView, tileView);

    @Test
    @DisplayName("Small pinch movements add up to one zoom step and the end of the gesture shows smooth images")
    void testPinching() throws InterruptedException, InvocationTargetException {
        when(mainView.getZoom()).thenReturn(100);
        SwingUtilities.invokeAndWait(() -> { // the zoom timer cannot interrupt this thread!
            // Less than a pixel:
            gestures.magnify(0.006);
            gestures.finishGesture();
            verify(mainView, never()).zoomAroundPointer(anyInt());
            verify(mainView, never()).updateToChangedZoomLevel(any());

            // Several movements that are more than two pixels together:
            gestures.magnify(0.006);
            gestures.magnify(0.012);
            gestures.magnify(0.003);
            gestures.finishGesture();
        });
        verify(mainView).zoomAroundPointer(2);
        verify(mainView).updateToChangedZoomLevel(ZoomMode.SMOOTH);
        verifyNoInteractions(tileView);
    }

    @Test
    @DisplayName("Rotating by a quarter turn rotates the tile only once")
    void testQuarterTurn() {
        rotate(90, 1);
        verify(tileView).rotateLeft();
        verify(tileView, never()).rotateRight();

        // Rotating further continues in the same direction:
        rotate(60, 1);
        verify(tileView, times(2)).rotateLeft();
        verify(tileView, never()).rotateRight();
    }

    @Test
    @DisplayName("A second twist after a short pause rotates the tile again")
    void testQuickTwists() throws InterruptedException, InvocationTargetException {
        SwingUtilities.invokeAndWait(() -> rotate(50, 1));
        Thread.sleep(350); // shorter than the end of a gesture!
        SwingUtilities.invokeAndWait(() -> rotate(50, 1)); // waits for the timer of the pause!
        verify(tileView, times(2)).rotateLeft();
    }

    @Test
    @DisplayName("Small rotations do not rotate the tile, not even over several gestures")
    void testSmallRotations() {
        for (int gesture = 0; gesture < 3; gesture++) {
            rotate(40, -1);
            gestures.finishGesture();
        }
        verify(tileView, never()).rotateRight();
        verifyNoInteractions(mainView);
    }

    @Test
    @DisplayName("Twisting does not zoom until the gesture ends")
    void testTwistingWithoutZooming() throws InterruptedException, InvocationTargetException {
        when(mainView.getZoom()).thenReturn(100);
        SwingUtilities.invokeAndWait(() -> { // the timers cannot interrupt this thread!
            rotate(11, 1);
            gestures.magnify(-0.05);
            gestures.finishGesture();
            verify(mainView, never()).zoomAroundPointer(anyInt());

            // Pinching is possible again with the next gesture:
            gestures.magnify(-0.05);
            gestures.finishGesture();
        });
        verify(mainView).zoomAroundPointer(-5);
    }

    private void rotate(int steps, double degreesPerStep) {
        for (int step = 0; step < steps; step++) {
            gestures.rotate(degreesPerStep);
        }
    }
}
