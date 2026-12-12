package app.mapsvoice.extension.assistant;

import android.content.Context;
import android.util.Log;

/**
 * Spotify's side of "Assistant autoplay": lets the BYD Destroyer Assistant connect to Spotify's player as Google
 * Assistant does, so it can play songs in the background (play from search / URI) with no Spotify screen.
 * <p>
 * Spotify only lets the apps on its own list connect to its player, each checked by package name and signing
 * certificate, and answers each one with the setup it keeps for that app. Google Assistant (the Google app) is on the
 * list. Here Spotify recognizes the BYD Destroyer Assistant (by the app that is really calling) and serves it as it
 * serves the Google app. No other app is let in, and nothing else changes in Spotify.
 * <p>
 * Logcat tag: {@code AssistantAutoplay}.
 */
@SuppressWarnings("unused")
public final class SpotifyAutoplay {
    private static final String TAG = "AssistantAutoplay";
    private static final String ASSISTANT = "com.overlay.byd.destroyer.assistant";
    private static final String GOOGLE_APP = "com.google.android.googlequicksearchbox";

    private SpotifyAutoplay() {
    }

    /** Whether the app with this user id is the BYD Destroyer Assistant. */
    private static boolean uidIsAssistant(int uid) {
        try {
            Context context = context();
            if (context == null) return false;
            String[] packages = context.getPackageManager().getPackagesForUid(uid);
            if (packages == null) return false;
            for (String p : packages) if (ASSISTANT.equals(p)) return true;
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
     * Injection point: the start of Spotify's caller check (user id, package). True for the assistant asking as the
     * Google app (see {@link #callerName}), which can't pass Google's certificate check; Spotify checks the rest.
     */
    public static boolean trusted(int uid, String name) {
        return (GOOGLE_APP.equals(name) || ASSISTANT.equals(name)) && uidIsAssistant(uid);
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
