package app.larptok.extension;

import android.content.Context;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;

/**
 * The Hub's on/off switches, kept in files/larptok/settings.json. Not in shared_prefs: TikTok's
 * launch-crash cleanup deletes preference files it doesn't know. Read once, then from memory.
 */
public final class LarptokSettings {
    /** Blue verified badge on your own profile. */
    public static final String FAKE_VERIFIED = "fake_verified";

    private static final String FILE = "settings.json";
    private static volatile JSONObject values;

    private LarptokSettings() {
    }

    public static boolean get(String key, boolean fallback) {
        JSONObject json = load();
        return json == null ? fallback : json.optBoolean(key, fallback);
    }

    public static String getString(String key, String fallback) {
        JSONObject json = load();
        if (json == null || !json.has(key) || json.isNull(key)) return fallback;
        return json.optString(key, fallback);
    }

    public static int getInt(String key, int fallback) {
        JSONObject json = load();
        return json == null ? fallback : json.optInt(key, fallback);
    }

    public static float getFloat(String key, float fallback) {
        JSONObject json = load();
        return json == null ? fallback : (float) json.optDouble(key, fallback);
    }

    public static void set(String key, boolean value) {
        put(key, value);
    }

    public static void setString(String key, String value) {
        put(key, value == null ? JSONObject.NULL : value);
    }

    public static void setInt(String key, int value) {
        put(key, value);
    }

    public static void setFloat(String key, float value) {
        put(key, (double) value);
    }

    /** Bumped on every change, so readers that cache derived values know to rebuild. */
    private static volatile int version;

    public static int version() {
        return version;
    }

    private static synchronized void put(String key, Object value) {
        JSONObject json = load();
        if (json == null) return;
        try {
            JSONObject next = new JSONObject(json.toString());
            next.put(key, value);
            values = next;
            version++;
            scheduleWrite();
        } catch (Throwable t) {
            LarptokLog.e("Could not save setting " + key, t);
        }
    }

    private static JSONObject load() {
        JSONObject json = values;
        if (json != null) return json;
        synchronized (LarptokSettings.class) {
            if (values != null) return values;
            File file = file();
            if (file == null) return null; // No context yet; ask again later.
            JSONObject loaded = new JSONObject();
            if (file.exists()) {
                try {
                    loaded = new JSONObject(read(file));
                } catch (Throwable t) {
                    LarptokLog.e("Could not read " + FILE, t);
                }
            }
            values = loaded;
            return loaded;
        }
    }

    private static android.os.Handler writer;
    private static final Runnable WRITE = new Runnable() {
        @Override
        public void run() {
            try {
                JSONObject json = values;
                if (json != null) write(json);
            } catch (Throwable t) {
                LarptokLog.e("Could not write " + FILE, t);
            }
        }
    };

    /** Writes pending changes now (before TikTok is restarted). */
    public static synchronized void flush() {
        if (writer != null) writer.removeCallbacks(WRITE);
        WRITE.run();
    }

    /** Saves a moment later on a background thread, so a dragged slider writes once. */
    private static synchronized void scheduleWrite() {
        if (writer == null) {
            android.os.HandlerThread thread = new android.os.HandlerThread("Larptok-Settings");
            thread.start();
            writer = new android.os.Handler(thread.getLooper());
        }
        writer.removeCallbacks(WRITE);
        writer.postDelayed(WRITE, 300);
    }

    private static void write(JSONObject json) throws Exception {
        File file = file();
        if (file == null) return;
        File temp = new File(file.getPath() + ".tmp");
        FileOutputStream out = new FileOutputStream(temp);
        try {
            out.write(json.toString().getBytes("UTF-8"));
            out.getFD().sync();
        } finally {
            out.close();
        }
        if (!temp.renameTo(file)) throw new IllegalStateException("rename failed");
    }

    private static File file() {
        Context context = LarptokApp.context();
        if (context == null) return null;
        File dir = new File(context.getFilesDir(), "larptok");
        if (!dir.isDirectory() && !dir.mkdirs()) return null;
        return new File(dir, FILE);
    }

    private static String read(File file) throws Exception {
        InputStream in = new FileInputStream(file);
        try {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            int n;
            while ((n = in.read(buffer)) > 0) bytes.write(buffer, 0, n);
            return bytes.toString("UTF-8");
        } finally {
            in.close();
        }
    }
}
