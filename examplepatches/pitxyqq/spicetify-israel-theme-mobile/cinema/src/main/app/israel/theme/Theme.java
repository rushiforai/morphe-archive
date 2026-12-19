package app.israel.theme;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** The three palettes, with the colors of this repository's color.ini files. */
public enum Theme {
    BLUE("blue", "Flag Blue", "Blue",
            "040A18 0E1D3D 0E1D3D 12295A 1A3A7E EDF3FF 9DB2D8 3D7BFF A9CEFF 000000 2B4A86 A9CEFF 1A3A7E 1A3A7E B3261E 000000"),
    GOLD("gold", "Jerusalem Gold", "Gold",
            "110C03 2C200A 2C200A 3A2A0D 4D3912 FFF8E6 DCC58E E8B923 FFD96B 000000 6B5622 FFD96B 4D3912 4D3912 B3261E 000000"),
    IVORY("ivory", "Desert Ivory", "Ivory",
            "100F0D 27251F 27251F 38342D 4A453C F6F1E4 CFC7B2 E6DCC4 FFF6DF 000000 6E6858 E6DCC4 4A453C 4A453C B3261E 000000");

    /** Apart from the enum, whose constants are made before its own static fields. */
    private static final class Names {
        static final String[] ROLES = {"main", "main-elevated", "card", "highlight", "highlight-elevated", "text",
                "subtext", "button", "button-active", "on-button", "button-disabled", "selected-row", "tab-active",
                "notification", "notification-error", "shadow"};
    }

    public final String key;
    public final String label;
    public final String shortName;
    /** ARGB colors by Spicetify's color.ini names. */
    public final Map<String, Integer> roles;

    Theme(String key, String label, String shortName, String colors) {
        this.key = key;
        this.label = label;
        this.shortName = shortName;
        Map<String, Integer> roles = new LinkedHashMap<>();
        String[] values = colors.split(" ");
        for (int i = 0; i < values.length; i++) roles.put(Names.ROLES[i], 0xFF000000 | Integer.parseInt(values[i], 16));
        this.roles = Collections.unmodifiableMap(roles);
    }

    /** The palette with this key, or Flag Blue. */
    public static Theme of(String key) {
        for (Theme theme : values()) {
            if (theme.key.equals(key)) return theme;
        }
        return BLUE;
    }
}
