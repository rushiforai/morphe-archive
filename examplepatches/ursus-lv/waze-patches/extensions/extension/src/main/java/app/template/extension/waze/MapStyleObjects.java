package app.template.extension.waze;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Reads and changes how Waze's map styles draw each type of object: roads, areas, route lines and
 * labels.
 *
 * Waze has steps for how far the map is zoomed out. A step only has the values that differ from
 * the step before it. Events also have steps for the part of the screen that they cover. The steps
 * and widths are in one Lua script for all styles (the structure). It takes the colors from the
 * script of the style, which computes them from the named colors that {@link MapStyleColors} reads.
 *
 * Values are passed in a map with keys such as "roads/street/20/width", "areas/generic_event/20%/color"
 * and "general/nav_selected_thickness".
 */
final class MapStyleObjects {
    /** Values that don't belong to a type of object. */
    static final String GENERAL = "general";

    private static final double MAX_NUMBER = 100;

    private enum Type {COLOR, NUMBER, WHOLE_NUMBER, BOOLEAN, VISIBILITY}

    private static final class Field {
        final String name;
        final Type type;
        /** Waze refuses a style that uses the field for an area. */
        final boolean onlyLines;

        Field(String name, Type type, boolean onlyLines) {
            this.name = name;
            this.type = type;
            this.onlyLines = onlyLines;
        }
    }

    /** What Waze uses with some named colors. */
    static final class Values {
        final Map<String, String> values = new LinkedHashMap<>();
        /** Such as "roads/street/20". A step can be without values. */
        private final Set<String> steps = new HashSet<>();
    }

    /**
     * The sections of the JSON file, with the names in the file and Waze's names. The base colors are
     * at the same level, so a section can't have the name of one, such as "labels".
     */
    private static final Map<String, Map<String, String>> SECTIONS = new LinkedHashMap<>();
    private static final Map<String, Field> FIELDS = new LinkedHashMap<>();
    /** These keep Waze's names. */
    private static final Map<String, Type> GENERAL_FIELDS = new LinkedHashMap<>();

    static {
        Map<String, String> roads = section("roads");
        // The names of the base colors.
        roads.put("freeways", "Freeways");
        roads.put("primary", "Primary");
        roads.put("secondary", "Secondary");
        roads.put("highways", "Highways");
        roads.put("street", "Streets");
        roads.put("private", "Private");
        roads.put("trails4x4", "4X4 Trails");
        roads.put("alleys", "Alleys");
        // Waze also uses these values for exits.
        roads.put("ramps", "Ramps");
        roads.put("parking", "Parking");
        roads.put("railroads", "Railroads");
        roads.put("ferry", "Ferry");
        roads.put("pedestrian", "Pedestrian");
        roads.put("trails", "Trails");
        roads.put("walkway", "Walkway");

        Map<String, String> areas = section("areas");
        areas.put("cities", "Cities");
        areas.put("islands", "Islands");
        areas.put("parks", "Parks");
        areas.put("sea", "Sea");
        areas.put("lakes", "Lakes");
        areas.put("rivers", "Rivers");
        areas.put("stations", "Stations");
        areas.put("parking_lots", "ParkingLot");
        areas.put("parking_lots_pins", "ParkingLotPins");
        areas.put("venue_parking_lots", "VenueParkingLot");
        areas.put("generic_event", "GenericEvent");

        Map<String, String> routes = section("routes");
        for (String route : new String[]{"Navigation", "Navigation Arrow", "Stop Point",
                "Shared Navigation", "Shared Stop", "Route Snail", "Via Snail", "Shared Snail",
                "Shared Via Snail", "Route Detour", "Route Preview Selected",
                "Route Preview Unselected", "Alt Green Selected", "Alt Green Unselected",
                "Alt Blue Selected", "Alt Blue Unselected", "Alt Orange Selected",
                "Alt Orange Unselected", "Carpool Ride", "Carpool Direct", "Recording", "Recorded"}) {
            routes.put(route.toLowerCase(Locale.ROOT).replace(' ', '_'), route);
        }

        section("pins").put("ad_pin_business_name", "AdPinBusinessName");

        FIELDS.put("width", new Field("thickness", Type.NUMBER, false));
        FIELDS.put("color", new Field("color", Type.COLOR, false));
        FIELDS.put("outline_width", new Field("border_width", Type.NUMBER, true));
        FIELDS.put("outline_color", new Field("border_color", Type.COLOR, false));
        FIELDS.put("label_visibility", new Field("label_visibility", Type.VISIBILITY, false));
        FIELDS.put("label_size", new Field("label_size", Type.WHOLE_NUMBER, false));
        FIELDS.put("label_color", new Field("label_color", Type.COLOR, false));
        FIELDS.put("label_background_color", new Field("label_bgcolor", Type.COLOR, false));
        FIELDS.put("label_outline_color", new Field("label_outline_color", Type.COLOR, false));
        FIELDS.put("label_bold", new Field("label_bold", Type.BOOLEAN, false));
        FIELDS.put("label_uppercase", new Field("label_uppercase", Type.BOOLEAN, false));
        FIELDS.put("shield_scale", new Field("shield_scale_factor", Type.NUMBER, true));

        GENERAL_FIELDS.put("global_color_mod", Type.COLOR);
        GENERAL_FIELDS.put("nav_selected_thickness", Type.NUMBER);
        GENERAL_FIELDS.put("nav_not_selected_thickness", Type.NUMBER);
        GENERAL_FIELDS.put("nav_arrow_length_meters", Type.NUMBER);
        GENERAL_FIELDS.put("nav_arrow_head_width_factor", Type.NUMBER);
        GENERAL_FIELDS.put("routing_label_size", Type.WHOLE_NUMBER);
        GENERAL_FIELDS.put("label_shields_max_count", Type.WHOLE_NUMBER);
    }

