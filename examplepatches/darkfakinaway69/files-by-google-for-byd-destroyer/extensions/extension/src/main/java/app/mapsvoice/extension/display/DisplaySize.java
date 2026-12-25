package app.mapsvoice.extension.display;

import android.app.Activity;
import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.util.Log;
import android.view.Display;

import app.mapsvoice.extension.settings.BydSettings;

/**
 * "Display size" (Files): Files' own display density, for Files only. Ported from the Maps patch of the same name
 * (google-maps-automotive-for-byd-destroyer, based on fangkampanat's UI density).
 * <p>
 * The choice is a scale of the system's density (75% to 150%), kept in Files' preferences and applied when Files'
 * Application and its activities attach their base context (the activities through {@link ActivityContext}), so a
 * new choice applies after Files restarts. With nothing chosen Files keeps the system's size.
 * <p>
 * Chosen in Settings › BYD Settings › Display size.
 */
@SuppressWarnings("unused")
public final class DisplaySize {
    public static final String TITLE = "Display size";
    private static final String TAG = "DisplaySize";
    private static final String PREFERENCES = "mapsvoice_display_size";
    private static final String KEY_PERCENT = "scale_percent";
    /** Percent of the system's density; 100 keeps it. */
    private static final int[] CHOICES = {75, 85, 100, 115, 130, 150};
    private static final String[] NAMES = {"Smallest", "Smaller", "Default", "Larger", "Larger still", "Largest"};
    private static boolean logged;

    private DisplaySize() {
    }

    /** Turned on by the patch (BYD Settings lists it, and the activities use it). */
    public static boolean patched() {
        return false;
    }

    /** The chosen scale in percent; 100 when nothing (or something unknown) is stored. */
    static int chosenPercent(Context context) {
        try {
            int value = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).getInt(KEY_PERCENT, 100);
            for (int choice : CHOICES) if (choice == value) return value;
            Log.w(TAG, "unknown stored scale " + value);
        } catch (Throwable t) {
            Log.w(TAG, "could not read the display size", t);
        }
        return 100;
    }

    private static int systemDpi() {
        return Resources.getSystem().getConfiguration().densityDpi;
    }

    private static int dpi(int percent) {
        return Math.round(systemDpi() * percent / 100f);
    }

    /**
     * The density an activity's context should use: the chosen one, or 0 to keep its own (nothing chosen, the patch
     * not in this Files, or another display such as a launcher's virtual display, which keeps its owner's density).
     */
    static int activityDpi(Context base) {
        if (!patched() || base == null || !onMainDisplay(base)) return 0;
        return chosenDpi(base);
    }

    private static int chosenDpi(Context base) {
        int percent = chosenPercent(base);
        if (percent == 100) return 0;
        int target = dpi(percent);
        if (!logged) {
            logged = true;
            Log.i(TAG, "display size " + percent + "% = " + target + " dpi (system " + systemDpi() + " dpi)");
        }
        return target;
    }

    // Injection point.

    /** The start of Files' Application attachBaseContext. */
    public static Context wrap(Context base) {
        if (base == null) return null;
        try {
            int target = chosenDpi(base);
            if (target == 0) return base;
            Configuration now = base.getResources().getConfiguration();
            if (now.densityDpi == target) return base;
            return base.createConfigurationContext(ActivityContext.scaled(now, target));
        } catch (Throwable t) {
            Log.w(TAG, "could not apply the display size", t);
            return base;
        }
    }

    private static boolean onMainDisplay(Context base) {
        try {
            Display display = base.getDisplay();
            if (display == null || display.getDisplayId() == Display.DEFAULT_DISPLAY) return true;
            return base.getResources().getConfiguration().densityDpi == systemDpi();
        } catch (Throwable t) {
            return true;   // no display yet: as the main display
        }
    }

    // BYD Settings › Display size.

    public static String summary(Context context) {
        return label(chosenPercent(context));
    }

    public static void choose(Activity host) {
        int current = chosenPercent(host);
        CharSequence[] labels = new CharSequence[CHOICES.length];
        int checked = 0;
        for (int i = 0; i < CHOICES.length; i++) {
            labels[i] = BydSettings.twoLines(host, NAMES[i], CHOICES[i] + "%, " + dpi(CHOICES[i]) + " dpi");
            if (CHOICES[i] == current) checked = i;
        }
        BydSettings.show(host, BydSettings.builder(host)
                .setTitle(TITLE)
                .setSingleChoiceItems(labels, checked, (dialog, which) -> {
                    dialog.dismiss();
                    int percent = CHOICES[which];
                    if (percent == current) return;
                    // commit, not apply: the process ends right after.
                    BydSettings.confirmRestart(host, TITLE, "Files restarts to use " + label(percent) + ".",
                            () -> host.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).edit()
                                    .putInt(KEY_PERCENT, percent).commit());
                })
                .setNegativeButton(android.R.string.cancel, null));
    }

    private static String label(int percent) {
        String name = "Default";
        for (int i = 0; i < CHOICES.length; i++) if (CHOICES[i] == percent) name = NAMES[i];
        return name + " (" + percent + "%, " + dpi(percent) + " dpi)";
    }
}
