package dev.mozkey.bridge;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;

/** The shapes of the 12-key keyboard to choose from: the samples, and the user's own as measured. */
final class FitLayouts {
    /** In Panta's preferences: the user's layouts and the one chosen. Not sent to the engine. */
    static final String DATA = "strip.fit_layouts";
    /** Gboard's own preference (its settings page stores it): whether the keys take the shape. */
    static final String ON = "panta_fit_12key";

    static final class Layout {
        String id, name;
        float h;                // the keyboard's height it was made on, in FitShape's unit
        FitShape.Key[] keys;
        boolean mine;
    }

    private String cur;
    private int made;           // for the names
    private final List<Layout> mine = new ArrayList<>();

    static FitLayouts load(Context ctx) {
        FitLayouts l = new FitLayouts();
        l.cur = sampleId(1);
        try {
            String raw = Settings.string(ctx, DATA, "");
            if (raw.isEmpty()) return l;
            JSONObject o = new JSONObject(raw);
            l.cur = o.optString("cur", l.cur);
            l.made = o.optInt("made");
            JSONArray a = o.optJSONArray("mine");
            for (int i = 0; a != null && i < a.length(); i++) {
                JSONObject j = a.getJSONObject(i);
                Layout m = new Layout();
                m.mine = true;
                m.id = j.getString("id");
                m.name = j.getString("name");
                m.h = (float) j.getDouble("h");
                JSONArray k = j.getJSONArray("keys");
                if (k.length() != FitShape.KEYS || m.h <= 0) continue;
                m.keys = new FitShape.Key[FitShape.KEYS];
                for (int n = 0; n < k.length(); n++) m.keys[n] = key(k.getJSONArray(n));
                l.mine.add(m);
            }
        } catch (Throwable t) {
            MozkeyBridge.trace("fit layouts unreadable " + t);
        }
        return l;
    }

    private static FitShape.Key key(JSONArray a) throws org.json.JSONException {
        FitShape.Key k = new FitShape.Key();
        k.x = (float) a.getDouble(0);
        k.y = (float) a.getDouble(1);
        k.t = (float) a.getDouble(2);
        k.w = (float) a.getDouble(3);
        k.h = (float) a.getDouble(4);
        for (int i = 0; i < 4; i++) k.a[i] = a.isNull(5 + i) ? Float.NaN : (float) a.getDouble(5 + i);
        return k;
    }

    private static double tenth(float v) {
        return Math.round(v * 10) / 10.0;
    }

    void save(Context ctx) {
        try {
            JSONArray a = new JSONArray();
            for (Layout m : mine) {
                JSONArray keys = new JSONArray();
                for (FitShape.Key k : m.keys) {
                    JSONArray j = new JSONArray().put(tenth(k.x)).put(tenth(k.y)).put(tenth(k.t))
                        .put(tenth(k.w)).put(tenth(k.h));
                    for (float v : k.a) j.put(Float.isNaN(v) ? JSONObject.NULL : (Object) tenth(v));
                    keys.put(j);
                }
                a.put(new JSONObject().put("id", m.id).put("name", m.name).put("h", m.h).put("keys", keys));
            }
            String s = new JSONObject().put("cur", cur).put("made", made).put("mine", a).toString();
            Settings.prefs(ctx).edit().putString(DATA, s).apply();
        } catch (Throwable t) {
            MozkeyBridge.trace("fit layouts not saved " + t);
        }
    }

    private static String sampleId(int i) {
        return "sample" + i;
    }

    List<Layout> all() {
        List<Layout> l = new ArrayList<>();
        for (int i = 0; i < FitShape.SAMPLES.length; i++) {
            Layout s = new Layout();
            s.id = sampleId(i);
            s.name = FitShape.SAMPLES[i];
            s.h = FitShape.H;
            s.keys = FitShape.sample(i);
            l.add(s);
        }
        l.addAll(mine);
        return l;
    }

    Layout current() {
        List<Layout> all = all();
        for (Layout l : all) if (l.id.equals(cur)) return l;
        return all.get(1);
    }

    Layout get(String id) {
        for (Layout l : all()) if (l.id.equals(id)) return l;
        return null;
    }

    void choose(String id) {
        cur = id;
    }

    /** A new layout of the user's, chosen. */
    Layout add(String name, FitShape.Key[] keys, float h) {
        Layout l = new Layout();
        l.mine = true;
        l.id = "mine" + ++made;
        l.name = name != null ? name : "マイ配置" + made;
        l.keys = keys;
        l.h = h;
        mine.add(l);
        cur = l.id;
        return l;
    }

    void remove(String id) {
        mine.removeIf(l -> l.id.equals(id));
        if (id.equals(cur)) cur = mine.isEmpty() ? sampleId(1) : mine.get(mine.size() - 1).id;
    }

    // ---- the switch, in Gboard's preferences

    static boolean on(Context ctx) {
        return StockEngine.gboardPref(ctx, ON, false);
    }

    static void turnOn(Context ctx) {
        SharedPreferences p = StockEngine.gboard(ctx);
        p.edit().putBoolean(ON, true).apply();
    }
}
