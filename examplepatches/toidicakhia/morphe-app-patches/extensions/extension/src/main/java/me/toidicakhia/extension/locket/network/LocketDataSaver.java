package me.toidicakhia.extension.locket.network;

import java.util.Map;

import me.toidicakhia.extension.locket.LocketSettings;

/**
 * Data Saver: lowers outgoing upload thumbnail size and quality
 * to save mobile data.
 */
@SuppressWarnings("unused")
public final class LocketDataSaver {
    private LocketDataSaver() {
    }

    public static void applyConfigConstants(Map<String, String> values) {
        if (values == null || !LocketSettings.isDataSaverActive()) {
            return;
        }
        values.put("android_upload_use_webp_thumbnail", "true");
        values.put("android_upload_thumbnail_image_size", "480");
        values.put("android_upload_thumbnail_image_quality", "0.55");
    }
}
