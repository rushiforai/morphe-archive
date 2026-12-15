package dev.mozkey.bridge;

import android.content.Context;
import android.net.Uri;
import android.util.Log;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.MessageDigest;
import java.util.Locale;

/**
 * Manages external Mozkey data files (mozc.data and zenz.gguf) stored in
 * {@code noBackupFilesDir/mozkey/}, supporting GitHub Releases download with SHA-256 verification,
 * SAF local file import, and optional fallback to APK assets.
 */
final class DataAssets {
    private static final String TAG = "MozkeyDataAssets";

    static final String MOZC_FILE_NAME = "mozc.data";
    static final String ZENZ_FILE_NAME = "zenz.gguf";

    static final String MOZC_ASSET_PATH = "mozkey/mozc.data";
    static final String ZENZ_ASSET_PATH = "mozkey/zenz.gguf";

    static final String MOZC_DOWNLOAD_URL =
        "https://github.com/nanbeimerco/Panta-Morphe/releases/download/native-libs-v20/mozc.data";
    static final String ZENZ_DOWNLOAD_URL =
        "https://github.com/nanbeimerco/Panta-Morphe/releases/download/v1.0.0/zenz-v3.2-small-Q5_K_M.gguf";

    static final String MOZC_EXPECTED_SHA256 =
        "1d2f3878f31ae252f71b932dfdaf7eaa2a29fc5ddf2cc12aeeab02d28d506005";
    /**
     * Size of the dictionary at MOZC_DOWNLOAD_URL. An installed mozc.data of another size is
     * an older one (v1.0.0's 19 MB) or the user's own: the settings offer the current one.
     */
    static final long MOZC_EXPECTED_BYTES = 45_634_668L;
    static final String ZENZ_EXPECTED_SHA256 =
        "29c223d4c23327b80fd13ebb5ab2555057a46317997d5da391584ffbef0db673";

    private static final long MIN_VALID_BYTES = 1024L * 1024L; // 1 MB sanity floor
    private static final int MAX_REDIRECTS = 6;

    interface ProgressListener {
        void onProgress(long downloadedBytes, long totalBytes);
    }

    private DataAssets() {}

    static File dataDir(Context ctx) {
        File dir = new File(ctx.getNoBackupFilesDir(), "mozkey");
        if (!dir.isDirectory()) {
            dir.mkdirs();
        }
        return dir;
    }

    static File mozcFile(Context ctx) {
        return new File(dataDir(ctx), MOZC_FILE_NAME);
    }

    static File zenzFile(Context ctx) {
        return new File(dataDir(ctx), ZENZ_FILE_NAME);
    }

    static boolean hasMozcData(Context ctx) {
        File f = mozcFile(ctx);
        return (f.isFile() && f.length() >= MIN_VALID_BYTES) || hasAsset(ctx, MOZC_ASSET_PATH);
    }

    static boolean hasZenzModel(Context ctx) {
        File f = zenzFile(ctx);
        return (f.isFile() && f.length() >= MIN_VALID_BYTES) || hasAsset(ctx, ZENZ_ASSET_PATH);
    }

    static File resolveMozcData(Context ctx) {
        File f = mozcFile(ctx);
        // A build that bundles mozc.data (the patch's mozc_data_path option) brings its own
        // dictionary: after each install of it, the bundled file replaces the one in use
        // (extractAsset's stamp makes that once per install).
        if (hasAsset(ctx, MOZC_ASSET_PATH)) {
            try {
                return extractAsset(ctx, MOZC_ASSET_PATH, f);
            } catch (Throwable t) {
                Log.w(TAG, "Failed extracting bundled mozc.data", t);
            }
        }
        if (f.isFile() && f.length() >= MIN_VALID_BYTES) {
            return f;
        }
        return null;
    }

    static File resolveZenzModel(Context ctx) {
        File f = zenzFile(ctx);
        if (f.isFile() && f.length() >= MIN_VALID_BYTES) {
            return f;
        }
        if (hasAsset(ctx, ZENZ_ASSET_PATH)) {
            try {
                return extractAsset(ctx, ZENZ_ASSET_PATH, f);
            } catch (Throwable t) {
                Log.w(TAG, "Failed extracting bundled zenz.gguf", t);
            }
        }
        return null;
    }

