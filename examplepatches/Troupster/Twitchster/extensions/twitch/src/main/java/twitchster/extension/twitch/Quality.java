package twitchster.extension.twitch;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;

/**
 * The stream quality the player saves and reads again ("video_quality" plus the video type) is
 * kept under one key per connection: "_wifi" for Wi-Fi or Ethernet, "_mobile" otherwise. Until
 * a quality has been picked on a connection, the app's own saved quality is used.
 */
public final class Quality {
    private Quality() {
    }

    /** Injection point: the key the player reads its quality from, with the preferences it reads. */
    public static String readKey(SharedPreferences prefs, String key) {
        try {
            if (!on() || key == null) return key;
            String own = key + suffix();
            return prefs != null && prefs.contains(own) ? own : key;
        } catch (Throwable t) {
            return key;
        }
    }

    /** Injection point: the key the player saves a picked quality under. */
    public static String saveKey(String key) {
        try {
            if (!on() || key == null) return key;
            return key + suffix();
        } catch (Throwable t) {
            return key;
        }
    }

    /**
     * Injection point: the stream has no quality named [wanted] (a saved 1080p on a stream that
     * stops at 720p). Instead of Auto, the highest quality not above the wanted one is used, or
     * the lowest the stream has when all are above it. Null keeps Auto.
     */
    public static Object closest(java.util.List<?> alternates, String wanted) {
        try {
            if (!on() || alternates == null || alternates.isEmpty()) return null;
            int[] want = parse(wanted);
            if (want == null) return null;
            Object best = null, lowest = null;
            int[] bestScore = null, lowestScore = null;
            for (Object alternate : alternates) {
                String name = (String) alternate.getClass().getMethod("getDisplayName").invoke(alternate);
                int[] score = parse(name);
                if (score == null) continue;
                if (lowestScore == null || compare(score, lowestScore) < 0) {
                    lowest = alternate;
                    lowestScore = score;
                }
                if (compare(score, want) <= 0 && (bestScore == null || compare(score, bestScore) > 0)) {
                    best = alternate;
                    bestScore = score;
                }
            }
            return best != null ? best : lowest;
        } catch (Throwable t) {
            return null;
        }
    }

    /** {height, frame rate} from a name such as "720p60" or "1080p60 (source)", or null. */
    private static int[] parse(String name) {
        if (name == null) return null;
        java.util.regex.Matcher match = java.util.regex.Pattern.compile("(\\d{3,4})p(\\d{2,3})?").matcher(name);
        if (!match.find()) return null;
        int height = Integer.parseInt(match.group(1));
        int rate = match.group(2) != null ? Integer.parseInt(match.group(2)) : 30;
        return new int[]{height, rate};
    }

    private static int compare(int[] a, int[] b) {
        return a[0] != b[0] ? Integer.compare(a[0], b[0]) : Integer.compare(a[1], b[1]);
    }

    private static boolean on() {
        return Tweaks.qualityPerNetwork && Settings.on(Settings.QUALITY_PER_NETWORK);
    }

    static String suffix() {
        Context context = Tweaks.appContext();
        if (context == null) return "_wifi";
        ConnectivityManager manager = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        Network network = manager != null ? manager.getActiveNetwork() : null;
        NetworkCapabilities caps = network != null ? manager.getNetworkCapabilities(network) : null;
        if (caps == null) return "_wifi";
        boolean unmetered = caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
                || caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET);
        return unmetered ? "_wifi" : "_mobile";
    }
}
