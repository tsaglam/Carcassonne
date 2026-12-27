package carcassonne.view;

import java.awt.EventQueue;
import java.lang.reflect.InvocationTargetException;
import java.util.List;

import javax.swing.ToolTipManager;
import javax.swing.UIManager;
import javax.swing.UIManager.LookAndFeelInfo;
import javax.swing.UnsupportedLookAndFeelException;

import carcassonne.control.ControllerFacade;
import carcassonne.control.MainController;
import carcassonne.settings.GameSettings;
import carcassonne.view.main.MainView;
import carcassonne.view.secondary.MeepleView;
import carcassonne.view.secondary.TileView;
import carcassonne.view.util.GameMessage;

/**
 * Starts the game with the Swing user interface: configures Swing, creates the game controller, builds the views
 * around it and connects them.
 * @author Timur Saglam
 */
public final class SwingApplication {
    private static final int TOOL_TIP_DISMISS_DELAY_IN_MILLISECONDS = 30000;
    private static final String LOOK_AND_FEEL_ERROR = "Could not use Nimbus LookAndFeel. Using default instead (";
    private static final String CLOSING_BRACKET = ").";
    private static final String NIMBUS = "Nimbus";
    private static final String MAC = "Mac";
    private static final String OS_NAME_KEY = "os.name";
    private static final String METAL_PIPELINE_KEY = "sun.java2d.metal";
    private static final String METAL_DISABLED = "false";
    private static final String IMAGE_UPLOAD_THRESHOLD_KEY = "sun.java2d.accthreshold";
    private static final String UPLOAD_ON_FIRST_DRAW = "0";
    private static final String VENDOR_KEY = "java.vendor";
    private static final String UNKNOWN_VENDOR = "";

    /**
     * Runtime vendors whose Metal rendering pipeline stalls the user interface on macOS: the AppKit thread blocks in
     * <code>CAMetalLayer nextDrawable</code> while holding the AWT lock, so the event dispatch thread waits. Add a vendor
     * after confirming the stall.
     */
    private static final List<String> RUNTIME_VENDORS_WITH_METAL_STALL = List.of("Oracle Corporation", "Homebrew");

    private final MainView mainView;
    private final SwingUserInterface userInterface;

    private SwingApplication(MainView mainView, SwingUserInterface userInterface) {
        this.mainView = mainView;
        this.userInterface = userInterface;
    }

    /**
     * Configures Swing, creates the game and shows the main window. Must be called before AWT or Swing is initialized.
     */
    public static void launch() {
        disableMetalOnMac();
        setLookAndFeel();
        ToolTipManager.sharedInstance().setDismissDelay(TOOL_TIP_DISMISS_DELAY_IN_MILLISECONDS);
        GameSettings settings = new GameSettings();
        settings.addListener(PaintShop::clearCachedImages); // registered first, so views repaint with fresh images
        MainController controller = new MainController(settings);
        SwingApplication application = create(controller.getFacade());
        controller.connect(application.userInterface);
        EventQueue.invokeLater(application.mainView::showUI);
    }

    /**
     * Creates the views on the event dispatch thread and waits on the completion of the creation.
     */
    private static SwingApplication create(ControllerFacade controller) {
        SwingApplication[] result = new SwingApplication[1];
        try {
            EventQueue.invokeAndWait(() -> result[0] = createOnEventDispatchThread(controller));
        } catch (InvocationTargetException | InterruptedException exception) {
            exception.printStackTrace();
            GameMessage.showError("Could not create user interface: " + exception.getCause().getMessage());
            throw new IllegalStateException("Could not create user interface.", exception);
        }
        return result[0];
    }

    private static SwingApplication createOnEventDispatchThread(ControllerFacade controller) {
        GameSettings settings = controller.getSettings();
        MainView mainView = new MainView(controller);
        TileView tileView = new TileView(controller, mainView);
        MeepleView meepleView = new MeepleView(controller, mainView);
        GlobalKeyBindingManager keyBindings = new GlobalKeyBindingManager(controller, mainView, tileView);
        mainView.addKeyBindings(keyBindings);
        tileView.addKeyBindings(keyBindings);
        meepleView.addKeyBindings(keyBindings);
        settings.addListener(NotifiableView.onEventDispatchThread(mainView.getScoreboard()));
        settings.addListener(NotifiableView.onEventDispatchThread(mainView));
        settings.addListener(NotifiableView.onEventDispatchThread(meepleView));
        settings.addListener(NotifiableView.onEventDispatchThread(tileView));
        return new SwingApplication(mainView, new SwingUserInterface(mainView, tileView, meepleView));
    }

    /**
     * Switches Java2D to the OpenGL rendering pipeline on macOS for runtimes with a stalling Metal pipeline, unless
     * <code>sun.java2d.metal</code> is set explicitly (e.g. <code>-Dsun.java2d.metal=true</code> to opt out). Uploads images on first draw when using OpenGL.
     * Must run before AWT or Swing is initialized.
     */
    private static void disableMetalOnMac() {
        if (System.getProperty(OS_NAME_KEY).startsWith(MAC) && System.getProperty(METAL_PIPELINE_KEY) == null
                && RUNTIME_VENDORS_WITH_METAL_STALL.contains(System.getProperty(VENDOR_KEY, UNKNOWN_VENDOR))) {
            System.setProperty(METAL_PIPELINE_KEY, METAL_DISABLED);
            System.setProperty(IMAGE_UPLOAD_THRESHOLD_KEY, UPLOAD_ON_FIRST_DRAW);
        }
    }

    /**
     * Tries to set a custom look and feel if the operating system is not macOS. This ensures an at least somewhat decent
     * user interface on Windows operating systems.
     */
    private static void setLookAndFeel() {
        if (!System.getProperty(OS_NAME_KEY).startsWith(MAC)) {
            for (LookAndFeelInfo lookAndFeel : UIManager.getInstalledLookAndFeels()) {
                if (NIMBUS.equals(lookAndFeel.getName())) {
                    try {
                        UIManager.setLookAndFeel(lookAndFeel.getClassName());
                    } catch (ClassNotFoundException | InstantiationException | IllegalAccessException | UnsupportedLookAndFeelException exception) {
                        GameMessage.showError(LOOK_AND_FEEL_ERROR + exception.getMessage() + CLOSING_BRACKET);
                    }
                }
            }
        }
    }
}
