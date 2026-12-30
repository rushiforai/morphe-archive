package dev.electroundead.gboardvoice;

import android.content.Context;

import java.io.File;
import java.io.FileOutputStream;
import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.zip.GZIPInputStream;

/**
 * Downloads, decompresses, and manages offline TinyASR language packs (.tzf) and Silero VAD (.onnx).
 */
public final class TinyAsrModelManager {
    public static final String VAD_FILE_NAME = "silero_vad.onnx";

    private static final String BASE_URL_PRIMARY =
            "https://huggingface.co/TelegramMessenger/TinyASR/resolve/main/models/";
    private static final String BASE_URL_FALLBACK =
            "https://raw.githubusercontent.com/dkaraush/tinyasr/main/models/";

    private static final long MIN_MODEL_BYTES = 10L * 1024L * 1024L;
    private static final long MIN_VAD_BYTES = 500L * 1024L;

    public static final class ModelPack {
        public final String id;
        public final String label;
        public final String[] languages;
        public final String[] languageLabels;

        public ModelPack(String id, String label, String[] languages, String[] languageLabels) {
            this.id = id;
            this.label = label;
            this.languages = languages;
            this.languageLabels = languageLabels;
        }

        public String getFileName() {
            return id + ".tzf";
        }

        public String getDefaultLanguage() {
            return languages.length > 0 ? languages[0] : "ru";
        }
    }

    public static final ModelPack[] PACKS = {
            new ModelPack("en-ru-uk", "Русский / English / Українська (~32 МБ)",
                    new String[]{"ru", "en", "uk"},
                    new String[]{"Русский (ru)", "English (en)", "Українська (uk)"}),
            new ModelPack("fr-de", "Français / Deutsch (~31 МБ)",
                    new String[]{"de", "fr"},
                    new String[]{"Deutsch (de)", "Français (fr)"}),
            new ModelPack("en-es-it-pt", "English / Español / Italiano / Português (~32 МБ)",
                    new String[]{"en", "es", "it", "pt"},
                    new String[]{"English (en)", "Español (es)", "Italiano (it)", "Português (pt)"}),
            new ModelPack("pl-cs-sk", "Polski / Čeština / Slovenčina (~30 МБ)",
                    new String[]{"pl", "cs", "sk"},
                    new String[]{"Polski (pl)", "Čeština (cs)", "Slovenčina (sk)"}),
            new ModelPack("tr-az", "Türkçe / Azərbaycanca (~30 МБ)",
                    new String[]{"tr", "az"},
                    new String[]{"Türkçe (tr)", "Azərbaycanca (az)"}),
            new ModelPack("kk-ky", "Қазақша / Кыргызча (~36 МБ)",
                    new String[]{"kk", "ky"},
                    new String[]{"Қазақша (kk)", "Кыргызча (ky)"}),
            new ModelPack("uz", "Oʻzbekcha (~33 МБ)",
                    new String[]{"uz-Latn", "uz-Cyrl"},
                    new String[]{"Oʻzbekcha Latin (uz-Latn)", "Ўзбекча Кирилл (uz-Cyrl)"}),
            new ModelPack("be", "Беларуская (~35 МБ)",
                    new String[]{"be"},
                    new String[]{"Беларуская (be)"}),
            new ModelPack("ka-hy", "ქართული / Հայերեն (~35 МБ)",
                    new String[]{"ka", "hy"},
                    new String[]{"ქართული (ka)", "Հայերեն (hy)"}),
            new ModelPack("zh", "中文 (~36 МБ)",
                    new String[]{"zh-Hans", "zh-Hant"},
                    new String[]{"中文 简体 (zh-Hans)", "中文 繁體 (zh-Hant)"}),
            new ModelPack("ja", "日本語 (~37 МБ)",
                    new String[]{"ja"},
                    new String[]{"日本語 (ja)"}),
            new ModelPack("ko", "한국어 (~36 МБ)",
                    new String[]{"ko"},
                    new String[]{"한국어 (ko)"}),
            new ModelPack("ar", "العربية (~30 МБ)",
                    new String[]{"ar"},
                    new String[]{"العربية (ar)"}),
            new ModelPack("he", "עברית (~36 МБ)",
                    new String[]{"he"},
                    new String[]{"עברית (he)"})
    };

