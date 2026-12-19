package app.larptok.extension.videolarp;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import app.larptok.extension.LarptokApp;
import app.larptok.extension.LarptokLog;

/**
 * Every larped video, kept in files/larptok/video_larp.json. Not in shared_prefs: TikTok's
 * launch-crash cleanup deletes preference files it doesn't know.
 *
 * TikTok asks for counts and captions many times a second while scrolling, so reads go to an
 * immutable map that a save swaps out whole; nothing is locked or parsed on that path.
 */
public final class LarpStore {
    private static final String DIR = "larptok";
    private static final String FILE = "video_larp.json";

    private static volatile Map<String, Larp> larps;
    private static volatile boolean enabled = true;
    /** Bumped on every change, so caches built from the larps know to rebuild. */
    private static volatile int version;

    public static int version() {
        return version;
    }

    private LarpStore() {
    }

    /** The larp for [aid], or null when there is none or Video Larp is off. */
    public static Larp get(String aid) {
        if (aid == null) return null;
        Map<String, Larp> map = larps;
        if (map == null) map = load();
        if (!enabled || map.isEmpty()) return null;
        return map.get(aid);
    }

    /** The saved larp for [aid] even while Video Larp is off, for the editor. */
    public static Larp saved(String aid) {
        Map<String, Larp> map = larps;
        if (map == null) map = load();
        return aid == null ? null : map.get(aid);
    }

    /** Whether anything is larped and shown: the cheap first check of every hook. */
    public static boolean any() {
        Map<String, Larp> map = larps;
        if (map == null) map = load();
        return enabled && !map.isEmpty();
    }

    public static boolean enabled() {
        if (larps == null) load();
        return enabled;
    }

    public static synchronized void setEnabled(boolean on) {
        if (larps == null) load();
        enabled = on;
        version++;
        write();
    }

    /** Newest first. */
    public static List<Larp> all() {
        Map<String, Larp> map = larps;
        if (map == null) map = load();
        List<Larp> list = new ArrayList<Larp>(map.values());
        Collections.sort(list, new Comparator<Larp>() {
            @Override
            public int compare(Larp a, Larp b) {
                return Long.compare(b.updated, a.updated);
            }
        });
        return list;
    }

    public static synchronized void put(Larp larp) {
        Map<String, Larp> next = new HashMap<String, Larp>(current());
        if (larp.isEmpty()) next.remove(larp.aid);
        else next.put(larp.aid, larp);
        larps = Collections.unmodifiableMap(next);
        version++;
        write();
    }

    public static synchronized void remove(String aid) {
        Map<String, Larp> next = new HashMap<String, Larp>(current());
        if (next.remove(aid) == null) return;
        larps = Collections.unmodifiableMap(next);
        version++;
        write();
    }

    public static synchronized void clear() {
        larps = Collections.unmodifiableMap(new HashMap<String, Larp>());
        version++;
        write();
    }

    private static Map<String, Larp> current() {
        Map<String, Larp> map = larps;
        return map != null ? map : load();
    }

    private static synchronized Map<String, Larp> load() {
        if (larps != null) return larps;
        Map<String, Larp> map = new HashMap<String, Larp>();
        File file = file();
        if (file == null) {
            // No context yet: answer "nothing larped" without caching, so a later call loads.
            return Collections.emptyMap();
        }
        if (file.exists()) {
            try {
                JSONObject json = new JSONObject(read(file));
                enabled = json.optBoolean("enabled", true);
                JSONArray videos = json.optJSONArray("videos");
                if (videos != null) {
                    for (int i = 0; i < videos.length(); i++) {
                        Larp larp = Larp.fromJson(videos.getJSONObject(i));
                        if (!larp.aid.isEmpty()) map.put(larp.aid, larp);
                    }
                }
            } catch (Throwable t) {
                LarptokLog.e("Could not read " + FILE, t);
            }
        }
        larps = Collections.unmodifiableMap(map);
        LarptokLog.i("Video Larp loaded: " + map.size() + " video(s), " + (enabled ? "on" : "off"));
        return larps;
    }

    private static void write() {
        File file = file();
        if (file == null) return;
        try {
            JSONObject json = new JSONObject();
            json.put("enabled", enabled);
            JSONArray videos = new JSONArray();
            for (Larp larp : current().values()) videos.put(larp.toJson());
            json.put("videos", videos);
            File temp = new File(file.getPath() + ".tmp");
            FileOutputStream out = new FileOutputStream(temp);
            try {
                out.write(json.toString().getBytes("UTF-8"));
                out.getFD().sync();
            } finally {
                out.close();
            }
            if (!temp.renameTo(file)) throw new IllegalStateException("rename failed");
        } catch (Throwable t) {
            LarptokLog.e("Could not write " + FILE, t);
        }
    }

    private static File file() {
        Context context = LarptokApp.context();
        if (context == null) return null;
        File dir = new File(context.getFilesDir(), DIR);
        if (!dir.isDirectory() && !dir.mkdirs()) return null;
        return new File(dir, FILE);
    }

    private static String read(File file) throws Exception {
        InputStream in = new FileInputStream(file);
        try {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            int n;
            while ((n = in.read(buffer)) > 0) bytes.write(buffer, 0, n);
            return bytes.toString("UTF-8");
        } finally {
            in.close();
        }
    }
}
