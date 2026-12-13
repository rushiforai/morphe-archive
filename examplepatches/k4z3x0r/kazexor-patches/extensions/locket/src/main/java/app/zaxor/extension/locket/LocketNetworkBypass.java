/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketNetworkBypass.java
// Java / Android API 26+ / Clean-room runtime policy helpers for Gold, Anti-Delete, Screenshot, Play Integrity & SSL Pinning

package app.zaxor.extension.locket;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Clean-room runtime policy helpers consulted by DEX hooks and in-app modules for
 * Gold entitlement, anti-delete retention, screenshot unblock, Play Integrity fallback,
 * SSL pinning bypass, and background push moment auto-saving.
 */
@SuppressWarnings("unused")
public final class LocketNetworkBypass {

    private static final String PLACEHOLDER_APP_CHECK_TOKEN = "kazexor-appcheck-placeholder-token";
    private static final int MAX_PUSH_IMAGE_BYTES = 16 * 1024 * 1024;
    private static final ExecutorService PUSH_SAVE_EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "LocketX0R-PushSave");
        t.setDaemon(true);
        return t;
    });

    private LocketNetworkBypass() {
    }

    public static boolean isGoldUnlocked() {
        return isFeatureActive(LocketPatchFeature.UNLOCK_LOCKET_GOLD);
    }

    public static boolean shouldKeepDeletedLockets() {
        return isFeatureActive(LocketPatchFeature.KEEP_DELETED_LOCKETS);
    }

    public static boolean shouldKeepUnsentMessages() {
        return isFeatureActive(LocketPatchFeature.KEEP_UNSENT_MESSAGES);
    }

    public static boolean shouldUnsendAnyMessage() {
        return isFeatureActive(LocketPatchFeature.UNSEND_ANY_MESSAGE);
    }

    public static boolean shouldUnblockScreenshot() {
        return isFeatureActive(LocketPatchFeature.SCREENSHOT_PRIVACY_UNBLOCK);
    }

    public static boolean shouldBypassPlayIntegrity() {
        return isFeatureActive(LocketPatchFeature.BYPASS_PLAY_INTEGRITY);
    }

    public static boolean shouldBypassSslPinning() {
        return isFeatureActive(LocketPatchFeature.BYPASS_SSL_PINNING);
    }

    public static String getPlaceholderAppCheckToken() {
        return PLACEHOLDER_APP_CHECK_TOKEN;
    }

    public static void onIncomingWidgetPush(Map<?, ?> data) {
        if (data == null || data.isEmpty()) {
            return;
        }
        if (!isFeatureActive(LocketPatchFeature.AUTO_SAVE_VIP_MOMENTS)
                && !isFeatureActive(LocketPatchFeature.SAVE_MOMENTS)) {
            return;
        }
        final Context ctx = LocketPatchesSettings.getAppContext();
        if (ctx == null) {
            return;
        }
        String imageUrl = firstHttpsUrl(data, "image", "notification_image", "photo_url", "media_url", "thumbnail_url");
        if (imageUrl == null) {
            return;
        }
        final String targetUrl = imageUrl;
        PUSH_SAVE_EXECUTOR.execute(() -> savePushImageToGallery(ctx, targetUrl));
    }

    private static String firstHttpsUrl(Map<?, ?> data, String... keys) {
        for (String key : keys) {
            Object v = data.get(key);
            if (v instanceof String) {
                String s = ((String) v).trim();
                if (s.startsWith("https://")) {
                    return s;
                }
            }
        }
        return null;
    }

    private static void savePushImageToGallery(Context ctx, String imageUrl) {
        HttpURLConnection conn = null;
        try {
            conn = (HttpURLConnection) new URL(imageUrl).openConnection();
            conn.setConnectTimeout(8000);
            conn.setReadTimeout(10000);
            conn.setRequestMethod("GET");
            if (conn.getResponseCode() < 200 || conn.getResponseCode() >= 300) {
                return;
            }
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int total = 0;
            try (InputStream is = conn.getInputStream()) {
                int read;
                while ((read = is.read(buf)) != -1) {
                    total += read;
                    if (total > MAX_PUSH_IMAGE_BYTES) {
                        return;
                    }
                    baos.write(buf, 0, read);
                }
            }
            byte[] bytes = baos.toByteArray();
            if (bytes.length < 512) {
                return;
            }
            String fileName = "Locket_X0R_Push_" + System.currentTimeMillis() + ".jpg";
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ContentResolver resolver = ctx.getContentResolver();
                ContentValues cv = new ContentValues();
                cv.put(MediaStore.Images.Media.DISPLAY_NAME, fileName);
                cv.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");
                cv.put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/Locket Aurora");
                Uri uri = resolver != null ? resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, cv) : null;
                if (uri != null) {
                    try (OutputStream os = resolver.openOutputStream(uri)) {
                        if (os != null) {
                            os.write(bytes);
                        }
                    }
                }
            } else {
                File dir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), "Locket Aurora");
                if (dir.exists() || dir.mkdirs()) {
                    try (FileOutputStream fos = new FileOutputStream(new File(dir, fileName))) {
                        fos.write(bytes);
                    }
                }
            }
        } catch (Throwable ignored) {
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    private static boolean isFeatureActive(LocketPatchFeature feature) {
        return LocketPatchesSettings.isApplied(feature) && LocketPatchesSettings.isActive(feature);
    }
}
