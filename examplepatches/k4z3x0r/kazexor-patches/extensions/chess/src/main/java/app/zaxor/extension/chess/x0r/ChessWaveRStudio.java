// extensions/chess/src/main/java/app/zaxor/extension/chess/x0r/ChessWaveRStudio.java
// Java / Android API 26+ / Fair-Play Wave R Studio: Grayscale Study Mode, Outdoor Brightness, Repertoire Notes & Non-Root Proxy

package app.zaxor.extension.chess.x0r;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Proxy;
import java.net.ProxySelector;
import java.net.SocketAddress;
import java.net.URI;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.WeakHashMap;

import app.zaxor.extension.chess.Features;

@SuppressWarnings("unused")
public final class ChessWaveRStudio {

    public static final String KEY_BRIGHTNESS_PCT = "x0r_chess_outdoor_brightness_pct";
    public static final String KEY_PROXY_TYPE = "x0r_chess_proxy_type";
    public static final String KEY_PROXY_HOST = "x0r_chess_proxy_host";
    public static final String KEY_PROXY_PORT = "x0r_chess_proxy_port";
    public static final String KEY_REPERTOIRE_JSON = "x0r_chess_repertoire_notes_json";
    public static final int MAX_REPERTOIRE_ENTRIES = 64;

    private static final Set<View> OWNED_MONOCHROME = Collections.newSetFromMap(new WeakHashMap<>());
    private static final WeakHashMap<Window, Float> OWNED_BRIGHTNESS = new WeakHashMap<>();
    private static volatile Paint monochromePaint;
    private static volatile ProxySelector originalSelector;
    private static volatile boolean proxyInstalled;

    public static final class RepertoireLine {
        public final long id;
        public final String eco;
        public final String side;
        public final String moves;
        public final String note;

        public RepertoireLine(long id, String eco, String side, String moves, String note) {
            this.id = id;
            this.eco = eco;
            this.side = side;
            this.moves = moves;
            this.note = note;
        }
    }

    private ChessWaveRStudio() {}

    // ---- 1. Grayscale Monochrome Study Mode ----

