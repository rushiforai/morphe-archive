package app.southstar21.extension.instagram.look;

import app.southstar21.extension.shared.settings.SystemColors;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Works out every color Look puts in the table, and the colors the studio's previews draw with.
 */
public final class Palette {
    private Palette() {
    }

    /** One of Instagram's color resources and its new day and night values (ARGB). */
    public static final class Override {
        public final String name;
        public final int id;
        public final int day;
        public final int night;

        public Override(String name, int id, int day, int night) {
            this.name = name;
            this.id = id;
            this.day = day;
            this.night = night;
        }
    }

    // Instagram's own neutrals, from its dark and light semantic colors.
    private static final int DARK_BG = SystemColors.PREVIEW_DARK, DARK_TEXT = 0xFFF8F9F9, DARK_SUB = 0xFFA2AAB4;
    private static final int DARK_ELEVATED = 0xFF191C1F, DARK_ICON = SystemColors.TEXT_ON_DARK;
    private static final int LIGHT_BG = 0xFFFFFFFF, LIGHT_TEXT = SystemColors.PREVIEW_DARK, LIGHT_SUB = 0xFF6F7680;
    /**
     * The secondary background and the separator, as the patch's look_bg2 and look_sep hold them:
     * camera_settings_secondary_background (both by night), fds_gray_95_deprecated and
     * igds_prism_gray_0400 by day.
     */
    private static final int DARK_SECONDARY = 0xFF25292E, DARK_LINE = DARK_SECONDARY;
    private static final int LIGHT_SECONDARY = 0xFFF0F2F5, LIGHT_LINE = 0xFFE7EAEE;
    /**
     * The other surfaces Instagram draws text on in each mode (both of its gray sets). Tinted and
     * paper backgrounds are checked against every one, not only the main background.
     */
    private static final int[] DARK_STEPS = {DARK_SECONDARY, DARK_ELEVATED, 0xFF212328, 0xFF2B3036, 0xFF1A1A1A,
            0xFF1E1E1E, 0xFF262626, 0xFF363636};
    private static final int[] LIGHT_STEPS = {LIGHT_SECONDARY, 0xFFF8F9F9, 0xFFF3F5F7, SystemColors.TEXT_ON_DARK, 0xFFEFEFEF};
    private static final int BLUE_BASE = SystemColors.INSTAGRAM_BLUE, INDIGO_BASE = 0xFF4A5DF9;
    /** igds_prism_bright_text_link_dark and _light, which igds_color_link points at in Instagram's themes. */
    private static final int LINK_DARK = 0xFF8593FF, LINK_LIGHT = 0xFF3849DA;
    // What the look_* colors hold when their option is off: the ring's yellow, red and purple stops.
    private static final int RING_PALE = 0xFFFFD600, RING_MIDDLE = 0xFFFE1D37, RING_DEEP = 0xFF7638FA;
    /** The ring stop the previews draw in the middle (red) and the last one (purple). */
    private static final int RING_MIDDLE_STOP = 2, RING_LAST_STOP = PaletteRoles.RING_STOPS - 1;
    private static final int RED = 0xFFFE1D37;
    /** The lightest and the middle stop of Instagram's gradient for your own chat bubbles. */
    private static final int BUBBLE_TOP = 0xFF4AC9FF, BUBBLE_MIDDLE = 0xFF4D93FF;
    private static final int WHITE = 0xFFFFFFFF;
    private static final double[] BLUE_LCH = ToneMath.lch(BLUE_BASE), INDIGO_LCH = ToneMath.lch(INDIGO_BASE);

