package app.southstar21.extension.instagram.settings;

/**
 * A user-changeable value of a patch, shown in the southstar21 Patches menu and stored in
 * the app's preferences.
 */
public abstract class Setting {
    public final String key;
    public final String title;
    public final String summary;
    /** Whether a change only takes effect after Instagram restarts. */
    public final boolean requiresRestart;

    Setting(String key, String title, String summary, boolean requiresRestart) {
        this.key = key;
        this.title = title;
        this.summary = summary;
        this.requiresRestart = requiresRestart;
    }

    /** Only shown in the menu while this switch is on, e.g. the times of an optional schedule. */
    public BooleanSetting shownWhen;

    /** Shows this setting only while {@code parent} is on. */
    @SuppressWarnings("unchecked")
    public <T extends Setting> T shownWhen(BooleanSetting parent) {
        this.shownWhen = parent;
        return (T) this;
    }

    /** The setting only does something while this holds: its row is greyed out when it doesn't. Null for always. */
    public java.util.function.BooleanSupplier appliesWhen;

    /** Greys this setting's row out while {@code applies} is false, e.g. a choice made higher up. */
    @SuppressWarnings("unchecked")
    public <T extends Setting> T appliesWhen(java.util.function.BooleanSupplier applies) {
        this.appliesWhen = applies;
        return (T) this;
    }

    /** A longer explanation behind the setting's "?" button, or null for none. */
    public String help;

    /** A small tag after the setting's name, e.g. "EXPERIMENTAL"; null for none. */
    public String badge;

    /** Tags the setting with {@code words} after its name, e.g. "EXPERIMENTAL". */
    @SuppressWarnings("unchecked")
    public <T extends Setting> T badge(String words) {
        this.badge = words;
        return (T) this;
    }

    /** Adds a "?" button to the setting's row that explains it with {@code text}. */
    @SuppressWarnings("unchecked")
    public <T extends Setting> T help(String text) {
        this.help = text;
        return (T) this;
    }

    /**
     * Where the setting acts, shown as chips in its "?" sheet; a name starting with "!" is a place
     * it leaves alone. Null for none.
     */
    public String[] places;

    /** Sets the places shown in the setting's "?" sheet; "!Reels tab" marks one it leaves alone. */
    @SuppressWarnings("unchecked")
    public <T extends Setting> T places(String... places) {
        this.places = places;
        return (T) this;
    }

    /** A caution shown on the setting's row while {@link #cautionWhen} holds, or null for none. */
    public String caution;
    public java.util.function.BooleanSupplier cautionWhen;

    /** Puts {@code text} on the setting's row with a warning sign, while {@code when} holds. */
    @SuppressWarnings("unchecked")
    public <T extends Setting> T caution(String text, java.util.function.BooleanSupplier when) {
        this.caution = text;
        this.cautionWhen = when;
        return (T) this;
    }

    /** Whether a value is stored that differs from the default, for the menu's "changed" dot. */
    public boolean isChanged() {
        android.content.SharedPreferences prefs = Settings.preferencesOrNull();
        return prefs != null && prefs.contains(key) && !storedMatchesDefault();
    }

    /** Whether the stored value equals the default; settings that can tell override it. */
    boolean storedMatchesDefault() {
        return false;
    }

    /** Forgets the stored value, falling back to the default. */
    public void reset() {
        android.content.SharedPreferences prefs = Settings.preferencesOrNull();
        if (prefs != null) prefs.edit().remove(key).apply();
    }
}
