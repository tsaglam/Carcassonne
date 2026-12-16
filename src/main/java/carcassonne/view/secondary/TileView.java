package carcassonne.view.secondary;

import java.awt.GridBagConstraints;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.border.Border;

import carcassonne.control.ControllerFacade;
import carcassonne.model.Player;
import carcassonne.model.terrain.RotationDirection;
import carcassonne.model.tile.Tile;
import carcassonne.model.tile.TileType;
import carcassonne.settings.GameSettings;
import carcassonne.view.PaintShop;
import carcassonne.view.image.ImageLoadingUtil;
import carcassonne.view.main.MainView;
import carcassonne.view.util.MouseClickListener;
import carcassonne.view.util.SwingColors;
import carcassonne.view.util.ThreadingUtil;

/**
 * view class for the tile orientation. It lets the user look at the tile to place and rotate it both right and left. The
 * selection and rotation are owned by the game logic: this view only requests changes and displays what it is told.
 * @author Timur Saglam
 */
public class TileView extends SecondaryView {
    private static final long serialVersionUID = -5179683977081970564L;
    private static final int BOTTOM_SPACE = 5;
    private static final int VERTICAL_SPACE = 10;
    private static final double SELECTION_FACTOR = 0.9;
    private static final int SELECTION_BORDER_WIDTH = 3;
    private static final String TOOL_TIP = "Tile of type ";
    private final int selectionSize;
    private final int defaultSize;
    private List<JLabel> tileLabels;
    private List<Tile> tiles;
    private int selectionIndex;

    /**
     * Simple constructor which uses the constructor of the <code>Smallview</code>.
     * @param controller is the game controller.
     * @param ui is the main view.
     */
    public TileView(ControllerFacade controller, MainView ui) {
        super(controller, ui);
        buildContent();
        pack();
        selectionSize = dialogPanel.getWidth() - VERTICAL_SPACE;
        defaultSize = (int) (selectionSize * SELECTION_FACTOR);
    }

    /**
     * If the UI is active, requests to rotate the selected tile to the left.
     */
    public void rotateLeft() {
        requestRotation(RotationDirection.LEFT);
    }

    /**
     * If the UI is active, requests to rotate the selected tile to the right.
     */
    public void rotateRight() {
        requestRotation(RotationDirection.RIGHT);
    }

    /**
     * Requests to select the next tile above the current selected one.
     */
    public void selectAbove() {
        requestSelection(selectionIndex - 1);
    }

    /**
     * Requests to select the next tile below the current selected one.
     */
    public void selectBelow() {
        requestSelection(selectionIndex + 1);
    }

    /**
     * Sets the tiles to choose from, updates the view and then makes it visible. Should be called to show the view.
     * @param currentPlayer is the active player.
     * @param tilesToChoose are the tiles the player can choose from, in display order.
     * @param selectedIndex is the index of the selected tile.
     */
    public void setTiles(Player currentPlayer, List<Tile> tilesToChoose, int selectedIndex) {
        tiles.clear();
        if (!tilesToChoose.isEmpty()) {
            tiles.addAll(tilesToChoose);
            selectionIndex = selectedIndex;
            setCurrentPlayer(currentPlayer);
            ThreadingUtil.runAndCallback(this::updatePreviewLabels, this::showUI);
        }
    }

    /**
     * Displays a changed selection or a changed rotation of the selected tile.
     * @param selectedIndex is the index of the selected tile.
     */
    public void updateSelection(int selectedIndex) {
        if (selectedIndex < tiles.size()) {
            int oldSelection = selectionIndex;
            selectionIndex = selectedIndex;
            updateTileLabel(selectedIndex);
            if (oldSelection != selectedIndex) {
                updateTileLabel(oldSelection);
            }
        }
    }

    @Override
    public void notifyChange() {
        super.notifyChange();
        if (!tiles.isEmpty()) {
            updateTileLabel(selectionIndex);
        }
    }

    private void requestRotation(RotationDirection direction) {
        if (isVisible() && selectionIndex < tiles.size()) {
            controller.requestTileRotation(direction);
        }
    }

    private void requestSelection(int index) {
        if (isVisible() && index >= 0 && index < tiles.size() && index != selectionIndex) {
            controller.requestTileSelection(index);
        }
    }

    // build the view content
    private void buildContent() {
        // create buttons:
        JButton buttonSkip = new JButton(ImageLoadingUtil.SKIP.createHighDpiImageIcon());
        JButton buttonRotateLeft = new JButton(ImageLoadingUtil.LEFT.createHighDpiImageIcon());
        JButton buttonRotateRight = new JButton(ImageLoadingUtil.RIGHT.createHighDpiImageIcon());
        // set tool tips:
        buttonSkip.setToolTipText("Don't place tile and skip turn");
        buttonRotateLeft.setToolTipText("Rotate left");
        buttonRotateRight.setToolTipText("Rotate right");
        // set listeners:
        buttonSkip.addMouseListener((MouseClickListener) _ -> controller.requestSkip());
        buttonRotateLeft.addMouseListener((MouseClickListener) _ -> rotateLeft());
        buttonRotateRight.addMouseListener((MouseClickListener) _ -> rotateRight());
        // set constraints:
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.fill = GridBagConstraints.VERTICAL;
        constraints.weightx = 1; // keeps buttons evenly positioned.
        // add buttons:
        dialogPanel.add(buttonRotateLeft, constraints);
        dialogPanel.add(buttonSkip, constraints);
        dialogPanel.add(buttonRotateRight, constraints);
        // change constraints and add label:
        constraints.gridy = 1;
        constraints.gridwidth = 3;
        ImageIcon defaultImage = PaintShop.getTileIcon(new Tile(TileType.Null), 50);
        tileLabels = new ArrayList<>();
        tiles = new ArrayList<>();
        for (int i = 0; i < GameSettings.MAXIMAL_TILES_ON_HAND; i++) {
            JLabel label = new JLabel(defaultImage);
            tileLabels.add(label);
            constraints.gridy++;
            final int index = i;
            label.addMouseListener((MouseClickListener) _ -> requestSelection(index));
            dialogPanel.add(label, constraints);
        }
        constraints.gridy++;
        dialogPanel.add(Box.createVerticalStrut(BOTTOM_SPACE), constraints);
    }

    // Updates the image of a specific tile label.
    private void updateTileLabel(int index) {
        boolean singleTile = tiles.size() == 1;
        boolean selected = index == selectionIndex; // is the label selected or not?
        ImageIcon icon = PaintShop.getTileIcon(tiles.get(index), selected || singleTile ? selectionSize : defaultSize);
        tileLabels.get(index).setToolTipText(TOOL_TIP + tiles.get(index).getType().readableRepresentation());
        tileLabels.get(index).setIcon(icon);
        tileLabels.get(index).setBorder(selected && !singleTile ? createSelectionBorder() : null);
    }

    // Adapts the tile labels to the given amount of tiles.
    private void updatePreviewLabels() {
        for (int i = tiles.size(); i < GameSettings.MAXIMAL_TILES_ON_HAND; i++) {
            tileLabels.get(i).setVisible(false);
        }
        for (int i = 0; i < tiles.size(); i++) {
            tileLabels.get(i).setVisible(true);
            updateTileLabel(i);
        }
        pack();
    }

    // Creates the selection border. The color is always up to date.
    private Border createSelectionBorder() {
        return BorderFactory.createLineBorder(SwingColors.of(currentPlayer.getColor()), SELECTION_BORDER_WIDTH);
    }
}