    /** Instagram draws white text and icons on its fills; the fill is darkened until white reads this well. */
    private static final double ON_COLOR_MIN = 3.0;
    /**
     * A light accent (Mono's near-white, a pale custom color) darkened only to 3:1 turns into a dull
     * mid tone with white text that barely reads, so its fill goes on to this. Accents white reads on
     * at 3:1 already keep their own color; the ones in between move along, so there is no jump.
     */
    private static final double ON_LIGHT_MIN = 4.5;
    /** White contrast on the accent at and below which the fill takes ON_LIGHT_MIN in full. */
    private static final double LIGHT_ACCENT = 2.5;
    /** White text on your chat bubbles. */
    private static final double BUBBLE_TEXT_MIN = 4.5;
    /** Mono's accent lightness in light mode, where its near-white would not show. */
    private static final double MONO_LIGHT_L = 0.22;
    /** Story ring stops stay in this lightness range, at least this far apart, and this readable. */
    private static final double RING_MIN_L = 0.2, RING_MAX_L = 0.9, RING_SPREAD = 0.32, RING_MIN_SPREAD = 0.18,
            RING_CONTRAST = 1.6;
    /**
     * Secondary text may move toward the primary text to stay readable on a tinted or paper
     * surface, but only this far: the stock secondary text must keep this part of the contrast
     * it needs, or the tint is reduced.
     */
    private static final double SUB_MOVE = 0.85;
    /** The tint is the accent's hue with its chroma and lightness held in these limits. */
    private static final double TINT_MAX_C = 0.14, TINT_DARK_MAX_L = 0.5, TINT_LIGHT_MIN_L = 0.7;

    /** Everything one mode (day or night) needs, worked out once. */
    private static final class Mode {
        final LookSettings.Values values;
        final boolean dark;
        /** The option chosen for this mode (a SURFACE_ or LIGHT_ constant). */
        final int option;
        final double shiftL;
        final int bg0;
        /** Instagram's other surfaces that carry text in this mode. */
        final int[] steps;
        /** The color tinted backgrounds mix in. */
        final int tint;
        /** How much of the tint or paper effect is kept, 0 to 1, lowered until text stays readable. */
        double scale = 1;
        /**
         * accent is the ink: icons, links and rings, 3:1 on the background. fill is the same color
         * darkened just enough for white on it (see onFillNeed): buttons, badges and the heart.
         */
        int bg, accent, fill, link;
        double accL, accC, accH, fillL;
        /** Lightness factor for the bubble gradient, so white text reads on its lightest stop. */
        double bubbleK = 1;

        Mode(LookSettings.Values values, boolean dark, int bg0Original, int text) {
            this.values = values;
            this.dark = dark;
            this.option = dark ? values.dark : values.light;
            this.shiftL = ToneMath.lab(bg0Original)[0];
            this.bg0 = bg0Original;
            this.tint = tintColor(values.accent, dark);
            this.steps = dark ? DARK_STEPS : LIGHT_STEPS;
            int sub = dark ? DARK_SUB : LIGHT_SUB;
            for (int i = 0; i <= 10; i++) {
                scale = 1 - i / 10.0;
                boolean ok = readable(bg0Original, text, sub);
                for (int s : steps) ok = ok && readable(s, text, sub);
                if (ok) break;
            }
            bg = surface(bg0Original);
            int base = values.style == LookSettings.STYLE_MONO && !dark ? monoLight(values.accent) : values.accent;
            accent = ToneMath.nudge(base, bg, 3.0);
            link = ToneMath.nudge(accent, bg, 4.5);
            initAccent();
        }

        /**
         * For colors in code, where one value serves both modes: the accent and link are moved
         * until they read on both backgrounds. Surfaces stay as they are.
         */
        Mode(LookSettings.Values values, int dayBg, int nightBg) {
            this.values = values;
            this.dark = false;
            this.option = LookSettings.LIGHT_WHITE;
            this.shiftL = ToneMath.lab(dayBg)[0];
            this.bg0 = dayBg;
            this.steps = new int[0];
            this.tint = values.accent;
            bg = dayBg;
            // Mono starts from its light mode accent; the move below finds the gray nearest to it.
            int base = values.style == LookSettings.STYLE_MONO ? monoLight(values.accent) : values.accent;
            accent = ToneMath.nudgeBoth(base, dayBg, nightBg, 3.0);
            link = ToneMath.nudgeBoth(accent, dayBg, nightBg, 4.5);
            initAccent();
        }

