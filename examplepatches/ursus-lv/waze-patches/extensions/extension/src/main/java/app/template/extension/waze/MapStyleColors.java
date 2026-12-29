package app.template.extension.waze;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Reads and changes the named colors of a map style file of Waze.
 *
 * Such a file is a Lua script. Its named colors are in a table called Palette, and the script
 * computes all other colors from these. Colors are written here as #RRGGBB or #RRGGBBAA.
 */
final class MapStyleColors {
    private static final String TABLE_START = "local Palette";
    private static final String TABLE_END = "\n}";

    /** Such as "parks = rgb(0xBEF2C9)". Lines that are commented out start with "--". */
    private static final Pattern ENTRY = Pattern.compile(
            "^([ \\t]*)(\\w+)(\\s*=\\s*)(rgba?)\\(0x([0-9A-Fa-f]+)\\)", Pattern.MULTILINE);
    private static final Pattern COLOR = Pattern.compile("#(?:[0-9A-Fa-f]{6}|[0-9A-Fa-f]{8})");

    private MapStyleColors() {
    }

    /** The colors by name, in the order of the file. */
    static Map<String, String> read(String style) {
        Map<String, String> colors = new LinkedHashMap<>();
        Matcher entry = ENTRY.matcher(style.substring(tableStart(style), tableEnd(style)));
        while (entry.find()) {
            StringBuilder digits = new StringBuilder(entry.group(5).toUpperCase(Locale.ROOT));
            int length = entry.group(4).equals("rgba") ? 8 : 6;
            while (digits.length() < length) digits.insert(0, '0');
            colors.put(entry.group(2), "#" + digits);
        }
        if (colors.isEmpty()) throw new IllegalArgumentException("Waze's map style has no colors");
        return colors;
    }

    /** Returns the style with these colors. Names that the style does not have are left out. */
    static String write(String style, Map<String, String> colors) {
        int start = tableStart(style);
        int end = tableEnd(style);
        Matcher entry = ENTRY.matcher(style.substring(start, end));
        StringBuffer table = new StringBuffer();
        while (entry.find()) {
            String color = colors.get(entry.group(2));
            String line = entry.group();
            if (color != null) {
                // Checked again, because this text becomes part of a script.
                String digits = check(entry.group(2), color).substring(1);
                line = entry.group(1) + entry.group(2) + entry.group(3)
                        + (digits.length() == 8 ? "rgba" : "rgb") + "(0x" + digits + ")";
            }
            entry.appendReplacement(table, Matcher.quoteReplacement(line));
        }
        entry.appendTail(table);
        return style.substring(0, start) + table + style.substring(end);
    }

    /** Returns the color in upper case. */
    static String check(String name, Object color) {
        if (!(color instanceof String) || !COLOR.matcher((String) color).matches()) {
            throw new IllegalArgumentException("\"" + name + "\" has to be a color such as #BEF2C9, not "
                    + color);
        }
        return ((String) color).toUpperCase(Locale.ROOT);
    }

    /** Returns the color as Android writes it, with the transparency first. */
    static int toInt(String color) {
        long value = Long.parseLong(color.substring(1), 16);
        return color.length() == 7 ? (int) (0xFF000000L | value)
                : (int) (value << 24 | value >> 8);
    }

    /** Returns the color as it is written here. It has no transparency if it is not needed. */
    static String toText(int color) {
        String text = String.format(Locale.ROOT, "#%06X", color & 0xFFFFFF);
        int alpha = color >>> 24;
        return alpha == 255 ? text : text + String.format(Locale.ROOT, "%02X", alpha);
    }

    private static int tableStart(String style) {
        int start = style.indexOf(TABLE_START);
        if (start < 0) throw new IllegalArgumentException("Waze's map style has no color table");
        return start;
    }

    private static int tableEnd(String style) {
        int end = style.indexOf(TABLE_END, tableStart(style));
        if (end < 0) throw new IllegalArgumentException("Waze's map style has no color table");
        return end;
    }
}
