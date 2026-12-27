package carcassonne.view;

import java.awt.AWTEvent;
import java.awt.KeyboardFocusManager;
import java.awt.Toolkit;
import java.awt.Window;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JComponent;
import javax.swing.MenuSelectionManager;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

import carcassonne.view.main.MainView;
import carcassonne.view.main.ZoomMode;
import carcassonne.view.secondary.TileView;

/**
 * Handles touchpad gestures on macOS. Pinching zooms the main view, and rotating with two fingers rotates the tile to
 * place. The gestures come from an internal part of the Java runtime for macOS, which is accessed via reflection. The
 * game works without gestures if it is missing.
 * @author Timur Saglam
 */
public class TouchpadGestureHandler {
    private static final String GESTURE_PACKAGE = "com.apple.eawt.event.";
    private static final int GESTURE_END_DELAY_IN_MILLISECONDS = 500;
    private static final int TWIST_PAUSE_IN_MILLISECONDS = 200;
    private static final int ZOOM_INTERVAL_IN_MILLISECONDS = 8; // one frame at 120 Hz
    private static final double QUARTER_TURN_IN_DEGREES = 90;
    private static final double ROTATION_THRESHOLD_IN_DEGREES = 40;
    private static final double TWIST_THRESHOLD_IN_DEGREES = 10; // pinching barely rotates
    private final MainView mainView;
    private final TileView tileView;
    private final Timer gestureEnd;
    private final Timer twistPause;
    private final Timer zoomTimer;
    private final List<Window> windows;
    private boolean zooming;
    private boolean twisting;
    private double zoomProgress;
    private double rotationProgress;
    private double lastDirection;

    /**
     * Creates the gesture handler.
     * @param mainView is the main user interface, which is zoomed.
     * @param tileView is the user interface for rotating tiles.
     */
    public TouchpadGestureHandler(MainView mainView, TileView tileView) {
        this.mainView = mainView;
        this.tileView = tileView;
        // macOS does not report the end of a gesture to Java!
        gestureEnd = new Timer(GESTURE_END_DELAY_IN_MILLISECONDS, _ -> finishGesture());
        gestureEnd.setRepeats(false);
        twistPause = new Timer(TWIST_PAUSE_IN_MILLISECONDS, _ -> resetRotation());
        twistPause.setRepeats(false);
        zoomTimer = new Timer(ZOOM_INTERVAL_IN_MILLISECONDS, _ -> applyZoomProgress());
        windows = new ArrayList<>();
    }

    /**
     * Listens to the gestures on a component and everything in it, if the Java runtime supports it.
     * @param component is the component to listen to.
     */
    public void listenTo(JComponent component) {
        try {
            Class<?> magnificationListener = Class.forName(GESTURE_PACKAGE + "MagnificationListener");
            Class<?> rotationListener = Class.forName(GESTURE_PACKAGE + "RotationListener");
            Method getMagnification = Class.forName(GESTURE_PACKAGE + "MagnificationEvent").getMethod("getMagnification");
            Method getRotation = Class.forName(GESTURE_PACKAGE + "RotationEvent").getMethod("getRotation");
            InvocationHandler handler = (_, method, arguments) -> switch (method.getName()) {
                case "magnify" -> {
                    magnify((double) getMagnification.invoke(arguments[0]));
                    yield null;
                }
                case "rotate" -> {
                    rotate((double) getRotation.invoke(arguments[0]));
                    yield null;
                }
                default -> method.invoke(this, arguments); // methods of the object class
            };
            Object listener = Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[] {magnificationListener, rotationListener}, handler);
            Class.forName(GESTURE_PACKAGE + "GestureUtilities")
                    .getMethod("addGestureListenerTo", JComponent.class, Class.forName(GESTURE_PACKAGE + "GestureListener"))
                    .invoke(null, component, listener);
            if (windows.isEmpty()) {
                Toolkit.getDefaultToolkit().addAWTEventListener(_ -> focusWindowUnderPointer(),
                        AWTEvent.MOUSE_EVENT_MASK | AWTEvent.MOUSE_MOTION_EVENT_MASK | AWTEvent.WINDOW_FOCUS_EVENT_MASK);
            }
            windows.add(SwingUtilities.getWindowAncestor(component));
        } catch (ReflectiveOperationException _) {
            // no gestures on other operating systems or without access to the internal package
        }
    }

    /**
     * Zooms the main view around the mouse pointer. Touchpads report several movements per frame, so they are added up and
     * zoom only once per frame. Does nothing while twisting, as the fingers also move closer together then.
     * @param magnification is the relative change in size since the last call, which is negative for zooming out.
     */
    public void magnify(double magnification) {
        if (twisting) {
            return;
        }
        gestureEnd.restart();
        zoomProgress += mainView.getZoom() * magnification;
        zoomTimer.start();
    }

    /**
     * Rotates the tile to place once the fingers rotated far enough. Rotating it further in the same direction takes a full
     * quarter turn, so a single twist does not rotate it twice. After a short pause, a new twist begins.
     * @param degrees is the rotation since the last call, which is positive for rotating to the left.
     */
    public void rotate(double degrees) {
        gestureEnd.restart();
        twistPause.restart();
        rotationProgress += degrees;
        twisting |= Math.abs(rotationProgress) > TWIST_THRESHOLD_IN_DEGREES;
        double direction = Math.signum(rotationProgress);
        double threshold = direction == lastDirection ? QUARTER_TURN_IN_DEGREES : ROTATION_THRESHOLD_IN_DEGREES;
        if (Math.abs(rotationProgress) > threshold) {
            rotationProgress = 0;
            lastDirection = direction;
            if (direction > 0) {
                tileView.rotateLeft();
            } else {
                tileView.rotateRight();
            }
        }
        tileView.tilt(rotationProgress);
    }

    /**
     * Finishes the current gesture, which replaces the zoom previews with smooth images and forgets all fractions.
     */
    public void finishGesture() {
        gestureEnd.stop();
        twistPause.stop();
        zoomTimer.stop();
        applyZoomProgress();
        zoomProgress = 0;
        resetRotation();
        twisting = false;
        if (zooming) {
            zooming = false;
            mainView.updateToChangedZoomLevel(ZoomMode.SMOOTH);
        }
    }

    private void resetRotation() {
        rotationProgress = 0;
        lastDirection = 0;
    }

    private void applyZoomProgress() {
        int pixels = (int) zoomProgress;
        if (pixels != 0) {
            zoomProgress -= pixels;
            zooming = true;
            mainView.zoomAroundPointer(pixels);
        }
    }

    /**
     * Moves the focus between the windows with gestures, as macOS only reports gestures to the focused window. Never takes
     * the focus from other windows, such as dialogs, or while a menu is open, as that would close the menu.
     */
    private void focusWindowUnderPointer() {
        Window focusedWindow = KeyboardFocusManager.getCurrentKeyboardFocusManager().getFocusedWindow();
        boolean menuOpen = MenuSelectionManager.defaultManager().getSelectedPath().length > 0;
        if (!menuOpen && windows.contains(focusedWindow) && focusedWindow.getMousePosition(true) == null) {
            windows.stream().filter(it -> it.getMousePosition(true) != null).findFirst().ifPresent(Window::requestFocus);
        }
    }
}
