package app.spotifybyd.extension.livecard;

import android.content.Context;
import android.util.Log;

/**
 * Spotify's side of the Live card ("Live card: Now playing support").
 * <p>
 * Spotify only lets the apps on its own list connect to its player (as Android Auto does): each is checked by its
 * package name and its signing certificate, and Spotify answers each one with the setup it keeps for that app. Google
 * Maps is on the list, but a patched Maps has another package name and no longer Google's signature, so Spotify
 * ignores it. Here Spotify recognizes the patched Maps (by the app that is really calling) and serves it as it serves
 * Google Maps. No other app is let in, and nothing else changes in Spotify.
 * <p>
 * Logcat tag: {@code MapsNowPlaying}.
 */
@SuppressWarnings("unused")
public final class SpotifySupport {
    private static final String TAG = "MapsNowPlaying";
    private static final String MAPS = "com.google.android.apps.maps";

    private SpotifySupport() {
    }

    /** A patched Maps (renamed app.morphe.android.apps.maps, or .automotive), not Google's own Maps. */
    static boolean isPatchedMaps(String name) {
        if (name == null || MAPS.equals(name)) return false;
        return name.endsWith(".android.apps.maps") || name.endsWith(".android.apps.maps.automotive");
    }

    /** Maps by its name: a patched, renamed one, or Google's own name. */
    private static boolean isMaps(String name) {
        return MAPS.equals(name) || isPatchedMaps(name);
    }

    /**
     * Whether the app with this user id is Maps: a patched, renamed one, or one that kept Google's name (MicroG-RE
     * support's Package name option). Package names are unique on a device, so the name is the app's own.
     */
    private static boolean uidIsMaps(int uid) {
        try {
            Context context = context();
            if (context == null) return false;
            String[] packages = context.getPackageManager().getPackagesForUid(uid);
            if (packages == null) return false;
            for (String p : packages) if (isMaps(p)) return true;
        } catch (Throwable t) {
            Log.w(TAG, "Spotify: could not check the calling app", t);
        }
        return false;
    }

    /**
     * The app on Spotify's list that a patched Maps connects as: Google Maps, or Waze for Spotify 9.2, whose list has
     * no Google Maps (the patch replaces this method's body then).
     */
    public static String connectAs() {
        return MAPS;
    }

    /**
     * Injection point: the start of Spotify's onGetRoot (the package asking to connect, and its user id). A patched
     * Maps is answered as an app on Spotify's list ({@link #connectAs()}); every other app keeps its own name.
     */
    public static String callerName(String name, int uid) {
        if (!isMaps(name)) return name;
        if (uidIsMaps(uid)) {
            SpotifyLyrics.start();
            String as = connectAs();
            Log.i(TAG, "Spotify: " + name + " connects as " + as);
            return as;
        }
        Log.w(TAG, "Spotify: " + name + " asked to connect, but user id " + uid + " isn't Maps (or Spotify can't see it)");
        return name;
    }

    /**
     * The name Spotify sends this app's commands under (SpotifyCommandCaller): {@link #connectAs()} for a patched
     * Maps, as it connected (see {@link #callerName}), so the card's buttons reach its session; every other app keeps
     * its own name.
     */
    public static String commandName(String name, int uid) {
        if (!isMaps(name) || !uidIsMaps(uid)) return name;
        return connectAs();
    }

    /** {@link #commandName(String, int)} for a package name Android reported (no user id to check). */
    public static String commandName(String name) {
        return isMaps(name) ? connectAs() : name;
    }

    /**
     * Injection point: the start of Spotify's caller check (user id, package). True for a patched Maps asking as
     * Google Maps or {@link #connectAs()} (see {@link #callerName}), renamed or not, which can't pass Google's certificate check; Spotify
     * checks the rest.
     */
    public static boolean trusted(int uid, String name) {
        return (isMaps(name) || connectAs().equals(name)) && uidIsMaps(uid);
    }

    /** Injection point (Spotify 8.9): the same, asked after Spotify's caller check said no. */
    public static boolean trustedCaller(String name, int uid) {
        return trusted(uid, name);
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
