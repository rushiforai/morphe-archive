package app.yydarlinker.aicaptions.appearance;

import java.util.Map;

/** A complete snapshot of the official single and bilingual presentation preferences. */
public record ResolvedCaptionAppearance(
        Mode single, Mode bilingual, boolean independent, boolean primaryBelow, int gapDp,
        float systemFontScale) {
    public ResolvedCaptionAppearance(Mode single, Mode bilingual, boolean independent, boolean primaryBelow, int gapDp) {
        this(single, bilingual, independent, primaryBelow, gapDp, 0f);
    }

    public boolean usesSystemStyle() { return systemFontScale > 0; }
    public record Mode(Row primary, Row secondary, int scale, int secondaryScale,
                       int widthPercent, boolean automaticWidth, int position) {
        public float secondaryRatio() {
            return secondaryScale < 0 ? 1f : (float) secondaryScale / scale;
        }
    }

    public enum Edge { HARD, SOFT, OUTLINE, NONE }

    public record Row(int fontId, int textColor, int lineColor, int windowColor,
                      Edge edge, int edgeColor, android.graphics.Typeface systemFont) {
        public Row(int fontId, int textColor, int lineColor, int windowColor, Edge edge, int edgeColor) {
            this(fontId, textColor, lineColor, windowColor, edge, edgeColor, null);
        }

        private static final int[] COLORS = {
            0xFFFFFF, 0, 0xFFFF00, 0x00FFFF, 0x00FF00, 0xFF0000, 0x0000FF
        };
        public static final Row BASE = new Row(0, 0xFFFFFFFF, 0xCC000000, 0, Edge.NONE, 0xFF000000);

        static Row decode(String encoded) {
            String[] fields = encoded.split(",", -1);
            if (fields.length != 10 || !fields[0].equals("1")) return BASE;
            int[] v = new int[9];
            try {
                for (int i = 0; i < v.length; i++) v[i] = Integer.parseInt(fields[i + 1]);
            } catch (NumberFormatException invalid) {
                return BASE;
            }
            int font = v[0];
            if (!(font >= 0 && font <= 3) && !(font >= 1024 && font <= 999999999)) font = 0;
            Edge edge = v[7] >= 0 && v[7] <= 3 ? Edge.values()[v[7]] : BASE.edge;
            return new Row(font, color(BASE.textColor, v[1], v[2]),
                    color(BASE.lineColor, v[3], v[4]), color(BASE.windowColor, v[5], v[6]),
                    edge, color(BASE.edgeColor, v[8], -1));
        }

        private static int color(int base, int color, int opacity) {
            int rgb = color >= 0 && color < COLORS.length ? COLORS[color] : base & 0xFFFFFF;
            int alpha = opacity >= 0 && opacity <= 10 ? (opacity * 255 + 5) / 10 : base >>> 24;
            return alpha << 24 | rgb;
        }

        Row withWindow(int window) {
            return new Row(fontId, textColor, lineColor, window, edge, edgeColor);
        }
    }

    ResolvedCaptionAppearance withSystemStyle(
            android.view.accessibility.CaptioningManager.CaptionStyle style, float fontScale) {
        float scale = Float.isFinite(fontScale) && fontScale > 0 ? fontScale : 1f;
        Row row = style == null ? Row.BASE : systemRow(style);
        return new ResolvedCaptionAppearance(systemMode(single, row), systemMode(bilingual, row),
                independent, primaryBelow, gapDp, scale);
    }

    private static Row systemRow(android.view.accessibility.CaptioningManager.CaptionStyle style) {
        Edge edge = switch (style.edgeType) {
            case 1 -> Edge.OUTLINE;
            case 2 -> Edge.SOFT;
            case 3, 4 -> Edge.HARD;
            default -> Edge.NONE;
        };
        return new Row(0, style.hasForegroundColor() ? style.foregroundColor : Row.BASE.textColor(),
                style.hasBackgroundColor() ? style.backgroundColor : Row.BASE.lineColor(),
                style.hasWindowColor() ? style.windowColor : Row.BASE.windowColor(),
                edge, style.hasEdgeColor() ? style.edgeColor : Row.BASE.edgeColor(), style.getTypeface());
    }

    private static Mode systemMode(Mode mode, Row row) {
        return new Mode(row, row, 100, -1, mode.widthPercent,
                mode.automaticWidth, mode.position);
    }

    public int gapPx(float density, float primaryPx) {
        return gapDp < 0 ? Math.max(Math.round(4 * density), Math.round(primaryPx * .28f))
                : Math.round(gapDp * density);
    }

    static int savedPosition(Map<String, ?> values, boolean bilingual) {
        return new Preferences(values).bounded(bilingual ? "bilingual_caption_position"
                : "caption_position", -1, 100, -1);
    }

    static ResolvedCaptionAppearance read(Map<String, ?> values) {
        return read(values, true);
    }

    static ResolvedCaptionAppearance read(Map<String, ?> values, boolean supportsIndependentRows) {
        var prefs = new Preferences(values);
        Row single = Row.decode(prefs.string("caption_style_profile"));
        boolean independent = supportsIndependentRows && prefs.enabled("bilingual_caption_independent");
        Row primary = Row.decode(prefs.string("bilingual_caption_style_profile"));
        String secondary = prefs.string("bilingual_secondary_caption_style");
        Row second = independent && !secondary.isEmpty()
                ? Row.decode(secondary).withWindow(primary.windowColor) : primary;
        Mode ordinary = prefs.mode(false, single, single, false);
        Mode bilingual = prefs.mode(true, primary, second, independent);
        return new ResolvedCaptionAppearance(ordinary, bilingual,
                independent, independent && prefs.enabled("bilingual_primary_below"),
                independent ? prefs.bounded("bilingual_caption_gap", -1, 32, -1) : -1, 0f);
    }

    private record Preferences(Map<String, ?> values) {
        private Object get(String key) { return values.get("morphe_" + key); }

        String string(String key) {
            return get(key) instanceof String text ? text : "";
        }

        boolean enabled(String key) { return Boolean.TRUE.equals(get(key)); }

        int integer(String key, int fallback) {
            Object value = get(key);
            if (value instanceof Integer number) return number;
            if (value instanceof String text) {
                try {
                    return Integer.parseInt(text);
                } catch (NumberFormatException invalid) {
                    return fallback;
                }
            }
            return fallback;
        }

        int bounded(String key, int min, int max, int fallback) {
            return Math.max(min, Math.min(max, integer(key, fallback)));
        }

        Mode mode(boolean dual, Row primary, Row secondary, boolean independent) {
            String prefix = dual ? "bilingual_caption_" : "caption_";
            int scale = bounded(prefix + "scale", 30, 150, 100);
            int second = independent ? integer("bilingual_secondary_caption_scale", -1) : -1;
            if (second != -1) second = Math.max(30, Math.min(150, second));
            int position = bounded(prefix + "position", -1, 100, -1);
            int policy = integer(prefix + "width_mode", -1);
            String widthKey = dual ? "bilingual_caption_width" : "caption_width_native_percent";
            boolean savedWidth = get(widthKey) != null;
            int width = integer(widthKey, 100);
            if (!savedWidth && !dual) {
                int legacy = integer("caption_width", 100);
                int safe = integer("caption_width_percent", 55);
                if (safe != 55) width = (Math.max(60, Math.min(100, safe)) * 85 + 50) / 100;
                else width = legacy;
                savedWidth = safe != 55 || legacy != 100;
            }
            boolean auto = policy == 1 || policy != 0 && !savedWidth;
            return new Mode(primary, secondary, scale, second,
                    width == -1 ? 100 : Math.max(50, Math.min(100, width)), auto, position);
        }
    }
}
