package app.morphe.extension.syncforreddit.ui.theme;

import android.content.SharedPreferences;
import android.graphics.Color;

import org.json.JSONObject;

import java.util.Locale;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.syncforreddit.settings.SyncUpSettings;

/**
 * Colours of the reader's own choosing, for the parts of the theme Sync works out by itself.
 *
 * <p>Every colour Sync draws comes out of one class, {@code gb.i}, as a pair of methods: one that
 * asks whether the app is dark and one that takes the answer. The patch asks this class first at
 * the top of each of the second kind, so a colour set here is the colour of that part of the
 * theme everywhere it is drawn, and a colour not set leaves Sync to work it out as it always has.
 * Links are the one part that is not a method of its own there: every text view takes its link
 * colour from the highlight colour, in one private method that the patch asks here first.
 *
 * <p>The rows that set them are Sync's own colour row, the one its *Primary text color* and
 * *Highlight color* already are, so they pick, reset, and save exactly as Sync's do. They are
 * kept in Sync's settings file, beside those, as {@code #RRGGBB} text, so Sync's Backup carries
 * them and a restore brings them back.
 *
 * @noinspection unused
 */
public final class ThemeColours {
    private ThemeColours() {}

    /** What every key of ours begins with. */
    public static final String PREFIX = "sync_up_theme_";

    /**
     * The parts of the theme, in the order the patch numbers them: the name each is kept under,
     * then the method of {@code gb.i} that works it out, or for links the one whose colour they
     * take where none is chosen. The patch hooks every one but the last.
     */
    static final String[][] ROLES = {
            {"background", "Q"},
            {"cards", "g"},
            {"chips", "i"},
            {"chip_icons", "y"},
            {"bars", "G"},
            {"selected", "N"},
            {"links", "r"},
            // Two-pane only. Neither is a method of its own: the rail asks the bar colour, and
            // the line between the panes is a fixed shadow. Each falls back to that.
            {"rail", "G"},
            {"divider", "G"},
            // The navigation pill, which draws itself in the colours of Sync's callout card: a
            // shade of the accent and the text that goes on it. Neither is hooked in Sync's
            // palette, since the callout card would follow; the pill asks here first instead.
            {"pill", "n"},
            {"pill_icons", "A"},
            // Glass only. Stock leaves these to Sync's own overrides in Theme management, so
            // nothing is ever chosen for them there and Sync answers.
            {"text", "E"},
            {"secondary_text", "L"},
            {"highlight", "r"},
            // A read post's title: Sync draws it in the secondary text color, which on the
            // wallpaper's palette sat too close to the unread title's to tell apart.
            {"read", "K"},
    };

    /** Where the parts only Glass colors are, in {@link #ROLES}. */
    static final int TEXT = 11;
    static final int SECONDARY_TEXT = 12;
    static final int HIGHLIGHT = 13;
    static final int READ = 14;

    /** What begins the keys of Glass's own colors, after {@link #PREFIX}. */
    private static final String GLASS = "glass_";

    /** What each part is set to in the Glass style, dark then light, where 0 is its default. */
    private static volatile int[][] glassChosen;

    /** Where links are, in {@link #ROLES}. */
    private static final int LINKS = 6;

    /** Where the rail is, in {@link #ROLES}. */
    static final int RAIL = 7;

    /** Where the line between the panes is, in {@link #ROLES}. */
    static final int DIVIDER = 8;

    /** Where the navigation pill and its icons are, in {@link #ROLES}. */
    static final int PILL = 9;
    static final int PILL_ICONS = 10;

    /** What each part is set to, dark then light, where 0 is "as Sync would have it". */
    private static volatile int[][] chosen;

    /** Set while Sync's own answer is being asked for, so this class stays out of the way. */
    private static boolean asSync;

