package dev.cliplink.extension.android;

import android.content.ContentResolver;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.provider.Settings;

/** Small settings store. The file name is unique to this patch. */
public final class ClinkPrefs {
    static final String FILE_NAME = "dev.cliplink.prefs";
    static final String KEY_ENABLED = "enabled";
    static final String KEY_PHONE_NAME = "phone_name";
    static final String KEY_SYNC_IMAGES = "sync_images";

    private ClinkPrefs() {
    }

    private static SharedPreferences prefs(Context context) {
        Context app = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        return app.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE);
    }

    public static boolean isEnabled(Context context) {
        return prefs(context).getBoolean(KEY_ENABLED, false);
    }

    public static void setEnabled(Context context, boolean enabled) {
        prefs(context).edit().putBoolean(KEY_ENABLED, enabled).apply();
    }

    public static boolean isSyncImages(Context context) {
        return prefs(context).getBoolean(KEY_SYNC_IMAGES, true);
    }

    public static void setSyncImages(Context context, boolean value) {
        prefs(context).edit().putBoolean(KEY_SYNC_IMAGES, value).apply();
    }

    /** The name that the phone shows to the computer. At most 64 bytes in UTF-8. */
    public static String phoneName(Context context) {
        String stored = prefs(context).getString(KEY_PHONE_NAME, null);
        String globalDeviceName = readGlobalDeviceName(context);
        return resolvePhoneName(stored, globalDeviceName, Build.MANUFACTURER, Build.MODEL);
    }

    private static String readGlobalDeviceName(Context context) {
        try {
            ContentResolver resolver = context.getContentResolver();
            if (resolver == null) {
                return null;
            }
            return Settings.Global.getString(resolver, Settings.Global.DEVICE_NAME);
        } catch (RuntimeException ignored) {
            return null;
        }
    }

    static String resolvePhoneName(String stored, String globalDeviceName, String manufacturer, String model) {
        String configured = cleanDeviceName(stored);
        if (configured != null && !isPlaceholderPhoneName(configured)) {
            return truncateUtf8(configured, 64);
        }
        String osName = cleanDeviceName(globalDeviceName);
        if (osName != null && !isPlaceholderPhoneName(osName)) {
            return truncateUtf8(osName, 64);
        }
        String mfg = cleanBuildName(manufacturer);
        String mdl = cleanBuildName(model);
        String combined;
        if (mfg != null && mdl != null) {
            if (startsWithIgnoreCaseWord(mdl, mfg)) {
                combined = mdl;
            } else {
                combined = mfg + " " + mdl;
            }
        } else if (mdl != null) {
            combined = mdl;
        } else if (mfg != null) {
            combined = mfg;
        } else {
            combined = "Phone";
        }
        return truncateUtf8(combined, 64);
    }

    private static String cleanDeviceName(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        if (trimmed.isEmpty() || "unknown".equalsIgnoreCase(trimmed)) {
            return null;
        }
        return trimmed;
    }

    private static String cleanBuildName(String value) {
        String cleaned = cleanDeviceName(value);
        if (cleaned == null || isPlaceholderPhoneName(cleaned)) {
            return null;
        }
        return cleaned;
    }

    private static boolean isPlaceholderPhoneName(String value) {
        return "phone".equalsIgnoreCase(value) || "android".equalsIgnoreCase(value);
    }

    private static boolean startsWithIgnoreCaseWord(String text, String prefix) {
        return text.length() >= prefix.length()
                && text.regionMatches(true, 0, prefix, 0, prefix.length())
                && (text.length() == prefix.length() || !Character.isLetterOrDigit(text.charAt(prefix.length())));
    }

    public static void setPhoneName(Context context, String name) {
        prefs(context).edit().putString(KEY_PHONE_NAME, truncateUtf8(name == null ? "" : name.trim(), 64)).apply();
    }

    /** Cuts a text to a maximum number of UTF-8 bytes without splitting a character. */
    static String truncateUtf8(String text, int maxBytes) {
        if (text.getBytes(java.nio.charset.StandardCharsets.UTF_8).length <= maxBytes) {
            return text;
        }
        StringBuilder out = new StringBuilder();
        int used = 0;
        for (int i = 0; i < text.length(); ) {
            int cp = text.codePointAt(i);
            int len = new String(Character.toChars(cp)).getBytes(java.nio.charset.StandardCharsets.UTF_8).length;
            if (used + len > maxBytes) {
                break;
            }
            out.appendCodePoint(cp);
            used += len;
            i += Character.charCount(cp);
        }
        return out.toString();
    }
}
