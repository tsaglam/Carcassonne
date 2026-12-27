package carcassonne.util;

import java.util.function.Consumer;

/**
 * Runnable that does not swallow any {@link Throwable} when executed in an executor service. Errors and exceptions are
 * printed and passed to an error handler, e.g. to show them to the user.
 * @author Timur Saglam
 */
public class ErrorReportingRunnable implements Runnable {

    private final Runnable wrappedTask;
    private final String messagePrefix;
    private final Consumer<String> errorHandler;

    /**
     * Creates an error-reporting task by wrapping any runnable.
     * @param wrappedTask is the wrapped runnable.
     * @param messagePrefix is a prefix for the error message.
     * @param errorHandler receives the error message.
     */
    public ErrorReportingRunnable(Runnable wrappedTask, String messagePrefix, Consumer<String> errorHandler) {
        this.wrappedTask = wrappedTask;
        this.messagePrefix = messagePrefix;
        this.errorHandler = errorHandler;
    }

    @Override
    public void run() {
        try {
            wrappedTask.run();
        } catch (Exception | Error throwable) {
            throwable.printStackTrace();
            errorHandler.accept(messagePrefix + throwable.getMessage());
        }
    }
}
