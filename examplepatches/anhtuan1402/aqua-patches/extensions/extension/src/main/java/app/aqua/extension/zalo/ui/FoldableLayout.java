package app.aqua.extension.zalo.ui;

import android.content.Context;
import android.content.res.Configuration;
import android.util.DisplayMetrics;

import app.aqua.extension.zalo.settings.AquaPrefs;
import app.aqua.extension.zalo.shared.ZaloEnv;

/**
 * Runtime controller for Zalo's foldable / dual-pane two-column messages layout.
 * Enables foldable posture detection on foldables/tablets, and optionally in landscape on phones.
 */
public final class FoldableLayout {
    private static final int MIN_SPLIT_RATIO = 25;
    private static final int MAX_SPLIT_RATIO = 65;

    private FoldableLayout() { }

    /** Overrides Zalo's {@code DevicePostureInfo.isFoldable} check based on Aqua preferences. */
    public static boolean overrideFoldable(boolean original) {
        Context context = ZaloEnv.appContext();
        if (context == null) return original;
        if (!AquaPrefs.bool(context, AquaPrefs.FOLDABLE_TWO_COLUMN, AquaPrefs.DEFAULT_FOLDABLE_TWO_COLUMN)) {
            return original;
        }
        if (original) return true;
        if (isLargeOrFoldableScreen(context)) return true;
        boolean allowLandscape = AquaPrefs.bool(
            context,
            AquaPrefs.FOLDABLE_TWO_COLUMN_LANDSCAPE,
            AquaPrefs.DEFAULT_FOLDABLE_TWO_COLUMN_LANDSCAPE
        );
        if (allowLandscape) {
            Configuration config = context.getResources().getConfiguration();
            return config.orientation == Configuration.ORIENTATION_LANDSCAPE;
        }
        return false;
    }

    public static boolean isTwoColumnEnabled(Context context) {
        return context != null && AquaPrefs.bool(
            context,
            AquaPrefs.FOLDABLE_TWO_COLUMN,
            AquaPrefs.DEFAULT_FOLDABLE_TWO_COLUMN
        );
    }

    public static int getSplitRatio(Context context) {
        int raw = AquaPrefs.getInt(context, AquaPrefs.FOLDABLE_SPLIT_RATIO, AquaPrefs.DEFAULT_FOLDABLE_SPLIT_RATIO);
        return Math.max(MIN_SPLIT_RATIO, Math.min(MAX_SPLIT_RATIO, raw));
    }

    public static void setSplitRatio(Context context, int ratioPercent) {
        if (context == null) return;
        int clamped = Math.max(MIN_SPLIT_RATIO, Math.min(MAX_SPLIT_RATIO, ratioPercent));
        AquaPrefs.of(context).edit().putInt(AquaPrefs.FOLDABLE_SPLIT_RATIO, clamped).apply();
    }

    private static boolean isLargeOrFoldableScreen(Context context) {
        Configuration config = context.getResources().getConfiguration();
        if (config.smallestScreenWidthDp >= 600) return true;
        DisplayMetrics dm = context.getResources().getDisplayMetrics();
        if (dm.density <= 0f) return false;
        float widthDp = dm.widthPixels / dm.density;
        float heightDp = dm.heightPixels / dm.density;
        float minDp = Math.min(widthDp, heightDp);
        return minDp >= 560f;
    }
}
