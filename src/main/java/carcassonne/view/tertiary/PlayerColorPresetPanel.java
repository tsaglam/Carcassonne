package carcassonne.view.tertiary;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.GridLayout;
import java.util.EnumMap;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.colorchooser.AbstractColorChooserPanel;

import carcassonne.model.terrain.TerrainType;
import carcassonne.settings.PlayerColor;
import carcassonne.settings.PlayerColorPreset;
import carcassonne.view.PaintShop;
import carcassonne.view.util.MouseClickListener;
import carcassonne.view.util.RoundedPanel;
import carcassonne.view.util.SwingColors;

/**
 * Color chooser tab with the preset player colors.
 * @author Timur Saglam
 */
public class PlayerColorPresetPanel extends AbstractColorChooserPanel {
    private static final long serialVersionUID = -4120931688402219183L;
    private static final String DISPLAY_NAME = "Presets";
    private static final int ROWS = 2;
    private static final int COLUMNS = 6;
    private static final int GRID_GAP = 4;
    private static final int PADDING = 8;
    private static final int ICON_SIZE = 36;
    private static final int LABEL_GAP = 3;
    private static final int CARD_VERTICAL_PADDING = 6;
    private static final int CARD_HORIZONTAL_PADDING = 10;
    private static final int OPTION_PADDING = 5;
    private static final int OPTION_BOTTOM_PADDING = 4;
    private static final Color SELECTED_BACKGROUND = new Color(0, 0, 0, 28);
    private static final Color UNSELECTED_BACKGROUND = new Color(0, 0, 0, 0);
    private final Map<PlayerColorPreset, JPanel> options = new EnumMap<>(PlayerColorPreset.class);

    @Override
    public void updateChooser() {
        Color selected = getColorFromModel();
        for (Map.Entry<PlayerColorPreset, JPanel> entry : options.entrySet()) {
            JPanel option = entry.getValue();
            if (entry.getKey().getColor().equals(SwingColors.toPlayerColor(selected))) {
                option.setBackground(SELECTED_BACKGROUND);
            } else {
                option.setBackground(UNSELECTED_BACKGROUND);
            }
        }
    }

    @Override
    public String getDisplayName() {
        return DISPLAY_NAME;
    }

    @Override
    public Icon getSmallDisplayIcon() {
        return null; // no icon in the tab!
    }

    @Override
    public Icon getLargeDisplayIcon() {
        return null; // no icon in the tab!
    }

    @Override
    protected void buildChooser() {
        setLayout(new GridLayout(ROWS, COLUMNS, GRID_GAP, GRID_GAP));
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING));
        for (PlayerColorPreset preset : PlayerColorPreset.values()) {
            add(createOption(preset));
        }
    }

    private JPanel createOption(PlayerColorPreset preset) {
        PlayerColor color = preset.getColor();
        JPanel card = new RoundedPanel();
        card.setLayout(new BorderLayout());
        card.setBackground(SwingColors.light(color));
        card.setBorder(
                BorderFactory.createEmptyBorder(CARD_VERTICAL_PADDING, CARD_HORIZONTAL_PADDING, CARD_VERTICAL_PADDING, CARD_HORIZONTAL_PADDING));
        card.add(new JLabel(PaintShop.getColoredMeeple(TerrainType.CASTLE, SwingColors.of(color), ICON_SIZE)), BorderLayout.CENTER);
        JLabel label = new JLabel(preset.getName(), SwingConstants.CENTER);
        label.setForeground(SwingColors.text(color));
        JPanel option = new RoundedPanel(); // darker background marks the selection
        option.setLayout(new BorderLayout(0, LABEL_GAP));
        option.setBorder(BorderFactory.createEmptyBorder(OPTION_PADDING, OPTION_PADDING, OPTION_BOTTOM_PADDING, OPTION_PADDING));
        option.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        option.add(card, BorderLayout.CENTER);
        option.add(label, BorderLayout.SOUTH);
        option.addMouseListener((MouseClickListener) _ -> getColorSelectionModel().setSelectedColor(SwingColors.of(color)));
        options.put(preset, option);
        return option;
    }
}