    public static void applyMonochrome(Activity activity) {
        if (activity == null || activity.isFinishing()) return;
        if (activity.getClass().getName().contains("ChessX0RSettingsActivity")) return;
        Window w = activity.getWindow();
        if (w == null) return;
        View decor = w.getDecorView();
        if (decor == null) return;
        boolean want = Features.grayscaleStudyModePatched() && Features.isEnabled(Features.GRAYSCALE_STUDY_MODE);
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
        } catch (Throwable ignored) {}
    }

    // ---- 2. Outdoor Board Brightness Boost ----

    public static int getOutdoorBrightnessPct(SharedPreferences sp) {
        int raw = sp != null ? sp.getInt(KEY_BRIGHTNESS_PCT, 88) : 88;
        return Math.max(50, Math.min(100, raw));
    }

    public static void setOutdoorBrightnessPct(SharedPreferences sp, int pct) {
        if (sp != null) {
            sp.edit().putInt(KEY_BRIGHTNESS_PCT, Math.max(50, Math.min(100, pct))).apply();
        }
    }

    public static void applyOutdoorBrightness(Activity activity) {
        if (activity == null || activity.isFinishing()) return;
        if (activity.getClass().getName().contains("ChessX0RSettingsActivity")) return;
        Window w = activity.getWindow();
        if (w == null) return;
        boolean want = Features.outdoorBoardBrightnessPatched() && Features.isEnabled(Features.OUTDOOR_BOARD_BRIGHTNESS);
        try {
            WindowManager.LayoutParams lp = w.getAttributes();
            if (lp == null) return;
            if (want) {
                synchronized (OWNED_BRIGHTNESS) {
                    if (!OWNED_BRIGHTNESS.containsKey(w)) {
                        OWNED_BRIGHTNESS.put(w, lp.screenBrightness);
                    }
                }
                float target = getOutdoorBrightnessPct(Features.preferences()) / 100f;
                if (Math.abs(lp.screenBrightness - target) > 0.01f) {
                    lp.screenBrightness = target;
                    w.setAttributes(lp);
                }
            } else {
                restoreBrightnessIfOwned(w);
            }
        } catch (Throwable ignored) {}
    }

    public static void onActivityPaused(Activity activity) {
        if (activity != null) restoreBrightnessIfOwned(activity.getWindow());
    }

    private static void restoreBrightnessIfOwned(Window w) {
        if (w == null) return;
        Float orig;
        synchronized (OWNED_BRIGHTNESS) {
            orig = OWNED_BRIGHTNESS.remove(w);
        }
        if (orig == null) return;
        try {
            WindowManager.LayoutParams lp = w.getAttributes();
            if (lp != null) {
                lp.screenBrightness = orig;
                w.setAttributes(lp);
            }
        } catch (Throwable ignored) {}
    }

    // ---- 3. Offline Opening Repertoire Flashcards (Strictly Post-Game / Study Only) ----

    public static List<RepertoireLine> listRepertoireLines(SharedPreferences sp) {
        List<RepertoireLine> out = new ArrayList<>();
        if (sp == null) return out;
        String raw = sp.getString(KEY_REPERTOIRE_JSON, null);
        if (raw == null || raw.isEmpty()) return out;
        try {
            JSONArray arr = new JSONArray(raw);
            int n = Math.min(arr.length(), MAX_REPERTOIRE_ENTRIES);
            for (int i = 0; i < n; i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o == null) continue;
                out.add(new RepertoireLine(
                        o.optLong("id", i + 1L),
                        o.optString("eco", ""),
                        o.optString("side", "White"),
                        o.optString("moves", ""),
                        o.optString("note", "")));
            }
        } catch (Throwable ignored) {}
        return out;
    }

    public static boolean addRepertoireLine(SharedPreferences sp, String eco, String side, String moves, String note) {
        if (sp == null) return false;
        String cleanMoves = moves != null ? moves.trim() : "";
        if (cleanMoves.isEmpty()) return false;
        String cleanEco = eco != null ? eco.trim().toUpperCase(Locale.US) : "";
        String cleanSide = "black".equalsIgnoreCase(side != null ? side.trim() : "") ? "Black" : "White";
        String cleanNote = note != null ? note.trim() : "";
        List<RepertoireLine> cur = listRepertoireLines(sp);
        long id = System.currentTimeMillis();
        for (RepertoireLine l : cur) {
            if (l.id >= id) id = l.id + 1L;
        }
        cur.add(0, new RepertoireLine(id, cleanEco, cleanSide, cleanMoves, cleanNote));
        while (cur.size() > MAX_REPERTOIRE_ENTRIES) cur.remove(cur.size() - 1);
        return saveRepertoire(sp, cur);
    }

    public static String exportRepertoireText(SharedPreferences sp) {
        List<RepertoireLine> list = listRepertoireLines(sp);
        if (list.isEmpty()) return "";
        StringBuilder sb = new StringBuilder("# Chess X0R Offline Repertoire Notes\n\n");
        for (RepertoireLine l : list) {
            sb.append("[").append(l.eco.isEmpty() ? "STUDY" : l.eco).append(" · ").append(l.side).append("] ")
                    .append(l.moves).append("\n");
            if (!l.note.isEmpty()) sb.append("  ").append(l.note).append("\n");
            sb.append("\n");
        }
        return sb.toString();
    }

    private static boolean saveRepertoire(SharedPreferences sp, List<RepertoireLine> list) {
        try {
            JSONArray arr = new JSONArray();
            for (RepertoireLine l : list) {
                JSONObject o = new JSONObject();
                o.put("id", l.id);
                o.put("eco", l.eco);
                o.put("side", l.side);
                o.put("moves", l.moves);
                o.put("note", l.note);
                arr.put(o);
            }
            sp.edit().putString(KEY_REPERTOIRE_JSON, arr.toString()).apply();
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    // ---- 4. Non-Root Per-App HTTP & SOCKS5 Proxy Router (LAN/Localhost Bypass Preserves sf-bridge) ----

    public static boolean isLanOrLocalHost(String host) {
        if (host == null || host.isEmpty()) return true;
        String h = host.toLowerCase(Locale.ROOT);
        return "localhost".equals(h) || "127.0.0.1".equals(h) || "::1".equals(h)
                || h.startsWith("192.168.") || h.startsWith("10.")
                || h.endsWith(".local");
    }

    public static List<Proxy> resolveProxy(URI uri, SharedPreferences sp, boolean featureActive, ProxySelector fallback) {
        if (uri == null || !featureActive || sp == null) {
            return delegate(fallback, uri);
        }
        if (isLanOrLocalHost(uri.getHost())) {
            return Collections.singletonList(Proxy.NO_PROXY);
        }
        String host = sp.getString(KEY_PROXY_HOST, "");
        int port = sp.getInt(KEY_PROXY_PORT, 0);
        if (host == null || host.trim().isEmpty() || port < 1 || port > 65535) {
            return delegate(fallback, uri);
        }
        String typeRaw = sp.getString(KEY_PROXY_TYPE, "http");
        Proxy.Type type = "socks".equalsIgnoreCase(typeRaw) ? Proxy.Type.SOCKS : Proxy.Type.HTTP;
        return Collections.singletonList(new Proxy(type, InetSocketAddress.createUnresolved(host.trim(), port)));
    }

    public static synchronized void installProxyRouter() {
        try {
            if (!proxyInstalled) {
                originalSelector = ProxySelector.getDefault();
                final ProxySelector base = originalSelector;
                ProxySelector.setDefault(new ProxySelector() {
                    @Override
                    public List<Proxy> select(URI uri) {
                        boolean active = Features.perAppProxyRouterPatched() && Features.isEnabled(Features.PER_APP_PROXY_ROUTER);
                        return resolveProxy(uri, Features.preferences(), active, base);
                    }

                    @Override
                    public void connectFailed(URI uri, SocketAddress sa, IOException ioe) {
                        if (base != null) {
                            try { base.connectFailed(uri, sa, ioe); } catch (Throwable ignored) {}
                        }
                    }
                });
                proxyInstalled = true;
            }
        } catch (Throwable ignored) {}
    }

    private static List<Proxy> delegate(ProxySelector fallback, URI uri) {
        if (fallback != null && uri != null) {
            try {
                List<Proxy> res = fallback.select(uri);
                if (res != null && !res.isEmpty()) return res;
            } catch (Throwable ignored) {}
        }
        return Collections.singletonList(Proxy.NO_PROXY);
    }
}
