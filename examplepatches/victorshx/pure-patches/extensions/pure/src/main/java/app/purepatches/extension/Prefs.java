package app.purepatches.extension;

import android.content.Context;
import android.content.SharedPreferences;

public final class Prefs {
    private static final String FILE = "victorshx_patches";
    public static final String ANALYTICS = "disable_analytics";
    public static final String PROMOTIONS = "hide_promotions";
    public static final String TYPING = "hide_typing_status";
    public static final String RATING = "disable_rating_prompt";
    public static final String UPDATE = "disable_update_prompt";
    public static final String NOTIFICATIONS = "notification_support";
    public static final String PREMIUM = "unlock_premium";
    public static final String FACEBOOK = "facebook_sign_in";

    private static volatile Context sContext;

    private Prefs() {
    }

    public static void setContext(Context context) {
        if (context != null) {
            Context application = context.getApplicationContext();
            sContext = application != null ? application : context;
        }
    }

    private static Context context() {
        Context context = sContext;
        if (context != null) {
            return context;
        }
        try {
            Class<?> activityThread = Class.forName("android.app.ActivityThread");
            Object application = activityThread.getMethod("currentApplication").invoke(null);
            if (application instanceof Context) {
                context = ((Context) application).getApplicationContext();
                sContext = context;
                return context;
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    public static boolean isEnabled(String key) {
        Context context = context();
        if (context == null) {
            return true;
        }
        try {
            SharedPreferences prefs = context.getSharedPreferences(FILE, Context.MODE_PRIVATE);
            return prefs.getBoolean(key, true);
        } catch (Throwable ignored) {
            return true;
        }
    }

    public static void setEnabled(Context context, String key, boolean enabled) {
        if (context == null) {
            return;
        }
        context.getApplicationContext()
            .getSharedPreferences(FILE, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(key, enabled)
            .apply();
    }

    public static boolean analytics() {
        return isEnabled(ANALYTICS);
    }

    public static boolean promotions() {
        return isEnabled(PROMOTIONS);
    }

    public static boolean typing() {
        return isEnabled(TYPING);
    }

    public static boolean rating() {
        return isEnabled(RATING);
    }

    public static boolean update() {
        return isEnabled(UPDATE);
    }

    public static boolean notifications() {
        return isEnabled(NOTIFICATIONS);
    }

    public static boolean premium() {
        return isEnabled(PREMIUM);
    }

    public static boolean facebook() {
        return isEnabled(FACEBOOK);
    }
}
