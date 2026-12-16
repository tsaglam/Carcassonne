package carcassonne.view;

import java.awt.EventQueue;

import carcassonne.settings.SettingsListener;

/**
 * Interface for the direct notification of view components.
 * @author Timur Saglam
 */
public interface NotifiableView {
    /**
     * Notifies the notifiable view element about changes in the game options. The changes need to be retrieved directly.
     */
    void notifyChange();

    /**
     * Creates a settings listener that notifies a view element on the event dispatch thread.
     * @param view is the view element to notify.
     * @return the settings listener.
     */
    static SettingsListener onEventDispatchThread(NotifiableView view) {
        return () -> EventQueue.invokeLater(view::notifyChange);
    }
}
