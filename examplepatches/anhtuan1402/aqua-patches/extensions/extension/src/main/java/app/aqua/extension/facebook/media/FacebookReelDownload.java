package app.aqua.extension.facebook.media;

import android.content.Context;
import android.net.Uri;
import android.util.Log;

import java.lang.reflect.Field;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.aqua.extension.facebook.settings.FacebookPrefs;
import app.aqua.extension.facebook.shared.FacebookEnv;
import kotlin.jvm.functions.Function1;

/**
 * Native Reels sidebar button handler injected into UDDSideBarComponent.
 * Implements kotlin.jvm.functions.Function1 against Facebook's bundled Kotlin stdlib.
 */
@SuppressWarnings("unused")
public final class FacebookReelDownload implements Function1<Object, Object> {
    private static final String TAG = "AquaFbReelDownload";
    private static final String VIDEO_DATA_SOURCE = "com.facebook.video.engine.api.VideoDataSource";
    private static final String VIDEO_PLAYER_PARAMS = "com.facebook.video.engine.api.VideoPlayerParams";
    private static final Pattern BASE_URL_PATTERN = Pattern.compile("<BaseURL[^>]*>([^<]+)</BaseURL>");

    private final Object playerParams;
    private final Context context;
    private final String hdField;
    private final String sdField;
    private final String manifestField;
    private final int slot;
    private final boolean saves;

    public FacebookReelDownload(
        Object playerParams,
        Context context,
        String hdField,
        String sdField,
        String manifestField,
        int slot,
        boolean saves
    ) {
        this.playerParams = playerParams;
        this.context = context;
        this.hdField = hdField;
        this.sdField = sdField;
        this.manifestField = manifestField;
        this.slot = slot;
        this.saves = saves;
    }

    public static boolean showsButton() {
        return FacebookPrefs.bool(FacebookPrefs.MEDIA_DOWNLOADER, FacebookPrefs.DEFAULT_MEDIA_DOWNLOADER);
    }

    public static boolean downloadButton() {
        return showsButton();
    }

    public static boolean verticalUfi(boolean facebooks) {
        return facebooks || showsButton();
    }

    public static String label() {
        try {
            return FacebookEnv.isVietnamese(FacebookEnv.appContext()) ? "Lưu" : "Save";
        } catch (Throwable ignored) {
            return "Save";
        }
    }

    @Override
    public Object invoke(Object argument) {
        if (!saves) return null;
        try {
            Object source = sourceOf(playerParams);
            String url = extractUrl(source);
            Context ctx = context != null ? context : FacebookEnv.appContext();
            FacebookMediaDownloader.downloadDirect(ctx, url, true);
        } catch (Throwable failure) {
            Log.w(TAG, "Failed to download reel from sidebar", failure);
        }
        return null;
    }

    private String extractUrl(Object source) {
        if (source == null) return null;
        String hd = readUriString(source, hdField);
        if (isHttpUrl(hd)) return hd;
        String sd = readUriString(source, sdField);
        if (isHttpUrl(sd)) return sd;
        String manifest = readStringField(source, manifestField);
        if (manifest != null && !manifest.isEmpty()) {
            Matcher m = BASE_URL_PATTERN.matcher(manifest);
            String best = null;
            while (m.find()) {
                String candidate = m.group(1);
                if (candidate != null && !candidate.isEmpty()) {
                    best = candidate.replace("&amp;", "&");
                    if (best.contains("mp4")) break;
                }
            }
            if (isHttpUrl(best)) return best;
        }
        return null;
    }

    private static boolean isHttpUrl(String url) {
        return url != null && (url.startsWith("http://") || url.startsWith("https://"));
    }

    private static String readUriString(Object target, String fieldName) {
        if (target == null || fieldName == null || fieldName.isEmpty()) return null;
        try {
            Field field = target.getClass().getField(fieldName);
            Object val = field.get(target);
            if (val instanceof Uri) return val.toString();
            if (val instanceof String) return (String) val;
        } catch (Throwable ignored) {
            try {
                Field field = target.getClass().getDeclaredField(fieldName);
                field.setAccessible(true);
                Object val = field.get(target);
                if (val instanceof Uri) return val.toString();
                if (val instanceof String) return (String) val;
            } catch (Throwable ignored2) {
                // Ignore.
            }
        }
        return null;
    }

    private static String readStringField(Object target, String fieldName) {
        if (target == null || fieldName == null || fieldName.isEmpty()) return null;
        try {
            Field field = target.getClass().getField(fieldName);
            Object val = field.get(target);
            return val instanceof String ? (String) val : null;
        } catch (Throwable ignored) {
            try {
                Field field = target.getClass().getDeclaredField(fieldName);
                field.setAccessible(true);
                Object val = field.get(target);
                return val instanceof String ? (String) val : null;
            } catch (Throwable ignored2) {
                return null;
            }
        }
    }

    private static Object sourceOf(Object params) {
        Object current = params;
        for (int depth = 0; depth < 3 && current != null; depth++) {
            Object next = null;
            Field sourceField = null;
            int sourceFields = 0;
            for (Field field : current.getClass().getDeclaredFields()) {
                try {
                    String type = field.getType().getName();
                    if (type.equals(VIDEO_DATA_SOURCE)) {
                        if (sourceFields++ == 0) sourceField = field;
                    } else if (type.equals(VIDEO_PLAYER_PARAMS)) {
                        field.setAccessible(true);
                        next = field.get(current);
                    }
                } catch (Throwable ignored) {
                    // Continue scanning.
                }
            }
            if (sourceFields == 1 && sourceField != null) {
                try {
                    sourceField.setAccessible(true);
                    return sourceField.get(current);
                } catch (Throwable ignored) {
                    return null;
                }
            }
            if (sourceFields > 1) return null;
            current = next;
        }
        return null;
    }
}
