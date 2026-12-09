package app.morphe.extension.headunit;

import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.AssetManager;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;

/**
 * The screen density (dpi) for this app, chosen in MyLauncher (Settings › Apps › Display size).
 * <p>
 * MyLauncher answers through its content provider {@code content://com.mylauncher.uidensity}: method "density",
 * argument this app's package name, result key "dpi" (0 = the system's). Asked once per process, at start-up;
 * MyLauncher stops the app when the choice changes, so it starts again with the new density. Without MyLauncher,
 * or on any error, the app keeps the system's density.
 */
@SuppressWarnings("unused")
public final class UiDensity {
    private static final String TAG = "HeadUnitDensity";
    private static final Uri PROVIDER = Uri.parse("content://com.mylauncher.uidensity");
    private static final int MIN_DPI = 120, MAX_DPI = 480;

    private static int target = -1;          // -1 = not asked yet, 0 = system

    private UiDensity() {}

    private static int target(Context context) {
        if (target >= 0) return target;
        int dpi = 0;
        try {
            Bundle result = context.getContentResolver().call(PROVIDER, "density", context.getPackageName(), null);
            if (result != null) dpi = result.getInt("dpi", 0);
        } catch (Throwable error) {
            // No MyLauncher, or it does not offer the setting: the system's density.
        }
        if (dpi < MIN_DPI || dpi > MAX_DPI) dpi = 0;
        target = dpi;
        if (dpi > 0) Log.i(TAG, "UI density " + dpi + " dpi from MyLauncher");
        return dpi;
    }

    /** The context with the chosen density, keeping everything else of its configuration (night mode, locale). */
    private static Context configured(Context base) {
        if (base == null) return null;
        int dpi = target(base);
        if (dpi <= 0) return null;
        try {
            Configuration current = base.getResources().getConfiguration();
            if (current.densityDpi == dpi) return null;
            Configuration override = new Configuration(current);
            override.densityDpi = dpi;
            return base.createConfigurationContext(override);
        } catch (Throwable error) {
            Log.w(TAG, "Could not apply UI density " + dpi, error);
            return null;
        }
    }

    /** Injection point: Application.attachBaseContext. */
    public static Context wrap(Context base) {
        Context configured = configured(base);
        return configured == null ? base : configured;
    }

    /**
     * Injection point: attachBaseContext of the app's activities (the first class under the framework's Activity,
     * so it runs after AndroidX and the app's own wrappers). The activity keeps its context as its base, for its
     * display and window manager, and takes only the resources, assets and theme of the configured context.
     */
    public static Context wrapActivity(Context base) {
        Context configured = configured(base);
        return configured == null ? base : new ConfiguredContext(base, configured);
    }

    private static final class ConfiguredContext extends ContextWrapper {
        private final Context configured;

        ConfiguredContext(Context base, Context configured) {
            super(base);
            this.configured = configured;
        }

        @Override
        public Resources getResources() {
            return configured.getResources();
        }

        @Override
        public AssetManager getAssets() {
            return configured.getAssets();
        }

        @Override
        public Resources.Theme getTheme() {
            return configured.getTheme();
        }

        // A configuration context made from this one (AndroidX, dialogs) keeps the chosen density.
        @Override
        public Context createConfigurationContext(Configuration overrideConfiguration) {
            Configuration merged = new Configuration(overrideConfiguration);
            merged.densityDpi = configured.getResources().getConfiguration().densityDpi;
            return super.createConfigurationContext(merged);
        }
    }
}
