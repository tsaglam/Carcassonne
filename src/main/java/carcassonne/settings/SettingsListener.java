package carcassonne.settings;

/**
 * Listener for changes of the cosmetic game settings, such as player names and colors.
 * @author Timur Saglam
 */
@FunctionalInterface
public interface SettingsListener {
    /**
     * Called on the thread that changed the settings. The changes need to be retrieved from the settings directly.
     */
    void settingsChanged();
}