    private static final Pattern COMMENT = Pattern.compile("--[^\\n]*");
    private static final Pattern STEP = Pattern.compile("(?:MinZoom|(?:Last)?Zoom\\s*\\((\\d+)\\)"
            + "|ScreenSizePercentage\\s*\\((\\d+)\\))\\s*\\{([^}]*)\\}");
    /** Such as "Colors.Street.strong_fill". */
    private static final Pattern COLOR_REFERENCE = Pattern.compile("Colors\\.(\\w+)\\.(\\w+)");
    /** Such as "FontSizes.big". */
    private static final Pattern NUMBER_REFERENCE = Pattern.compile("(\\w+)\\.(\\w+)");
    private static final Pattern VISIBILITY = Pattern.compile("all|shield_only|none");
    private static final String VISIBILITIES = "LabelVisibility.";
    private static final Pattern NUMBER = Pattern.compile("\\d+(?:\\.\\d+)?");
    /** Such as "color.lighten(0.1,Palette.street)". The last part can be another call. */
    private static final Pattern CALL = Pattern.compile("color\\.(\\w+)\\((-?[\\d.]+),(.*)\\)");
    private static final Pattern LITERAL = Pattern.compile("rgba?\\(0x([0-9A-Fa-f]+)\\)");

    /** Uses the values that addTo puts in the script of a style. */
    private static final String STRUCTURE_ADDITION = "\n"
            + "for _, change in ipairs(MorpheObjects or {}) do\n"
            + "\tfor _, step in pairs(_categories[change[1]] or {}) do\n"
            + "\t\tif type(step) == \"table\" and step[change[2]] == change[3] then\n"
            + "\t\t\tstep[change[4]] = change[5]\n"
            + "\t\tend\n"
            + "\tend\n"
            + "end\n"
            + "for key, value in pairs(MorpheGeneral or {}) do\n"
            + "\t_general[key] = value\n"
            + "end\n";

    private MapStyleObjects() {
    }

    private static Map<String, String> section(String name) {
        Map<String, String> section = new LinkedHashMap<>();
        SECTIONS.put(name, section);
        return section;
    }

    /** The sections with types of objects, so without the general one. */
    static Set<String> sections() {
        return SECTIONS.keySet();
    }

    /** Whether it is a key of this class, and not the name of a base color. */
    static boolean isKey(String key) {
        return key.contains("/");
    }