    /**
     * Asked at the top of the method in {@code gb.i} that works out one part of the theme.
     *
     * @return The colour the reader chose for it, or 0 to let Sync work it out.
     */
    public static int colour(int role, boolean dark) {
        if (asSync) {
            return 0;
        }
        if (previewing == GLASS_PREVIEW || (previewing == 0 && glassStyle())) {
            int picked = glassPicked(role, dark);
            return picked != 0 ? picked : fromWallpaper(role, dark);
        }
        int[][] held = chosen;
        if (held == null) {
            held = load();
        }
        if (role >= TEXT) return 0;
        int picked = held[dark ? 0 : 1][role];
        // The Expressive style is Stock's colors with Material's tonal surfaces on Auto: what
        // the reader picked in Theme management still wins.
        if (picked == 0 && previewing == 0 && expressiveColors()) return Tones.role(role, dark);
        return picked;
    }

    /** @return Whether Expressive's tonal colors stand in for what is left on Auto. */
    static boolean expressiveColors() {
        try {
            return app.morphe.extension.syncforreddit.ui.expressive.ExpressiveConfig.colorsOn();
        } catch (Throwable ex) {
            return false;
        }
    }

    /** @return Whether the app is drawn in the Expressive style. */
    public static boolean expressiveStyle() {
        try {
            return app.morphe.extension.syncforreddit.ui.expressive.ExpressiveConfig.styled();
        } catch (Throwable ex) {
            return false;
        }
    }

    /** While a preview draws, which style's colors it shows, or 0 for the app's own. */
    static int previewing;
    static final int STOCK_PREVIEW = 1;
    static final int GLASS_PREVIEW = 2;

    /** @return The Glass color chosen for a part in a mode, or 0 where it is left on Auto. */
    public static int glassPicked(int role, boolean dark) {
        int[][] glass = glassChosen;
        if (glass == null) glass = loadGlass();
        return glass[dark ? 0 : 1][role];
    }

    /**
     * What the glass is tinted with in a mode, as an opaque color whose alpha the caller sets:
     * the color chosen for Glass's posts and comments, or else its Auto color: the wallpaper's
     * accent (Android 12 and later), a mid shade in dark mode and the palest in light, or else a
     * lightened version of Sync's own accent.
     */
    public static int glassTint(boolean dark) {
        int picked = glassPicked(CARDS, dark);
        if (picked != 0) return picked | 0xFF000000;
        // A mid accent in dark mode, so the panes stay dim, and the palest in light mode, so
        // they stay clear.
        if (android.os.Build.VERSION.SDK_INT >= 31) {
            try {
                return Utils.getContext().getColor(dark
                        ? android.R.color.system_accent1_500
                        : android.R.color.system_accent1_10) | 0xFF000000;
            } catch (Throwable ignored) {
                // Falls through to Sync's accent.
            }
        }
        int accent;
        try {
            accent = gb.i.q();
        } catch (Throwable ex) {
            return 0xFFFFFFFF;
        }
        return towardsWhite(accent, dark ? 0.2f : 0.96f);
    }

    /** @return A color moved a share of the way to white. */
    public static int towardsWhite(int color, float share) {
        int r = Math.round(Color.red(color) + (255 - Color.red(color)) * share);
        int g = Math.round(Color.green(color) + (255 - Color.green(color)) * share);
        int b = Math.round(Color.blue(color) + (255 - Color.blue(color)) * share);
        return Color.rgb(r, g, b);
    }

    /**
     * A read post's title, where Sync asks for it: in the Glass style, the color for read posts,
     * and otherwise Sync's own.
     */
    public static int readTitle(int sync) {
        if (!(previewing == GLASS_PREVIEW || (previewing == 0 && glassStyle()))) return sync;
        int picked = glassPicked(READ, t7.s.e());
        if (picked != 0) return picked;
        int wallpaper = fromWallpaper(READ, t7.s.e());
        if (wallpaper != 0) return wallpaper;
        // Below Android 12: the secondary text, halfway to the background.
        try {
            int background = gb.i.Q(t7.s.e());
            return blend(sync, background, 0.35f);
        } catch (Throwable ex) {
            return sync;
        }
    }

    private static int blend(int from, int to, float share) {
        int r = Math.round(Color.red(from) + (Color.red(to) - Color.red(from)) * share);
        int g = Math.round(Color.green(from) + (Color.green(to) - Color.green(from)) * share);
        int b = Math.round(Color.blue(from) + (Color.blue(to) - Color.blue(from)) * share);
        return Color.rgb(r, g, b);
    }

    /** Where posts and comments are, in {@link #ROLES}. */
    public static final int CARDS = 1;

