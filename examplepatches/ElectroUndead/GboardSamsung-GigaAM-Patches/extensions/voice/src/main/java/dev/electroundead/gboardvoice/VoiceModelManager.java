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

    public static final String URL_DEFAULT =
            "https://huggingface.co/alesha-pro/GigaAM-Dev-GGUF/resolve/main/" + FILE_DEFAULT;
    public static final String URL_10K =
            "https://huggingface.co/alesha-pro/GigaAM-Dev-GGUF/resolve/main/" + FILE_10K;

    private static final long MIN_VALID_BYTES = 100L * 1024L * 1024L;

    public interface ProgressListener {
        void onProgress(long downloadedBytes, long totalBytes);
    }

    private VoiceModelManager() {}

    public static String getFileName(String variant) {
        return VoiceSettings.VARIANT_10K.equals(variant) ? FILE_10K : FILE_DEFAULT;
    }

    public static String getDownloadUrl(String variant) {
        return VoiceSettings.VARIANT_10K.equals(variant) ? URL_10K : URL_DEFAULT;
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
        String name = getFileName(VoiceSettings.getModelVariant(ctx));
        if (VoiceSettings.isUseSharedFolder(ctx) && hasAllFilesAccess()) {
            File shared = new File(getSharedDir(), name);
            if (isValidModelFile(shared)) return shared;
        }
        File priv = new File(getPrivateDir(ctx), name);
        if (isValidModelFile(priv)) return priv;
        if (hasAllFilesAccess()) {
            File sharedFallback = new File(getSharedDir(), name);
            if (isValidModelFile(sharedFallback)) return sharedFallback;
        }
        return null;
    }

    public static boolean isValidModelFile(File f) {
        return f != null && f.isFile() && f.length() >= MIN_VALID_BYTES;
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
            if (downloaded < MIN_VALID_BYTES) {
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
        for (String name : new String[]{FILE_DEFAULT, FILE_10K, FILE_DEFAULT + ".part", FILE_10K + ".part"}) {
            File f = new File(dir, name);
            if (f.exists()) f.delete();
        }
    }
}