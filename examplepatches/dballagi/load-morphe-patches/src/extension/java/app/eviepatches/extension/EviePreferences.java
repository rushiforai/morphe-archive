package app.eviepatches.extension;

import java.io.IOException;

public final class EviePreferences {
    public static final String MENU_THEME = "load_patches_menu_theme";
    public static final String FOLDER_SIZE = "load_patches_folder_size";
    public static final String FOLDER_COLOUR = "load_patches_folder_colour";
    public static final String ICON_SIZE_PREFIX = "load_patches_icon_size:";
    public static final String LOCATION_ENABLED = "load_patches_location_enabled";

    private EviePreferences() {}

    public static boolean validMenuTheme(Object value) {
        return value instanceof Integer && (Integer) value >= 0 && (Integer) value <= 2;
    }

    public static void validate(String group, String key, String type, Object value) throws IOException {
        boolean theme = MENU_THEME.equals(key);
        boolean size = FOLDER_SIZE.equals(key) || key.startsWith(ICON_SIZE_PREFIX);
        boolean colour = FOLDER_COLOUR.equals(key);
        boolean location = LOCATION_ENABLED.equals(key);
        if (!theme && !size && !colour && !location) return;
        boolean valid;
        if (location) {
            valid = "boolean".equals(type) && value instanceof Boolean;
        } else {
            valid = "int".equals(type) && value instanceof Number;
            if (valid) {
                Number number = (Number) value;
                long integer = number.longValue();
                valid = integer >= Integer.MIN_VALUE && integer <= Integer.MAX_VALUE
                        && number.doubleValue() == integer;
                if (theme) valid &= integer >= 0 && integer <= 2;
                if (size) valid &= integer >= 50 && integer <= 125 && integer % 5 == 0;
            }
        }
        if (!"settings_storage".equals(group) || !valid) {
            throw new IOException("Invalid patched preference: " + key);
        }
    }
}
