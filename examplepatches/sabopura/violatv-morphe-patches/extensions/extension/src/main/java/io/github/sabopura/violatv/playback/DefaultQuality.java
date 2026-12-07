package io.github.sabopura.violatv.playback;

import android.annotation.SuppressLint;
import android.content.Context;
import android.net.ConnectivityManager;

import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import io.github.sabopura.violatv.core.App;
import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature D1. Twitch saves the quality picked in the player for each kind of video, and starts at
 * "auto" while none is saved. While the switch is on, an unsaved quality reads as the one chosen in
 * ViolaTV's settings (the one for mobile data on a metered network, when it is set). The player then
 * picks a quality by its name; for ViolaTV's default it gets the video's own name of the best quality
 * at or below the chosen one ("source" is the best there is), since a video need not have that exact
 * quality and IVS names the source quality like any other.
 */
public final class DefaultQuality {
    static final String AUTO = "auto";
    static final String SOURCE = "source";
    static final String SAME = "same";
    private static final Pattern NAME = Pattern.compile("(\\d+)p(\\d+)?");
    private static final int FEATURE = Features.PLAYBACK_DEFAULT_QUALITY;
    /** The default the last unsaved read got, so only that is resolved, never a quality the user saved. */
    private static volatile String given;
    /**
     * The video's own name [given] was last resolved to. Later reads give it, so the player's quality
     * list marks the quality that plays; on a video without it, [given] is resolved again.
     */
    private static volatile String resolved;
    /**
     * The keys (live, video, ...) whose last read gave ViolaTV's default (nothing was saved), and the quality each
     * other key's last read gave the viewer's own. A name is resolved only while some key took the default, and a name
     * resolved before never again when the viewer saved it for any key: the player picks by name, not by key (QA 1.1.0,
     * Q6-R1-10: a saved 1080p60 turned into a better quality on the next stream; Q13b: one key's default made another's
     * saved quality ViolaTV's).
     */
    static final Set<String> DEFAULTED = ConcurrentHashMap.newKeySet();
    static final Map<String, String> SAVED = new ConcurrentHashMap<>();

    private DefaultQuality() {
    }

    /** Hook (ReplaceCalls of the store's read where the player reads a saved quality). */
    public static String read(Object store, String key, String fallback) {
        String wanted = fallback;
        String offered = null;
        try {
            if (AUTO.equals(fallback) && key != null && key.startsWith("video_quality") && on()) {
                String chosen = chosen(metered());
                if (!chosen.equals(given)) {
                    given = chosen;
                    resolved = null;
                }
                // A string of its own: the store (Android's preferences) hands this very one back only when nothing is saved.
                // Not a name resolved before that the viewer saved for another key: that one is never resolved again,
                // and the default would stay at it on every stream (QA 1.1.0, Q13c).
                String last = resolved;
                offered = new String(last != null && !savedElsewhere(last, key) ? last : chosen);
                wanted = offered;
            }
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        String got = stored(store, key, wanted);
        if (offered != null) {
            if (got == offered) {
                DEFAULTED.add(key);
                SAVED.remove(key);
            } else {
                DEFAULTED.remove(key);
                if (got != null) SAVED.put(key, got);
            }
        }
        return got;
    }

    /** Whether the viewer saved [name] for another key than [key]. */
    static boolean savedElsewhere(String name, String key) {
        for (Map.Entry<String, String> saved : SAVED.entrySet()) if (!saved.getKey().equals(key) && saved.getValue().equals(name)) return true;
        return false;
    }

    /** The quality to start at: the one for mobile data on a metered network when it is set, else the main one. */
    static String chosen(boolean metered) {
        String mobile = Settings.choice(Features.CHOICE_PLAYBACK_DEFAULT_QUALITY_MOBILE);
        return metered && !SAME.equals(mobile) ? mobile : Settings.choice(Features.CHOICE_PLAYBACK_DEFAULT_QUALITY_WIFI);
    }

    /**
     * Hook (SkipIf at the entry of the player's choice by name): for ViolaTV's default, asks [choice]
     * for the video's own name of the best quality at or below it instead. Until the video's qualities
     * are known, the choice keeps the name pending as Twitch does, and resolves it when they arrive.
     */
    public static boolean pick(Object choice, String wanted, boolean flag) {
        String name = null;
        try {
            String token = given;
            // The default itself resolves to the best at or below it, which never passes a quality saved by that name.
            if (!DEFAULTED.isEmpty() && wanted != null && token != null
                    && (wanted.equals(token) || wanted.equals(resolved) && !SAVED.containsValue(wanted)) && on()) {
                name = best(qualities(player(choice)), token);
                if (name != null) resolved = name;
            }
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        if (name == null || name.equalsIgnoreCase(wanted)) return false;
        select(choice, name, flag);
        return true;
    }

    /**
     * The name of the best of [qualities] at or below [wanted] (a height and frame rate such as
     * "720p60"; "source" is the best of all), the lowest when all are above, or null when there are none.
     */
    static String best(Collection<?> qualities, String wanted) {
        Matcher parts = NAME.matcher(wanted);
        boolean source = SOURCE.equals(wanted);
        if (qualities == null || (!source && !parts.matches())) return null;
        int height = source ? Integer.MAX_VALUE : Integer.parseInt(parts.group(1));
        // A name without a frame rate ("1080p") means 30.
        float rate = source ? Float.MAX_VALUE : parts.group(2) == null ? 30 : Integer.parseInt(parts.group(2));
        Object best = null, lowest = null;
        for (Object quality : qualities) {
            // Audio only has no height.
            if (height(quality) <= 0) continue;
            if (lowest == null || bitrate(quality) < bitrate(lowest)) lowest = quality;
            boolean fits = height(quality) < height || (height(quality) == height && framerate(quality) < rate + 1);
            if (fits && (best == null || bitrate(quality) > bitrate(best))) best = quality;
        }
        Object picked = best != null ? best : lowest;
        return picked == null ? null : name(picked);
    }

    private static boolean on() {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
    }

    /**
     * Whether the active network is metered (mobile data, or Wi-Fi marked so). Twitch's manifest asks
     * for ACCESS_NETWORK_STATE (32.2.0), and the extension runs inside Twitch.
     */
    @SuppressLint("MissingPermission")
    static boolean metered() {
        Context context = App.context();
        ConnectivityManager connectivity = context == null ? null : (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        return connectivity != null && connectivity.isActiveNetworkMetered();
    }

    /** A bridge: the patch fills this with a call of the store's read. */
    static String stored(Object store, String key, String fallback) {
        return null;
    }

    /** A bridge: the patch fills this with a read of the choice's IVS player. */
    static Object player(Object choice) {
        return null;
    }

    /** A bridge: the patch fills this with a call of the choice by name. */
    static void select(Object choice, String name, boolean flag) {
    }

    /** A bridge: the patch fills this with a call of IVS's Player.getQualities(). */
    static java.util.Set<?> qualities(Object player) {
        return null;
    }

    /** A bridge: the patch fills this with a call of IVS's Quality.getName(). */
    static String name(Object quality) {
        return null;
    }

    /** A bridge: the patch fills this with a call of IVS's Quality.getHeight(). */
    static int height(Object quality) {
        return 0;
    }

    /** A bridge: the patch fills this with a call of IVS's Quality.getFramerate(). */
    static float framerate(Object quality) {
        return 0;
    }

    /** A bridge: the patch fills this with a call of IVS's Quality.getBitrate(). */
    static int bitrate(Object quality) {
        return 0;
    }
}
