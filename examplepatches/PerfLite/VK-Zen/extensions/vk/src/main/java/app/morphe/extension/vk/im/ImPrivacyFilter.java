package app.morphe.extension.vk.im;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import app.morphe.extension.vk.layout.NavigationFilter;

public final class ImPrivacyFilter {

    private static final String TAG = "MorpheImPrivacy";
    public static final String KEY_NO_READ = "pref_im_no_read";
    public static final String KEY_NO_TYPING = "pref_im_no_typing";
    public static final String KEY_NO_STORY_SEEN = "pref_no_story_seen";

    private ImPrivacyFilter() {}

    public static boolean isNoReadEnabled() {
        try {
            SharedPreferences prefs = NavigationFilter.getPrefs(null);
            return prefs != null && prefs.getBoolean(KEY_NO_READ, false);
        } catch (Throwable t) {
            Log.e(TAG, "Error reading no-read preference", t);
            return false;
        }
    }

    public static void setNoReadEnabled(Context context, boolean enabled) {
        try {
            SharedPreferences prefs = NavigationFilter.getPrefs(context);
            if (prefs != null) {
                prefs.edit().putBoolean(KEY_NO_READ, enabled).commit();
            }
        } catch (Throwable t) {
            Log.e(TAG, "Error saving no-read preference", t);
        }
    }

    public static boolean isNoTypingEnabled() {
        try {
            SharedPreferences prefs = NavigationFilter.getPrefs(null);
            return prefs != null && prefs.getBoolean(KEY_NO_TYPING, false);
        } catch (Throwable t) {
            Log.e(TAG, "Error reading no-typing preference", t);
            return false;
        }
    }

    public static void setNoTypingEnabled(Context context, boolean enabled) {
        try {
            SharedPreferences prefs = NavigationFilter.getPrefs(context);
            if (prefs != null) {
                prefs.edit().putBoolean(KEY_NO_TYPING, enabled).commit();
            }
        } catch (Throwable t) {
            Log.e(TAG, "Error saving no-typing preference", t);
        }
    }

    public static boolean isNoStorySeenEnabled() {
        try {
            SharedPreferences prefs = NavigationFilter.getPrefs(null);
            return prefs != null && prefs.getBoolean(KEY_NO_STORY_SEEN, false);
        } catch (Throwable t) {
            Log.e(TAG, "Error reading no-story-seen preference", t);
            return false;
        }
    }

    public static void setNoStorySeenEnabled(Context context, boolean enabled) {
        try {
            SharedPreferences prefs = NavigationFilter.getPrefs(context);
            if (prefs != null) {
                prefs.edit().putBoolean(KEY_NO_STORY_SEEN, enabled).commit();
            }
        } catch (Throwable t) {
            Log.e(TAG, "Error saving no-story-seen preference", t);
        }
    }
}