    /** @return Whether the app is drawn in the Glass style, which has colors of its own. */
    private static boolean glassStyle() {
        try {
            return app.morphe.extension.syncforreddit.ui.glass.GlassConfig.styled();
        } catch (Throwable ex) {
            return false;
        }
    }

    /**
     * The Glass style's color for a part where none is chosen: the wallpaper's, through the
     * colors Android works out from it, from Android 12. Where there are none, 0, so Sync
     * works it out.
     */
    static int fromWallpaper(int role, boolean dark) {
        if (android.os.Build.VERSION.SDK_INT < 31) return 0;
        int id;
        switch (role) {
            case 0: case 4: case RAIL: id = dark ? android.R.color.system_neutral1_900 : android.R.color.system_neutral1_50; break;
            case 1: id = dark ? android.R.color.system_neutral1_800 : android.R.color.system_neutral1_10; break;
            case 2: id = dark ? android.R.color.system_neutral2_800 : android.R.color.system_neutral2_100; break;
            case 3: id = dark ? android.R.color.system_accent1_200 : android.R.color.system_accent1_600; break;
            case 5: case PILL: id = dark ? android.R.color.system_accent2_700 : android.R.color.system_accent2_100; break;
            case LINKS: case HIGHLIGHT: id = dark ? android.R.color.system_accent1_200 : android.R.color.system_accent1_600; break;
            case DIVIDER: id = dark ? android.R.color.system_neutral2_700 : android.R.color.system_neutral2_200; break;
            case PILL_ICONS: id = dark ? android.R.color.system_accent2_100 : android.R.color.system_accent2_900; break;
            case TEXT: id = dark ? android.R.color.system_neutral1_100 : android.R.color.system_neutral1_900; break;
            case SECONDARY_TEXT: id = dark ? android.R.color.system_neutral2_200 : android.R.color.system_neutral2_700; break;
            // Well apart from the text, a step dimmer than the secondary text, both ways.
            case READ: id = dark ? android.R.color.system_neutral2_400 : android.R.color.system_neutral2_500; break;
            default: return 0;
        }
        try {
            android.content.Context app = Utils.getContext();
            return app.getColor(id) | 0xFF000000;
        } catch (Throwable ex) {
            return 0;
        }
    }

    /**
     * Asked where a text view is given its link colour.
     *
     * @return The colour the reader chose for links, or 0 to use the highlight colour.
     */
    public static int link() {
        try {
            return colour(LINKS, t7.s.e());
        } catch (Throwable ex) {
            Logger.printInfo(() -> "theme: could not tell which mode is on: " + ex);
            return 0;
        }
    }

    /**
     * Folds the colours chosen here into Sync's own summary of its theme.
     *
     * <p>Sync redraws a screen only when that summary changes: every screen notes it as it is
     * built, and compares it again when told the theme changed and whenever it comes back into
     * view. It is worked out from Sync's own theme settings alone, so a colour changed here
     * left every screen as it was, and screens further back never noticed either. Where nothing
     * is chosen the summary is Sync's own, so a copy that sets nothing is redrawn exactly as
     * often as before.
     */
    public static int hash(int sync) {
        if (glassStyle()) {
            int[][] glass = glassChosen;
            if (glass == null) glass = loadGlass();
            int[] wallpaper = new int[ROLES.length];
            for (int role = 0; role < ROLES.length; role++) {
                wallpaper[role] = fromWallpaper(role, t7.s.e());
            }
            // The wash's color too, which is Glass's alone and would otherwise change nothing
            // Sync compares, leaving the screen and its preview drawn in the old one.
            return 31 * (31 * (31 * sync + java.util.Arrays.deepHashCode(glass))
                    + java.util.Arrays.hashCode(wallpaper)) + wash() + 0x6c617373;
        }
        int[][] held = chosen;
        if (held == null) {
            held = load();
        }
        if (expressiveColors()) {
            int[] tones = new int[ROLES.length];
            for (int role = 0; role < TEXT; role++) tones[role] = Tones.role(role, t7.s.e());
            return 31 * (31 * sync + java.util.Arrays.deepHashCode(held))
                    + java.util.Arrays.hashCode(tones) + 0x6d337865;
        }
        for (int[] mode : held) {
            for (int colour : mode) {
                if (colour != 0) {
                    return 31 * sync + java.util.Arrays.deepHashCode(held);
                }
            }
        }
        return sync;
    }

