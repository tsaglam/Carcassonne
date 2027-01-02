package carcassonne.view.secondary;

import java.awt.GridBagConstraints;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.border.Border;

import carcassonne.control.ControllerFacade;
import carcassonne.model.Player;
import carcassonne.model.tile.Tile;
import carcassonne.model.tile.TileType;
import carcassonne.settings.GameSettings;
import carcassonne.util.ImageLoadingUtil;
import carcassonne.view.main.MainView;
import carcassonne.view.util.MouseClickListener;
import carcassonne.view.util.TiltingLabel;

/**
 * view class for the tile orientation. It lets the user look at the tile to place and rotate it both right and left.
 * @author Timur Saglam
 */
public class TileView extends SecondaryView {
    private static final long serialVersionUID = -5179683977081970564L;
    private static final int BOTTOM_SPACE = 5;
    private static final int VERTICAL_SPACE = 10;
    private static final double SELECTION_FACTOR = 0.9;
    private static final int SELECTION_BORDER_WIDTH = 3;
    private static final String NO_TILE_TO_SELECT = "has no Tile to select!";
    private static final String TOOL_TIP = "Tile of type ";
    private final int selectionSize;
    private final int defaultSize;
    private List<TiltingLabel> tileLabels;
    private List<Tile> tiles;
    private int selectionIndex;
    private final MainView mainView;

    /**
     * Simple constructor which uses the constructor of the <code>Smallview</code>.
     * @param controller is the game controller.
     * @param ui is the main view.
     */
    public TileView(ControllerFacade controller, MainView ui) {
        super(controller, ui);
        mainView = ui;
        buildContent();
        pack();
        selectionSize = dialogPanel.getWidth() - VERTICAL_SPACE;
        defaultSize = (int) (selectionSize * SELECTION_FACTOR);
    }

    /**
     * Returns the tile correlating to the selected tile label.
     * @return the tile.
     */
    public Tile getSelectedTile() {
        if (selectionIndex < tiles.size()) {
            return tiles.get(selectionIndex);
        }
        throw new IllegalStateException(getClass().getSimpleName() + NO_TILE_TO_SELECT);
    }

    /**
     * If the UI is active, rotates the tile to the left.
     */
    public void rotateLeft() {
        if (isVisible() && selectionIndex < tiles.size()) {
            tiles.get(selectionIndex).rotateLeft();
            updateTileLabel(selectionIndex);
            mainView.setTilePreview(getSelectedTile());
        }
    }

    /**
     * If the UI is active, rotates the tile to the right.
     */
    public void rotateRight() {
        if (isVisible() && selectionIndex < tiles.size()) {
            tiles.get(selectionIndex).rotateRight();
            updateTileLabel(selectionIndex);
            mainView.setTilePreview(getSelectedTile());
        }
    }

    /**
     * If the UI is active, tilts the selected tile and its preview, which glide back after a moment.
     * @param degrees is the angle, which is positive for tilting to the left.
     */
    public void tilt(double degrees) {
        if (isVisible()) {
            tileLabels.get(selectionIndex).tilt(degrees);
            mainView.tiltTilePreview(degrees);
        }
    }

    /**
     * If the UI is active, lets the selected tile and its preview glide to the upright position.
     * @param degrees is the angle to start from, which is added to the current one and positive for the left.
     */
    public void glideFrom(double degrees) {
        if (isVisible()) {
            tileLabels.get(selectionIndex).glideFrom(degrees);
            mainView.glideTilePreviewFrom(degrees);
        }
    }

    /**
     * Selects the next tile label above the current selected one.
     */
    public void selectAbove() {
        if (selectionIndex > 0) {
            selectTileLabel(selectionIndex - 1);
        }
    }

    /**
     * Selects the next tile label below the current selected one.
     */
    public void selectBelow() {
        if (selectionIndex + 1 < tiles.size()) {
            selectTileLabel(selectionIndex + 1);
        }

    }

    /**
     * Sets the tiles of the view to the tiles of the current player, updates the view and then makes it visible. Should be
     * called to show the view.
     * @param currentPlayer is the active player.
     */
    public void setTiles(Player currentPlayer) {
        tiles.clear();
        if (!currentPlayer.getHandOfTiles().isEmpty()) {
            tiles.addAll(currentPlayer.getHandOfTiles());
            setCurrentPlayer(currentPlayer);
            updatePreviewLabels();
            showUI();
            mainView.setTilePreview(getSelectedTile());
        }
    }

    @Override
    public void notifyChange() {
        super.notifyChange();
        if (currentPlayer != null && !tiles.isEmpty()) {
            updateTileLabel(selectionIndex);
        }
    }

    /**
     * Selects a specific tile label, increasing its size and adding a border. Resets the previous selection.
     * @param index is the index of the label. If the index is not valid or the UI is not active nothing will happen.
     */
    private void selectTileLabel(int index) {
        if (isVisible() && index < tiles.size()) {
            int oldSelection = selectionIndex;
            selectionIndex = index;
            updateTileLabel(index);
            updateTileLabel(oldSelection);
            mainView.setTilePreview(getSelectedTile());
            mainView.tiltTilePreview(0);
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
        ImageIcon defaultImage = new Tile(TileType.Null).getScaledIcon(50);
        tileLabels = new ArrayList<>();
        tiles = new ArrayList<>();
        for (int i = 0; i < GameSettings.MAXIMAL_TILES_ON_HAND; i++) {
            TiltingLabel label = new TiltingLabel(defaultImage);
            tileLabels.add(label);
            constraints.gridy++;
            final int index = i;
            label.addMouseListener((MouseClickListener) _ -> selectTileLabel(index));
            dialogPanel.add(label, constraints);
        }
        constraints.gridy++;
        dialogPanel.add(Box.createVerticalStrut(BOTTOM_SPACE), constraints);
    }

    // Updates the image of a specific tile label.
    private void updateTileLabel(int index) {
        boolean singleTile = tiles.size() == 1;
        boolean selected = index == selectionIndex; // is the label selected or not?
        ImageIcon icon = tiles.get(index).getScaledIcon(selected || singleTile ? selectionSize : defaultSize);
        tileLabels.get(index).setToolTipText(TOOL_TIP + tiles.get(index).getType().readableRepresentation());
        tileLabels.get(index).setIcon(icon);
        tileLabels.get(index).setBorder(selected && !singleTile ? createSelectionBorder() : null);
    }

    // Resets the selection index and adapts the tile labels to the given amount of tiles.
    private void updatePreviewLabels() {
        selectionIndex = 0;
        for (int i = tiles.size(); i < GameSettings.MAXIMAL_TILES_ON_HAND; i++) {
            tileLabels.get(i).setVisible(false);
        }
        for (int i = 0; i < tiles.size(); i++) {
            tileLabels.get(i).setVisible(true);
            updateTileLabel(i);
        }
    }

    // Creates the selection border. The color is always up to date.
    private Border createSelectionBorder() {
        return BorderFactory.createLineBorder(currentPlayer.getColor().textColor(), SELECTION_BORDER_WIDTH);
    }
}