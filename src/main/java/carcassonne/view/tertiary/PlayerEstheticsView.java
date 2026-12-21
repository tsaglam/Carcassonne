package carcassonne.view.tertiary;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JColorChooser;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.UIManager;
import javax.swing.colorchooser.AbstractColorChooserPanel;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import carcassonne.model.terrain.TerrainType;
import carcassonne.settings.GameSettings;
import carcassonne.settings.PlayerColor;
import carcassonne.view.PaintShop;
import carcassonne.view.main.MainView;
import carcassonne.view.util.GameMessage;
import carcassonne.view.util.RoundedPanel;
import carcassonne.view.util.ThreadingUtil;

/**
 * Custom UI for the cosmetic player settings. Allows changing the name and the color of a player.
 * @author Timur Saglam
 */
public class PlayerEstheticsView extends JDialog implements ChangeListener, ActionListener {
    private static final int MEEPLE_PREVIEW_SIZE = 30;
    private static final int PADDING = 8;
    private static final int TITLE_GAP = 6;
    private static final int PREVIEW_GAP = 16;
    private static final int PREVIEW_CARD_MARGIN = 10;
    private static final float PREVIEW_NAME_SIZE = 15f;
    private static final List<String> CHOOSER_PANEL_NAME_KEYS = List.of("ColorChooser.swatchesNameText", "ColorChooser.hsvNameText",
            "ColorChooser.rgbNameText");
    private static final long serialVersionUID = 1293883978626527260L; // generated serial UID
    private static final String CHANGE_COLOR = "Choose Meeple Color:";
    private static final String EMPTY_NAME = "The player name cannot be empty!";
    private static final String ACCEPT_CHANGES = "Accept Changes";
    private static final String CHANGE_NAME = "Choose Player Name:";
    private JColorChooser colorChooser;
    private Map<TerrainType, JLabel> labelMap;
    private final GameSettings settings;
    private final int playerNumber;
    private JTextField nameTextField;
    private JPanel previewCard;
    private JLabel previewName;

    /**
     * Creates a new player settings UI for a specific player.
     * @param playerNumber is the number of the player.
     * @param settings are the game settings which are modified based on the user interaction with this UI.
     * @param mainView is the main user interface.
     */
    public PlayerEstheticsView(int playerNumber, GameSettings settings, MainView mainView) {
        super(mainView);
        this.playerNumber = playerNumber;
        this.settings = settings;
        JPanel mainPanel = new JPanel(new BorderLayout(0, PADDING));
        mainPanel.setBackground(Color.LIGHT_GRAY);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING));
        setContentPane(mainPanel);
        createNamePanel();
        createCloseButton();
        setModalityType(ModalityType.APPLICATION_MODAL);
    }

    /**
     * Updates the name and color of the correlating player and then makes the UI visible.
     */
    public void updateAndShow() {
        if (colorChooser == null) { // create JColorChooser on demand for optimal performance
            createColorChooser();
            pack(); // adapt UI size to content
            setLocationRelativeTo(null); // place UI in the center of the screen
        }
        colorChooser.setColor(settings.getPlayerColor(playerNumber));
        nameTextField.setText(settings.getPlayerName(playerNumber));
        setVisible(true);
    }

    @Override
    public void stateChanged(ChangeEvent event) {
        for (TerrainType terrain : TerrainType.basicTerrain()) {
            ThreadingUtil.runAndCallback(() -> PaintShop.getColoredMeeple(terrain, colorChooser.getColor(), MEEPLE_PREVIEW_SIZE),
                    it -> labelMap.get(terrain).setIcon(it)); // Update the preview labels.
        }
        updatePreviewColors();
    }

    @Override
    public void actionPerformed(ActionEvent event) {
        if (nameTextField.getText().isEmpty()) {
            GameMessage.showMessage(EMPTY_NAME);
        } else {
            ThreadingUtil.runAndCallback(() -> {
                settings.setPlayerName(nameTextField.getText(), playerNumber);
                settings.setPlayerColor(colorChooser.getColor(), playerNumber);
            }, () -> setVisible(false));
        }
    }

    private void createNamePanel() {
        nameTextField = new JTextField();
        JPanel namePanel = createCard(CHANGE_NAME);
        namePanel.add(nameTextField, BorderLayout.CENTER);
        add(namePanel, BorderLayout.NORTH);
    }

    private void createColorChooser() {
        colorChooser = new JColorChooser();
        colorChooser.setChooserPanels(selectChooserPanels(colorChooser));
        colorChooser.setOpaque(false);
        colorChooser.getSelectionModel().addChangeListener(this);
        colorChooser.setPreviewPanel(createMeeplePreview());
        JPanel colorPanel = createCard(CHANGE_COLOR);
        colorPanel.add(colorChooser, BorderLayout.CENTER);
        add(colorPanel, BorderLayout.CENTER);
    }

    private JPanel createMeeplePreview() {
        JPanel previewPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, PREVIEW_GAP, 0));
        previewPanel.setOpaque(false);
        labelMap = new EnumMap<>(TerrainType.class);
        for (TerrainType terrain : TerrainType.basicTerrain()) {
            JLabel label = new JLabel();
            labelMap.put(terrain, label);
            previewPanel.add(label);
        }
        previewCard = new RoundedPanel(); // shows the light player color
        previewCard.setPreferredSize(new Dimension(MEEPLE_PREVIEW_SIZE + PREVIEW_CARD_MARGIN, MEEPLE_PREVIEW_SIZE + PREVIEW_CARD_MARGIN));
        previewPanel.add(previewCard);
        previewName = new JLabel(); // shows the name in the text player color
        previewName.setFont(previewName.getFont().deriveFont(Font.BOLD, PREVIEW_NAME_SIZE));
        previewPanel.add(previewName);
        nameTextField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent event) {
                updatePreviewColors();
            }

            @Override
            public void removeUpdate(DocumentEvent event) {
                updatePreviewColors();
            }

            @Override
            public void changedUpdate(DocumentEvent event) {
                updatePreviewColors();
            }
        });
        return previewPanel;
    }

    private void updatePreviewColors() {
        PlayerColor color = new PlayerColor(colorChooser.getColor());
        previewCard.setBackground(color.lightColor());
        previewCard.repaint();
        previewName.setForeground(color.textColor());
        previewName.setText(nameTextField.getText());
    }

    private void createCloseButton() {
        JButton closeButton = new JButton(ACCEPT_CHANGES);
        closeButton.addActionListener(this);
        JPanel buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);
        buttonPanel.add(closeButton);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private JPanel createCard(String title) {
        JPanel card = new RoundedPanel();
        card.setLayout(new BorderLayout(0, TITLE_GAP));
        card.setBorder(BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING));
        JLabel label = new JLabel(title);
        label.setFont(label.getFont().deriveFont(Font.BOLD));
        card.add(label, BorderLayout.NORTH);
        return card;
    }

    private static AbstractColorChooserPanel[] selectChooserPanels(JColorChooser chooser) {
        List<String> names = CHOOSER_PANEL_NAME_KEYS.stream().map(UIManager::getString).toList();
        List<AbstractColorChooserPanel> panels = new ArrayList<>(
                Arrays.stream(chooser.getChooserPanels()).filter(it -> names.contains(it.getDisplayName())).toList());
        if (panels.isEmpty()) {
            panels.addAll(Arrays.asList(chooser.getChooserPanels())); // keep all panels if the look and feel names them differently!
        }
        panels.addFirst(new PresetColorPanel());
        return panels.toArray(AbstractColorChooserPanel[]::new);
    }
}