    /**
     * Stands in for the highlight colour where the theme's own preview draws its link example,
     * so the preview shows what links will actually look like in either mode.
     */
    public static int linkFor(boolean dark) {
        int chosen = colour(LINKS, dark);
        if (chosen != 0) {
            return chosen;
        }
        try {
            return Palette.ask(ROLES[LINKS][1], dark);
        } catch (Throwable ex) {
            Logger.printInfo(() -> "theme: could not ask Sync for the highlight: " + ex);
            return 0xFF6A80C8;
        }
    }

    /**
     * Asked where the navigation rail takes its colour, which is the bar colour Sync works out.
     *
     * @return The rail colour the reader chose, or the bar colour handed in where none is.
     */
    public static int rail(int bars) {
        try {
            int chosen = colour(RAIL, t7.s.e());
            return chosen == 0 ? bars : chosen;
        } catch (Throwable ex) {
            Logger.printInfo(() -> "theme: could not color the rail: " + ex);
            return bars;
        }
    }

    /**
     * @return The rail colour for one mode, as the rail will draw it: the one chosen, or the bar
     *         colour where none is.
     */
    static int railFor(boolean dark) {
        int chosen = colour(RAIL, dark);
        if (chosen != 0) {
            return chosen;
        }
        try {
            return Palette.ask("G", dark);
        } catch (Throwable ex) {
            return dark ? 0xFF1E1F26 : 0xFFE3E1EC;
        }
    }

    /**
     * @return The pill's colour, or its icons', only where the reader picked one in Theme
     *         management, without the style's own fallback; 0 otherwise.
     */
    public static int pillPicked(boolean background) {
        try {
            int[][] held = chosen;
            if (held == null) {
                held = load();
            }
            return held[t7.s.e() ? 0 : 1][background ? PILL : PILL_ICONS];
        } catch (Throwable ex) {
            return 0;
        }
    }

    /**
     * Asked where the navigation pill is coloured.
     *
     * @return The colour chosen for the pill, or for its icons, or 0 for Sync's callout colours.
     */
    public static int pill(boolean background) {
        try {
            return colour(background ? PILL : PILL_ICONS, t7.s.e());
        } catch (Throwable ex) {
            Logger.printInfo(() -> "theme: could not color the pill: " + ex);
            return 0;
        }
    }

    /** @return The pill's colour, or its icons', in one mode, as the pill will draw it. */
    static int pillFor(boolean background, boolean dark) {
        int role = background ? PILL : PILL_ICONS;
        int chosen = colour(role, dark);
        if (chosen != 0) {
            return chosen;
        }
        try {
            return Palette.ask(ROLES[role][1], dark);
        } catch (Throwable ex) {
            return background ? 0xFF2B2B2B : 0xFFFFFFFF;
        }
    }

    /** @return The colour chosen for the line between the panes, or 0 for Sync's shadow. */
    static int dividerFor(boolean dark) {
        return colour(DIVIDER, dark);
    }

    /**
     * Colours the line between the two panes, which is a view of the tablet layout the patch
     * gives an id. Asked as the rail is dressed, which is when the tablet layout is built and
     * whenever the theme changes, and posted so that the layout is whole by then.
     */
    public static void panes(android.view.View rail) {
        if (rail == null) {
            return;
        }
        rail.post(() -> {
            try {
                android.view.View root = rail.getRootView();
                int id = rail.getResources().getIdentifier(
                        "sync_up_pane_divider", "id", rail.getContext().getPackageName());
                android.view.View line = id == 0 ? null : root.findViewById(id);
                if (line == null) {
                    return;
                }
                int chosen = dividerFor(t7.s.e());
                if (chosen != 0) {
                    line.setBackgroundColor(chosen);
                } else {
                    int shadow = rail.getResources().getIdentifier(
                            "shadow_vertical", "drawable", rail.getContext().getPackageName());
                    if (shadow != 0) {
                        line.setBackgroundResource(shadow);
                    }
                }
            } catch (Throwable ex) {
                Logger.printInfo(() -> "theme: could not color the line between panes: " + ex);
            }
        });
    }

