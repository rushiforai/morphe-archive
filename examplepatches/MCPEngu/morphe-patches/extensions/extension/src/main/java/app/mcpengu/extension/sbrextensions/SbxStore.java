package app.mcpengu.extension.sbrextensions;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Registry of user-installed extensions: id -> {name, version, path, idp}.
 *
 * Samsung's native installer persists installed CRXs itself, but the registry lets the
 * boot hook distinguish "extension the user installed through us" (re-install / remove it)
 * from Samsung's own default CRXs, and survives the native profile being reset.
 */
final class SbxStore {
    private static final String DIR = "sbrextensions";
    private static final long MAX_REGISTRY_BYTES = 16L * 1024 * 1024;
    private static JSONObject cachedRegistry;
    private static long cachedLen = -1L;
    private static long cachedMtime = -1L;
    private static String cachedPath;

    private SbxStore() { }

    static File dir(android.content.Context c) {
        File d = new File(c.getFilesDir(), DIR);
        if (!d.isDirectory()) d.mkdirs();
        return d;
    }

    static File crxDir(android.content.Context c) {
        File d = new File(dir(c), "crx");
        if (!d.isDirectory()) d.mkdirs();
        return d;
    }

    static File registryFile(android.content.Context c) {
        return new File(dir(c), "registry.json");
    }

    static synchronized JSONObject load(android.content.Context c) {
        try {
            File f = registryFile(c);
            if (!f.isFile()) return new JSONObject();
            long len = f.length();
            if (len <= 0 || len > MAX_REGISTRY_BYTES) return new JSONObject();
            long mtime = f.lastModified();
            String path = f.getAbsolutePath();
            if (cachedRegistry != null && len == cachedLen && mtime == cachedMtime
                    && path.equals(cachedPath)) {
                return cachedRegistry;
            }
            byte[] buf = new byte[(int) len];
            int off = 0;
            try (FileInputStream in = new FileInputStream(f)) {
                while (off < buf.length) {
                    int n = in.read(buf, off, buf.length - off);
                    if (n < 0) break;
                    off += n;
                }
            }
            JSONObject obj = new JSONObject(new String(buf, 0, off, StandardCharsets.UTF_8));
            cachedRegistry = obj;
            cachedLen = len;
            cachedMtime = mtime;
            cachedPath = path;
            return obj;
        } catch (Exception e) {
            return new JSONObject();
        }
    }

    static synchronized void save(android.content.Context c, JSONObject registry) {
        cachedRegistry = null;
        cachedLen = -1L;
        cachedMtime = -1L;
        try {
            File f = registryFile(c);
            File tmp = new File(f.getParentFile(), "registry.json.tmp");
            byte[] data = registry.toString().getBytes(StandardCharsets.UTF_8);
            try (FileOutputStream out = new FileOutputStream(tmp)) {
                out.write(data);
            }
            if (!tmp.renameTo(f)) {
                try (FileOutputStream out = new FileOutputStream(f)) {
                    out.write(data);
                }
                tmp.delete();
            }
            cachedRegistry = registry;
            cachedLen = f.length();
            cachedMtime = f.lastModified();
            cachedPath = f.getAbsolutePath();
        } catch (IOException ignored) {
        }
    }

    static synchronized void put(android.content.Context c, String id, JSONObject entry) {
        JSONObject registry = load(c);
        try {
            registry.put(id, entry);
        } catch (Exception ignored) {
        }
        save(c, registry);
    }

    static synchronized void remove(android.content.Context c, String id) {
        JSONObject registry = load(c);
        registry.remove(id);
        save(c, registry);
        File crx = crxFile(c, id);
        if (crx != null) crx.delete();
    }

    static synchronized JSONObject entry(android.content.Context c, String id) {
        return load(c).optJSONObject(id);
    }

    static synchronized JSONArray ids(android.content.Context c) {
        JSONArray names = load(c).names();
        return names != null ? names : new JSONArray();
    }

    static File crxFile(android.content.Context c, String id) {
        if (id == null || id.isEmpty() || id.contains("/") || id.contains("\\")
                || id.contains("..") || id.indexOf('\0') >= 0) {
            throw new IllegalArgumentException("invalid extension id");
        }
        return new File(crxDir(c), id + ".crx");
    }
}
