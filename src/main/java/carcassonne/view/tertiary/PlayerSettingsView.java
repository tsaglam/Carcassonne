package carcassonne.view.tertiary;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Hashtable;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JSlider;

import carcassonne.model.ai.Difficulty;
import carcassonne.model.terrain.TerrainType;
import carcassonne.settings.GameSettings;
import carcassonne.util.MinkowskiDistance;
import carcassonne.view.NotifiableView;
import carcassonne.view.menubar.Scoreboard;
import carcassonne.view.util.FixedSizeLabel;
import carcassonne.view.util.MouseClickListener;

/**
 * All-in-one settings UI for the player settings. This includes the player name, the player type and the number of
 * players.
 * @author Timur Saglam
 */
public class PlayerSettingsView extends JDialog implements NotifiableView {

    // GENERAL:
    private static final long serialVersionUID = -4633728570151183720L;

    // UI LAYOUT:
    private static final int PADDING = 5;
    private static final int PLAYER_LABEL_WIDTH = 75;
    private static final int PLAYER_LABEL_POSITION = 1;
    private static final int BUTTON_HORIZONTAL_STRUT = 81; // leaves room for the difficulty dropdown and keeps the dialog width on macOS!
    private static final int CLOSE_BUTTON_WIDTH = 125;
    private static final int AI_MOVE_DELAY_SLIDER_WIDTH = 280;
    private static final int AI_MOVE_DELAY_VALUE_WIDTH = 40;
    private static final int AI_MOVE_DELAY_LABEL_STEP_IN_MILLISECONDS = 500;
    private static final int MILLISECONDS_PER_SECOND = 1000;

    // TEXT:
    private static final String AESTHETIC = "AI Aesthetic:";
    private static final String AESTHETIC_TOOL_TIP = "Affects how AI players place tiles. The effect is most pronounced with only AI players and a bigger tile stack.";
    private static final String AI_MOVE_DELAY = "AI Move Delay:";
    private static final String AI_MOVE_DELAY_TOOL_TIP = "Minimum time each AI move takes, so that the moves of several AI players stay easy to follow.";
    private static final String NO_AI_MOVE_DELAY = "None";
    private static final String SECONDS = " s";
    private static final String HAND_TOOL_TIP = "Number of tiles on the player's hand";
    private static final String HAND = "Hand of Tiles:";
    private static final String MEEPLE_RULES = "Meeple Placement on:";
    private static final String MEEPLE_RULES_TOOL_TIP = "Allow or forbid placing meeples on certain terrain";
    private static final String FORTIFYING = " Allow Fortifying Own Patterns:";
    private static final String FORTIFYING_TOOL_TIP = "Allow or forbid directly placing meeples on own patterns";
    private static final String ENCLAVE = "Allow Enclaves of Free Spots";
    private static final String ENCLAVE_TOOL_TIP = "Allow or forbid enclosing free spots in the grid, leading to these spots forming enclaves.";
    private static final String SCORE_SPLITTING = " Split Score on Shared Patterns:";
    private static final String SCORE_SPLITTING_TOOL_TIP = "Split score among dominant players of pattern instead of warding the full score.";
    private static final String MULTI_TILE = " Tiles";
    private static final String CLASSIC = " Tile (Classic)";
    private static final String CUSTOMIZE = "Customize";
    private static final String AI_PLAYER = "AI player";
    private static final String DIFFICULTY_TOOL_TIP = "Hard places farmers earlier, easy sometimes picks a weaker move at random.";
    private static final String PLAYERS = "Players:";
    private static final String CLOSE = "Close";
    private static final String TITLE = "Player Settings";
    private static final String COLON = ":";
    private static final String PLAYER = "Player ";
    private static final String SPACE = " ";

    // STATE:
    private final GameSettings settings;
    private final Scoreboard scoreboard;
    private final List<JPanel> playerPanels;
    private final List<JLabel> playerLabels;

    /**
     * Creates the UI and shows it.
     */
    public PlayerSettingsView(GameSettings settings, Scoreboard scoreboard) {
        this.settings = settings;
        this.scoreboard = scoreboard;
        playerPanels = new ArrayList<>();
        playerLabels = new ArrayList<>();
        buildPanels();
        buildWindow();
        settings.registerNotifiable(this);
    }