    private TinyAsrModelManager() {}

    public static ModelPack findPack(String packId) {
        if (packId != null) {
            for (ModelPack p : PACKS) {
                if (p.id.equals(packId)) return p;
            }
        }
        return PACKS[0];
    }

    public static String resolveEffectiveLanguage(Context ctx) {
        ModelPack pack = findPack(VoiceSettings.getTinyAsrPack(ctx));
        String configured = VoiceSettings.getTinyAsrLanguage(ctx);
        for (String code : pack.languages) {
            if (code.equalsIgnoreCase(configured)) {
                return code;
            }
        }
        return pack.getDefaultLanguage();
    }

    public static File getSharedDir() {
        return new File(VoiceModelManager.getSharedDir(), "tinyasr");
    }

    public static File[] getSharedCandidateDirs() {
        File gigaRoot = VoiceModelManager.getSharedDir();
        return new File[]{
                getSharedDir(),
                gigaRoot,
                new File(gigaRoot, "models")
        };
    }

    public static File getPrivateDir(Context ctx) {
        return new File(ctx.getApplicationContext().getFilesDir(), "tinyasr");
    }

    public static File resolveTargetDir(Context ctx) {
        if (VoiceSettings.isUseSharedFolder(ctx) && VoiceModelManager.hasAllFilesAccess()) {
            return getSharedDir();
        }
        return getPrivateDir(ctx);
    }

    public static File resolveActiveModelFile(Context ctx) {
        ModelPack pack = findPack(VoiceSettings.getTinyAsrPack(ctx));
        return resolveFile(ctx, pack.getFileName(), MIN_MODEL_BYTES);
    }

    public static File resolveVadFile(Context ctx) {
        return resolveFile(ctx, VAD_FILE_NAME, MIN_VAD_BYTES);
    }

    public static boolean isActiveModelReady(Context ctx) {
        return resolveActiveModelFile(ctx) != null && resolveVadFile(ctx) != null;
    }

    private static File resolveFile(Context ctx, String name, long minBytes) {
        if (VoiceSettings.isUseSharedFolder(ctx) && VoiceModelManager.hasAllFilesAccess()) {
            File shared = VoiceModelManager.findFileInDirs(getSharedCandidateDirs(), name, minBytes);
            if (shared != null) return shared;
        }
        File priv = VoiceModelManager.findFileInDirs(new File[]{getPrivateDir(ctx)}, name, minBytes);
        if (priv != null) return priv;
        if (VoiceModelManager.hasAllFilesAccess()) {
            File sharedFallback = VoiceModelManager.findFileInDirs(getSharedCandidateDirs(), name, minBytes);
            if (sharedFallback != null) return sharedFallback;
            File dlFallback = VoiceModelManager.findFileInDirs(
                    new File[]{VoiceModelManager.getDownloadDir()}, name, minBytes);
            if (dlFallback != null) return dlFallback;
        }
        return null;
    }

    private static boolean isValidFile(File f, long minBytes) {
        return f != null && f.isFile() && f.length() >= minBytes;
    }

    public static File downloadPack(
            Context ctx,
            String packId,
            AtomicBoolean cancelled,
            VoiceModelManager.ProgressListener listener) throws Exception {
        File dir = resolveTargetDir(ctx);
        if (!dir.exists() && !dir.mkdirs()) {
            throw new IllegalStateException("Не удалось создать папку: " + dir.getAbsolutePath());
        }

        File vadTarget = new File(dir, VAD_FILE_NAME);
        if (!isValidFile(vadTarget, MIN_VAD_BYTES)) {
            downloadAndGunzipWithFallback(
                    VAD_FILE_NAME + ".gz", vadTarget, MIN_VAD_BYTES, cancelled, null);
        }

        ModelPack pack = findPack(packId);
        File modelTarget = new File(dir, pack.getFileName());
        downloadAndGunzipWithFallback(
                pack.getFileName() + ".gz", modelTarget, MIN_MODEL_BYTES, cancelled, listener);
        TinyAsrNative.unload();
        return modelTarget;
    }

