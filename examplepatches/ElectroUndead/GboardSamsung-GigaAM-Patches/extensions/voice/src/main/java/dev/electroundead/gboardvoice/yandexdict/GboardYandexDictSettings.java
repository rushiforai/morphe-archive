package dev.electroundead.gboardvoice.yandexdict;

import android.content.Context;
import android.content.SharedPreferences;
import dev.electroundead.gboardvoice.VoiceModelManager;
import dev.electroundead.gboardvoice.VoiceSettings;
import java.io.File;

/** Persistent settings for the custom Yandex Max / YDIC suggestion engine. */
public final class GboardYandexDictSettings {
    public static final String KEY_ENABLED = "yandex_dict_enabled";
    public static final String KEY_HIDE_STOCK_SUGGESTIONS = "yandex_dict_hide_stock_suggestions";
    public static final String KEY_FILE_PATH = "yandex_dict_file_path";
    public static final String KEY_DOWNLOAD_SUPPRESSED = "yandex_dict_download_suppressed";
    public static final String DEFAULT_FILE_NAME = "yandex_max_ru.ydic";
    public static final String DICT_SUBDIR = "yandex_dict";

    private GboardYandexDictSettings() {
    }

    public static boolean isEnabled(Context context) {
        if (context == null) return false;
        SharedPreferences prefs = VoiceSettings.prefs(context);
        return prefs.getBoolean(KEY_ENABLED, false);
    }

    public static void setEnabled(Context context, boolean enabled) {
        if (context == null) return;
        SharedPreferences prefs = VoiceSettings.prefs(context);
        prefs.edit().putBoolean(KEY_ENABLED, enabled).apply();
        GboardYandexDictRuntime.onSettingChanged(context, enabled);
    }

    public static boolean isAutocorrectEnabled(Context context) {
        return VoiceSettings.prefs(context).getBoolean("yandex_dict_autocorrect", false);
    }

    public static void setAutocorrectEnabled(Context context, boolean enabled) {
        VoiceSettings.prefs(context).edit().putBoolean("yandex_dict_autocorrect", enabled).apply();
    }

    public static boolean isHideStockSuggestions(Context context) {
        if (context == null) return false;
        return VoiceSettings.prefs(context).getBoolean(KEY_HIDE_STOCK_SUGGESTIONS, false);
    }

    public static void setHideStockSuggestions(Context context, boolean hide) {
        if (context == null) return;
        SharedPreferences prefs = VoiceSettings.prefs(context);
        prefs.edit().putBoolean(KEY_HIDE_STOCK_SUGGESTIONS, hide).apply();
        GboardYandexDictRuntime.onHideStockSettingChanged();
    }

    public static File getPrivateDictFile(Context context) {
        File dir = new File(context.getFilesDir(), DICT_SUBDIR);
        return new File(dir, DEFAULT_FILE_NAME);
    }

    public static File getSharedDictFile() {
        return new File(VoiceModelManager.getSharedDir(), DEFAULT_FILE_NAME);
    }

    public static File[] getSharedCandidateDirs() {
        File gigaRoot = VoiceModelManager.getSharedDir();
        return new File[]{
                gigaRoot,
                new File(gigaRoot, DICT_SUBDIR),
                new File(gigaRoot, "dict")
        };
    }

    public static File resolveImportTargetFile(Context context) {
        if (VoiceSettings.isUseSharedFolder(context) && VoiceModelManager.hasAllFilesAccess()) {
            return getSharedDictFile();
        }
        return getPrivateDictFile(context);
    }

    private static File findDictInDirs(File[] dirs) {
        File named = VoiceModelManager.findFileInDirs(dirs, DEFAULT_FILE_NAME, 33L);
        if (named != null) return named;
        return VoiceModelManager.findFirstByExtensionInDirs(dirs, ".ydic", 33L);
    }

    public static File resolveActiveDictFile(Context context) {
        if (context == null) return null;
        SharedPreferences prefs = VoiceSettings.prefs(context);
        String customPath = prefs.getString(KEY_FILE_PATH, null);
        if (customPath != null && !customPath.isEmpty()) {
            File f = new File(customPath);
            if (f.isFile() && f.length() > 32) {
                return f;
            }
        }
        if (VoiceSettings.isUseSharedFolder(context) && VoiceModelManager.hasAllFilesAccess()) {
            File shared = findDictInDirs(getSharedCandidateDirs());
            if (shared != null) {
                return shared;
            }
        }
        File priv = findDictInDirs(new File[]{new File(context.getFilesDir(), DICT_SUBDIR)});
        if (priv != null) {
            return priv;
        }
        if (prefs.getBoolean(KEY_DOWNLOAD_SUPPRESSED, false)) {
            return null;
        }
        if (VoiceModelManager.hasAllFilesAccess()) {
            File sharedFallback = findDictInDirs(getSharedCandidateDirs());
            if (sharedFallback != null) {
                return sharedFallback;
            }
        }
        File download = findDictInDirs(new File[]{VoiceModelManager.getDownloadDir()});
        if (download != null) {
            return download;
        }
        return null;
    }

    public static void setCustomFilePath(Context context, String path) {
        if (context == null) return;
        SharedPreferences prefs = VoiceSettings.prefs(context);
        SharedPreferences.Editor e = prefs.edit().putString(KEY_FILE_PATH, path);
        if (path != null && !path.isEmpty()) {
            e.putBoolean(KEY_DOWNLOAD_SUPPRESSED, false);
        }
        e.apply();
        GboardYandexDictRuntime.reloadAsync(context);
    }

    public static boolean isDownloadSuppressed(Context context) {
        if (context == null) return false;
        return VoiceSettings.prefs(context).getBoolean(KEY_DOWNLOAD_SUPPRESSED, false);
    }

    public static boolean deleteDict(Context context) {
        if (context == null) return false;
        File priv = getPrivateDictFile(context);
        boolean ok = !priv.exists() || priv.delete();
        SharedPreferences prefs = VoiceSettings.prefs(context);
        prefs.edit()
                .remove(KEY_FILE_PATH)
                .putBoolean(KEY_DOWNLOAD_SUPPRESSED, true)
                .apply();
        GboardYandexDictRuntime.reloadAsync(context);
        return ok;
    }
}
