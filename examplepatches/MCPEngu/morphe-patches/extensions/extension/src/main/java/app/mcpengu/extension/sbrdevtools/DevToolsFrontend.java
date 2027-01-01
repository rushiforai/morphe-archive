package app.mcpengu.extension.sbrdevtools;

import android.content.Context;
import android.util.Log;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

/**
 * The DevTools frontend files (what Chrome serves at devtools://devtools/bundled/).
 *
 * Samsung ships none, so the patch bundles the frontend matching the browser's Chromium
 * revision under {@code assets/sbdt-frontend/} (with a {@code REVISION} file). A file the
 * bundle lacks, or every file when the browser runs a different revision, is downloaded
 * once from chrome-devtools-frontend.appspot.com and kept in {@code files/sbdt-frontend/<rev>/},
 * so a browser update keeps working (online the first time) and never mixes revisions.
 */
final class DevToolsFrontend {
    private static final String TAG = "app.mcpengu.sbdt";
    private static final String ASSETS = "sbdt-frontend/";
    private static final String HOSTED = "https://chrome-devtools-frontend.appspot.com/serve_rev/@";

    private static final int MAX_ASSET_BYTES = 16 * 1024 * 1024;

    private final Context context;
    private final String revision;
    private final boolean bundled;
    private final File cacheRoot;
    private final String cacheRootCanon;

    DevToolsFrontend(Context context, String revision) {
        this.context = context.getApplicationContext();
        this.revision = (revision != null && revision.matches("[0-9a-f]{40}")) ? revision : "";
        File root = this.revision.isEmpty()
                ? null
                : new File(this.context.getFilesDir(), "sbdt-frontend/" + this.revision);
        String canon = null;
        if (root != null) {
            try {
                canon = root.getCanonicalPath() + File.separator;
            } catch (IOException ignored) {
                root = null;
            }
        }
        this.cacheRoot = root;
        this.cacheRootCanon = canon;
        String bundledRevision = null;
        try (InputStream in = this.context.getAssets().open(ASSETS + "REVISION")) {
            bundledRevision = new String(readAll(in), StandardCharsets.US_ASCII).trim();
        } catch (IOException ignored) {
        }
        bundled = !this.revision.isEmpty() && this.revision.equals(bundledRevision);
        Log.i(TAG, "frontend: rev " + this.revision + (bundled ? " (bundled)"
                : " (bundled " + bundledRevision + ", downloading as needed)"));
    }

    /**
     * The frontend declares no viewport, which a phone lays out at 980 CSS px and scales down.
     * Chrome only ever shows it in a desktop window; here it is the tab's own document.
     */
    private static final String VIEWPORT =
            "<meta name=\"viewport\" content=\"width=device-width, initial-scale=1\">";

    /** File contents for a path below bundled/, or null when it does not exist. */
    byte[] read(String path) {
        byte[] data = readFile(path);
        return data != null && path.endsWith(".html") ? withViewport(data) : data;
    }

    private static byte[] withViewport(byte[] html) {
        String text = new String(html, StandardCharsets.UTF_8);
        if (text.contains("name=\"viewport\"")) return html;
        int charset = text.indexOf("<meta charset");
        if (charset < 0) return html;
        int at = text.indexOf('>', charset) + 1;
        return (text.substring(0, at) + VIEWPORT + text.substring(at))
                .getBytes(StandardCharsets.UTF_8);
    }

    private byte[] readFile(String path) {
        if (!isSafe(path)) return null;
        if (bundled) {
            try (InputStream in = context.getAssets().open(ASSETS + path)) {
                return readAll(in);
            } catch (IOException ignored) {
                // Not in the bundle: try the cache and the hosted copy below.
            }
        }
        if (cacheRoot == null || cacheRootCanon == null) return null;
        File cached = new File(cacheRoot, path);
        try {
            if (!cached.getCanonicalPath().startsWith(cacheRootCanon)) return null;
        } catch (IOException e) {
            return null;
        }
        if (cached.isFile()) {
            try (InputStream in = new FileInputStream(cached)) {
                return readAll(in);
            } catch (IOException ignored) {
            }
        }
        byte[] data = download(path);
        if (data != null) {
            File parent = cached.getParentFile();
            if (parent != null) parent.mkdirs();
            File temp = null;
            try {
                temp = File.createTempFile("sbdt_", ".tmp", parent);
                try (FileOutputStream out = new FileOutputStream(temp)) {
                    out.write(data);
                }
                if (!temp.renameTo(cached)) temp.delete();
            } catch (IOException e) {
                Log.i(TAG, "frontend: cache write failed: " + e);
                if (temp != null) temp.delete();
            }
        }
        return data;
    }

    private byte[] download(String path) {
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) new URL(HOSTED + revision + "/" + path).openConnection();
            connection.setInstanceFollowRedirects(false);
            connection.setConnectTimeout(15000);
            connection.setReadTimeout(30000);
            if (connection.getResponseCode() != 200) {
                Log.i(TAG, "frontend: " + path + " not found (" + connection.getResponseCode() + ")");
                return null;
            }
            try (InputStream in = connection.getInputStream()) {
                byte[] data = readAll(in);
                Log.i(TAG, "frontend: downloaded " + path + " (" + data.length + " bytes)");
                return data;
            }
        } catch (IOException e) {
            Log.i(TAG, "frontend: download of " + path + " failed: " + e);
            return null;
        } finally {
            if (connection != null) connection.disconnect();
        }
    }

    /** Relative paths only, strictly matching {@code ^[A-Za-z0-9._/@-]+$} without . or .. segments. */
    static boolean isSafe(String path) {
        if (path == null || path.isEmpty() || path.charAt(0) == '/') return false;
        int segStart = 0;
        int len = path.length();
        for (int i = 0; i <= len; i++) {
            if (i == len || path.charAt(i) == '/') {
                int segLen = i - segStart;
                if (segLen == 0) return false;
                if (segLen == 1 && path.charAt(segStart) == '.') return false;
                if (segLen == 2 && path.charAt(segStart) == '.' && path.charAt(segStart + 1) == '.') {
                    return false;
                }
                segStart = i + 1;
                continue;
            }
            char ch = path.charAt(i);
            boolean ok = (ch >= 'A' && ch <= 'Z')
                    || (ch >= 'a' && ch <= 'z')
                    || (ch >= '0' && ch <= '9')
                    || ch == '.' || ch == '_' || ch == '@' || ch == '-';
            if (!ok) return false;
        }
        return true;
    }

    static String contentType(String path) {
        String ext = path.substring(path.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
        switch (ext) {
            case "html": return "text/html; charset=utf-8";
            case "js":
            case "mjs": return "text/javascript; charset=utf-8";
            case "css": return "text/css; charset=utf-8";
            case "json":
            case "map": return "application/json; charset=utf-8";
            case "svg": return "image/svg+xml";
            case "png": return "image/png";
            case "avif": return "image/avif";
            case "gif": return "image/gif";
            case "woff2": return "font/woff2";
            case "wasm": return "application/wasm";
            default: return "application/octet-stream";
        }
    }

    private static byte[] readAll(InputStream in) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buf = new byte[16384];
        int total = 0;
        int n;
        while ((n = in.read(buf)) > 0) {
            total += n;
            if (total > MAX_ASSET_BYTES) {
                throw new IOException("frontend asset exceeds 16 MB cap");
            }
            out.write(buf, 0, n);
        }
        return out.toByteArray();
    }
}