    /** Returns the values that Waze uses with these named colors. */
    static Values read(String style, String structure, Map<String, String> colors) {
        String plainStyle = COMMENT.matcher(style).replaceAll("");
        String plainStructure = COMMENT.matcher(structure).replaceAll("");
        Values result = new Values();

        String general = between(plainStructure, "\nGeneral {", "\n}");
        for (Map.Entry<String, Type> field : GENERAL_FIELDS.entrySet()) {
            String value = value(general, field.getKey(), field.getValue(), plainStyle, plainStructure, colors);
            if (value != null) result.values.put(GENERAL + "/" + field.getKey(), value);
        }
        SECTIONS.forEach((section, objects) -> objects.forEach((object, category) -> {
            Matcher step = STEP.matcher(
                    between(plainStructure, "\nCategory(\"" + category + "\")", "\n}"));
            while (step.find()) {
                String name = step.group(1) != null ? step.group(1)
                        : step.group(2) != null ? step.group(2) + "%" : "0";
                String key = section + "/" + object + "/" + name;
                result.steps.add(key);
                FIELDS.forEach((fieldName, field) -> {
                    String value = value(step.group(3), field.name, field.type, plainStyle,
                            plainStructure, colors);
                    if (value != null) result.values.put(key + "/" + fieldName, value);
                });
            }
        }));
        return result;
    }

    /** Returns a value of the general section as it is saved. */
    static String checkGeneral(String field, Object value) {
        Type type = GENERAL_FIELDS.get(field);
        if (type == null) {
            throw new IllegalArgumentException("\"" + field + "\" is not known. Use "
                    + String.join(", ", GENERAL_FIELDS.keySet()));
        }
        return check(field, type, value);
    }

    /** Returns the value as it is saved. */
    static String check(String section, String object, String step, String field, Object value,
                        Values known) {
        String name = object + " " + step + " " + field;
        if (!SECTIONS.get(section).containsKey(object)) {
            throw new IllegalArgumentException("Waze has no \"" + object + "\" in \"" + section + "\"");
        }
        if (!known.steps.contains(section + "/" + object + "/" + step)) {
            throw new IllegalArgumentException("\"" + object + "\" has no step \"" + step + "\"");
        }
        Field found = FIELDS.get(field);
        if (found == null) {
            throw new IllegalArgumentException("\"" + name + "\" is not known. Use "
                    + String.join(", ", FIELDS.keySet()));
        }
        // Waze refuses the whole style if a field is used where it does not belong.
        if (found.onlyLines && section.equals("areas")
                || step.endsWith("%") && !field.equals("color") && !field.equals("label_visibility")) {
            throw new IllegalArgumentException("\"" + name + "\" can't be used by Waze");
        }
        return check(name, found.type, value);
    }

    static String checkWidth(String name, Object value) {
        return check(name, Type.NUMBER, value);
    }

    private static String check(String name, Type type, Object value) {
        switch (type) {
            case COLOR:
                return MapStyleColors.check(name, value);
            case BOOLEAN:
                if (value instanceof Boolean) return value.toString();
                throw new IllegalArgumentException("\"" + name + "\" has to be true or false, not " + value);
            case VISIBILITY:
                if (value instanceof String && VISIBILITY.matcher((String) value).matches()) {
                    return (String) value;
                }
                throw new IllegalArgumentException("\"" + name + "\" has to be \"all\", \"shield_only\" or "
                        + "\"none\", not " + value);
            default:
                double number = value instanceof Number ? ((Number) value).doubleValue() : -1;
                boolean isWhole = type == Type.WHOLE_NUMBER;
                if (!(number >= 0 && number <= MAX_NUMBER) || isWhole && number != Math.rint(number)) {
                    throw new IllegalArgumentException("\"" + name + "\" has to be a "
                            + (isWhole ? "whole " : "") + "number from 0 to 100, not " + value);
                }
                return number(String.format(Locale.ROOT, "%.2f", number));
        }
    }

    /** Returns the value for the JSON file. */
    static Object toJsonValue(String key, String value) {
        switch (type(key)) {
            case NUMBER:
            case WHOLE_NUMBER:
                return Double.valueOf(value);
            case BOOLEAN:
                return Boolean.valueOf(value);
            default:
                return value;
        }
    }

