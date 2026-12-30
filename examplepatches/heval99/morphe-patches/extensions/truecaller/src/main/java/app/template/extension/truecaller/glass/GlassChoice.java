package app.template.extension.truecaller.glass;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * The choice rows of the Navigation bar page: glass style, tint colour and rounded ends. Saved as
 * strings in the page's preferences file; the first value of each is the shipped look.
 * SEARCH_SIDE (#279) is a Behaviour choice: presets do not list it, Reset puts it back.
 */
enum GlassChoice {

    STYLE("style", "Style", "Frosted blurs the page behind the bar. Tinted only colours it",
            new String[] { "frosted", "tinted" }, new String[] { "Frosted", "Tinted" }),

    TINT("tint_color", "Tint colour", "Sets the colour of the glass. Auto follows the app",
            new String[] { "auto", "light", "dark" }, new String[] { "Auto", "Light", "Dark" }),

    ROUND_ENDS("round_ends", "Rounded ends", "Gives the bar fully round ends instead of rounded corners",
            new String[] { "round", "corners" }, new String[] { "On", "Off" }),

    SEARCH_SIDE("search_side", "Search button side", "Puts the search button after or before the tabs",
            new String[] { "end", "start" }, new String[] { "End", "Start" });

    /** Shown on the Style row where the bar is drawn solid (GlassUnits.drawsSolid). */
    static final String SOLID_REQUIREMENT = "Frosted requires Android 12 or later";

    static final String FROSTED = "frosted";

    static final String TINTED = "tinted";

    static final String LIGHT = "light";

    static final String DARK = "dark";

    static final String ROUND = "round";

    static final String START = "start";

    private final String keySuffix;

    private final String title;

    private final String description;

    private final String[] values;

    private final String[] labels;

    GlassChoice(String keySuffix, String title, String description, String[] values, String[] labels) {
        this.keySuffix = keySuffix;
        this.title = title;
        this.description = description;
        this.values = values;
        this.labels = labels;
    }

    String key() {
        return FloatingBarSetting.KEY_PREFIX + this.keySuffix;
    }

    String title() {
        return this.title;
    }

    String description() {
        return this.description;
    }

    String[] labels() {
        return this.labels.clone();
    }

    String defaultValue() {
        return this.values[0];
    }

    /** True for a two-way choice shown as a switch (on is the first value). */
    boolean isSwitch() {
        return this == ROUND_ENDS;
    }

    /** Position of a saved value, or -1 when it is not one of this choice's values. */
    int indexOf(String value) {
        for (int index = 0; index < this.values.length; index++) {
            if (this.values[index].equals(value)) {
                return index;
            }
        }
        return -1;
    }

    String valueAt(int index) {
        return this.values[Math.max(0, Math.min(this.values.length - 1, index))];
    }

    String label(String value) {
        final int index = indexOf(value);
        return this.labels[Math.max(0, index)];
    }

    /** The saved value; the default when nothing valid is saved. */
    String read(Context context) {
        final SharedPreferences preferences = FloatingBarSetting.preferences(context);
        if (preferences == null) {
            return defaultValue();
        }
        try {
            final String saved = preferences.getString(key(), null);
            return indexOf(saved) >= 0 ? saved : defaultValue();
        } catch (ClassCastException wrongType) {
            return defaultValue();
        }
    }

    /** Saves a value; an unknown value is ignored. */
    void write(Context context, String value) {
        final SharedPreferences preferences = FloatingBarSetting.preferences(context);
        if (preferences != null && indexOf(value) >= 0) {
            preferences.edit().putString(key(), value).commit(); // committed: "Restart now" exits the process right away
        }
    }

    /** Frosted style: the page behind the bar is blurred (Tinted only colours it, the only style without blur). */
    static boolean isFrosted(Context context) {
        return !GlassUnits.drawsSolid() && FROSTED.equals(STYLE.read(context));
    }

    static boolean hasRoundEnds(Context context) {
        return ROUND.equals(ROUND_ENDS.read(context));
    }

    /** Whether the search button sits before the tabs (Start) instead of after them (End, the default). */
    static boolean searchAtStart(Context context) {
        return START.equals(SEARCH_SIDE.read(context));
    }

    /** Whether the glass is dark: the Tint colour choice, or the app's theme on Auto. */
    static boolean isDarkGlass(String tint, boolean nightTheme) {
        if (DARK.equals(tint)) return true;
        if (LIGHT.equals(tint)) return false;
        return nightTheme;
    }

}
