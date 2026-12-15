package app.morphe.extension.syncforreddit.ui.theme;

import android.content.SharedPreferences;
import android.graphics.Color;

import org.json.JSONObject;

import java.util.Locale;

import app.morphe.extension.shared.Logger;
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
    };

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
        int[][] held = chosen;
        if (held == null) {
            held = load();
        }
        return held[dark ? 0 : 1][role];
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
        int[][] held = chosen;
        if (held == null) {
            held = load();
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
        chosen = null;
    }

    /** @return Whether a settings key is one of ours, rather than one of Sync's own. */
    public static boolean isOurs(String key) {
        return key != null && key.startsWith(PREFIX);
    }

    /** Stands in for Sync's reflective read of a colour setting, for a key of ours. */
    public static int read(String key) {
        Part part = partOf(key);
        return part == null ? 0 : colour(part.role, part.dark);
    }

    /**
     * Stands in for Sync's reflective write of a colour setting, for a key of ours. The text
     * form has already been saved by then, so all that is left is to read it again.
     */
    public static void wrote(String key, int colour) {
        forget();
    }

    /**
     * What a row of ours shows where nothing has been chosen, which is what Sync would draw.
     */
    public static int automatic(String key) {
        Part part = partOf(key);
        if (part == null) {
            return 0;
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
                return new Part(role, dark);
            }
        }
        return null;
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
