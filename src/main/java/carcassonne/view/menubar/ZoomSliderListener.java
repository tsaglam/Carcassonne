package carcassonne.view.menubar;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.JSlider;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

import carcassonne.view.main.MainView;
import carcassonne.view.main.ZoomMode;

/**
 * Event and mouse listener for the zoom slider. Zooms with previews while dragging and smoothly on release.
 * @author Timur Saglam
 */
public class ZoomSliderListener extends MouseAdapter implements ChangeListener {
    private final MainView mainView;
    private final JSlider slider;

    /**
     * Creates the listener.
     * @param mainView is the main user interface, needed for zooming.
     * @param slider is the slider, needed for the values.
     */
    public ZoomSliderListener(MainView mainView, JSlider slider) {
        this.mainView = mainView;
        this.slider = slider;
    }

    @Override
    public void mouseReleased(MouseEvent event) {
        mainView.setZoom(slider.getValue(), ZoomMode.SMOOTH);
    }

    @Override
    public void stateChanged(ChangeEvent event) {
        if (slider.getValue() != mainView.getZoom()) { // equal when the main view moves the slider!
            mainView.setZoom(slider.getValue(), ZoomMode.FAST);
        }
    }
}
