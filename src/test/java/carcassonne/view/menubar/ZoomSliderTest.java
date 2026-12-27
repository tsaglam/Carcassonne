package carcassonne.view.menubar;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import carcassonne.view.main.MainView;
import carcassonne.view.main.ZoomMode;
import carcassonne.view.util.ZoomConfig;

/**
 * Test class for the {@link ZoomSlider} and its {@link ZoomSliderListener}.
 */
class ZoomSliderTest {
    private static final int INITIAL_LEVEL = ZoomConfig.DEFAULT_LEVEL.pixels();
    private static final int DRAGGED_LEVEL = INITIAL_LEVEL + ZoomConfig.STEP_SMALL.pixels();

    @Test
    @DisplayName("Only moving the slider away from the current zoom level updates the zoom")
    void testMovingSlider() {
        MainView mainView = mock(MainView.class);
        when(mainView.getZoom()).thenReturn(INITIAL_LEVEL);
        ZoomSlider slider = new ZoomSlider(mainView);

        slider.setValue(DRAGGED_LEVEL);
        verify(mainView).setZoom(DRAGGED_LEVEL, ZoomMode.FAST);

        slider.setValue(INITIAL_LEVEL); // the main view does this after zooming with keys or the mouse wheel!
        verify(mainView, never()).setZoom(INITIAL_LEVEL, ZoomMode.FAST);
    }
}
