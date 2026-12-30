package app.southstar21.extension.shared.bar;

/**
 * A value of the bar that the user can change, for the app's menu, kept in its preferences
 * ({@link BarApp#settings}).
 */
public abstract class Setting {
    public final String key;
    public final String title;
    public final String summary;
    /** Whether a change only takes effect after the app restarts. */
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

    /** Adds a "?" button to the setting's row that explains it with {@code text}. */
    @SuppressWarnings("unchecked")
    public <T extends Setting> T help(String text) {
        this.help = text;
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
        android.content.SharedPreferences prefs = BarKit.preferencesOrNull();
        return prefs != null && prefs.contains(key) && !storedMatchesDefault();
    }

    /** Whether the stored value equals the default; settings that can tell override it. */
    boolean storedMatchesDefault() {
        return false;
    }

    /** Forgets the stored value, falling back to the default. */
    public void reset() {
        android.content.SharedPreferences prefs = BarKit.preferencesOrNull();
        if (prefs != null) prefs.edit().remove(key).apply();
    }
}
