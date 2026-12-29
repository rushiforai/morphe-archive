package app.vibegram.extension.settings;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import app.vibegram.extension.BuildConfig;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Method;
import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Date;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TimeZone;
import org.json.JSONObject;

/**
 * Exports and imports VibeGram patch preferences in a strictly validated JSON format.
 * Only allowlisted user-facing settings are exported/imported; internal runtime state
 * (e.g. ghost_saved_sub_mask, last-seen timestamps, backup metadata) is never included.
 */
public final class VibeGramSettingsBackup {
    public static final int FORMAT_VERSION = 1;
    public static final String CONFIG_RELATIVE_DIR =
            Environment.DIRECTORY_DOWNLOADS + "/Telegram/VibeGram/config";
    public static final String KEY_LAST_BACKUP_AT = "vibegram_last_backup_at";
    private static final int MAX_IMPORT_BYTES = 256 * 1024;
    private static final Uri MEDIA_DOWNLOADS_URI =
            Uri.parse("content://media/external/downloads");

    private static final Set<String> BOOLEAN_KEYS;
    private static final Set<String> INT_KEYS;

    static {
        Set<String> bools = new LinkedHashSet<String>();
        bools.add("amoled_theme");
        bools.add("ghost_mode_enabled");
        bools.add("ghost_hide_read");
        bools.add("ghost_hide_typing");
        bools.add("ghost_hide_story_views");
        bools.add("ghost_hide_online");
        bools.add("ghost_hide_local_online");
        bools.add("ghost_deferred_send");
        bools.add("ghost_show_badge");
        bools.add("hide_stories");
        bools.add("hide_sponsored_messages");
        bools.add("unlock_copy_forward");
        bools.add("unlock_screenshots");
        bools.add("anti_delete_messages");
        bools.add("edit_history_enabled");
        bools.add("edit_history_keep_alive");
        BOOLEAN_KEYS = Collections.unmodifiableSet(bools);

        Set<String> ints = new LinkedHashSet<String>();
        ints.add("ghost_deferred_delay_sec");
        INT_KEYS = Collections.unmodifiableSet(ints);
    }

    public enum ParseError {
        NONE,
        READ_FAILED,
        TOO_LARGE,
        INVALID_FORMAT,
        UNSUPPORTED_VERSION,
        NO_VALID_SETTINGS
    }

    public static final class ParsedBackup {
        public final ParseError error;
        public final int formatVersion;
        public final String patchVersion;
        public final Map<String, Object> settings;
        public final int skippedCount;

        ParsedBackup(
                ParseError error,
                int formatVersion,
                String patchVersion,
                Map<String, Object> settings,
                int skippedCount
        ) {
            this.error = error;
            this.formatVersion = formatVersion;
            this.patchVersion = patchVersion;
            this.settings = settings;
            this.skippedCount = skippedCount;
        }

        public boolean isOk() {
            return error == ParseError.NONE && settings != null && !settings.isEmpty();
        }
    }

    private VibeGramSettingsBackup() {
    }

