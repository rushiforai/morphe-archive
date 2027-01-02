package dev.electroundead.gboardvoice;

import android.content.Context;
import android.os.Build;
import android.os.Environment;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.atomic.AtomicBoolean;

public final class VoiceModelManager {
    public static final String FILE_DEFAULT = "GigaAM-Dev-Q8_0.gguf";
    public static final String FILE_10K = "GigaAM-Dev-10K-Q8_0.gguf";
    public static final String FILE_MULTI_V2_Q4 = "gigaam-multilingual-v2-e2e-rnnt-Q4_K_M.gguf";
    public static final String FILE_MULTI_V2_Q8 = "gigaam-multilingual-v2-e2e-rnnt-Q8_0.gguf";

    public static final String URL_DEFAULT =
            "https://huggingface.co/alesha-pro/GigaAM-Dev-GGUF/resolve/main/" + FILE_DEFAULT;
    public static final String URL_10K =
            "https://huggingface.co/alesha-pro/GigaAM-Dev-GGUF/resolve/main/" + FILE_10K;
    public static final String URL_MULTI_V2_Q4 =
            "https://huggingface.co/ai-babai/gigaam-multilingual-v2-gguf/resolve/main/" + FILE_MULTI_V2_Q4;
    public static final String URL_MULTI_V2_Q8 =
            "https://huggingface.co/ai-babai/gigaam-multilingual-v2-gguf/resolve/main/" + FILE_MULTI_V2_Q8;

    private static final long MIN_VALID_BYTES = 100L * 1024L * 1024L;
    private static final long MIN_VALID_MULTI_Q4_BYTES = 400L * 1024L * 1024L;
    private static final long MIN_VALID_MULTI_Q8_BYTES = 750L * 1024L * 1024L;

    public static final String[][] MULTILINGUAL_LANGUAGES = {
            {VoiceSettings.GIGAAM_MULTI_LANG_AUTO, "Автоопределение (21 язык)"},
            {"ru", "Русский (ru)"},
            {"en", "English (en)"},
            {"kk", "Қазақша (kk)"},
            {"ky", "Кыргызча (ky)"},
            {"uz", "Oʻzbekcha (uz)"},
            {"be", "Беларуская (be)"},
            {"tg", "Тоҷикӣ (tg)"},
            {"tk", "Türkmençe (tk)"},
            {"az", "Azərbaycan (az)"},
            {"hy", "Հայերեն (hy)"},
            {"ka", "ქართული (ka)"},
            {"ba", "Башҡортса (ba)"},
            {"tt", "Татарча (tt)"},
            {"de", "Deutsch (de)"},
            {"fr", "Français (fr)"},
            {"es", "Español (es)"},
            {"it", "Italiano (it)"},
            {"nl", "Nederlands (nl)"},
            {"pl", "Polski (pl)"},
            {"pt", "Português (pt)"},
            {"ro", "Română (ro)"}
    };

    public interface ProgressListener {
        void onProgress(long downloadedBytes, long totalBytes);
    }

    private VoiceModelManager() {}

    public static String getFileName(String variant) {
        if (VoiceSettings.VARIANT_10K.equals(variant)) return FILE_10K;
        if (VoiceSettings.VARIANT_MULTI_V2_Q4.equals(variant)) return FILE_MULTI_V2_Q4;
        if (VoiceSettings.VARIANT_MULTI_V2_Q8.equals(variant)) return FILE_MULTI_V2_Q8;
        return FILE_DEFAULT;
    }

    public static String getDownloadUrl(String variant) {
        if (VoiceSettings.VARIANT_10K.equals(variant)) return URL_10K;
        if (VoiceSettings.VARIANT_MULTI_V2_Q4.equals(variant)) return URL_MULTI_V2_Q4;
        if (VoiceSettings.VARIANT_MULTI_V2_Q8.equals(variant)) return URL_MULTI_V2_Q8;
        return URL_DEFAULT;
    }

    public static long getMinValidBytes(String variant) {
        if (VoiceSettings.VARIANT_MULTI_V2_Q4.equals(variant)) return MIN_VALID_MULTI_Q4_BYTES;
        if (VoiceSettings.VARIANT_MULTI_V2_Q8.equals(variant)) return MIN_VALID_MULTI_Q8_BYTES;
        return MIN_VALID_BYTES;
    }