    static boolean hasAsset(Context ctx, String assetPath) {
        try (InputStream ignored = ctx.getAssets().open(assetPath)) {
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    static File extractAsset(Context ctx, String assetPath, File out) throws Exception {
        long installed = ctx.getPackageManager()
            .getPackageInfo(ctx.getPackageName(), 0).lastUpdateTime;
        File stamp = new File(out.getPath() + ".stamp");
        if (out.isFile() && stamp.isFile() && readStamp(stamp) == installed) {
            return out;
        }
        File parent = out.getParentFile();
        if (parent != null && !parent.isDirectory()) {
            parent.mkdirs();
        }
        File tmp = new File(out.getPath() + ".tmp");
        try (InputStream in = ctx.getAssets().open(assetPath);
             OutputStream os = new FileOutputStream(tmp)) {
            byte[] buf = new byte[1 << 16];
            int n;
            while ((n = in.read(buf)) > 0) {
                os.write(buf, 0, n);
            }
        }
        replaceFile(tmp, out);
        try (OutputStream os = new FileOutputStream(stamp)) {
            os.write(Long.toString(installed).getBytes("UTF-8"));
        }
        return out;
    }

    static void downloadFile(
        Context ctx,
        String urlStr,
        File target,
        String expectedSha256,
        boolean requireGgufMagic,
        ProgressListener listener
    ) throws Exception {
        File parent = target.getParentFile();
        if (parent != null && !parent.isDirectory() && !parent.mkdirs()) {
            throw new IOException("ディレクトリを作成できませんでした: " + parent);
        }
        File tmp = new File(target.getPath() + ".dl.tmp");
        HttpURLConnection conn = openFollowingRedirects(urlStr);
        try {
            int code = conn.getResponseCode();
            if (code != HttpURLConnection.HTTP_OK) {
                throw new IOException("HTTP エラー (" + code + "): リリースにファイルが見つかりません");
            }
            long total = conn.getContentLengthLong();
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            long copied = 0;
            byte[] header = new byte[4];
            int headerFilled = 0;
            try (InputStream in = new BufferedInputStream(conn.getInputStream(), 1 << 16);
                 OutputStream os = new FileOutputStream(tmp)) {
                byte[] buf = new byte[1 << 16];
                int n;
                long lastNotify = 0;
                while ((n = in.read(buf)) > 0) {
                    if (headerFilled < 4) {
                        int take = Math.min(4 - headerFilled, n);
                        System.arraycopy(buf, 0, header, headerFilled, take);
                        headerFilled += take;
                    }
                    digest.update(buf, 0, n);
                    os.write(buf, 0, n);
                    copied += n;
                    long now = System.currentTimeMillis();
                    if (listener != null && (now - lastNotify >= 120 || (total > 0 && copied >= total))) {
                        lastNotify = now;
                        listener.onProgress(copied, total);
                    }
                }
            }
            if (copied < MIN_VALID_BYTES) {
                tmp.delete();
                throw new IOException("ファイルサイズが小さすぎます (" + formatSize(copied) + ")");
            }
            if (requireGgufMagic && !isGgufHeader(header, headerFilled)) {
                tmp.delete();
                throw new IOException("GGUF モデル形式ではありません");
            }
            if (expectedSha256 != null && !expectedSha256.isEmpty()) {
                String actual = toHex(digest.digest());
                if (!expectedSha256.equalsIgnoreCase(actual)) {
                    tmp.delete();
                    throw new IOException("SHA-256 検証に失敗しました（通信破損の可能性があります）");
                }
            }
            replaceFile(tmp, target);
            new File(target.getPath() + ".stamp").delete();
        } catch (Throwable t) {
            tmp.delete();
            throw t;
        } finally {
            conn.disconnect();
        }
    }

    static void importFromUri(
        Context ctx,
        Uri uri,
        File target,
        boolean requireGgufMagic,
        ProgressListener listener
    ) throws Exception {
        File parent = target.getParentFile();
        if (parent != null && !parent.isDirectory() && !parent.mkdirs()) {
            throw new IOException("ディレクトリを作成できませんでした: " + parent);
        }
        File tmp = new File(target.getPath() + ".import.tmp");
        try (InputStream raw = ctx.getContentResolver().openInputStream(uri)) {
            if (raw == null) {
                throw new IOException("選択されたファイルを開けませんでした");
            }
            long copied = 0;
            byte[] header = new byte[4];
            int headerFilled = 0;
            try (InputStream in = new BufferedInputStream(raw, 1 << 16);
                 OutputStream os = new FileOutputStream(tmp)) {
                byte[] buf = new byte[1 << 16];
                int n;
                long lastNotify = 0;
                while ((n = in.read(buf)) > 0) {
                    if (headerFilled < 4) {
                        int take = Math.min(4 - headerFilled, n);
                        System.arraycopy(buf, 0, header, headerFilled, take);
                        headerFilled += take;
                    }
                    os.write(buf, 0, n);
                    copied += n;
                    long now = System.currentTimeMillis();
                    if (listener != null && now - lastNotify >= 120) {
                        lastNotify = now;
                        listener.onProgress(copied, -1);
                    }
                }
            }
            if (copied < MIN_VALID_BYTES) {
                tmp.delete();
                throw new IOException("ファイルサイズが小さすぎます（正しいファイルか確認してください）");
            }
            if (requireGgufMagic && !isGgufHeader(header, headerFilled)) {
                tmp.delete();
                throw new IOException("選択されたファイルは GGUF モデル (.gguf) ではありません");
            }
            replaceFile(tmp, target);
            new File(target.getPath() + ".stamp").delete();
        } catch (Throwable t) {
            tmp.delete();
            throw t;
        }
    }

    static boolean deleteFile(File target) {
        new File(target.getPath() + ".stamp").delete();
        return !target.exists() || target.delete();
    }

    static String formatSize(long bytes) {
        if (bytes < 1024L) return bytes + " B";
        if (bytes < 1024L * 1024L) return String.format(Locale.US, "%.1f KB", bytes / 1024.0);
        return String.format(Locale.US, "%.1f MB", bytes / (1024.0 * 1024.0));
    }

    private static HttpURLConnection openFollowingRedirects(String urlStr) throws IOException {
        String current = urlStr;
        for (int i = 0; i < MAX_REDIRECTS; i++) {
            HttpURLConnection conn = (HttpURLConnection) new URL(current).openConnection();
            conn.setInstanceFollowRedirects(false);
            conn.setConnectTimeout(15000);
            conn.setReadTimeout(30000);
            conn.setRequestProperty("User-Agent", "Panta-Morphe/1.0");
            int code = conn.getResponseCode();
            if (code == HttpURLConnection.HTTP_MOVED_PERM
                || code == HttpURLConnection.HTTP_MOVED_TEMP
                || code == HttpURLConnection.HTTP_SEE_OTHER
                || code == 307
                || code == 308) {
                String loc = conn.getHeaderField("Location");
                conn.disconnect();
                if (loc == null || loc.isEmpty()) {
                    throw new IOException("リダイレクト先が空です");
                }
                current = new URL(new URL(current), loc).toString();
                continue;
            }
            return conn;
        }
        throw new IOException("リダイレクト回数が上限を超えました");
    }

    private static boolean isGgufHeader(byte[] h, int len) {
        return len >= 4 && h[0] == 'G' && h[1] == 'G' && h[2] == 'U' && h[3] == 'F';
    }

    private static void replaceFile(File tmp, File target) throws IOException {
        if (target.exists() && !target.delete()) {
            throw new IOException("既存ファイルを上書きできませんでした: " + target);
        }
        if (!tmp.renameTo(target)) {
            throw new IOException("ファイル配置に失敗しました: " + target);
        }
    }

    private static long readStamp(File stamp) {
        try (InputStream in = new java.io.FileInputStream(stamp)) {
            byte[] buf = new byte[64];
            int n = in.read(buf);
            if (n <= 0) return -1;
            return Long.parseLong(new String(buf, 0, n, "UTF-8").trim());
        } catch (Exception e) {
            return -1;
        }
    }

    private static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(Character.forDigit((b >>> 4) & 0xF, 16));
            sb.append(Character.forDigit(b & 0xF, 16));
        }
        return sb.toString();
    }
}
