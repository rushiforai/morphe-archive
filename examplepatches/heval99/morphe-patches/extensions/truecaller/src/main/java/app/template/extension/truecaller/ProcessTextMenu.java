package app.template.extension.truecaller;

import android.content.ComponentName;
import android.content.Context;
import android.content.pm.PackageManager;
import android.util.Log;

import app.template.extension.hevalcontrols.HevalSettings;

/**
 * "Hide Search in Truecaller" (#257): Truecaller adds "Search in Truecaller" to the text selection
 * menu of every app through one exported activity with a PROCESS_TEXT filter. The manifest is left
 * alone (a manifest edit re-encodes the resources); instead that activity is disabled through the
 * package manager while the switch is on and set back to its manifest default while it is off. The
 * setting is saved by the system, so this only acts when the wanted state differs. Any error leaves
 * the menu as it is.
 */
@SuppressWarnings("unused")
public final class ProcessTextMenu {
    static final String FEATURE = "truecaller.hide_search_in_text_menu";

    /** The activity behind "Search in Truecaller" (kept name: it is declared in the manifest). */
    static final String ACTIVITY = "com.truecaller.search.process_text.ProcessTextActivity";

    private static final String TAG = "Morphe-Truecaller";

    private ProcessTextMenu() {
    }

    /** Patched in right after TruecallerInit.onCreate (the main screen) calls setContentView. */
    public static void apply(Context context) {
        try {
            if (context == null) return;
            final boolean hide = HevalSettings.isEnabled(FEATURE);
            final Context app = (context.getApplicationContext() != null) ? context.getApplicationContext() : context;
            // Two binder calls at most: off the main thread.
            new Thread(() -> applyState(app, hide), "Morphe-ProcessTextMenu").start();
        } catch (Throwable failure) {
            Log.e(TAG, "Search in Truecaller menu entry not updated", failure);
        }
    }

    private static void applyState(Context context, boolean hide) {
        try {
            final PackageManager packageManager = context.getPackageManager();
            final ComponentName component = new ComponentName(context.getPackageName(), ACTIVITY);
            final int wanted = wantedState(hide);
            if (packageManager.getComponentEnabledSetting(component) == wanted) return;
            packageManager.setComponentEnabledSetting(component, wanted, PackageManager.DONT_KILL_APP);
        } catch (Throwable failure) {
            Log.e(TAG, "Search in Truecaller menu entry not updated", failure);
            if (hide) HevalSettings.reportFailure(FEATURE, failure);
        }
    }

    /** Disabled while hidden; otherwise the manifest default (enabled), which is stock. */
    static int wantedState(boolean hide) {
        return hide ? PackageManager.COMPONENT_ENABLED_STATE_DISABLED : PackageManager.COMPONENT_ENABLED_STATE_DEFAULT;
    }
}
