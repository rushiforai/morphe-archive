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
        settleTrial(f);
        // A build that bundles mozc.data (the patch's mozc_data_path option) brings its own
        // dictionary: after each install of it, the bundled file replaces the one in use
        // (the stamp makes that once per install: one imported since then stays).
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
        if (MOZC_FILE_NAME.equals(out.getName())) dropTrial(out);
        replaceFile(tmp, out);
        write(stamp, Long.toString(installed));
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
            install(ctx, tmp, target);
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
            if (!requireGgufMagic) checkDictionary(tmp);
            install(ctx, tmp, target);
        } catch (Throwable t) {
            tmp.delete();
            throw t;
        }
    }

    static boolean deleteFile(File target) {
        beside(target, ".stamp").delete();
        if (MOZC_FILE_NAME.equals(target.getName())) dropTrial(target);
        return !target.exists() || target.delete();
    }

    // ---- a dictionary on trial. An engine that cannot read its dictionary starts without one and
    // types kana only, or ends the process: the one before stays beside the new one (.prev) until
    // the engine converted with it (dictionary_trial.h clears .trying, which says it is on trial).

    private static File beside(File target, String end) {
        return new File(target.getPath() + end);
    }

    /** Puts [tmp] in place of [target], for this install of the app (its own does not come back). */
    static void install(Context ctx, File tmp, File target) throws Exception {
        if (MOZC_FILE_NAME.equals(target.getName())) {
            File prev = beside(target, ".prev"), trying = beside(target, ".trying");
            // One that is still on trial is not what to go back to.
            if (target.isFile() && !trying.isFile()) replaceFile(target, prev);
            write(trying, "new");
            beside(target, ".rejected").delete();
        }
        replaceFile(tmp, target);
        write(beside(target, ".stamp"), Long.toString(ctx.getPackageManager()
            .getPackageInfo(ctx.getPackageName(), 0).lastUpdateTime));
    }

    /** Before the engine starts: the dictionary before comes back when the new one did not work. */
    static void settleTrial(File target) {
        File prev = beside(target, ".prev"), trying = beside(target, ".trying");
        String state = read(trying);
        if (target.isFile() && "new".equals(state)) return;  // its first start is to come
        if (state != null) target.delete();
        if (prev.isFile()) {
            if (target.isFile()) prev.delete();
            else prev.renameTo(target);
        }
        if (state == null) return;
        trying.delete();
        if (!"new".equals(state)) {
            try {
                write(beside(target, ".rejected"), "1");
            } catch (IOException ignored) {
            }
        }
    }

    private static void dropTrial(File target) {
        for (String s : new String[] {".prev", ".trying", ".rejected"}) beside(target, s).delete();
    }

    /** The dictionary installed last did not work, and is not in use. */
    static boolean rejected(File target) {
        return beside(target, ".rejected").isFile() || "started".equals(read(beside(target, ".trying")));
    }

    /**
     * A dictionary of Mozc begins with its mark, and ends with the checksum of what is before it
     * and the file's size (dataset_reader.cc, which does not look at the checksum).
     */
    static void checkDictionary(File f) throws Exception {
        byte[] mark = {(byte) 0xEF, 'M', 'O', 'Z', 'C', '\r', '\n'}, end = new byte[28];
        try (java.io.RandomAccessFile in = new java.io.RandomAccessFile(f, "r")) {
            long size = in.length();
            byte[] begin = new byte[mark.length];
            if (size < mark.length + 36) throw new IOException("選択されたファイルは変換辞書 (mozc.data) ではありません");
            in.readFully(begin);
            if (!java.util.Arrays.equals(begin, mark)) {
                throw new IOException("選択されたファイルは変換辞書 (mozc.data) ではありません");
            }
            in.seek(size - end.length);
            in.readFully(end);
            boolean whole = java.nio.ByteBuffer.wrap(end, 20, 8).getLong() == size;
            if (whole) {
                MessageDigest sha = MessageDigest.getInstance("SHA-1");
                byte[] buf = new byte[1 << 16];
                in.seek(0);
                for (long left = size - end.length; left > 0; ) {
                    int n = in.read(buf, 0, (int) Math.min(buf.length, left));
                    if (n <= 0) throw new IOException("辞書を読み込めませんでした");
                    sha.update(buf, 0, n);
                    left -= n;
                }
                whole = java.util.Arrays.equals(sha.digest(), java.util.Arrays.copyOf(end, 20));
            }
            if (!whole) throw new IOException("変換辞書が壊れています（途中で切れている可能性があります）");
        }
    }

    private static void write(File f, String s) throws IOException {
        try (OutputStream os = new FileOutputStream(f)) {
            os.write(s.getBytes("UTF-8"));
        }
    }

    /** What the small file [f] says; null when there is none. */
    private static String read(File f) {
        if (!f.isFile()) return null;
        try (InputStream in = new java.io.FileInputStream(f)) {
            byte[] buf = new byte[64];
            int n = in.read(buf);
            return n <= 0 ? "" : new String(buf, 0, n, "UTF-8").trim();
        } catch (IOException e) {
            return "";
        }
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
        try {
            return Long.parseLong(String.valueOf(read(stamp)));
        } catch (NumberFormatException e) {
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