    private static Type type(String key) {
        String field = key.substring(key.lastIndexOf('/') + 1);
        Type type = key.startsWith(GENERAL + "/") ? GENERAL_FIELDS.get(field)
                : FIELDS.containsKey(field) ? FIELDS.get(field).type : null;
        if (type == null) throw new IllegalArgumentException("Unknown value " + key);
        return type;
    }

    /** Returns the script of a style with the changed values, for the changed structure. */
    static String addTo(String style, Map<String, String> changes) {
        StringBuilder objects = new StringBuilder();
        StringBuilder general = new StringBuilder();
        for (Map.Entry<String, String> change : changes.entrySet()) {
            if (!isKey(change.getKey())) continue;
            String[] key = change.getKey().split("/");
            // Checked again, because this text becomes part of a script.
            String value = toScript(change.getKey(), change.getValue());
            if (key[0].equals(GENERAL)) {
                general.append('\t').append(key[1]).append(" = ").append(value).append(",\n");
                continue;
            }
            boolean isPercentage = key[2].endsWith("%");
            int step = Integer.parseInt(isPercentage ? key[2].substring(0, key[2].length() - 1) : key[2]);
            objects.append("\t{\"").append(SECTIONS.get(key[0]).get(key[1])).append("\", \"")
                    .append(isPercentage ? "_percentageValue" : "_zoomValue").append("\", ").append(step)
                    .append(", \"").append(FIELDS.get(key[3]).name).append("\", ").append(value)
                    .append("},\n");
        }
        String result = style;
        if (objects.length() > 0) result += "\nMorpheObjects = {\n" + objects + "}\n";
        if (general.length() > 0) result += "\nMorpheGeneral = {\n" + general + "}\n";
        return result;
    }

    private static String toScript(String key, String value) {
        Type type = type(key);
        switch (type) {
            case COLOR:
                String digits = MapStyleColors.check(key, value).substring(1);
                return (digits.length() == 8 ? "rgba" : "rgb") + "(0x" + digits + ")";
            case BOOLEAN:
                return Boolean.valueOf(value).toString();
            case VISIBILITY:
                return VISIBILITIES + check(key, type, value);
            default:
                if (!NUMBER.matcher(value).matches()) {
                    throw new IllegalArgumentException(key + " is not a number");
                }
                return value;
        }
    }

    static String changedStructure(String structure) {
        return structure + STRUCTURE_ADDITION;
    }

    /** Null if the step has no such field, or if it uses a color that the style does not have. */
    private static String value(String step, String field, Type type, String style, String structure,
                                Map<String, String> colors) {
        String value = find(step, field);
        if (value == null) return null;
        switch (type) {
            case COLOR:
                Matcher reference = COLOR_REFERENCE.matcher(value);
                if (reference.matches()) {
                    String table = style.substring(style.indexOf("\nColors = {"));
                    Matcher section = Pattern.compile("\\n\\s*" + reference.group(1)
                            + "\\s*=\\s*\\{([^}]*)\\}").matcher(table);
                    if (!section.find()) return null;
                    Matcher color = Pattern.compile("\\b" + reference.group(2) + "\\s*=\\s*([^\\n]+)")
                            .matcher(section.group(1));
                    if (!color.find()) return null;
                    value = color.group(1);
                }
                value = value.replaceAll("\\s", "");
                if (value.endsWith(",")) value = value.substring(0, value.length() - 1);
                return toText(compute(value, colors));
            case BOOLEAN:
                return Boolean.valueOf(value).toString();
            case VISIBILITY:
                return value.substring(VISIBILITIES.length());
            default:
                Matcher constant = NUMBER_REFERENCE.matcher(value);
                if (!NUMBER.matcher(value).matches() && constant.matches()) {
                    value = find(between(structure, "\n" + constant.group(1) + " = {", "\n}"),
                            constant.group(2));
                }
                return number(value);
        }
    }

    private static String find(String table, String field) {
        Matcher value = Pattern.compile("(?<![\\w.])" + field + "\\s*=\\s*([^,\\n]+)").matcher(table);
        return value.find() ? value.group(1).trim() : null;
    }

    private static String number(String value) {
        BigDecimal number = new BigDecimal(value);
        return number.signum() == 0 ? "0" : number.stripTrailingZeros().toPlainString();
    }