        private void initAccent() {
            double[] k = ToneMath.lch(accent);
            accL = k[0];
            accC = k[1];
            accH = k[2];
            // Darken only as far as white needs. By night this also keeps the most contrast on
            // the background that white allows.
            fill = accent;
            fillL = accL;
            double need = onFillNeed(ToneMath.contrast(WHITE, accent));
            while (ToneMath.contrast(WHITE, fill) < need && fillL > 0.005) {
                fillL -= 0.005;
                fill = ToneMath.fromLch(fillL, accC, accH, 255);
            }
            double[] top = ToneMath.lch(BUBBLE_TOP);
            double l = toneL(top[0], false, accL);
            int readable = ToneMath.nudge(ToneMath.fromLch(l, toneC(top[1], false), accH, 255), WHITE, BUBBLE_TEXT_MIN);
            if (l > 0) bubbleK = Math.min(1, ToneMath.lch(readable)[0] / l);
        }

        /**
         * Text keeps its contrast on {@code s} as this mode changes it (7 at most), and secondary
         * text needs only a small move to keep its own (see {@link #secondText}).
         */
        private boolean readable(int s, int text, int sub) {
            int n = surface(s);
            return ToneMath.contrast(text, n) >= Math.min(7, ToneMath.contrast(text, s) * 0.98)
                    && ToneMath.contrast(sub, n) >= SUB_MOVE * subNeed(sub, s);
        }

        private static double subNeed(int sub, int s) {
            return Math.min(4.5, ToneMath.contrast(sub, s) * 0.98);
        }

        /**
         * One of the story ring stops, 0 palest to the last, deepest: shades of the accent spread
         * evenly in lightness around it. The range is moved, not cut, where it would leave the
         * lightness limits or the stops' contrast on the background, so near-white and near-black
         * accents keep a visible gradient.
         */
        int ringStop(int i) {
            double lo = RING_MIN_L, hi = RING_MAX_L;
            if (ToneMath.luminance(bg) > 0.4) {
                while (hi > lo && ToneMath.contrast(ToneMath.fromLch(hi, accC, accH, 255), bg) < RING_CONTRAST) hi -= 0.005;
            } else {
                while (lo < hi && ToneMath.contrast(ToneMath.fromLch(lo, accC, accH, 255), bg) < RING_CONTRAST) lo += 0.005;
            }
            double deep = Math.max(lo, Math.min(accL - RING_SPREAD / 2, hi - RING_SPREAD));
            double pale = Math.min(hi, deep + RING_SPREAD);
            // Only when the range left is narrow (it never is on Instagram's own backgrounds).
            if (pale - deep < RING_MIN_SPREAD) deep = Math.max(0.05, pale - RING_MIN_SPREAD);
            int last = PaletteRoles.RING_STOPS - 1;
            double l = pale + (deep - pale) * i / last;
            int c = ToneMath.fromLch(l, accC * (0.9 + 0.2 * i / last), accH, 255);
            return ToneMath.nudge(c, bg, RING_CONTRAST);
        }

        /**
         * A badge or carousel dot: toned from the family its original belongs to (blue or indigo,
         * by hue), kept at 3:1 on the background and dark enough for white on it. Alpha is kept.
         */
        int badge(int orig) {
            boolean indigo = ToneMath.lch(orig | 0xFF000000)[2] >= 258;
            int c = ToneMath.nudge(tone(orig, indigo), bg, 3.0);
            return ToneMath.nudge(c, WHITE, ON_COLOR_MIN);
        }

        /** One stop of your chat bubble gradient: toned like the blues, dark enough for white text. */
        int bubble(int orig) {
            double[] k = ToneMath.lch(orig);
            int c = ToneMath.fromLch(toneL(k[0], false, accL) * bubbleK, toneC(k[1], false), accH, orig >>> 24);
            return ToneMath.nudge(c, WHITE, BUBBLE_TEXT_MIN);
        }

        /**
         * Secondary text, moved just far enough to keep the contrast it had on each of Instagram's
         * own surfaces (4.5 at most) on this mode's version of it. Every move goes the same way,
         * so each one keeps the ones before.
         */
        int secondText(int c) {
            int out = ToneMath.nudge(c, bg, subNeed(c, bg0));
            for (int s : steps) out = ToneMath.nudge(out, surface(s), subNeed(c, s));
            return out;
        }