    /** Throws away what was read, so the next colour asked for is read afresh. */
    public static void forget() {
        Tones.forget();
        chosen = null;
        glassChosen = null;
    }

    /** @return Whether a settings key is one of ours, rather than one of Sync's own. */
    public static boolean isOurs(String key) {
        return key != null && key.startsWith(PREFIX);
    }

    /**
     * The glass look's wash, a color row of Sync's own on the glass look's page, which comes
     * here like the theme's because its key begins as theirs do. It is one color for both
     * modes, and on Auto it is the theme's accent.
     */
    public static final String WASH = PREFIX + "glass_wash";

    /** @return The wash's chosen color, or 0 where it is left on Auto. */
    public static int wash() {
        try {
            String held = app.morphe.extension.syncforreddit.settings.SyncUpSettings.word(WASH, "");
            if (held == null || held.isEmpty()) return 0;
            return 0xFF000000 | android.graphics.Color.parseColor(
                    held.startsWith("#") ? held : "#" + held);
        } catch (Throwable ex) {
            return 0;
        }
    }

    /** Stands in for Sync's reflective read of a colour setting, for a key of ours. */
    public static int read(String key) {
        if (WASH.equals(key)) {
            return wash();
        }
        Part part = partOf(key);
        if (part == null) return 0;
        if (part.glass) {
            int[][] glass = glassChosen;
            if (glass == null) glass = loadGlass();
            return glass[part.dark ? 0 : 1][part.role];
        }
        return colour(part.role, part.dark);
    }

    /**
     * Stands in for Sync's reflective write of a colour setting, for a key of ours. The text
     * form has already been saved by then, so all that is left is to read it again.
     */
    public static void wrote(String key, int colour) {
        forget();
        // A Glass preview is drawn from what was just saved, whether or not Sync redraws it.
        try {
            new android.os.Handler(android.os.Looper.getMainLooper()).post(PanePreview::redrawGlass);
        } catch (Throwable ignored) {
            // Nothing to redraw.
        }
    }

    /**
     * What a row of ours shows where nothing has been chosen, which is what Sync would draw.
     */
    public static int automatic(String key) {
        if (WASH.equals(key)) {
            try {
                return gb.i.q();
            } catch (Throwable ex) {
                return 0;
            }
        }
        Part part = partOf(key);
        if (part == null) {
            return 0;
        }
        if (part.glass) {
            int wallpaper = fromWallpaper(part.role, part.dark);
            if (wallpaper != 0) return wallpaper;
        }
        if (part.role >= RAIL) {
            // These are not hooked in the palette, so asking it is Sync's answer already: the
            // rail and divider fall back to the bar colour as it is drawn, chosen here or not,
            // and the pill to Sync's callout colours.
            try {
                return Palette.ask(ROLES[part.role][1], part.dark);
            } catch (Throwable ex) {
                return 0;
            }
        }
        asSync = true;
        try {
            return Palette.ask(ROLES[part.role][1], part.dark);
        } catch (Throwable ex) {
            Logger.printInfo(() -> "theme: could not ask Sync for " + key + ": " + ex);
            return 0;
        } finally {
            asSync = false;
        }
    }

    /**
     * Adds the colours chosen here to a theme being shared. Sync's own *Share theme* writes only
     * the keys of its own, so without this a shared theme would leave these behind.
     */
    public static void share(JSONObject theme) {
        if (theme == null) {
            return;
        }
        for (int role = 0; role < ROLES.length; role++) {
            for (boolean dark : new boolean[]{true, false}) {
                int colour = colour(role, dark);
                if (colour == 0) {
                    continue;
                }
                try {
                    theme.put(keyOf(role, dark), hex(colour));
                } catch (Exception ex) {
                    Logger.printInfo(() -> "theme: could not share a color: " + ex);
                }
            }
        }
    }

