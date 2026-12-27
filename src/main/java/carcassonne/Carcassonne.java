package carcassonne;

import carcassonne.view.SwingApplication;

/**
 * Carcassonne main class.
 * @author Timur Saglam
 */
public final class Carcassonne {

    /**
     * Main method that starts the game with the Swing user interface.
     * @param args are not used.
     */
    public static void main(String[] args) {
        SwingApplication.launch();
    }

    private Carcassonne() {
        // private constructor ensures non-instantiability!
    }
}