    public static String resolveMultilingualEffectiveLanguage(Context ctx) {
        String lang = VoiceSettings.getGigaAmMultiLanguage(ctx);
        if (lang == null || lang.trim().isEmpty() || VoiceSettings.GIGAAM_MULTI_LANG_AUTO.equalsIgnoreCase(lang.trim())) {
            return "";
        }
        String trimmed = lang.trim();
        for (int i = 1; i < MULTILINGUAL_LANGUAGES.length; i++) {
            if (MULTILINGUAL_LANGUAGES[i][0].equalsIgnoreCase(trimmed)) {
                return MULTILINGUAL_LANGUAGES[i][0];
            }
        }
        return "";
    }

    public static String getMultilingualLanguageLabel(String code) {
        if (code == null || code.trim().isEmpty() || VoiceSettings.GIGAAM_MULTI_LANG_AUTO.equalsIgnoreCase(code.trim())) {
            return MULTILINGUAL_LANGUAGES[0][1];
        }
        for (String[] entry : MULTILINGUAL_LANGUAGES) {
            if (entry[0].equalsIgnoreCase(code.trim())) {
                return entry[1];
            }
        }
        return MULTILINGUAL_LANGUAGES[0][1];
    }

    public static boolean hasAllFilesAccess() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            return Environment.isExternalStorageManager();
        }
        return true;
    }

    public static File getSharedDir() {
        return new File(Environment.getExternalStorageDirectory(), "GigaAM");
    }

    public static File getDownloadDir() {
        return new File(Environment.getExternalStorageDirectory(), "Download");
    }

    public static File[] getSharedModelCandidateDirs() {
        File root = getSharedDir();
        return new File[]{
                root,
                new File(root, "gigaam-dev"),
                new File(root, "gigaam"),
                new File(root, "models")
        };
    }

    /**
     * Searches candidate directories for a valid file matching exactName (exact match first,
     * then case-insensitive match to tolerate filename casing differences).
     */
    public static File findFileInDirs(File[] dirs, String exactName, long minBytes) {
        if (dirs == null || exactName == null || exactName.isEmpty()) return null;
        for (File dir : dirs) {
            if (dir == null || !dir.isDirectory()) continue;
            File exact = new File(dir, exactName);
            if (exact.isFile() && exact.length() >= minBytes) return exact;
            // Use dir.list() and compare filenames in memory BEFORE calling stat() (isFile/length)
            // so huge FUSE directories like /sdcard/Download never trigger hundreds of syscalls.
            String[] names = dir.list();
            if (names == null) continue;
            for (String name : names) {
                if (name != null && name.equalsIgnoreCase(exactName)) {
                    File child = new File(dir, name);
                    if (child.isFile() && child.length() >= minBytes) {
                        return child;
                    }
                }
            }
        }
        return null;
    }

    /**
     * Finds the first valid file ending with extLower (e.g. ".ydic") in candidate directories.
     */
    public static File findFirstByExtensionInDirs(File[] dirs, String extLower, long minBytes) {
        if (dirs == null || extLower == null || extLower.isEmpty()) return null;
        for (File dir : dirs) {
            if (dir == null || !dir.isDirectory()) continue;
            String[] names = dir.list();
            if (names == null) continue;
            java.util.List<String> matched = null;
            for (String name : names) {
                if (name != null && name.toLowerCase(java.util.Locale.US).endsWith(extLower)) {
                    if (matched == null) matched = new java.util.ArrayList<>();
                    matched.add(name);
                }
            }
            if (matched == null) continue;
            java.util.Collections.sort(matched, String.CASE_INSENSITIVE_ORDER);
            for (String name : matched) {
                File child = new File(dir, name);
                if (child.isFile() && child.length() >= minBytes) {
                    return child;
                }
            }
        }
        return null;
    }

    public static File getPrivateDir(Context ctx) {
        return new File(ctx.getApplicationContext().getFilesDir(), "gigaam-dev");
    }

    public static File resolveTargetDir(Context ctx) {
        if (VoiceSettings.isUseSharedFolder(ctx) && hasAllFilesAccess()) {
            return getSharedDir();
        }
        return getPrivateDir(ctx);
    }

    public static File resolveActiveModelFile(Context ctx) {
        String variant = VoiceSettings.getModelVariant(ctx);
        String name = getFileName(variant);
        long minBytes = getMinValidBytes(variant);
        boolean allFiles = hasAllFilesAccess();
        boolean preferShared = VoiceSettings.isUseSharedFolder(ctx) && allFiles;
        if (preferShared) {
            File shared = findFileInDirs(getSharedModelCandidateDirs(), name, minBytes);
            if (shared != null) return shared;
        }
        File priv = findFileInDirs(new File[]{getPrivateDir(ctx)}, name, minBytes);
        if (priv != null) return priv;
        if (allFiles) {
            if (!preferShared) {
                File sharedFallback = findFileInDirs(getSharedModelCandidateDirs(), name, minBytes);
                if (sharedFallback != null) return sharedFallback;
            }
            File downloadFallback = findFileInDirs(new File[]{getDownloadDir()}, name, minBytes);
            if (downloadFallback != null) return downloadFallback;
        }
        return null;
    }

    public static boolean isValidModelFile(File f) {
        return f != null && f.isFile() && f.length() >= MIN_VALID_BYTES;
    }

    public static boolean isValidModelFile(File f, String variant) {
        return f != null && f.isFile() && f.length() >= getMinValidBytes(variant);
    }

    public static File downloadModel(
            Context ctx,
            String variant,
            AtomicBoolean cancelled,
            ProgressListener listener) throws Exception {
        File dir = resolveTargetDir(ctx);
        if (!dir.exists() && !dir.mkdirs()) {
            throw new IllegalStateException("Не удалось создать папку: " + dir.getAbsolutePath());
        }
        File target = new File(dir, getFileName(variant));
        File tmp = new File(dir, getFileName(variant) + ".part");
        if (tmp.exists()) tmp.delete();

        String urlStr = getDownloadUrl(variant);
        HttpURLConnection conn = openWithRedirects(urlStr, 5);
        try {
            int code = conn.getResponseCode();
            if (code < 200 || code >= 300) {
                throw new IllegalStateException("HTTP " + code + " при скачивании модели");
            }
            long total = conn.getContentLengthLong();
            long downloaded = 0L;
            byte[] buf = new byte[65536];
            try (InputStream in = conn.getInputStream();
                 FileOutputStream out = new FileOutputStream(tmp)) {
                int r;
                long lastNotify = 0L;
                while ((r = in.read(buf)) > 0) {
                    if (cancelled != null && cancelled.get()) {
                        tmp.delete();
                        throw new InterruptedException("Скачивание отменено");
                    }
                    out.write(buf, 0, r);
                    downloaded += r;
                    long now = System.currentTimeMillis();
                    if (listener != null && (now - lastNotify >= 200 || downloaded == total)) {
                        lastNotify = now;
                        listener.onProgress(downloaded, total);
                    }
                }
                out.flush();
            }
            if (downloaded < getMinValidBytes(variant)) {
                tmp.delete();
                throw new IllegalStateException("Скачанный файл слишком мал (" + downloaded + " байт)");
            }
            TranscribeNative.unload();
            if (target.exists()) target.delete();
            if (!tmp.renameTo(target)) {
                throw new IllegalStateException("Не удалось сохранить файл модели");
            }
            return target;
        } finally {
            conn.disconnect();
        }
    }

    private static HttpURLConnection openWithRedirects(String urlStr, int maxRedirects) throws Exception {
        String current = urlStr;
        for (int i = 0; i <= maxRedirects; i++) {
            HttpURLConnection conn = (HttpURLConnection) new URL(current).openConnection();
            conn.setInstanceFollowRedirects(false);
            conn.setConnectTimeout(15000);
            conn.setReadTimeout(30000);
            conn.setRequestProperty("User-Agent", "GboardVoice/1.0");
            int code = conn.getResponseCode();
            if (code == 301 || code == 302 || code == 303 || code == 307 || code == 308) {
                String loc = conn.getHeaderField("Location");
                conn.disconnect();
                if (loc == null || loc.isEmpty()) throw new IllegalStateException("Пустой редирект");
                current = new URL(new URL(current), loc).toString();
                continue;
            }
            return conn;
        }
        throw new IllegalStateException("Слишком много редиректов");
    }

    public static void deleteAllModels(Context ctx) {
        TranscribeNative.unload();
        deleteInDir(getPrivateDir(ctx));
        if (hasAllFilesAccess()) {
            deleteInDir(getSharedDir());
        }
    }

    private static void deleteInDir(File dir) {
        if (dir == null || !dir.isDirectory()) return;
        for (String name : new String[]{
                FILE_DEFAULT, FILE_10K, FILE_MULTI_V2_Q4, FILE_MULTI_V2_Q8,
                FILE_DEFAULT + ".part", FILE_10K + ".part",
                FILE_MULTI_V2_Q4 + ".part", FILE_MULTI_V2_Q8 + ".part"}) {
            File f = new File(dir, name);
            if (f.exists()) f.delete();
        }
    }
}