    /**
     * Takes the colours chosen here from a theme being loaded. A theme loaded is meant to look
     * as it did where it was shared, so a part it says nothing about goes back to automatic
     * rather than keeping what was chosen here before.
     */
    public static void loaded(JSONObject theme) {
        SharedPreferences settings = store();
        if (theme == null || settings == null) {
            return;
        }
        SharedPreferences.Editor editing = settings.edit();
        int taken = 0;
        for (int role = 0; role < ROLES.length; role++) {
            for (boolean dark : new boolean[]{true, false}) {
                String key = keyOf(role, dark);
                String written = theme.optString(key, "");
                if (isColour(written)) {
                    editing.putString(key, written.trim());
                    taken++;
                } else {
                    editing.remove(key);
                }
            }
        }
        editing.apply();
        forget();
        int counted = taken;
        Logger.printInfo(() -> "theme: took " + counted + " colors from a loaded theme");
    }

    private static final class Part {
        final int role;
        final boolean dark;
        boolean glass;

        Part(int role, boolean dark) {
            this.role = role;
            this.dark = dark;
        }
    }

    /** @return Which part and which mode a key names, or null where it names neither. */
    private static Part partOf(String key) {
        if (!isOurs(key)) {
            return null;
        }
        String rest = key.substring(PREFIX.length());
        boolean glass = rest.startsWith(GLASS);
        if (glass) rest = rest.substring(GLASS.length());
        boolean dark;
        if (rest.startsWith("dark_")) {
            dark = true;
            rest = rest.substring("dark_".length());
        } else if (rest.startsWith("light_")) {
            dark = false;
            rest = rest.substring("light_".length());
        } else {
            return null;
        }
        for (int role = 0; role < ROLES.length; role++) {
            if (ROLES[role][0].equals(rest)) {
                Part part = new Part(role, dark);
                part.glass = glass;
                return part;
            }
        }
        return null;
    }

    /** @return The key a part is kept under in one mode in the Glass style. */
    static String glassKeyOf(int role, boolean dark) {
        return PREFIX + GLASS + (dark ? "dark_" : "light_") + ROLES[role][0];
    }

    private static synchronized int[][] loadGlass() {
        int[][] held = glassChosen;
        if (held != null) return held;
        held = new int[2][ROLES.length];
        SharedPreferences settings = store();
        if (settings != null) {
            for (int role = 0; role < ROLES.length; role++) {
                held[0][role] = parse(settings, glassKeyOf(role, true));
                held[1][role] = parse(settings, glassKeyOf(role, false));
            }
        }
        glassChosen = held;
        return held;
    }

    /** @return The key a part is kept under in one mode. */
    static String keyOf(int role, boolean dark) {
        return PREFIX + (dark ? "dark_" : "light_") + ROLES[role][0];
    }

    private static String hex(int colour) {
        return String.format(Locale.US, "#%06X", colour & 0xFFFFFF);
    }

    private static boolean isColour(String written) {
        if (written == null || written.trim().isEmpty()) {
            return false;
        }
        try {
            Color.parseColor(written.trim());
            return true;
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }

    private static synchronized int[][] load() {
        int[][] held = chosen;
        if (held != null) {
            return held;
        }
        held = new int[2][ROLES.length];
        SharedPreferences settings = store();
        if (settings != null) {
            for (int role = 0; role < ROLES.length; role++) {
                held[0][role] = parse(settings, keyOf(role, true));
                held[1][role] = parse(settings, keyOf(role, false));
            }
        }
        chosen = held;
        return held;
    }

    /**
     * The file Sync's own colour rows write to, asked for the same way they ask for it, so that
     * what one writes the other reads whichever account is signed in and however the app is
     * keeping its settings at the time.
     */
    private static SharedPreferences store() {
        try {
            return t7.z.g("ThemeColours");
        } catch (Throwable ex) {
            Logger.printInfo(() -> "theme: Sync's settings could not be reached, using ours: " + ex);
            return SyncUpSettings.store();
        }
    }

    private static int parse(SharedPreferences settings, String key) {
        try {
            String written = settings.getString(key, null);
            if (written == null || written.isEmpty()) {
                return 0;
            }
            // Sync writes its colours without an alpha, and a colour picked here is never
            // see-through: the background behind everything being transparent shows whatever
            // the window is over.
            return Color.parseColor(written.trim()) | 0xFF000000;
        } catch (Exception ex) {
            Logger.printInfo(() -> "theme: could not read " + key + ": " + ex);
            return 0;
        }
    }
}
