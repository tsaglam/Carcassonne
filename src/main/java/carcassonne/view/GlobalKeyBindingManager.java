package carcassonne.view;

import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.ActionMap;
import javax.swing.InputMap;
import javax.swing.KeyStroke;

import carcassonne.control.ControllerFacade;
import carcassonne.view.main.MainView;
import carcassonne.view.main.ZoomMode;
import carcassonne.view.secondary.TileView;

/**
 * Container class for global key bindings. Offers a global action map and input map which are supposed to be used as
 * parents to the local ones.
 * @author Timur Saglam
 */
public class GlobalKeyBindingManager {
    private static final int NO_MODIFIER = 0;
    private final Map<String, Action> actions;
    private final Map<String, KeyStroke> inputs;
    private final List<String> inputToActionKeys;

    /**
     * Creates the key binding manager.
     * @param controller is the main controller.
     * @param mainView is the main user interface.
     * @param previewUI is the user interface for rotating tiles.
     */
    public GlobalKeyBindingManager(ControllerFacade controller, MainView mainView, TileView previewUI) {
        actions = new HashMap<>();
        inputs = new HashMap<>();
        inputToActionKeys = new ArrayList<>();
        // on key press:
        addKeyBinding("up", KeyStroke.getKeyStroke(KeyEvent.VK_UP, NO_MODIFIER), previewUI::selectAbove);
        addKeyBinding("down", KeyStroke.getKeyStroke(KeyEvent.VK_DOWN, NO_MODIFIER), previewUI::selectBelow);
        addKeyBinding("left", KeyStroke.getKeyStroke(KeyEvent.VK_LEFT, NO_MODIFIER), previewUI::rotateLeft);
        addKeyBinding("right", KeyStroke.getKeyStroke(KeyEvent.VK_RIGHT, NO_MODIFIER), previewUI::rotateRight);
        addKeyBinding("escape", KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, NO_MODIFIER), controller::requestSkip);
        // on key release:
        addKeyBinding("plus", KeyStroke.getKeyStroke(KeyEvent.VK_PLUS, NO_MODIFIER, true), () -> mainView.zoomIn(ZoomMode.SMOOTH));
        addKeyBinding("minus", KeyStroke.getKeyStroke(KeyEvent.VK_MINUS, NO_MODIFIER, true), () -> mainView.zoomOut(ZoomMode.SMOOTH));
        Runnable finishZooming = () -> mainView.updateToChangedZoomLevel(ZoomMode.SMOOTH);
        addKeyBinding("meta", KeyStroke.getKeyStroke(KeyEvent.VK_META, NO_MODIFIER, true), finishZooming);
        addKeyBinding("control", KeyStroke.getKeyStroke(KeyEvent.VK_CONTROL, NO_MODIFIER, true), finishZooming);
    }

    /**
     * Adds the global key bindings of the manager to the specified maps.
     * @param inputMap is the map for the key inputs.
     * @param actionMap is the map for the consequential actions.
     */
    public void addKeyBindingsToMaps(InputMap inputMap, ActionMap actionMap) {
        for (String key : inputToActionKeys) {
            inputMap.put(inputs.get(key), key);
            actionMap.put(key, actions.get(key));
        }
    }

    private void addKeyBinding(String inputToActionKey, KeyStroke keyStroke, Runnable action) {
        inputs.put(inputToActionKey, keyStroke);
        inputToActionKeys.add(inputToActionKey);
        actions.put(inputToActionKey, new AbstractAction() {
            private static final long serialVersionUID = 5619589338409339194L;

            @Override
            public void actionPerformed(ActionEvent event) {
                action.run();
            }
        });
    }
}