    private static void downloadAndGunzipWithFallback(
            String remoteGzName,
            File target,
            long minBytes,
            AtomicBoolean cancelled,
            VoiceModelManager.ProgressListener listener) throws Exception {
        try {
            downloadAndGunzip(BASE_URL_PRIMARY + remoteGzName, target, minBytes, cancelled, listener);
        } catch (InterruptedException e) {
            throw e;
        } catch (Exception primaryErr) {
            if (cancelled != null && cancelled.get()) throw primaryErr;
            downloadAndGunzip(BASE_URL_FALLBACK + remoteGzName, target, minBytes, cancelled, listener);
        }
    }

    private static void downloadAndGunzip(
            String urlStr,
            File target,
            long minBytes,
            AtomicBoolean cancelled,
            VoiceModelManager.ProgressListener listener) throws Exception {
        File tmp = new File(target.getParentFile(), target.getName() + ".part");
        if (tmp.exists()) tmp.delete();

        HttpURLConnection conn = openWithRedirects(urlStr, 5);
        try {
            int code = conn.getResponseCode();
            if (code < 200 || code >= 300) {
                throw new IllegalStateException("HTTP " + code + " при скачивании " + target.getName());
            }
            long totalCompressed = conn.getContentLengthLong();
            CountingInputStream counted = new CountingInputStream(conn.getInputStream());
            long written = 0L;
            byte[] buf = new byte[65536];
            try (GZIPInputStream gz = new GZIPInputStream(counted, 65536);
                 FileOutputStream out = new FileOutputStream(tmp)) {
                int r;
                long lastNotify = 0L;
                while ((r = gz.read(buf)) > 0) {
                    if (cancelled != null && cancelled.get()) {
                        tmp.delete();
                        throw new InterruptedException("Скачивание отменено");
                    }
                    out.write(buf, 0, r);
                    written += r;
                    long now = System.currentTimeMillis();
                    if (listener != null && (now - lastNotify >= 200)) {
                        lastNotify = now;
                        listener.onProgress(counted.bytesRead, totalCompressed);
                    }
                }
                out.flush();
                if (listener != null) {
                    listener.onProgress(
                            totalCompressed > 0 ? totalCompressed : counted.bytesRead,
                            totalCompressed);
                }
            }
            if (written < minBytes) {
                tmp.delete();
                throw new IllegalStateException("Скачанный файл слишком мал (" + written + " байт)");
            }
            if (target.exists()) target.delete();
            if (!tmp.renameTo(target)) {
                throw new IllegalStateException("Не удалось сохранить файл " + target.getName());
            }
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
        TinyAsrNative.unload();
        deleteInDir(getPrivateDir(ctx));
        if (VoiceModelManager.hasAllFilesAccess()) {
            deleteInDir(getSharedDir());
            deleteTinyAsrFilesOnlyInDir(VoiceModelManager.getSharedDir());
        }
    }

    private static void deleteTinyAsrFilesOnlyInDir(File dir) {
        if (dir == null || !dir.isDirectory()) return;
        File[] files = dir.listFiles();
        if (files == null) return;
        for (File f : files) {
            String name = f.getName().toLowerCase(java.util.Locale.US);
            if (name.endsWith(".tzf") || name.equals(VAD_FILE_NAME) || name.endsWith(".tzf.part") || name.endsWith(".onnx.part")) {
                f.delete();
            }
        }
    }

    private static void deleteInDir(File dir) {
        if (dir == null || !dir.isDirectory()) return;
        File[] files = dir.listFiles();
        if (files == null) return;
        for (File f : files) {
            String name = f.getName();
            if (name.endsWith(".tzf") || name.endsWith(".onnx") || name.endsWith(".part")) {
                f.delete();
            }
        }
    }

    private static final class CountingInputStream extends FilterInputStream {
        long bytesRead = 0L;

        CountingInputStream(InputStream in) {
            super(in);
        }

        @Override
        public int read() throws IOException {
            int r = super.read();
            if (r >= 0) bytesRead++;
            return r;
        }

        @Override
        public int read(byte[] b, int off, int len) throws IOException {
            int r = super.read(b, off, len);
            if (r > 0) bytesRead += r;
            return r;
        }
    }
}
