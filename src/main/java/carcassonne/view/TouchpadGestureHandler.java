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

import carcassonne.model.tile.Tile;
import carcassonne.view.main.MainView;
import carcassonne.view.main.ZoomMode;
import carcassonne.view.secondary.TileView;

/**
 * Handles touchpad gestures on macOS, where pinching zooms the main view and twisting rotates the tile to place. Uses
 * an internal part of the Java runtime for macOS via reflection, and the game works without gestures if it is missing.
 * @author Timur Saglam
 */
public class TouchpadGestureHandler {
    private static final String GESTURE_PACKAGE = "com.apple.eawt.event.";
    private static final String OS_NAME_KEY = "os.name";
    private static final String MAC = "Mac";

    private static final int GESTURE_END_DELAY_IN_MILLISECONDS = 500;
    private static final int ROTATION_PAUSE_IN_MILLISECONDS = 200;
    private static final int FRAME_INTERVAL_IN_MILLISECONDS = 8; // one frame at 120 Hz
    private static final double QUARTER_TURN_IN_DEGREES = 90;
    private static final double ROTATION_THRESHOLD_IN_DEGREES = 20;
    private static final double TWIST_THRESHOLD_IN_DEGREES = 10; // pinching barely rotates
    private static final double PINCH_THRESHOLD = 0.1; // twisting barely changes the size

    private final MainView mainView;
    private final TileView tileView;
    private final Timer gestureEnd;
    private final Timer rotationPause;
    private final Timer zoomTimer;
    private final List<Window> windows;
    private boolean zooming;
    private boolean twisting;
    private double zoomProgress;
    private double pinchProgress;
    private double rotationProgress;
    private double lastDirection;
    private double furthestProgress;
    private Tile twistedTile;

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
        rotationPause = new Timer(ROTATION_PAUSE_IN_MILLISECONDS, _ -> resetRotation());
        rotationPause.setRepeats(false);
        zoomTimer = new Timer(FRAME_INTERVAL_IN_MILLISECONDS, _ -> applyZoomProgress());
        windows = new ArrayList<>();
    }

    /**
     * Listens to the gestures on a component and everything in it, if the Java runtime supports it. Also moves the focus to
     * its window when the mouse pointer enters it.
     * @param component is the component to listen to.
     */
    public void listenTo(JComponent component) {
        if (!System.getProperty(OS_NAME_KEY).startsWith(MAC)) {
            return; // only macOS reports gestures to Java!
        }
        try {
            Class<?> magnificationListener = Class.forName(GESTURE_PACKAGE + "MagnificationListener");
            Class<?> rotationListener = Class.forName(GESTURE_PACKAGE + "RotationListener");
            Method getMagnification = Class.forName(GESTURE_PACKAGE + "MagnificationEvent").getMethod("getMagnification");
            Method getRotation = Class.forName(GESTURE_PACKAGE + "RotationEvent").getMethod("getRotation");

            InvocationHandler handler = (_, method, arguments) -> {
                switch (method.getName()) {
                    case "magnify" -> magnify((double) getMagnification.invoke(arguments[0]));
                    case "rotate" -> rotate((double) getRotation.invoke(arguments[0]));
                    default -> throw new UnsupportedOperationException(method.getName());
                }
                return null;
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
            // no gestures without access to the internal package
        }
    }

    /**
     * Zooms the main view around the mouse pointer. Does nothing while twisting, as the fingers also move closer together
     * then.
     * @param magnification is the relative change in size since the last call, which is negative for zooming out.
     */
    private void magnify(double magnification) {
        if (twisting) {
            return;
        }
        gestureEnd.restart();
        pinchProgress += Math.abs(magnification);
        zoomProgress += mainView.getZoom() * magnification;
        zoomTimer.start(); // zooms once per frame, as touchpads report several movements per frame!
    }

    /**
     * Lets the tile to place follow the fingers. It rotates once the fingers rotated far enough, and rotates back once they
     * clearly return. Rotating it further in the same direction takes a full quarter turn, unless the fingers pause for a
     * moment. Does nothing while pinching, as the fingers also rotate a little then.
     * @param degrees is the rotation since the last call, which is positive for rotating to the left.
     */
    private void rotate(double degrees) {
        gestureEnd.restart();
        if (pinchProgress > PINCH_THRESHOLD) {
            return;
        }
        rotationPause.restart();
        Tile tile = tileView.isVisible() ? tileView.getSelectedTile() : null;
        if (tile != twistedTile) {
            resetRotation();
            twistedTile = tile;
        }
        rotationProgress += degrees;
        twisting |= Math.abs(rotationProgress) > TWIST_THRESHOLD_IN_DEGREES;
        double direction = Math.signum(rotationProgress);
        double progress = lastDirection * rotationProgress;
        furthestProgress = Math.max(furthestProgress, progress);
        boolean isReturning = furthestProgress - progress > ROTATION_THRESHOLD_IN_DEGREES;
        boolean isAdvancing = direction != -lastDirection && Math.abs(rotationProgress) > ROTATION_THRESHOLD_IN_DEGREES;
        if (isReturning || isAdvancing) {
            rotationProgress -= direction * QUARTER_TURN_IN_DEGREES;
            lastDirection = direction;
            furthestProgress = direction * rotationProgress;
            if (direction > 0) {
                tileView.rotateLeft();
            } else {
                tileView.rotateRight();
            }
        }
        tileView.tilt(rotationProgress);
    }

    private void finishGesture() {
        zoomTimer.stop();
        applyZoomProgress();
        zoomProgress = 0;
        twisting = false;
        pinchProgress = 0;
        if (zooming) {
            zooming = false;
            mainView.updateToChangedZoomLevel(ZoomMode.SMOOTH);
        }
    }

    private void resetRotation() {
        rotationProgress = 0;
        lastDirection = 0;
        furthestProgress = 0;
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
