package carcassonne.control;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

import carcassonne.model.grid.GridDirection;
import carcassonne.model.terrain.RotationDirection;
import carcassonne.settings.GameSettings;
import carcassonne.util.ErrorReportingRunnable;

/**
 * ControllerFacade adapter for user interfaces that runs every request on a single game logic thread and delegates it
 * to the real controller. Errors during a request are passed to an error handler.
 */
public class ControllerAdapter implements ControllerFacade {

    private final MainController controller;
    private static final String REQUEST_ERROR = "UI request led to an error:" + System.lineSeparator();
    private final ExecutorService service;
    private final Consumer<String> errorHandler;

    /**
     * Creates the controller adapter from an original controller.
     * @param controller is the original to which all calls are delegated to.
     * @param errorHandler receives the message of an error that occurred during a request.
     */
    ControllerAdapter(MainController controller, Consumer<String> errorHandler) {
        this.controller = controller;
        this.errorHandler = errorHandler;
        service = Executors.newSingleThreadExecutor();
    }

    @Override
    public void requestAbortGame() {
        controller.requestAsynchronousAbort(); // require for AI vs. AI play where the thread never pauses
        runInBackground(controller::requestAbortGame);
    }

    @Override
    public void requestMeeplePlacement(GridDirection position) {
        runInBackground(() -> controller.requestMeeplePlacement(position));

    }

    @Override
    public void requestNewRound() {
        runInBackground(controller::requestNewRound);
    }

    @Override
    public void requestSkip() {
        runInBackground(controller::requestSkip);
    }

    @Override
    public void requestTilePlacement(int x, int y) {
        runInBackground(() -> controller.requestTilePlacement(x, y));
    }

    @Override
    public void requestTileSelection(int index) {
        runInBackground(() -> controller.requestTileSelection(index));
    }

    @Override
    public void requestTileRotation(RotationDirection direction) {
        runInBackground(() -> controller.requestTileRotation(direction));
    }

    @Override
    public GameSettings getSettings() {
        return controller.getSettings(); // TODO (HIGH) [THREADING] Should this be on view thread?
    }

    private void runInBackground(Runnable task) {
        service.submit(new ErrorReportingRunnable(task, REQUEST_ERROR, errorHandler));
    }

}
