package carcassonne.view.tertiary;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.GridLayout;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.colorchooser.AbstractColorChooserPanel;

import carcassonne.model.terrain.TerrainType;
import carcassonne.settings.PlayerColor;
import carcassonne.view.PaintShop;
import carcassonne.view.util.MouseClickListener;
import carcassonne.view.util.RoundedPanel;

/**
 * Color chooser tab with preset player colors, each shown as a meeple on its light color and its name in its text
 * color.
 * @author Timur Saglam
 */
public class PresetColorPanel extends AbstractColorChooserPanel {
    private static final long serialVersionUID = -4120931688402219183L; // generated serial UID
    private static final String DISPLAY_NAME = "Presets";
    private static final int ROWS = 2;
    private static final int COLUMNS = 6;
    private static final int GRID_GAP = 4;
    private static final int PADDING = 8;
    private static final int ICON_SIZE = 36;
    private static final int LABEL_GAP = 3;
    private static final int CARD_VERTICAL_PADDING = 6;
    private static final int CARD_HORIZONTAL_PADDING = 10;
    private static final int SWATCH_PADDING = 5;
    private static final int SWATCH_BOTTOM_PADDING = 4;
    private static final Color SELECTED_BACKGROUND = new Color(0, 0, 0, 28);
    private static final Color UNSELECTED_BACKGROUND = new Color(0, 0, 0, 0);
    private static final Map<String, PlayerColor> PRESETS = new LinkedHashMap<>();
    static {
        PRESETS.put("Blue", PlayerColor.BLUE);
        PRESETS.put("Red", PlayerColor.RED);
        PRESETS.put("Green", PlayerColor.GREEN);
        PRESETS.put("Orange", PlayerColor.ORANGE);
        PRESETS.put("Purple", PlayerColor.PURPLE);
        PRESETS.put("Sky", new PlayerColor(52, 124, 169));
        PRESETS.put("Teal", new PlayerColor(21, 113, 113));
        PRESETS.put("Olive", new PlayerColor(130, 117, 37));
        PRESETS.put("Brown", new PlayerColor(106, 66, 37));
        PRESETS.put("Navy", new PlayerColor(33, 53, 102));
        PRESETS.put("Rose", new PlayerColor(152, 66, 96));
        PRESETS.put("Graphite", new PlayerColor(62, 67, 72));
    }
    private final Map<PlayerColor, JPanel> swatches = new LinkedHashMap<>();

    @Override
    public void updateChooser() {
        Color selected = getColorFromModel();
        swatches.forEach((color, swatch) -> {
            if (color.getRGB() == selected.getRGB()) {
                swatch.setBackground(SELECTED_BACKGROUND);
            } else {
                swatch.setBackground(UNSELECTED_BACKGROUND);
            }
            swatch.repaint();
        });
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
        PRESETS.forEach((name, color) -> add(createSwatch(name, color)));
    }

    private JPanel createSwatch(String name, PlayerColor color) {
        JPanel card = new RoundedPanel();
        card.setLayout(new BorderLayout());
        card.setBackground(color.lightColor());
        card.setBorder(
                BorderFactory.createEmptyBorder(CARD_VERTICAL_PADDING, CARD_HORIZONTAL_PADDING, CARD_VERTICAL_PADDING, CARD_HORIZONTAL_PADDING));
        card.add(new JLabel(PaintShop.getColoredMeeple(TerrainType.CASTLE, color, ICON_SIZE)), BorderLayout.CENTER);
        JLabel label = new JLabel(name, SwingConstants.CENTER);
        label.setForeground(color.textColor());
        JPanel swatch = new RoundedPanel(); // darker background marks the selection
        swatch.setLayout(new BorderLayout(0, LABEL_GAP));
        swatch.setBackground(UNSELECTED_BACKGROUND);
        swatch.setBorder(BorderFactory.createEmptyBorder(SWATCH_PADDING, SWATCH_PADDING, SWATCH_BOTTOM_PADDING, SWATCH_PADDING));
        swatch.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        swatch.add(card, BorderLayout.CENTER);
        swatch.add(label, BorderLayout.SOUTH);
        swatch.addMouseListener((MouseClickListener) _ -> getColorSelectionModel().setSelectedColor(color));
        swatches.put(color, swatch);
        return swatch;
    }
}
