// extensions/soundcloud/src/main/java/app/zaxor/extension/soundcloud/ui/SoundCloudLikesWidgetFix.java
// Java / Android API 26+ / Safe BitmapFactory decoding for Likes widget + Android 8-10 edge-to-edge guard
// Portions derived from Allvoid/arsound (GPL-3.0).

package app.zaxor.extension.soundcloud.ui;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Build;
import android.view.Window;

import app.zaxor.extension.soundcloud.SoundCloudSettings;

@SuppressWarnings("unused")
public final class SoundCloudLikesWidgetFix {

    private static volatile Bitmap fallbackBitmap;

    private SoundCloudLikesWidgetFix() {
    }

    /**
     * Replaces {@code BitmapFactory.decodeFile(String)} inside SoundCloud's "Your likes" Glance widget
     * so missing or corrupt cached images never return null and break widget rendering.
     */
    public static Bitmap safeDecodeFile(String path) {
        if (!SoundCloudSettings.isActive("fix_likes_widget")) {
            return path == null ? null : BitmapFactory.decodeFile(path);
        }
        if (path != null && !path.isEmpty()) {
            try {
                Bitmap decoded = BitmapFactory.decodeFile(path);
                if (decoded != null && !decoded.isRecycled()) {
                    return decoded;
                }
            } catch (Throwable ignored) {
            }
        }
        return placeholderBitmap();
    }

    private static Bitmap placeholderBitmap() {
        Bitmap bmp = fallbackBitmap;
        if (bmp != null && !bmp.isRecycled()) return bmp;
        Bitmap created = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888);
        created.eraseColor(0xFF262626);
        fallbackBitmap = created;
        return created;
    }

    /**
     * Prevents SoundCloud from forcing legacy edge-to-edge flags on Android 8-10 (API < 30),
     * avoiding bottom navigation / full-screen player overlap with system bars. No-op on Android 11+.
     */
    public static boolean shouldSkipLegacyEdgeToEdge(Window window, boolean decorFitsSystemWindows) {
        if (!SoundCloudSettings.isActive("legacy_edge_to_edge_fix")) {
            return false;
        }
        return shouldSkipEdgeToEdgeForSdk(Build.VERSION.SDK_INT, decorFitsSystemWindows);
    }

    public static boolean shouldSkipEdgeToEdgeForSdk(int sdkInt, boolean decorFitsSystemWindows) {
        return sdkInt < 30 && !decorFitsSystemWindows;
    }
}
