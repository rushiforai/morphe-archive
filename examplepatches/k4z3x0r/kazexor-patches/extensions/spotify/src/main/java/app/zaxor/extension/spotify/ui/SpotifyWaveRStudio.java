// extensions/spotify/src/main/java/app/zaxor/extension/spotify/ui/SpotifyWaveRStudio.java
// Java / Android API 26+ / Zero-DRM Wave R Studio: Grayscale Focus Mode, Offline Track Notes Vault, Symlink-Safe Cache Cleaner & Non-Root Proxy

package app.zaxor.extension.spotify.ui;

import android.app.Activity;
import android.content.Context;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;
import android.view.View;
import android.view.Window;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Proxy;
import java.net.ProxySelector;
import java.net.SocketAddress;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.WeakHashMap;

import app.zaxor.extension.spotify.SpotifySettings;
import app.zaxor.extension.spotify.SpotifySettingsActivity;

@SuppressWarnings("unused")
public final class SpotifyWaveRStudio {

    public static final String KEY_PROXY_TYPE = "sp_waver_proxy_type";
    public static final String KEY_PROXY_HOST = "sp_waver_proxy_host";
    public static final String KEY_PROXY_PORT = "sp_waver_proxy_port";
    public static final String KEY_TRACK_NOTES_JSON = "sp_waver_track_notes_json";
    public static final int MAX_TRACK_NOTES = 100;

    private static final Set<View> OWNED_MONOCHROME = Collections.newSetFromMap(new WeakHashMap<>());
    private static volatile Paint monochromePaint;
    private static volatile ProxySelector originalSelector;
    private static volatile boolean proxyInstalled;

    public static final class TrackNote {
        public final long id;
        public final String trackTitle;
        public final String artist;
        public final String note;
        public final long createdAtMs;

        public TrackNote(long id, String trackTitle, String artist, String note, long createdAtMs) {
            this.id = id;
            this.trackTitle = trackTitle;
            this.artist = artist;
            this.note = note;
            this.createdAtMs = createdAtMs;
        }
    }

    private SpotifyWaveRStudio() {
    }

    // ---- 1. Grayscale Focus Listening Mode ----