    private static String between(String text, String start, String end) {
        int from = text.indexOf(start);
        int to = from < 0 ? -1 : text.indexOf(end, from);
        if (to < 0) throw new IllegalArgumentException("Waze's map style has no" + start);
        return text.substring(from, to);
    }

    // region Colors, computed as in Waze's enviroment.lua. Another order of the same steps can round
    // to another color.

    /** Red, green, blue and alpha, from 0 to 255. */
    private static int[] compute(String expression, Map<String, String> colors) {
        if (expression.startsWith("Palette.")) {
            String color = colors.get(expression.substring("Palette.".length()));
            if (color == null) throw new IllegalArgumentException("Waze has no color " + expression);
            return fromDigits(color.substring(1));
        }
        Matcher literal = LITERAL.matcher(expression);
        if (literal.matches()) return fromDigits(literal.group(1));
        Matcher call = CALL.matcher(expression);
        if (!call.matches()) throw new IllegalArgumentException("Unknown color " + expression);

        int[] color = compute(call.group(3), colors);
        double amount = Double.parseDouble(call.group(2));
        double[] hsv = toHsv(color);
        switch (call.group(1)) {
            case "lighten":
                hsv[2] = clamp(hsv[2] + amount);
                break;
            case "darken":
                hsv[2] = clamp(hsv[2] - amount);
                break;
            case "saturate":
                hsv[1] = clamp(hsv[1] + amount);
                break;
            case "desaturate":
                hsv[1] = clamp(hsv[1] - amount);
                break;
            case "shiftHue":
                hsv[0] = modulo(hsv[0] + amount, 1);
                break;
            default:
                throw new IllegalArgumentException("Unknown color " + expression);
        }
        return fromHsv(hsv, color[3]);
    }

    private static int[] fromDigits(String digits) {
        int[] color = {0, 0, 0, 255};
        for (int i = 0; i < digits.length() / 2; i++) {
            color[i] = Integer.parseInt(digits.substring(2 * i, 2 * i + 2), 16);
        }
        return color;
    }

    private static String toText(int[] color) {
        String text = String.format(Locale.ROOT, "#%02X%02X%02X", color[0], color[1], color[2]);
        return color[3] == 255 ? text : text + String.format(Locale.ROOT, "%02X", color[3]);
    }

    private static double[] toHsv(int[] color) {
        double r = color[0] / 255.0;
        double g = color[1] / 255.0;
        double b = color[2] / 255.0;
        double max = Math.max(r, Math.max(g, b));
        double range = max - Math.min(r, Math.min(g, b));
        double hue = 0;
        if (range != 0) {
            if (max == r) {
                hue = 1.0 / 6 * modulo((g - b) / range, 6);
            } else if (max == g) {
                hue = 1.0 / 6 * ((b - r) / range + 2);
            } else {
                hue = 1.0 / 6 * ((r - g) / range + 4);
            }
        }
        return new double[]{hue, max > 0 ? range / max : 0, max};
    }

    private static int[] fromHsv(double[] hsv, int alpha) {
        double hue = hsv[0] * 6;
        double c = hsv[2] * hsv[1];
        double x = (1 - Math.abs(modulo(hue, 2) - 1)) * c;
        double m = hsv[2] - c;
        double[] rgb;
        if (hue < 1) {
            rgb = new double[]{c, x, 0};
        } else if (hue < 2) {
            rgb = new double[]{x, c, 0};
        } else if (hue < 3) {
            rgb = new double[]{0, c, x};
        } else if (hue < 4) {
            rgb = new double[]{0, x, c};
        } else if (hue < 5) {
            rgb = new double[]{x, 0, c};
        } else {
            rgb = new double[]{c, 0, x};
        }
        int[] color = {0, 0, 0, alpha};
        for (int i = 0; i < 3; i++) color[i] = (int) Math.floor((rgb[i] + m) * 255 + 0.5);
        return color;
    }

    private static double clamp(double value) {
        return Math.max(0, Math.min(1, value));
    }

    /** As in Lua, where the result has the sign of the divisor. */
    private static double modulo(double value, double divisor) {
        double rest = value % divisor;
        return rest < 0 ? rest + divisor : rest;
    }

    // endregion
}
