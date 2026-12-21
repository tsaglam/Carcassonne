package carcassonne.settings;

/**
 * Defines preset player colors, the first five of which are the default colors of the players.
 * @author Timur Saglam
 */
public enum PlayerColorPreset {
    BLUE("Blue", 12, 84, 160),
    RED("Red", 151, 37, 39),
    GREEN("Green", 53, 108, 56),
    ORANGE("Orange", 165, 85, 6),
    PURPLE("Purple", 112, 48, 108),
    SKY("Sky", 52, 124, 169),
    TEAL("Teal", 21, 113, 113),
    OLIVE("Olive", 130, 117, 37),
    BROWN("Brown", 106, 66, 37),
    NAVY("Navy", 33, 53, 102),
    ROSE("Rose", 152, 66, 96),
    GRAPHITE("Graphite", 62, 67, 72);

    private final String displayName;
    private final PlayerColor color;

    PlayerColorPreset(String displayName, int red, int green, int blue) {
        this.displayName = displayName;
        color = new PlayerColor(red, green, blue);
    }

    /**
     * Getter for the display name of the preset.
     * @return the display name.
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Getter for the player color of the preset.
     * @return the player color.
     */
    public PlayerColor getColor() {
        return color;
    }
}