        /** A neutral surface color as this mode's options change it. */
        int surface(int c) {
            if (dark) {
                if (option == LookSettings.SURFACE_BLACK) {
                    // The darkest background becomes black; the steps above it drop by a part of
                    // that distance, so they stay apart from it and from each other.
                    double[] k = ToneMath.lab(c);
                    if (k[0] <= shiftL + 0.004) return c & 0xFF000000;
                    double l = Math.max(0.06, k[0] - 0.4 * shiftL);
                    double f = l / k[0];
                    return ToneMath.fromLab(l, k[1] * f, k[2] * f, c >>> 24);
                }
                if (option == LookSettings.SURFACE_TINTED) {
                    return ToneMath.mix(c, tint, values.tint / 100.0 * scale);
                }
                return c;
            }
            if (option == LookSettings.LIGHT_PAPER) {
                int g = (int) Math.round(((c >> 8) & 255) * (1 - 0.02 * scale));
                int b = (int) Math.round((c & 255) * (1 - 0.06 * scale));
                return (c & 0xFFFF0000) | (g << 8) | b;
            }
            if (option == LookSettings.LIGHT_TINTED) {
                return ToneMath.mix(c, tint, values.tint / 100.0 * scale);
            }
            return c;
        }

        /**
         * An accent-family color moved onto this mode's fill (the family's base is Instagram's
         * button color). Lightness is kept relative to Instagram's base of its family (lighter tints
         * stay lighter, deeper shades deeper); chroma is kept in proportion and clipped to sRGB;
         * alpha is unchanged.
         */
        int tone(int orig, boolean indigo) {
            double[] k = ToneMath.lch(orig);
            return ToneMath.fromLch(toneL(k[0], indigo, fillL), toneC(k[1], indigo), accH, orig >>> 24);
        }

        /** Lightness {@code l} of a blue or indigo moved so the family's base lands on {@code to}. */
        private static double toneL(double l, boolean indigo, double to) {
            double[] base = indigo ? INDIGO_LCH : BLUE_LCH;
            return l >= base[0] ? to + (l - base[0]) * (1 - to) / (1 - base[0]) : to * l / base[0];
        }

        private double toneC(double c, boolean indigo) {
            return accC * Math.min(c / (indigo ? INDIGO_LCH : BLUE_LCH)[1], 1.6);
        }
    }

    /** The contrast white needs on a fill made from an accent that white has {@code onAccent} on. */
    static double onFillNeed(double onAccent) {
        if (onAccent >= ON_COLOR_MIN) return ON_COLOR_MIN;
        double t = Math.min(1, (ON_COLOR_MIN - onAccent) / (ON_COLOR_MIN - LIGHT_ACCENT));
        return ON_COLOR_MIN + (ON_LIGHT_MIN - ON_COLOR_MIN) * t;
    }

    /** Mono's near-white as a dark gray, for light mode. */
    private static int monoLight(int accent) {
        double[] k = ToneMath.lch(accent);
        return ToneMath.fromLch(MONO_LIGHT_L, k[1], k[2], 255);
    }

    /**
     * What tinted backgrounds mix in: the accent's hue, with its chroma capped and its lightness
     * kept dark at night and light by day, so a near-white or near-black accent can't turn the
     * background gray.
     */
    private static int tintColor(int accent, boolean dark) {
        double[] k = ToneMath.lch(accent);
        double l = dark ? Math.min(k[0], TINT_DARK_MAX_L) : Math.max(k[0], TINT_LIGHT_MIN_L);
        return ToneMath.fromLch(l, Math.min(k[1], TINT_MAX_C), k[2], 255);
    }

    private static int valueOf(ResourceScan s, String name, boolean night, int fallback) {
        int i = s.indexOf(name);
        return i < 0 ? fallback : (night ? s.night[i] : s.day[i]) | 0xFF000000;
    }

