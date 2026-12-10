package app.morphe.extension.syncforreddit.ui.feedback.record;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.res.Resources;
import android.content.res.XmlResourceParser;
import android.os.Build;
import android.provider.Settings;

import org.xmlpull.v1.XmlPullParser;

import app.morphe.extension.shared.Logger;

/**
 * Slowing the animations down, which is what makes a glitch that lasts a fifth of a second
 * something that can be seen and recorded.
 *
 * <p><b>The app cannot change the setting itself</b>: writing it takes a permission only adb can
 * grant. What it can do is read it, and open Developer options at the very row. A highlighted
 * row is asked for through the extra the system's own settings search uses; a settings app that
 * ignores it still opens on the right screen.
 */
public final class Animations {
    /**
     * The row's key in stock Android. <b>Samsung renamed it</b>, to the key below, while keeping
     * {@code show_touches} as it was: read out of One UI 9's {@code SecSettings.apk}, in
     * {@code res/xml/development_settings.xml}, and measured on a Fold, where this key opened
     * Developer options at the top and Samsung's highlighted the row.
     */
    static final String SCALE_ROW = "animator_duration_scale";

    private static final String SAMSUNG_SCALE_ROW = "animator_duration_scale_pref_key";

    static final String TAPS_ROW = "show_touches";

    /** What the settings app reads to pick a row out. */
    private static final String HIGHLIGHT = ":settings:fragment_args_key";

    private Animations() {}

    /** @return The animator duration scale, where 1 is normal speed. */
    public static float scale(Context context) {
        try {
            return Settings.Global.getFloat(context.getContentResolver(),
                    Settings.Global.ANIMATOR_DURATION_SCALE, 1f);
        } catch (Throwable ex) {
            return 1f;
        }
    }

    /** @return Whether animations are running at anything other than their normal speed. */
    public static boolean slowed(Context context) {
        return Math.abs(scale(context) - 1f) > 0.01f;
    }

    /** @return The scale as Android's own settings write it, such as 5x. */
    public static String said(Context context) {
        float scale = scale(context);
        return scale == Math.round(scale) ? Math.round(scale) + "x" : scale + "x";
    }

    /** Opens Developer options at a row, or says how to turn them on where they are off. */
    public static void open(Activity activity, String row) {
        if (activity == null) {
            return;
        }
        boolean on;
        try {
            on = Settings.Global.getInt(activity.getContentResolver(),
                    Settings.Global.DEVELOPMENT_SETTINGS_ENABLED, 0) == 1;
        } catch (Throwable ex) {
            on = false;
        }
        if (on) {
            Intent opening = new Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS);
            go(activity, opening.putExtra(HIGHLIGHT, keyFor(activity, opening, row)));
            return;
        }
        app.morphe.extension.syncforreddit.ui.feedback.record.OnScreen.show(new AlertDialog.Builder(activity)
                .setTitle("Developer options are off")
                .setMessage("They are turned on from About phone: tap Build number seven "
                        + "times, then come back here and tap this again.")
                .setPositiveButton("Open About phone", (dialog, which) ->
                        go(activity, new Intent(Settings.ACTION_DEVICE_INFO_SETTINGS)))
                .setNegativeButton("Cancel", null)
                );
    }

    /**
     * The key this device's settings app gives the row. Its own screen is read where it can be,
     * since which of the two a settings app uses is what matters rather than who made the
     * phone; where it cannot be read, Samsung's phones are given Samsung's.
     */
    private static String keyFor(Activity activity, Intent opening, String row) {
        if (!SCALE_ROW.equals(row)) {
            return row;
        }
        try {
            PackageManager packages = activity.getPackageManager();
            ResolveInfo found = packages.resolveActivity(opening, 0);
            String settings = found != null && found.activityInfo != null
                    ? found.activityInfo.packageName : "com.android.settings";
            Resources theirs = packages.getResourcesForApplication(settings);
            int screen = theirs.getIdentifier("development_settings", "xml", settings);
            if (screen != 0) {
                try (XmlResourceParser parser = theirs.getXml(screen)) {
                    for (int event = parser.getEventType(); event != XmlPullParser.END_DOCUMENT;
                         event = parser.next()) {
                        if (event != XmlPullParser.START_TAG) {
                            continue;
                        }
                        String key = parser.getAttributeValue(ANDROID, "key");
                        if (SCALE_ROW.equals(key) || SAMSUNG_SCALE_ROW.equals(key)) {
                            Logger.printInfo(() -> "record: " + settings + " calls the animator "
                                    + "row " + key);
                            return key;
                        }
                    }
                }
            }
        } catch (Throwable ex) {
            Logger.printInfo(() -> "record: could not read the settings app's own screen: " + ex);
        }
        return "samsung".equalsIgnoreCase(Build.MANUFACTURER) ? SAMSUNG_SCALE_ROW : SCALE_ROW;
    }

    private static final String ANDROID = "http://schemas.android.com/apk/res/android";

    private static void go(Activity activity, Intent intent) {
        try {
            activity.startActivity(intent);
        } catch (Throwable ex) {
            Logger.printInfo(() -> "record: could not open the system settings: " + ex);
            try {
                activity.startActivity(new Intent(Settings.ACTION_SETTINGS));
            } catch (Throwable ignored) {
                // No settings app at all, which leaves nothing to open.
            }
        }
    }
}