    @Override
    public void notifyChange() {
        for (int player = 0; player < GameSettings.MAXIMAL_PLAYERS; player++) {
            JLabel label = new FixedSizeLabel(SPACE + settings.getPlayerName(player), PLAYER_LABEL_WIDTH);
            label.setForeground(settings.getPlayerColor(player));
            if (playerLabels.size() == GameSettings.MAXIMAL_PLAYERS) {
                playerPanels.get(player).remove(playerLabels.remove(player));
            }
            playerPanels.get(player).add(label, PLAYER_LABEL_POSITION);
            playerLabels.add(player, label);
        }
        validate();
    }

    private void addWithBox(JPanel panel, JComponent component) {
        panel.add(component);
        panel.add(Box.createRigidArea(new Dimension(0, PADDING)));
    }

    private void buildPanels() {
        JPanel mainPanel = new JPanel();
        mainPanel.setBackground(Color.GRAY);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING));
        BoxLayout layout = new BoxLayout(mainPanel, BoxLayout.Y_AXIS);
        mainPanel.setLayout(layout);
        addWithBox(mainPanel, createPlayerNumberPanel());
        addWithBox(mainPanel, createHandOfTilePanel());
        addWithBox(mainPanel, createPlayerPanel());
        addWithBox(mainPanel, createAIAestheticPanel());
        addWithBox(mainPanel, createAIMoveDelayPanel());
        addWithBox(mainPanel, createPlacementRulePanel());
        addWithBox(mainPanel, createScoreSplittingPanel());
        addWithBox(mainPanel, createDualPanel());
        mainPanel.add(createCloseButton());
        getContentPane().add(mainPanel);
    }

    private void buildWindow() {
        setTitle(TITLE);
        setResizable(false);
        setModalityType(ModalityType.APPLICATION_MODAL);
        pack();
        setLocationRelativeTo(null);
    }

    private void createAIAestheticButton(MinkowskiDistance distanceMeasure, JPanel panel, ButtonGroup group) {
        JRadioButton button = new JRadioButton(distanceMeasure.getDescription());
        button.setSelected(settings.getDistanceMeasure() == distanceMeasure);
        button.addMouseListener((MouseClickListener) _ -> settings.setDistanceMeasure(distanceMeasure));
        group.add(button);
        panel.add(button);
    }

    private JPanel createAIAestheticPanel() {
        JPanel panel = createBasicPanel(AESTHETIC);
        panel.setToolTipText(AESTHETIC_TOOL_TIP);
        ButtonGroup group = new ButtonGroup();
        for (MinkowskiDistance distanceMeasure : MinkowskiDistance.values()) {
            createAIAestheticButton(distanceMeasure, panel, group);
        }
        return panel;
    }

    private static Hashtable<Integer, JLabel> createAIMoveDelayLabels(int stepInMilliseconds) {
        Hashtable<Integer, JLabel> labels = new Hashtable<>(); // the slider API requires a dictionary!
        for (int delay = 0; delay <= GameSettings.MAXIMAL_AI_MOVE_DELAY_IN_MILLISECONDS; delay += AI_MOVE_DELAY_LABEL_STEP_IN_MILLISECONDS) {
            labels.put(delay / stepInMilliseconds, new JLabel(toSeconds(delay)));
        }
        return labels;
    }

    private JPanel createAIMoveDelayPanel() {
        JPanel panel = createBasicPanel(AI_MOVE_DELAY);
        panel.setToolTipText(AI_MOVE_DELAY_TOOL_TIP);
        int stepInMilliseconds = GameSettings.AI_MOVE_DELAY_STEP_IN_MILLISECONDS;
        JSlider slider = new JSlider(0, GameSettings.MAXIMAL_AI_MOVE_DELAY_IN_MILLISECONDS / stepInMilliseconds,
                settings.getAIMoveDelay() / stepInMilliseconds);
        slider.setOpaque(false);
        slider.setSnapToTicks(true);
        slider.setMinorTickSpacing(1);
        slider.setMajorTickSpacing(AI_MOVE_DELAY_LABEL_STEP_IN_MILLISECONDS / stepInMilliseconds);
        slider.setLabelTable(createAIMoveDelayLabels(stepInMilliseconds));
        slider.setPaintTicks(true);
        slider.setPaintLabels(true);
        slider.setPreferredSize(new Dimension(AI_MOVE_DELAY_SLIDER_WIDTH, slider.getPreferredSize().height));
        JLabel valueLabel = new FixedSizeLabel(describeAIMoveDelay(settings.getAIMoveDelay()), AI_MOVE_DELAY_VALUE_WIDTH);
        slider.addChangeListener(_ -> {
            int delayInMilliseconds = slider.getValue() * stepInMilliseconds;
            settings.setAIMoveDelay(delayInMilliseconds);
            valueLabel.setText(describeAIMoveDelay(delayInMilliseconds));
        });
        panel.add(slider);
        panel.add(valueLabel);
        return panel;
    }

    private JPanel createBasicPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new FlowLayout(FlowLayout.LEFT));
        panel.setBackground(Color.LIGHT_GRAY);
        panel.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY, 2));
        return panel;
    }

    private JPanel createBasicPanel(String labelText) {
        JPanel panel = createBasicPanel();
        panel.add(embolden(new JLabel(labelText + SPACE)));
        return panel;
    }

    private JPanel createCloseButton() {
        JButton closeButton = new JButton(CLOSE);
        closeButton.addActionListener(_ -> dispose());
        closeButton.setPreferredSize(new Dimension(CLOSE_BUTTON_WIDTH, closeButton.getPreferredSize().height));
        JPanel buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);
        buttonPanel.add(closeButton); // Weirdly, the button needs to be in a panel, or it will not be centered.
        return buttonPanel;
    }

    private JPanel createDualPanel() {
        JPanel dualPanel = new JPanel();
        dualPanel.setOpaque(false);
        dualPanel.setLayout(new BoxLayout(dualPanel, BoxLayout.X_AXIS));
        dualPanel.add(createFortificationPanel());
        dualPanel.add(Box.createRigidArea(new Dimension(PADDING, 0)));
        dualPanel.add(createEnclavePanel());
        return dualPanel;
    }

    private JPanel createFortificationPanel() {
        JPanel panel = createBasicPanel(FORTIFYING);
        panel.setToolTipText(FORTIFYING_TOOL_TIP);
        JCheckBox checkBox = new JCheckBox();
        checkBox.setSelected(settings.isAllowingFortifying());
        checkBox.addActionListener(_ -> settings.setAllowFortifying(checkBox.isSelected()));
        panel.add(checkBox);
        return panel;
    }

    private JPanel createEnclavePanel() {
        JPanel panel = createBasicPanel(ENCLAVE);
        panel.setToolTipText(ENCLAVE_TOOL_TIP);
        JCheckBox checkBox = new JCheckBox();
        checkBox.setSelected(settings.isAllowingEnclaves());
        checkBox.addActionListener(_ -> settings.setAllowEnclaves(checkBox.isSelected()));
        panel.add(checkBox);
        return panel;
    }

    private JPanel createScoreSplittingPanel() {
        JPanel panel = createBasicPanel(SCORE_SPLITTING);
        panel.setToolTipText(SCORE_SPLITTING_TOOL_TIP);
        JCheckBox checkBox = new JCheckBox();
        checkBox.setSelected(settings.getSplitPatternScore());
        checkBox.addActionListener(_ -> settings.setSplitPatternScore(checkBox.isSelected()));
        panel.add(checkBox);
        return panel;
    }

    private void createHandOfTileButton(int numberOfTiles, JPanel panel, ButtonGroup group) {
        String description = numberOfTiles + (numberOfTiles == 1 ? CLASSIC : MULTI_TILE);
        JRadioButton button = new JRadioButton(description);
        button.setSelected(settings.getTilesPerPlayer() == numberOfTiles);
        button.addMouseListener((MouseClickListener) _ -> settings.setTilesPerPlayer(numberOfTiles));
        group.add(button);
        panel.add(button);
    }

    private JPanel createHandOfTilePanel() {
        JPanel panel = createBasicPanel(HAND);
        panel.setToolTipText(HAND_TOOL_TIP);
        ButtonGroup group = new ButtonGroup();
        for (int tiles = 1; tiles <= GameSettings.MAXIMAL_TILES_ON_HAND; tiles++) {
            createHandOfTileButton(tiles, panel, group);
        }
        return panel;
    }

    private void createPlacementRuleButton(TerrainType type, JPanel panel) {
        JCheckBox button = new JCheckBox(type.toReadableString());
        button.setSelected(settings.getMeepleRule(type));
        button.addMouseListener((MouseClickListener) _ -> settings.toggleMeepleRule(type));
        panel.add(button);
    }

    private JPanel createPlacementRulePanel() {
        JPanel panel = createBasicPanel(MEEPLE_RULES);
        panel.setToolTipText(MEEPLE_RULES_TOOL_TIP);
        for (TerrainType type : TerrainType.basicTerrain()) {
            createPlacementRuleButton(type, panel);
        }
        return panel;
    }

    private void createPlayerNumberButton(int numberOfPlayers, JPanel panel, ButtonGroup group) {
        JRadioButton button = new JRadioButton(numberOfPlayers + SPACE + PLAYERS);
        button.setSelected(settings.getNumberOfPlayers() == numberOfPlayers);
        button.addMouseListener((MouseClickListener) _ -> settings.setNumberOfPlayers(numberOfPlayers));
        group.add(button);
        panel.add(button);
    }

    private JPanel createPlayerNumberPanel() {
        JPanel panel = createBasicPanel(PLAYERS);
        ButtonGroup group = new ButtonGroup();
        for (int numberOfPlayers = 2; numberOfPlayers <= GameSettings.MAXIMAL_PLAYERS; numberOfPlayers++) {
            createPlayerNumberButton(numberOfPlayers, panel, group);
        }
        return panel;
    }

    private JPanel createPlayerPanel() {
        JPanel playerPanel = createBasicPanel();
        playerPanel.setLayout(new BoxLayout(playerPanel, BoxLayout.Y_AXIS));
        for (int i = 0; i < GameSettings.MAXIMAL_PLAYERS; i++) {
            playerPanel.add(createPlayerRow(i));
        }
        notifyChange(); // set label text and color
        return playerPanel;
    }

    private JPanel createPlayerRow(int playerNumber) {
        JPanel panel = new JPanel();
        playerPanels.add(panel);
        panel.setLayout(new FlowLayout(FlowLayout.LEFT));
        panel.setOpaque(false);
        panel.add(embolden(new JLabel(PLAYER + (playerNumber + 1) + COLON)));
        JComboBox<Difficulty> difficultyDropdown = new JComboBox<>(Difficulty.values());
        difficultyDropdown.setSelectedItem(settings.getDifficulty(playerNumber));
        difficultyDropdown.setEnabled(settings.isPlayerComputerControlled(playerNumber));
        difficultyDropdown.setToolTipText(DIFFICULTY_TOOL_TIP);
        difficultyDropdown.addActionListener(_ -> settings.setDifficulty((Difficulty) difficultyDropdown.getSelectedItem(), playerNumber));
        JCheckBox checkBox = new JCheckBox(AI_PLAYER);
        checkBox.setSelected(settings.isPlayerComputerControlled(playerNumber));
        checkBox.addActionListener(_ -> {
            settings.setPlayerComputerControlled(checkBox.isSelected(), playerNumber);
            difficultyDropdown.setEnabled(checkBox.isSelected()); // difficulty only applies to AI players!
        });
        panel.add(checkBox);
        panel.add(difficultyDropdown);
        panel.add(Box.createHorizontalStrut(BUTTON_HORIZONTAL_STRUT));
        JButton configurationButton = new JButton(CUSTOMIZE);
        configurationButton.addActionListener(scoreboard.getSettingsListener(playerNumber));
        panel.add(configurationButton);
        return panel;
    }

    private static String describeAIMoveDelay(int delayInMilliseconds) {
        if (delayInMilliseconds == 0) {
            return NO_AI_MOVE_DELAY;
        }
        return toSeconds(delayInMilliseconds) + SECONDS;
    }

    private JLabel embolden(JLabel label) {
        Font font = label.getFont();
        label.setFont(font.deriveFont(font.getStyle() | Font.BOLD));
        return label;
    }

    private static String toSeconds(int milliseconds) {
        BigDecimal seconds = BigDecimal.valueOf(milliseconds).divide(BigDecimal.valueOf(MILLISECONDS_PER_SECOND));
        return seconds.stripTrailingZeros().toPlainString(); // locale independent and without trailing zeros!
    }
}