    public static String exportToJson(Context context) {
        try {
            JSONObject root = new JSONObject();
            root.put("format_version", FORMAT_VERSION);
            root.put("patch_version", BuildConfig.VIBEGRAM_VERSION);

            SimpleDateFormat iso = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US);
            iso.setTimeZone(TimeZone.getTimeZone("UTC"));
            root.put("exported_at", iso.format(new Date()));

            Map<String, Object> defaultsAndStored = collectExportableSettings(context);
            JSONObject settingsObj = new JSONObject();
            for (Map.Entry<String, Object> entry : defaultsAndStored.entrySet()) {
                settingsObj.put(entry.getKey(), entry.getValue());
            }
            root.put("settings", settingsObj);
            return root.toString(2);
        } catch (Throwable t) {
            VibeGramLog.warn("backup.exportJson", t);
            return null;
        }
    }

    private static Map<String, Object> collectExportableSettings(Context context) {
        Map<String, Object> result = new LinkedHashMap<String, Object>();
        java.util.List<VibeGramSettingsCategory> categories =
                VibeGramSettingsRegistry.getCategories();
        for (int c = 0; c < categories.size(); c++) {
            java.util.List<VibeGramSettingsSection> sections = categories.get(c).getSections();
            for (int s = 0; s < sections.size(); s++) {
                java.util.List<VibeGramSettingItem> items = sections.get(s).getItems();
                for (int i = 0; i < items.size(); i++) {
                    VibeGramSettingItem item = items.get(i);
                    String key = item.getKey();
                    if (item.getType() == VibeGramSettingItem.Type.TOGGLE
                            && BOOLEAN_KEYS.contains(key)) {
                        result.put(key, Boolean.valueOf(item.getDefaultBoolean()));
                    }
                }
            }
        }
        Map<String, Object> stored = VibeGramSettingsStore.getAll(context);
        for (Map.Entry<String, Object> entry : stored.entrySet()) {
            String key = entry.getKey();
            Object val = entry.getValue();
            if (BOOLEAN_KEYS.contains(key) && val instanceof Boolean) {
                result.put(key, val);
            } else if (INT_KEYS.contains(key) && val instanceof Integer) {
                Integer normalized = validateIntSetting(key, ((Integer) val).intValue());
                if (normalized != null) {
                    result.put(key, normalized);
                }
            }
        }
        return result;
    }

    public static String buildSuggestedFileName() {
        SimpleDateFormat stamp = new SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US);
        return "vibegram-settings-" + stamp.format(new Date()) + ".json";
    }

    public static Uri saveToPublicConfigFolder(Context context, String fileName) {
        if (context == null || Build.VERSION.SDK_INT < 29) {
            return null;
        }
        String json = exportToJson(context);
        if (json == null) {
            return null;
        }
        String safeName = (fileName != null && fileName.length() > 0)
                ? fileName
                : buildSuggestedFileName();
        ContentResolver resolver = context.getContentResolver();
        ContentValues cv = new ContentValues();
        cv.put("_display_name", safeName);
        cv.put("mime_type", "application/json");
        cv.put("relative_path", CONFIG_RELATIVE_DIR);
        cv.put("is_pending", 1);

        Uri uri = null;
        OutputStream out = null;
        try {
            uri = resolver.insert(MEDIA_DOWNLOADS_URI, cv);
            if (uri == null) {
                return null;
            }
            out = resolver.openOutputStream(uri, "wt");
            if (out == null) {
                resolver.delete(uri, null, null);
                return null;
            }
            out.write(json.getBytes("UTF-8"));
            out.flush();
            out.close();
            out = null;

            ContentValues done = new ContentValues();
            done.put("is_pending", 0);
            resolver.update(uri, done, null, null);
            recordBackupTimestamp(context);
            return uri;
        } catch (Throwable t) {
            VibeGramLog.warn("backup.savePublicConfig", t);
            if (uri != null) {
                try {
                    resolver.delete(uri, null, null);
                } catch (Throwable delErr) {
                    VibeGramLog.warn("backup.savePublicConfig.cleanup", delErr);
                }
            }
            return null;
        } finally {
            if (out != null) {
                try {
                    out.close();
                } catch (Throwable closeErr) {
                    VibeGramLog.warn("backup.savePublicConfig.close", closeErr);
                }
            }
        }
    }

    /**
     * Writes the exported JSON into a temporary file under filesDir/cache (matching
     * Telegram's provider_paths.xml <files-path name="cache" path="/cache/"/>) and exposes it
     * via Telegram's FileProvider so sharing sends an actual .json file without polluting Download/.
     */
    public static Uri createShareableTempUri(Context context, String fileName) {
        if (context == null) {
            return null;
        }
        String json = exportToJson(context);
        if (json == null) {
            return null;
        }
        File filesDir = context.getFilesDir();
        if (filesDir == null) {
            return null;
        }
        File shareDir = new File(filesDir, "cache");
        if (!shareDir.exists() && !shareDir.mkdirs()) {
            return null;
        }
        File[] oldFiles = shareDir.listFiles();
        if (oldFiles != null) {
            for (int i = 0; i < oldFiles.length; i++) {
                File f = oldFiles[i];
                if (f != null && f.isFile() && f.getName().startsWith("vibegram-settings-")
                        && f.getName().endsWith(".json")) {
                    f.delete();
                }
            }
        }
        String safeName = (fileName != null && fileName.length() > 0)
                ? fileName
                : buildSuggestedFileName();
        File tempFile = new File(shareDir, safeName);
        FileOutputStream fos = null;
        try {
            fos = new FileOutputStream(tempFile, false);
            fos.write(json.getBytes("UTF-8"));
            fos.flush();
            fos.close();
            fos = null;

            Class<?> fpCls = Class.forName("androidx.core.content.FileProvider");
            Method getUri = resolveFileProviderUriMethod(fpCls);
            if (getUri == null) {
                return null;
            }
            Uri uri = (Uri) getUri.invoke(
                    null,
                    context,
                    context.getPackageName() + ".provider",
                    tempFile
            );
            if (uri != null) {
                recordBackupTimestamp(context);
            }
            return uri;
        } catch (Throwable t) {
            VibeGramLog.warn("backup.shareTempUri", t);
            return null;
        } finally {
            if (fos != null) {
                try {
                    fos.close();
                } catch (Throwable closeErr) {
                    VibeGramLog.warn("backup.shareTempUri.close", closeErr);
                }
            }
        }
    }

    public static boolean writeToUri(Context context, Uri uri) {
        if (context == null || uri == null) {
            return false;
        }
        String json = exportToJson(context);
        if (json == null) {
            return false;
        }
        OutputStream out = null;
        try {
            out = context.getContentResolver().openOutputStream(uri, "wt");
            if (out == null) {
                return false;
            }
            out.write(json.getBytes("UTF-8"));
            out.flush();
            recordBackupTimestamp(context);
            return true;
        } catch (Throwable t) {
            VibeGramLog.warn("backup.writeUri", t);
            return false;
        } finally {
            if (out != null) {
                try {
                    out.close();
                } catch (Throwable t) {
                    VibeGramLog.warn("backup.writeUri.close", t);
                }
            }
        }
    }

    public static ParsedBackup readFromUri(Context context, Uri uri) {
        if (context == null || uri == null) {
            return new ParsedBackup(ParseError.READ_FAILED, -1, "", null, 0);
        }
        InputStream in = null;
        try {
            in = context.getContentResolver().openInputStream(uri);
            if (in == null) {
                return new ParsedBackup(ParseError.READ_FAILED, -1, "", null, 0);
            }
            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            byte[] chunk = new byte[4096];
            int total = 0;
            int read;
            while ((read = in.read(chunk)) != -1) {
                total += read;
                if (total > MAX_IMPORT_BYTES) {
                    VibeGramLog.warn("backup.readUri.tooLarge", null);
                    return new ParsedBackup(ParseError.TOO_LARGE, -1, "", null, 0);
                }
                buffer.write(chunk, 0, read);
            }
            String raw = new String(buffer.toByteArray(), "UTF-8");
            return parseJson(raw);
        } catch (Throwable t) {
            VibeGramLog.warn("backup.readUri", t);
            return new ParsedBackup(ParseError.READ_FAILED, -1, "", null, 0);
        } finally {
            if (in != null) {
                try {
                    in.close();
                } catch (Throwable t) {
                    VibeGramLog.warn("backup.readUri.close", t);
                }
            }
        }
    }

    public static ParsedBackup parseJson(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return new ParsedBackup(ParseError.INVALID_FORMAT, -1, "", null, 0);
        }
        try {
            JSONObject root = new JSONObject(raw);
            if (!root.has("format_version")) {
                return new ParsedBackup(ParseError.INVALID_FORMAT, -1, "", null, 0);
            }
            int format = root.optInt("format_version", -1);
            if (format > FORMAT_VERSION) {
                return new ParsedBackup(
                        ParseError.UNSUPPORTED_VERSION,
                        format,
                        root.optString("patch_version", ""),
                        null,
                        0
                );
            }
            if (format != FORMAT_VERSION) {
                return new ParsedBackup(ParseError.INVALID_FORMAT, format, "", null, 0);
            }
            JSONObject settingsObj = root.optJSONObject("settings");
            if (settingsObj == null) {
                return new ParsedBackup(ParseError.INVALID_FORMAT, format, "", null, 0);
            }

            Map<String, Object> parsed = new LinkedHashMap<String, Object>();
            int skipped = 0;
            Iterator<String> keys = settingsObj.keys();
            while (keys.hasNext()) {
                String key = keys.next();
                if (key == null || key.length() == 0 || settingsObj.isNull(key)) {
                    skipped++;
                    continue;
                }
                Object val = settingsObj.get(key);
                if (BOOLEAN_KEYS.contains(key)) {
                    if (val instanceof Boolean) {
                        parsed.put(key, val);
                    } else {
                        skipped++;
                    }
                } else if (INT_KEYS.contains(key)) {
                    if (val instanceof Integer || val instanceof Long) {
                        int rawInt = ((Number) val).intValue();
                        Integer normalized = validateIntSetting(key, rawInt);
                        if (normalized != null) {
                            parsed.put(key, normalized);
                        } else {
                            skipped++;
                        }
                    } else {
                        skipped++;
                    }
                } else {
                    skipped++;
                }
            }
            String patchVersion = root.optString("patch_version", "");
            if (parsed.isEmpty()) {
                return new ParsedBackup(
                        ParseError.NO_VALID_SETTINGS,
                        format,
                        patchVersion,
                        parsed,
                        skipped
                );
            }
            return new ParsedBackup(ParseError.NONE, format, patchVersion, parsed, skipped);
        } catch (Throwable t) {
            VibeGramLog.warn("backup.parseJson", t);
            return new ParsedBackup(ParseError.INVALID_FORMAT, -1, "", null, 0);
        }
    }

    /**
     * Snapshots current allowlisted values before applying imported settings so a failed
     * reload can be rolled back cleanly without losing existing preferences.
     */
    public static void applyBackup(Context context, ParsedBackup backup) {
        if (context == null || backup == null || !backup.isOk()) {
            return;
        }
        Map<String, Object> rollbackSnapshot = collectExportableSettings(context);
        try {
            VibeGramSettingsStore.putValues(context, backup.settings);
            VibeGramSettingsRegistry.reloadAllSettings(context);
        } catch (Throwable t) {
            VibeGramLog.warn("backup.applyRollback", t);
            VibeGramSettingsStore.putValues(context, rollbackSnapshot);
            VibeGramSettingsRegistry.reloadAllSettings(context);
        }
    }

    public static void recordBackupTimestamp(Context context) {
        if (context == null) {
            return;
        }
        SimpleDateFormat fmt = new SimpleDateFormat("dd.MM HH:mm", Locale.getDefault());
        VibeGramSettingsStore.setString(context, KEY_LAST_BACKUP_AT, fmt.format(new Date()));
    }

    public static CharSequence getLastBackupLabel(Context context) {
        String ts = context != null
                ? VibeGramSettingsStore.getString(context, KEY_LAST_BACKUP_AT, "")
                : "";
        if (ts != null && ts.length() > 0) {
            return ts;
        }
        return VibeGramStrings.pick("Нет", "None");
    }

    private static Method resolveFileProviderUriMethod(Class<?> fpCls) {
        try {
            return fpCls.getMethod("getUriForFile", Context.class, String.class, File.class);
        } catch (NoSuchMethodException ignored) {
            // R8 renames getUriForFile (e.g. to "c" in Telegram 13.4.6).
        }
        Method[] methods = fpCls.getDeclaredMethods();
        for (int i = 0; i < methods.length; i++) {
            Method m = methods[i];
            if (!java.lang.reflect.Modifier.isStatic(m.getModifiers())) {
                continue;
            }
            if (!Uri.class.equals(m.getReturnType())) {
                continue;
            }
            Class<?>[] params = m.getParameterTypes();
            if (params.length == 3
                    && Context.class.equals(params[0])
                    && String.class.equals(params[1])
                    && File.class.equals(params[2])) {
                m.setAccessible(true);
                return m;
            }
        }
        return null;
    }

    private static Integer validateIntSetting(String key, int value) {
        if ("ghost_deferred_delay_sec".equals(key)) {
            if (value == 10 || value == 15 || value == 30) {
                return Integer.valueOf(value);
            }
            return null;
        }
        return null;
    }
}
