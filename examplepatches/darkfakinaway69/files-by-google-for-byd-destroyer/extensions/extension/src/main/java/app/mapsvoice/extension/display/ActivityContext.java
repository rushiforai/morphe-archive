package app.mapsvoice.extension.display;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.AssetManager;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.util.Log;

import app.mapsvoice.extension.twopane.TwoPane;

/**
 * The configuration of Files' activities, shared by Display size and Two panes: the start of attachBaseContext in the
 * activities' shared base class (AppCompatActivity) passes the activity's context through {@link #wrap}.
 * <p>
 * Display size gives the activity the chosen density; Two panes gives the home screen half its width, as Android does
 * for each side of a split, so each pane picks its layouts for the width it has. The activity keeps its own context as
 * its base and takes only the resources, assets and theme of the configured one.
 */
@SuppressWarnings("unused")
public final class ActivityContext {
    private static final String TAG = "ActivityContext";

    private ActivityContext() {
    }

    public static Context wrap(Activity activity, Context base) {
        if (base == null) return null;
        try {
            Configuration now = base.getResources().getConfiguration();
            int dpi = DisplaySize.activityDpi(base);
            boolean scaled = dpi != 0 && dpi != now.densityDpi;
            Configuration override = scaled ? scaled(now, dpi) : sizes(now);

            boolean split = TwoPane.split(activity, base, override.screenWidthDp);
            if (split) {
                override.screenWidthDp = TwoPane.paneWidthDp(override.screenWidthDp);
                override.smallestScreenWidthDp = Math.min(override.screenWidthDp, override.screenHeightDp);
            }
            if (!scaled && !split) return base;
            return new Configured(base, base.createConfigurationContext(override));
        } catch (Throwable t) {
            Log.w(TAG, "could not configure " + activity, t);
            return base;
        }
    }

    /** An override for [now] at [dpi]: the density, and the sizes in dp it gives the same pixels. */
    static Configuration scaled(Configuration now, int dpi) {
        Configuration override = new Configuration();
        override.densityDpi = dpi;
        override.screenWidthDp = scale(now.screenWidthDp, now.densityDpi, dpi);
        override.screenHeightDp = scale(now.screenHeightDp, now.densityDpi, dpi);
        override.smallestScreenWidthDp = scale(now.smallestScreenWidthDp, now.densityDpi, dpi);
        return override;
    }

    private static Configuration sizes(Configuration now) {
        Configuration override = new Configuration();
        override.screenWidthDp = now.screenWidthDp;
        override.screenHeightDp = now.screenHeightDp;
        override.smallestScreenWidthDp = now.smallestScreenWidthDp;
        return override;
    }

    private static int scale(int dp, int from, int to) {
        if (dp == Configuration.SCREEN_WIDTH_DP_UNDEFINED || from == 0 || to == 0) return dp;
        return Math.round(dp * (float) from / to);
    }

    /** An activity's own context with the resources of the configured one. */
    private static final class Configured extends ContextWrapper {
        private final Context configured;

        Configured(Context base, Context configured) {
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
    }
}
