package io.github.slyakotdev.extension.cbcgem;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;

/** Remembers the CBC Gem video quality separately for Wi-Fi and mobile data. */
@SuppressWarnings("unused")
public final class VideoQuality {
    private static final String PREFERENCES = "slyakot_video_quality";

    private VideoQuality() {
    }

    /**
     * The quality id to start with; null is Automatic. The app has a single saved quality, so on
     * mobile data it is not used as a stand-in: it may be a high one that was chosen on Wi-Fi.
     */
    public static Integer load(Integer appDefault) {
        try {
            Context context = PatchPreferences.context();
            SharedPreferences preferences = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
            String key = key(context);
            if (preferences.contains(key)) {
                return preferences.getInt(key, 0);
            }
            return metered(context) ? null : appDefault;
        } catch (Exception e) {
            return appDefault;
        }
    }

    /** The user picked a quality (or a new video re-applied the loaded one). */
    public static void save(int qualityId) {
        try {
            Context context = PatchPreferences.context();
            context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).edit()
                    .putInt(key(context), qualityId).apply();
        } catch (Exception ignored) {
            // The app's own setting still holds the choice.
        }
    }

    /** On Wi-Fi a chosen quality is used from the first second instead of being ramped up to. */
    public static boolean holdChosenQuality() {
        try {
            return !metered(PatchPreferences.context());
        } catch (Exception e) {
            return false;
        }
    }

    private static String key(Context context) {
        return metered(context) ? "mobile" : "wifi";
    }

    private static boolean metered(Context context) {
        ConnectivityManager manager = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        return manager != null && manager.isActiveNetworkMetered();
    }
}