    public static void applyMonochrome(Activity activity) {
        if (activity == null || activity.isFinishing() || activity instanceof SpotifySettingsActivity) return;
        Window w = activity.getWindow();
        if (w == null) return;
        View decor = w.getDecorView();
        if (decor == null) return;
        boolean want = SpotifySettings.isActive("grayscale_focus_mode");
        try {
            if (want) {
                Paint p = monochromePaint;
                if (p == null) {
                    p = new Paint();
                    ColorMatrix cm = new ColorMatrix();
                    cm.setSaturation(0f);
                    p.setColorFilter(new ColorMatrixColorFilter(cm));
                    monochromePaint = p;
                }
                decor.setLayerType(View.LAYER_TYPE_HARDWARE, p);
                synchronized (OWNED_MONOCHROME) {
                    OWNED_MONOCHROME.add(decor);
                }
            } else {
                boolean owned;
                synchronized (OWNED_MONOCHROME) {
                    owned = OWNED_MONOCHROME.remove(decor);
                }
                if (owned) {
                    decor.setLayerType(View.LAYER_TYPE_NONE, null);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    // ---- 2. Offline Track & Lyrics Notes Vault ----

    public static List<TrackNote> listTrackNotes() {
        List<TrackNote> out = new ArrayList<>();
        String raw = SpotifySettings.getString(KEY_TRACK_NOTES_JSON, "");
        if (raw == null || raw.isEmpty()) return out;
        try {
            JSONArray arr = new JSONArray(raw);
            int n = Math.min(arr.length(), MAX_TRACK_NOTES);
            for (int i = 0; i < n; i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o == null) continue;
                out.add(new TrackNote(
                        o.optLong("id", i + 1L),
                        o.optString("track", ""),
                        o.optString("artist", ""),
                        o.optString("note", ""),
                        o.optLong("ts", 0L)));
            }
        } catch (Throwable ignored) {
        }
        return out;
    }

    public static boolean addTrackNote(String trackTitle, String artist, String note) {
        String t = trackTitle != null ? trackTitle.trim() : "";
        String a = artist != null ? artist.trim() : "";
        String n = note != null ? note.trim() : "";
        if (t.isEmpty() && n.isEmpty()) return false;
        List<TrackNote> cur = listTrackNotes();
        long id = System.currentTimeMillis();
        for (TrackNote item : cur) {
            if (item.id >= id) id = item.id + 1L;
        }
        cur.add(0, new TrackNote(id, t, a, n, System.currentTimeMillis()));
        while (cur.size() > MAX_TRACK_NOTES) cur.remove(cur.size() - 1);
        return saveTrackNotes(cur);
    }

    public static String exportNotesPlainText() {
        List<TrackNote> all = listTrackNotes();
        if (all.isEmpty()) return "";
        StringBuilder sb = new StringBuilder("# Spotify X0R Offline Track Notes\n\n");
        for (TrackNote tn : all) {
            sb.append("- ").append(tn.trackTitle);
            if (!tn.artist.isEmpty()) sb.append(" — ").append(tn.artist);
            sb.append("\n");
            if (!tn.note.isEmpty()) sb.append("  ").append(tn.note).append("\n");
            sb.append("\n");
        }
        return sb.toString();
    }

    private static boolean saveTrackNotes(List<TrackNote> list) {
        try {
            JSONArray arr = new JSONArray();
            for (TrackNote tn : list) {
                JSONObject o = new JSONObject();
                o.put("id", tn.id);
                o.put("track", tn.trackTitle);
                o.put("artist", tn.artist);
                o.put("note", tn.note);
                o.put("ts", tn.createdAtMs);
                arr.put(o);
            }
            SpotifySettings.putString(KEY_TRACK_NOTES_JSON, arr.toString());
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    // ---- 3. Symlink-Safe Temporary Cache Cleaner (Never Touches Offline Downloads or Login) ----

    public static long measureTempCacheBytes(Context ctx) {
        if (ctx == null) return 0L;
        long total = 0L;
        total += measureDirSafe(ctx.getCacheDir());
        total += measureDirSafe(ctx.getExternalCacheDir());
        return total;
    }

    public static long clearTempCacheSafe(Context ctx) {
        if (ctx == null || !SpotifySettings.isActive("storage_cache_cleaner")) return 0L;
        long freed = 0L;
        freed += clearDirSafe(ctx.getCacheDir());
        freed += clearDirSafe(ctx.getExternalCacheDir());
        return freed;
    }

    private static long measureDirSafe(File root) {
        if (root == null || !root.exists()) return 0L;
        try {
            Path p = root.toPath();
            if (Files.isSymbolicLink(p)) return 0L;
            if (!root.isDirectory()) return root.length();
            long sum = 0L;
            File[] children = root.listFiles();
            if (children != null) {
                for (File c : children) {
                    sum += measureDirSafe(c);
                }
            }
            return sum;
        } catch (Throwable ignored) {
            return 0L;
        }
    }

    private static long clearDirSafe(File dir) {
        if (dir == null || !dir.isDirectory()) return 0L;
        long freed = 0L;
        File[] children = dir.listFiles();
        if (children == null) return 0L;
        for (File c : children) {
            try {
                Path cp = c.toPath();
                if (Files.isSymbolicLink(cp)) continue;
                String name = c.getName().toLowerCase(Locale.ROOT);
                // Strictly preserve Spotify offline encrypted track storage & auth caches
                if (name.contains("storage") || name.contains("offline") || name.contains("auth")) continue;
                if (Files.isDirectory(cp, LinkOption.NOFOLLOW_LINKS)) {
                    freed += clearDirSafe(c);
                    c.delete();
                } else {
                    long len = c.length();
                    if (c.delete()) freed += len;
                }
            } catch (Throwable ignored) {
            }
        }
        return freed;
    }

    // ---- 4. Non-Root Per-App Proxy Router (Preserves Local Spotify Connect / LAN Cast) ----

    public static void configureProxy(String type, String host, int port) {
        String norm = "socks".equalsIgnoreCase(type) ? "socks" : "http";
        String cleanHost = host != null ? host.trim() : "";
        int cleanPort = (port >= 1 && port <= 65535) ? port : 0;
        SpotifySettings.putString(KEY_PROXY_TYPE, norm);
        SpotifySettings.putString(KEY_PROXY_HOST, cleanHost);
        SpotifySettings.putInt(KEY_PROXY_PORT, cleanPort);
        installProxyRouter();
    }

    public static boolean isLanOrLocalHost(String host) {
        if (host == null || host.isEmpty()) return true;
        String h = host.toLowerCase(Locale.ROOT);
        return "localhost".equals(h) || "127.0.0.1".equals(h) || "::1".equals(h)
                || h.startsWith("192.168.") || h.startsWith("10.")
                || h.endsWith(".local");
    }

    public static List<Proxy> resolveProxy(URI uri, ProxySelector fallback) {
        if (uri == null || !SpotifySettings.isActive("per_app_proxy_router")) {
            return delegate(fallback, uri);
        }
        if (isLanOrLocalHost(uri.getHost())) {
            return Collections.singletonList(Proxy.NO_PROXY);
        }
        String host = SpotifySettings.getString(KEY_PROXY_HOST, "").trim();
        int port = SpotifySettings.getInt(KEY_PROXY_PORT, 0);
        if (host.isEmpty() || port < 1 || port > 65535 || host.contains(" ") || host.contains("/")) {
            return delegate(fallback, uri);
        }
        Proxy.Type type = "socks".equalsIgnoreCase(SpotifySettings.getString(KEY_PROXY_TYPE, "http"))
                ? Proxy.Type.SOCKS : Proxy.Type.HTTP;
        return Collections.singletonList(new Proxy(type, InetSocketAddress.createUnresolved(host, port)));
    }

    public static synchronized void installProxyRouter() {
        try {
            if (!proxyInstalled) {
                originalSelector = ProxySelector.getDefault();
                final ProxySelector base = originalSelector;
                ProxySelector.setDefault(new ProxySelector() {
                    @Override
                    public List<Proxy> select(URI uri) {
                        return resolveProxy(uri, base);
                    }

                    @Override
                    public void connectFailed(URI uri, SocketAddress sa, IOException ioe) {
                        if (base != null) {
                            try { base.connectFailed(uri, sa, ioe); } catch (Throwable ignored) { }
                        }
                    }
                });
                proxyInstalled = true;
            }
        } catch (Throwable ignored) {
        }
    }

    private static List<Proxy> delegate(ProxySelector fallback, URI uri) {
        if (fallback != null && uri != null) {
            try {
                List<Proxy> res = fallback.select(uri);
                if (res != null && !res.isEmpty()) return res;
            } catch (Throwable ignored) {
            }
        }
        return Collections.singletonList(Proxy.NO_PROXY);
    }
}
