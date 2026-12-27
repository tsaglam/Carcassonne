package carcassonne.testutils;

import java.lang.reflect.Proxy;
import java.util.Arrays;
import java.util.stream.Collectors;

import carcassonne.control.GameUserInterface;

/**
 * Test double for the {@link GameUserInterface} that ignores every call and can log it. Tile choices of human players
 * are scripted through {@link carcassonne.control.state.StateExposingStateMachine#selectNextTile}.
 */
public final class TestUserInterface {

    private TestUserInterface() {
        // static factory only
    }

    /**
     * Creates a user interface that ignores all calls, including messages and waiting for the presentation.
     * @param logUiCalls controls whether every call is printed to the console.
     * @return the user interface.
     */
    public static GameUserInterface create(boolean logUiCalls) {
        return (GameUserInterface) Proxy.newProxyInstance(GameUserInterface.class.getClassLoader(), new Class<?>[] {GameUserInterface.class},
                (proxy, method, arguments) -> {
                    switch (method.getName()) {
                        case "toString" -> {
                            return TestUserInterface.class.getSimpleName();
                        }
                        case "hashCode" -> {
                            return System.identityHashCode(proxy);
                        }
                        case "equals" -> {
                            return proxy == arguments[0];
                        }
                        default -> {
                            if (logUiCalls) {
                                System.out.println("[UI event] " + method.getName() + describe(arguments));
                            }
                            return null; // all interface methods return void
                        }
                    }
                });
    }

    private static String describe(Object[] arguments) {
        if (arguments == null) {
            return "()";
        }
        return Arrays.stream(arguments).map(String::valueOf).collect(Collectors.joining(", ", "(", ")"));
    }
}
