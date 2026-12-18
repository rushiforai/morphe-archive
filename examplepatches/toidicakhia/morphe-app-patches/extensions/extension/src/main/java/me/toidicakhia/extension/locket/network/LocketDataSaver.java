package me.toidicakhia.extension.locket.network;

import android.content.Context;
import android.graphics.BitmapFactory;
import android.net.ConnectivityManager;
import android.net.NetworkCapabilities;

import java.util.Map;

import me.toidicakhia.extension.locket.LocketSettings;

/**
 * Data Saver: lowers image/thumbnail quality and downsamples decoded bitmaps
 * to save mobile data when rendering friends' Lockets.
 */
@SuppressWarnings("unused")
public final class LocketDataSaver {
    private LocketDataSaver() {
    }

    public static boolean isActive(Context context) {
        return LocketSettings.isDataSaverActive();
    }

    public static boolean isMetered(Context context) {
        if (context == null) return false;
        try {
            ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm == null) return false;
            NetworkCapabilities caps = cm.getNetworkCapabilities(cm.getActiveNetwork());
            return caps != null && !caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED);
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static void applyConfigConstants(Map<String, String> values) {
        if (values == null || !LocketSettings.isDataSaverActive()) {
            return;
        }
        values.put("android_upload_use_webp_thumbnail", "true");
        values.put("android_upload_thumbnail_image_size", "480");
        values.put("android_upload_thumbnail_image_quality", "0.55");
    }

    public static void applyDecodeOptions(BitmapFactory.Options options) {
        if (options == null || !LocketSettings.isDataSaverActive() || options.inJustDecodeBounds) {
            return;
        }
        if (options.inSampleSize < 2) {
            options.inSampleSize = 2;
        }
    }
}