    /**
     * Every override for {@code values}, from Instagram's own colors ({@code colors}, type "color").
     * Empty for Instagram's own look. Pure: no Android calls, so it can be tested on the desktop.
     */
    public static List<Override> compute(LookSettings.Values values, ResourceScan colors) {
        if (colors == null || !"color".equals(colors.type) || values.isStock()) return Collections.emptyList();
        Mode day = dayMode(values, colors), night = nightMode(values, colors);
        boolean accentOn = values.style != LookSettings.STYLE_INSTAGRAM;
        int n = colors.size();
        HashSet<Integer> blueValues = new HashSet<>(), indigoValues = new HashSet<>();
        if (accentOn) families(colors, blueValues, indigoValues);

        ArrayList<Override> out = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            String name = colors.names[i];
            if (name.startsWith("look_")) {
                // Unknown look_* names are left alone.
                PaletteRoles.LookName look = PaletteRoles.look(name);
                if (look == null) continue;
                Mode m = look.dark ? night : day;
                if (!lookOn(values, accentOn, look.role, m)) continue;
                // One value for both modes: the patch made a color per mode, so the one the other
                // mode would read is never drawn.
                int from = look.dark ? colors.night[i] : colors.day[i];
                int to = recolorLook(look, from, m);
                if (to != from) out.add(new Override(name, colors.ids[i], to, to));
                continue;
            }
            int byName = PaletteRoles.byName(name);
            int d = colors.day[i], nt = colors.night[i];
            int nd = recolor(values, accentOn, name, byName, d, false, day, night, blueValues, indigoValues);
            int nn = recolor(values, accentOn, name, byName, nt, true, day, night, blueValues, indigoValues);
            if (nd != d || nn != nt) out.add(new Override(name, colors.ids[i], nd, nn));
        }
        return out;
    }

    /**
     * Whether a look_* role's option is on in mode {@code m}. Rings and badges follow the accent
     * style too (they stay Instagram's in Instagram's own style). The on-color text and icons stay
     * Instagram's white: the fills are kept dark enough for it instead.
     */
    private static boolean lookOn(LookSettings.Values v, boolean accentOn, int role, Mode m) {
        switch (role) {
            case PaletteRoles.LOOK_RING:
                return v.rings && accentOn;
            case PaletteRoles.LOOK_SURFACE:
                return m.dark ? v.dark != LookSettings.SURFACE_INSTAGRAM : v.light != LookSettings.LIGHT_WHITE;
            case PaletteRoles.LOOK_ICON:
                return v.icons;
            case PaletteRoles.LOOK_HEART:
                return v.heart;
            case PaletteRoles.LOOK_BADGE:
                return v.badges && accentOn;
            default:
                // LOOK_ON_COLOR included: Instagram also draws white text from many other places,
                // and uses this color for icons and strokes on dark surfaces.
                return false;
        }
    }

    /** The new value of a look_* color whose option is on, from its original value. */
    private static int recolorLook(PaletteRoles.LookName look, int value, Mode m) {
        switch (look.role) {
            case PaletteRoles.LOOK_RING:
                return m.ringStop(look.index);
            case PaletteRoles.LOOK_SURFACE:
                // Instagram's older dark theme (IgdsSemanticColorsDark, which chats still use) has
                // a black primary background under the gray one. Tinted, it would look like a
                // darker room than the inbox it opens from, so it takes the main background.
                if (look.index == PaletteRoles.SURFACE_BG && m.dark && m.option == LookSettings.SURFACE_TINTED
                        && value >>> 24 == 0xFF && ToneMath.luminance(value) < ToneMath.luminance(m.bg0)) {
                    return m.bg;
                }
                return m.surface(value);
            case PaletteRoles.LOOK_ICON:
                return m.accent & 0xFFFFFF | (value & 0xFF000000);
            case PaletteRoles.LOOK_HEART:
                // The heart's color is also the red dot behind white counts.
                return m.fill & 0xFFFFFF | (value & 0xFF000000);
            case PaletteRoles.LOOK_BADGE:
                return m.badge(value);
            default:
                return value;
        }
    }

    private static Mode dayMode(LookSettings.Values values, ResourceScan colors) {
        return new Mode(values, false, valueOf(colors, "cardview_light_background", false, LIGHT_BG),
                valueOf(colors, "camera_settings_background", false, LIGHT_TEXT));
    }

    private static Mode nightMode(LookSettings.Values values, ResourceScan colors) {
        return new Mode(values, true, valueOf(colors, "camera_settings_background", true, DARK_BG),
                valueOf(colors, "camera_settings_control_selected", true, DARK_TEXT));
    }

    /** Instagram's own blues and indigos by value, so aliases of them follow their family. */
    private static void families(ResourceScan colors, HashSet<Integer> blues, HashSet<Integer> indigos) {
        for (int i = 0; i < colors.size(); i++) {
            int role = PaletteRoles.byName(colors.names[i]);
            if (role != PaletteRoles.ACCENT_BLUE && role != PaletteRoles.ACCENT_INDIGO) continue;
            if (PaletteRoles.needsBlueValue(colors.names[i])) continue;
            for (int v : new int[]{colors.day[i], colors.night[i]}) {
                if (ToneMath.lch(v | 0xFF000000)[1] < 0.06) continue;
                (role == PaletteRoles.ACCENT_INDIGO ? indigos : blues).add(v & 0xFFFFFF);
            }
        }
    }

    /** Meta's own blues in its design system (not Instagram's): primary buttons, and their dark mode partner. */
    private static final int[] META_BLUES = {0x0064E0, 0x0082FB};

    /** Code colors this close to gray stay as they are: Instagram uses one value for text and backgrounds. */
    private static final int NEUTRAL_SPREAD = 24;

    /**
     * The colors Instagram keeps as literals in code (its Compose palettes, two indigo buttons), as
     * {sorted RGB keys, the RGB each becomes}, from the table's {@code overrides}. A literal is the
     * same in both modes, so a key the table sends to one value by day and another by night gets a
     * single value instead, worked out with an accent that reads on both backgrounds. Grays are
     * left out. Pure, like {@link #compute}.
     */
    public static int[][] codeColors(LookSettings.Values values, ResourceScan colors, List<Override> overrides) {
        int[][] none = {new int[0], new int[0]};
        if (colors == null || overrides == null || overrides.isEmpty()) return none;
        HashMap<String, Override> byName = new HashMap<>();
        // The look_* colors are theme attributes; their values are never literals in code.
        for (Override o : overrides) if (!o.name.startsWith("look_")) byName.put(o.name, o);
        // Each key's value; keys whose day and night values differ are marked split.
        TreeMap<Integer, Integer> map = new TreeMap<>();
        HashSet<Integer> split = new HashSet<>();
        for (int i = 0; i < colors.size(); i++) {
            Override o = byName.get(colors.names[i]);
            if (o == null) continue;
            note(map, split, colors.day[i], o.day);
            note(map, split, colors.night[i], o.night);
        }
        Mode day = dayMode(values, colors), night = nightMode(values, colors);
        if (!split.isEmpty()) {
            // Compose keeps some of Instagram's own backgrounds, so a literal has to read on the
            // stricter of Instagram's background and Look's in each mode.
            int dayBg = darker(day.bg, day.bg0), nightBg = darker(night.bg, night.bg0) == night.bg ? night.bg0 : night.bg;
            Mode both = new Mode(values, dayBg, nightBg);
            boolean accentOn = values.style != LookSettings.STYLE_INSTAGRAM;
            HashSet<Integer> blues = new HashSet<>(), indigos = new HashSet<>();
            if (accentOn) families(colors, blues, indigos);
            HashSet<Integer> done = new HashSet<>();
            // The first color resource holding the key, in the mode Look changes it, decides its role.
            for (int i = 0; i < colors.size() && done.size() < split.size(); i++) {
                Override o = byName.get(colors.names[i]);
                if (o == null) continue;
                for (int m = 0; m < 2; m++) {
                    boolean atNight = m == 1;
                    int from = atNight ? colors.night[i] : colors.day[i];
                    int to = atNight ? o.night : o.day;
                    int key = from & 0xFFFFFF;
                    if (!split.contains(key) || (to & 0xFFFFFF) == key || !done.add(key)) continue;
                    String name = colors.names[i];
                    int value = recolor(values, accentOn, name, PaletteRoles.byName(name), from, atNight, both,
                            both, blues, indigos);
                    // A color Instagram can draw on both of its backgrounds keeps reading on both.
                    int src = from | 0xFF000000;
                    if (ToneMath.contrast(src, day.bg0) >= 3.0 && ToneMath.contrast(src, night.bg0) >= 3.0) {
                        value = ToneMath.nudgeBoth(value | 0xFF000000, dayBg, nightBg, 3.0);
                    }
                    value &= 0xFFFFFF;
                    if (value == key) map.remove(key);
                    else map.put(key, value);
                }
            }
        }
        // Meta's design system themes (Bloks sheets such as Add account, the account switcher)
        // fill primary buttons and checks with Meta's blues, under white; the patch routes those
        // literals through here.
        if (values.style != LookSettings.STYLE_INSTAGRAM) {
            int dayBg = darker(day.bg, day.bg0);
            int nightBg = darker(night.bg, night.bg0) == night.bg ? night.bg0 : night.bg;
            int fill = new Mode(values, dayBg, nightBg).fill & 0xFFFFFF;
            for (int blue : META_BLUES) map.put(blue, fill);
        }
        // Compose screens such as the DM inbox paint Instagram's dark background from a literal.
        // It is a neutral, so the rules above skip it. Light mode draws its text with the same
        // literal, so the new value must stay dark enough to read on the light background.
        // Instagram's white literal is also text and icons on colored buttons and over media,
        // so Paper and Tinted light backgrounds don't map it.
        if (values.dark == LookSettings.SURFACE_BLACK || values.dark == LookSettings.SURFACE_TINTED) {
            int from = night.bg0 & 0xFFFFFF, to = night.bg & 0xFFFFFF;
            if (from != to && ToneMath.contrast(night.bg | 0xFF000000, day.bg) >= 7) map.put(from, to);
        }
        int[] keys = new int[map.size()], out = new int[map.size()];
        int k = 0;
        for (Map.Entry<Integer, Integer> e : map.entrySet()) {
            keys[k] = e.getKey();
            out[k++] = e.getValue();
        }
        return new int[][]{keys, out};
    }

    private static int darker(int a, int b) {
        return ToneMath.luminance(a) <= ToneMath.luminance(b) ? a : b;
    }

    private static void note(TreeMap<Integer, Integer> map, HashSet<Integer> split, int from, int to) {
        int a = from & 0xFFFFFF, b = to & 0xFFFFFF;
        if (a == b || isNeutral(a)) return;
        Integer had = map.get(a);
        if (had == null) map.put(a, b);
        else if (had != b) split.add(a);
    }

    private static boolean isNeutral(int rgb) {
        int r = rgb >> 16 & 0xFF, g = rgb >> 8 & 0xFF, b = rgb & 0xFF;
        return Math.max(r, Math.max(g, b)) - Math.min(r, Math.min(g, b)) < NEUTRAL_SPREAD;
    }

    /** The new value of one color in one mode, or {@code value} itself when Look leaves it. */
    private static int recolor(LookSettings.Values v, boolean accentOn, String name, int role, int value,
                               boolean nightMode, Mode day, Mode night, HashSet<Integer> blues,
                               HashSet<Integer> indigos) {
        if (PaletteRoles.keep(name)) return value;
        Mode m = nightMode ? night : day;
        int rgb = value & 0xFFFFFF;
        boolean indigo = role == PaletteRoles.ACCENT_INDIGO;
        if (role == PaletteRoles.NONE) {
            if (!accentOn || PaletteRoles.notOurs(name)) return value;
            if (indigos.contains(rgb)) {
                role = PaletteRoles.ACCENT_INDIGO;
                indigo = true;
            } else if (blues.contains(rgb)) {
                role = PaletteRoles.ACCENT_BLUE;
            } else if (PaletteRoles.hinted(name)) {
                double[] k = ToneMath.lch(value | 0xFF000000);
                if (k[1] < 0.10 || k[0] < 0.35 || k[0] > 0.85 || k[2] < 225 || k[2] >= 285) return value;
                role = PaletteRoles.ACCENT_BLUE;
                indigo = k[2] >= 258;
            } else {
                return value;
            }
        } else if ((role == PaletteRoles.ACCENT_BLUE || role == PaletteRoles.ACCENT_INDIGO) && PaletteRoles.needsBlueValue(name)
                && rgb != (BLUE_BASE & 0xFFFFFF) && rgb != (INDIGO_BASE & 0xFFFFFF)) {
            return value;
        }
        switch (role) {
            case PaletteRoles.ACCENT_BLUE:
            case PaletteRoles.ACCENT_INDIGO:
                if (!accentOn) return value;
                return m.tone(value, indigo);
            case PaletteRoles.LINK:
                if (!accentOn) return value;
                Mode lm = name.endsWith("_dark") ? night : name.endsWith("_light") ? day : m;
                return lm.link & 0xFFFFFF | (value & 0xFF000000);
            case PaletteRoles.BUBBLE:
                return accentOn && v.bubbles ? m.bubble(value) : value;
            case PaletteRoles.ICON:
                return v.icons ? m.accent & 0xFFFFFF | (value & 0xFF000000) : value;
            case PaletteRoles.SECOND_TEXT:
                return (PaletteRoles.secondTextModes(name) & (nightMode ? PaletteRoles.NIGHT : PaletteRoles.DAY)) != 0
                        ? (m.secondText(value | 0xFF000000) & 0xFFFFFF) | (value & 0xFF000000) : value;
            case PaletteRoles.SURFACE:
                return m.surface(value);
            default:
                return value;
        }
    }

    /** The colors a preview of one screen draws with. */
    public static final class Preview {
        public int background, surface, raised, line, text, subtext, link, icon;
        /** A button's fill and the text on it (always Instagram's white). */
        public int accent, onAccent;
        /** The like heart and the red notification dot: one theme color, so they follow one switch. */
        public int heart, dot;
        /** The new badge; follows the badges switch. */
        public int badge;
        /** A story ring's three stops: pale, middle, deep. */
        public int ringPale, ringMiddle, ringDeep;
        /** Your chat bubble and its text. */
        public int bubble, onBubble;
    }

    /**
     * What the studio's previews draw for {@code values}, in dark or light mode: the same values
     * {@link #compute} gives the colors these stand for. Pure, like {@link #compute}.
     */
    public static Preview preview(LookSettings.Values values, boolean dark) {
        Mode m = dark ? new Mode(values, true, DARK_BG, DARK_TEXT)
                : new Mode(values, false, LIGHT_BG, LIGHT_TEXT);
        boolean accentOn = values.style != LookSettings.STYLE_INSTAGRAM;
        Preview p = new Preview();
        p.background = m.bg;
        p.surface = m.surface(dark ? DARK_SECONDARY : LIGHT_SECONDARY);
        // Sheets and menus use the elevated background.
        p.raised = m.surface(dark ? DARK_ELEVATED : LIGHT_BG);
        p.line = m.surface(dark ? DARK_LINE : LIGHT_LINE);
        p.text = dark ? DARK_TEXT : LIGHT_TEXT;
        p.subtext = m.secondText(dark ? DARK_SUB : LIGHT_SUB);
        p.accent = m.fill;
        // The on-color is never changed; the fill keeps white readable.
        p.onAccent = WHITE;
        p.link = accentOn ? m.link : (dark ? LINK_DARK : LINK_LIGHT);
        p.heart = values.heart ? m.fill : RED;
        p.dot = p.heart;
        p.badge = values.badges && accentOn ? m.badge(INDIGO_BASE) : INDIGO_BASE;
        p.icon = values.icons ? m.accent : (dark ? DARK_ICON : LIGHT_TEXT);
        boolean rings = values.rings && accentOn;
        p.ringPale = rings ? m.ringStop(0) : RING_PALE;
        p.ringMiddle = rings ? m.ringStop(RING_MIDDLE_STOP) : RING_MIDDLE;
        p.ringDeep = rings ? m.ringStop(RING_LAST_STOP) : RING_DEEP;
        p.bubble = accentOn && values.bubbles ? m.bubble(BUBBLE_MIDDLE) : BUBBLE_MIDDLE;
        // Instagram draws the text on your bubbles in white.
        p.onBubble = WHITE;
        return p;
    }

}
