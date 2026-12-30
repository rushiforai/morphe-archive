package app.southstar21.extension.shared.compat;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.XmlResourceParser;

import org.xmlpull.v1.XmlPullParser;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

import app.southstar21.extension.shared.community.Diagnostics;


/**
 * Morphe Patches' settings in this app as they lie on disk, for what has to be known before the app
 * builds its screen. Their settings classes need their own start up code to have run and stay broken when
 * loaded before it, so this only reads the preferences and never starts one of those classes.
 */
public final class MorphePreferences {
    private static final String PREFERENCES = "morphe_prefs";
    private static final String ANDROID = "http://schemas.android.com/apk/res/android";

    /** How their keys start, and those of YouTube Music's settings. */
    private static final String THEIRS = "morphe_", MUSIC = "morphe_music_";
    /** A choice's name, as Java writes it, or a short number. */
    private static final Pattern CHOICE = Pattern.compile("[A-Z][A-Z0-9_]*|-?\\d{1,4}(\\.\\d{1,3})?");

    private final String settingsClass;
    private Set<String> keys;

    /** @param settingsClass the class that is in this app only with their patches, e.g. "app.morphe.extension.youtube.settings.Settings" */
    public MorphePreferences(String settingsClass) {
        this.settingsClass = settingsClass;
    }

    /** Whether Morphe Patches' extension is in this app. Doesn't start it. */
    public boolean installed() {
        try {
            Class.forName(settingsClass, false, MorphePreferences.class.getClassLoader());
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    /**
     * Whether their switch {@code key} is on: {@code fallback} is its default. Off when the patch
     * it belongs to isn't in this app, as far as their settings screen tells: it lists only the ones that
     * are, and a value from an older build stays behind in the preferences.
     */
    public boolean on(Context context, String key, boolean fallback) {
        return on(context, key, key, fallback);
    }

    /** The same for a switch that isn't on their settings screen itself but on the page {@code listed} opens. */
    public boolean on(Context context, String listed, String key, boolean fallback) {
        try {
            if (!listed(context, listed)) return false;
            return preferences(context).getBoolean(key, fallback);
        } catch (Throwable t) {
            return fallback;
        }
    }

    /** What their choice {@code key} is at, by its name, or {@code fallback} when it isn't stored or not in this app. */
    public String choice(Context context, String key, String fallback) {
        try {
            return listed(context, key) ? preferences(context).getString(key, fallback) : fallback;
        } catch (Throwable t) {
            return fallback;
        }
    }

    /**
     * Their changed settings for a report, {title, value, "clash" or ""}, those in {@code clashing} marked and
     * first. They store a setting once it was changed. Null when their patches aren't in this app.
     */
    public List<String[]> changed(Context context, Collection<String> clashing) {
        if (!installed()) return null;
        try {
            return changed(preferences(context).getAll(), clashing);
        } catch (Throwable t) {
            return new ArrayList<>();
        }
    }

    /** Switches, numbers and choices by their name. Anything else may have been typed, so it's left out. */
    public static List<String[]> changed(Map<String, ?> stored, Collection<String> clashing) {
        List<String[]> clashes = new ArrayList<>(), rest = new ArrayList<>();
        for (String key : Diagnostics.sorted(stored.keySet())) {
            Object value = stored.get(key);
            if (!key.startsWith(THEIRS) || value instanceof Set) continue;
            if (value instanceof String && !CHOICE.matcher((String) value).matches()) continue;
            String worded = Diagnostics.word(key, value);
            if (worded == null) continue;
            boolean clash = clashing.contains(key);
            (clash ? clashes : rest).add(new String[]{Diagnostics.title(key, key.startsWith(MUSIC) ? MUSIC : THEIRS), worded,
                    clash ? "clash" : ""});
        }
        clashes.addAll(rest);
        return clashes;
    }

    private static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
    }

    private boolean listed(Context context, String key) {
        if (!installed()) return false;
        Set<String> known = keys(context);
        // Empty where their screen isn't made from a file: any of their keys may be in this app then.
        return known.isEmpty() || known.contains(key);
    }

    /** The keys their settings screen lists, read once; empty if it can't be read. */
    private synchronized Set<String> keys(Context context) {
        if (keys != null) return keys;
        Set<String> found = new HashSet<>();
        int id = context.getResources().getIdentifier(PREFERENCES, "xml", context.getPackageName());
        if (id != 0) {
            try (XmlResourceParser parser = context.getResources().getXml(id)) {
                for (int event = parser.getEventType(); event != XmlPullParser.END_DOCUMENT; event = parser.next()) {
                    if (event != XmlPullParser.START_TAG) continue;
                    String key = parser.getAttributeValue(ANDROID, "key");
                    if (key != null) found.add(key);
                }
            } catch (Throwable t) {
                // Unreadable: every key counts as in this app.
                found.clear();
            }
        }
        keys = found;
        return keys;
    }
}
