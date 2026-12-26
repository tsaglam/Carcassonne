package carcassonne.view.menubar;

import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.mock;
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
    @DisplayName("Moving the slider back after zooming with the mouse wheel updates the zoom")
    void testMovingBackAfterMouseWheel() {
        MainView mainView = mock(MainView.class);
        when(mainView.getZoom()).thenReturn(INITIAL_LEVEL);
        ZoomSlider slider = new ZoomSlider(mainView);
        slider.setValue(DRAGGED_LEVEL);
        slider.setValueSneakily(INITIAL_LEVEL); // the main view does this for the mouse wheel!
        clearInvocations(mainView);

        slider.setValue(DRAGGED_LEVEL);
        verify(mainView).setZoom(DRAGGED_LEVEL, ZoomMode.FAST);
    }
}
