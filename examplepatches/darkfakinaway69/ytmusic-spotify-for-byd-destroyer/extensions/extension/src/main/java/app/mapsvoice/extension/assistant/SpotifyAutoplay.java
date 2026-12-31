package app.mapsvoice.extension.assistant;

import android.content.Context;
import android.util.Log;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Spotify's side of "Assistant autoplay": lets the BYD Destroyer Assistant connect to Spotify's player as Google
 * Assistant does, so it can play songs in the background (play from search / URI) with no Spotify screen.
 * <p>
 * Spotify only lets the apps on its own list connect to its player, each checked by package name and signing
 * certificate, and answers each one with the setup it keeps for that app. Google Assistant (the Google app) is on the
 * list. Here Spotify recognizes the BYD Destroyer Assistant (by the app that is really calling) and serves it as it
 * serves the Google app. No other app is let in, and nothing else changes in Spotify.
 * <p>
 * Its name stays app.mapsvoice.extension.assistant.SpotifyAutoplay (from the Maps patches, where this was until
 * 1.2.9): the BYD Destroyer Assistant looks this class up to know Spotify has the patch.
 * <p>
 * Logcat tag: {@code AssistantAutoplay}.
 */
@SuppressWarnings("unused")
public final class SpotifyAutoplay {
    private static final String TAG = "AssistantAutoplay";
    private static final String ASSISTANT = "com.gil.byd.destroyer.assistant";
    private static final String GOOGLE_APP = "com.google.android.googlequicksearchbox";

    /** The playlist Spotify itself plays for its DJ. */
    private static final String DJ = "spotify:playlist:37i9dQZF1EYkqdzj48dyYq";
    /** "DJ" as the assistant may write it: also D.J., Russian and Thai, and Chinese has no space before it. */
    private static final Pattern DJ_NAMES = Pattern.compile("(?<![a-z])d(\\. ?)?j(?![a-z])\\.?|\u0434\u0438-?\u0434\u0436\u0435\u0439|\u0e14\u0e35\u0e40\u0e08");
    private static final Pattern NOT_WORDS = Pattern.compile("[^\\p{L}\\p{M}\\p{N}]+");
    /** Words that may stand around it (X is the DJ's name). Any other word means a song, an artist or a mix. */
    private static final Set<String> DJ_WORDS = new HashSet<>(Arrays.asList(
            "dj", "spotify", "s", "ai", "x", "the", "my", "a", "on", "in", "from", "play", "start",
            "el", "mi", "tu", "de", "en", "ia", "o", "meu", "do", "no", "da", "saya", "di",
            "\u043c\u043e\u0439", "\u0432", "\u0438\u0437", "\u6211\u7684", "\u7684", "\u0e02\u0e2d\u0e07", "\u0e02\u0e2d\u0e07\u0e09\u0e31\u0e19"));

    private static volatile boolean loggedCommands;
    private static volatile int assistantUid = -1;

    private SpotifyAutoplay() {
    }

    /** Whether the app with this user id is the BYD Destroyer Assistant. */
    private static boolean uidIsAssistant(int uid) {
        if (uid == assistantUid) return true;
        try {
            Context context = context();
            if (context == null) return false;
            String[] packages = context.getPackageManager().getPackagesForUid(uid);
            if (packages == null) return false;
            for (String p : packages) {
                if (ASSISTANT.equals(p)) {
                    assistantUid = uid;
                    return true;
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "Spotify: could not check the calling app", t);
        }
        return false;
    }

    /**
     * Injection point: the start of Spotify's onGetRoot (the package asking to connect, and its user id). The BYD
     * Destroyer Assistant is answered as the Google app; every other app keeps its own name.
     */
    public static String callerName(String name, int uid) {
        if (!ASSISTANT.equals(name)) return name;
        if (uidIsAssistant(uid)) {
            Log.i(TAG, "Spotify: the BYD Destroyer Assistant connects as Google Assistant");
            return GOOGLE_APP;
        }
        Log.w(TAG, "Spotify: " + name + " asked to connect, but user id " + uid + " isn't the BYD Destroyer Assistant"
                + " (or Spotify can't see it)");
        return name;
    }

    /**
     * The name Spotify sends this app's commands under (SpotifyCommandCaller): the Google app for the BYD Destroyer
     * Assistant, as it connected (see {@link #callerName}); every other app keeps its own name.
     */
    public static String commandName(String name, int uid) {
        if (!ASSISTANT.equals(name) || !uidIsAssistant(uid)) return name;
        return commandName(name);
    }

    /** {@link #commandName(String, int)} for a package name Android reported (no user id to check). */
    public static String commandName(String name) {
        if (!ASSISTANT.equals(name)) return name;
        if (!loggedCommands) {
            loggedCommands = true;
            Log.i(TAG, "Spotify: the BYD Destroyer Assistant's commands go to its Google Assistant session");
        }
        return GOOGLE_APP;
    }

    /**
     * Injection point: the start of Spotify's caller check (user id, package). True for the assistant asking as the
     * Google app (see {@link #callerName}), which can't pass Google's certificate check; Spotify checks the rest.
     */
    public static boolean trusted(int uid, String name) {
        return (GOOGLE_APP.equals(name) || ASSISTANT.equals(name)) && uidIsAssistant(uid);
    }

    /** Injection point (Spotify 8.9): the same, asked after Spotify's caller check said no. */
    public static boolean trustedCaller(String name, int uid) {
        return trusted(uid, name);
    }

    /**
     * Injection point (Spotify 8.9): play from search, with the app that asks and what for. Spotify's DJ when the
     * assistant asks for it, else null (Spotify searches as always).
     */
    public static String djItem(String caller, String query) {
        try {
            if (!GOOGLE_APP.equals(caller) || !isDj(query)) return null;
            Log.i(TAG, "Spotify: playing the DJ");
            return DJ;
        } catch (Throwable t) {
            return null;
        }
    }

    static boolean isDj(String query) {
        if (query == null) return false;
        String text = DJ_NAMES.matcher(query.toLowerCase(Locale.ROOT)).replaceAll(" dj ");
        boolean dj = false;
        for (String word : NOT_WORDS.split(text)) {
            if (word.isEmpty()) continue;
            if (!DJ_WORDS.contains(word)) return false;
            if (word.equals("dj")) dj = true;
        }
        return dj;
    }

    private static Context context() {
        try {
            Object app = Class.forName("android.app.ActivityThread").getMethod("currentApplication").invoke(null);
            return app instanceof Context ? (Context) app : null;
        } catch (Throwable t) {
            return null;
        }
    }
}
