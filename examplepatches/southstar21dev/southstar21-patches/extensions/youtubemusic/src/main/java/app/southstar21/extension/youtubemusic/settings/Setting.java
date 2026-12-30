package app.southstar21.extension.youtubemusic.settings;

import android.app.Activity;
import android.util.Log;
import android.view.View;

import java.util.Objects;

import app.southstar21.extension.youtubemusic.YouTubeMusicHooks;

/**
 * One setting as the menu shows it: its name, a line under it, what its "?" explains, and how to
 * read and write it. The values themselves stay in {@link Settings}: a setting here takes its key,
 * its default and its storage from the value declared there (e.g. {@code Settings.HIDE_DISLIKE}),
 * the one place they're spelled out, so declaring one changes nothing about how it's stored.
 * <p>
 * Declared with a chain, e.g.
 * {@code new BooleanSetting(Settings.HIDE_DISLIKE, "Hide dislike", "Like stays.").help(HELP).then(REFRESH)}.
 */
public abstract class Setting {
    /** A yes or no worked out when asked, e.g. whether another setting is on. */
    public interface Condition {
        boolean test();
    }

    /** Puts a change into effect, e.g. redraws the player. Runs after the value is stored. */
    public interface Apply {
        void run(Activity activity);
    }

    /** Builds a setting's row itself, for a setting no plain row fits (a list to order, say). */
    public interface Row {
        View build(SettingsMenu menu, Setting setting);
    }

    /** Stored under this key in {@link Settings}; also how search and the rows tell settings apart. */
    public final String key;
    public final String title;
    /** The line under the name, or null. */
    public final String summary;
    /** What the "?" after the name explains, or null for no "?". */
    public String help;
    /** Changes apply only after YouTube Music restarts: the restart bar counts them. */
    public boolean requiresRestart;
    /** The thin line icon of its row (a {@link PatchIcons#line} kind); null picks one by its key. */
    public String icon;
    /** A small tag after the name, e.g. "EXPERIMENTAL"; null for none. */
    public String badge;
    /** Folds away under this switch, which sits above it in the same group, while it's off. */
    public BooleanSetting shownWhen;
    /** Listed at all, e.g. only without the Liquid Glass mini player; null for always. */
    public Condition available;
    /**
     * For one listed only with a choice of another setting (a custom color's sliders, say): that
     * setting, and when it shows in words, e.g. "Custom is chosen". Search lists it either way.
     */
    public Setting shownWith;
    public String shownWithWords;
    /** Usable now, else greyed out, e.g. a size while the art is hidden; null for always. */
    public Condition usable;
    /** Counts toward its patch's "N on" on the home page. */
    public boolean counts = true;
    /** Built by hand instead of the plain row for its kind, or null. */
    public Row row;
    Apply apply;

    Setting(String key, String title, String summary) {
        this.key = key;
        this.title = title;
        this.summary = summary;
    }

    // region Declaring

    @SuppressWarnings("unchecked")
    public <T extends Setting> T help(String text) {
        this.help = text;
        return (T) this;
    }

    /** Its changes apply after a restart. */
    @SuppressWarnings("unchecked")
    public <T extends Setting> T restart() {
        this.requiresRestart = true;
        return (T) this;
    }

    @SuppressWarnings("unchecked")
    public <T extends Setting> T icon(String kind) {
        this.icon = kind;
        return (T) this;
    }

    /** Tags it with {@code words} after its name, e.g. "EXPERIMENTAL". */
    @SuppressWarnings("unchecked")
    public <T extends Setting> T badge(String words) {
        this.badge = words;
        return (T) this;
    }

    /** Shown, indented, only while {@code parent} (above it in the same group) is on. */
    @SuppressWarnings("unchecked")
    public <T extends Setting> T shownWhen(BooleanSetting parent) {
        this.shownWhen = parent;
        return (T) this;
    }

    /** Listed only while {@code condition} holds. */
    @SuppressWarnings("unchecked")
    public <T extends Setting> T onlyIf(Condition condition) {
        this.available = condition;
        return (T) this;
    }

    /**
     * Listed only while {@code condition} holds, which {@code parent} decides: search still finds
     * it, says it shows when {@code words}, and opens {@code parent} while it's hidden.
     */
    @SuppressWarnings("unchecked")
    public <T extends Setting> T onlyWith(Setting parent, Condition condition, String words) {
        this.available = condition;
        this.shownWith = parent;
        this.shownWithWords = words;
        return (T) this;
    }

    /** Greyed out unless {@code condition} holds. */
    @SuppressWarnings("unchecked")
    public <T extends Setting> T usableIf(Condition condition) {
        this.usable = condition;
        return (T) this;
    }

    /** Runs {@code apply} after each change, to put it into effect. */
    @SuppressWarnings("unchecked")
    public <T extends Setting> T then(Apply apply) {
        this.apply = apply;
        return (T) this;
    }

    /** Leaves it out of its patch's "N on". */
    @SuppressWarnings("unchecked")
    public <T extends Setting> T notCounted() {
        this.counts = false;
        return (T) this;
    }

    /** Builds its row with {@code row} rather than the plain one. */
    @SuppressWarnings("unchecked")
    public <T extends Setting> T row(Row row) {
        this.row = row;
        return (T) this;
    }

    // endregion

    // region Values

    /** The value now, as stored (a Boolean, an Integer, a list...). */
    public abstract Object value();

    /**
     * What puts the setting back as it is now, for the Undo after a reset: the value, unless that
     * alone can't bring it back (a picture whose file the reset deletes).
     */
    Object undoValue() {
        return value();
    }

    public abstract Object defaultValue();

    /** Writes {@code value} through {@link Settings}, without putting it into effect. */
    abstract void store(Object value);

    /** Whether it's on, for its patch's "N on". */
    abstract boolean on();

    /** Stores {@code value} and puts it into effect. */
    public void put(Object value, Activity activity) {
        store(value);
        applied(activity);
    }

    /** Puts the stored value into effect. */
    public void applied(Activity activity) {
        if (apply == null) return;
        try {
            apply.run(YouTubeMusicHooks.mainOr(activity));
        } catch (Throwable t) {
            Log.e(YouTubeMusicHooks.TAG, "Applying " + key + " failed", t);
        }
    }

    /** Back to its default, put into effect. */
    public void reset(Activity activity) {
        put(defaultValue(), activity);
    }

    /** Whether a reset does anything: not for one only the phone's own settings can change. */
    public boolean canReset() {
        return true;
    }

    /** Away from its default, for the menu's "changed" dot. */
    public boolean isChanged() {
        return !Objects.equals(value(), defaultValue());
    }

    public boolean isShown() {
        return available == null || available.test();
    }

    public boolean isUsable() {
        return usable == null || usable.test();
    }

    /** Counts as on for its patch's "N on": listed, usable and on. */
    public boolean isOn() {
        return counts && isShown() && isUsable() && on();
    }

    /** Its value in words, e.g. "On", "Large" or "40". */
    public abstract String valueText();

    // endregion
}
