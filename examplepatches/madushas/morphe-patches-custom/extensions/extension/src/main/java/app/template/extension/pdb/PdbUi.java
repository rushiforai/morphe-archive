package app.template.extension.pdb;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.widget.LinearLayout;

/**
 * UI decoration, local Soul history and palette helpers for Pdb.
 *
 * The profile-name wrapper added by the "Show profile IDs on names" patch calls
 * {@link #decorateName(String, String, Object)} on every profile name. The
 * decoration is idempotent and never throws into the host.
 */
public final class PdbUi {
    /** Set by PdbStartup from Morphe settings + installed patch status. */
    public static volatile boolean IDS_EVERYWHERE = false;
    /** Set by PdbStartup; when false no local Soul rows are recorded. */
    public static volatile boolean SOUL_HISTORY = false;

    private static final int HISTORY_MAX = 200;
    private static final String HISTORY_KEY = "pdb_soul_history";
    private static final String SOUL_CLASS_KEY = "pdb_soul_class";

    /** A history row: action, id, name, epoch-ms. action: seen | like. */
    public static final class SoulRow {
        public final String action, id, name;
        public final long ts;

        SoulRow(String action, String id, String name, long ts) {
            this.action = action;
            this.id = id;
            this.name = name;
            this.ts = ts;
        }
    }

    private PdbUi() {}

    public static String decorateName(String name, String id) {
        return decorateName(name, id, null);
    }

    /**
     * Appends `" #id"` plus compact badges (verified/pro/mod) while enabled.
     * Records a seen Soul row only for the learned Soul-card model class, so
     * unrelated list profiles do not pollute the local history.
     */
    public static String decorateName(String name, String id, Object profile) {
        if (name == null) return null;
        if (id != null && !id.isEmpty() && isSoulUser(profile)) {
            recordSoul("seen", id, name);
        }
        if (!IDS_EVERYWHERE || id == null || id.isEmpty() || name.isEmpty()) return name;
        if (name.endsWith("#" + id)) return name; // idempotent for recomposition/caches
        return name + badges(profile) + " #" + id;
    }

    private static String badges(Object profile) {
        if (profile == null) return "";
        StringBuilder sb = new StringBuilder();
        try {
            if (boolField(profile, "manualVerified") || boolField(profile, "autoVerified")
                || boolField(profile, "faceVerified")) {
                sb.append(" \u2713");
            }
        } catch (Throwable ignored) {
        }
        try {
            Object ps = field(profile, "proStatus");
            if (ps != null) {
                Object v = ps.getClass().getMethod("getIsPro").invoke(ps);
                if (Boolean.TRUE.equals(v)) sb.append(" \u2605");
            }
        } catch (Throwable ignored) {
        }
        try {
            if (boolField(profile, "_isMod") || boolField(profile, "isMod")) {
                sb.append(" \u25C6");
            }
        } catch (Throwable ignored) {
        }
        return sb.toString();
    }

    private static Object field(Object obj, String name) throws Exception {
        Class<?> c = obj.getClass();
        while (c != null) {
            try {
                java.lang.reflect.Field f = c.getDeclaredField(name);
                f.setAccessible(true);
                return f.get(obj);
            } catch (NoSuchFieldException ignored) {
                c = c.getSuperclass();
            }
        }
        return null;
    }

    private static boolean boolField(Object obj, String name) {
        try {
            Object v = field(obj, name);
            return Boolean.TRUE.equals(v);
        } catch (Throwable ignored) {
            return false;
        }
    }

    /* ── local Soul history ── */

    private static long lastSeenTs;
    private static String lastSeenId;
    private static volatile String soulClass;

    public static void recordSoul(String action, String id, String name) {
        if (!SOUL_HISTORY) return;
        try {
            if (id == null || id.trim().isEmpty()) return;
            if (name == null) name = "";
            id = id.trim();
            boolean like = "like".equals(action);
            long now = System.currentTimeMillis();
            if (!like && lastSeenId != null && lastSeenId.equals(id)
                && now - lastSeenTs < 30000) {
                lastSeenTs = now;
                return;
            }
            lastSeenId = id;
            lastSeenTs = now;

            org.json.JSONArray arr = readHistory();
            org.json.JSONArray next = new org.json.JSONArray();
            int replaced = -1;
            for (int i = 0; i < arr.length() && replaced < 0; i++) {
                org.json.JSONObject o = arr.optJSONObject(i);
                if (o != null && id.equals(o.optString("id"))) replaced = i;
            }
            for (int i = 0; i < arr.length() && next.length() < HISTORY_MAX; i++) {
                if (i == replaced) continue;
                next.put(arr.get(i));
            }
            org.json.JSONObject row = new org.json.JSONObject()
                .put("a", like ? "like" : "seen").put("id", id)
                .put("n", name).put("t", now);
            if (replaced >= 0) {
                org.json.JSONObject old = arr.optJSONObject(replaced);
                if (old != null && "like".equals(old.optString("a")) && !like) {
                    row.put("a", "like");
                }
            }
            next.put(row);
            PdbMmkv.putString(HISTORY_KEY, next.toString());
        } catch (Throwable ignored) {
        }
    }

    /** Called by the Soul-like hook at the app's vote path (card object). */
    public static void recordSoulLike(Object card) {
        if (!SOUL_HISTORY) return;
        try {
            if (card == null) return;
            String id = null, name = null, userClass = null;
            for (java.lang.reflect.Field f : card.getClass().getDeclaredFields()) {
                f.setAccessible(true);
                Object v;
                try { v = f.get(card); } catch (Throwable ignored) { continue; }
                if (v == null || v.getClass().isPrimitive()
                    || v instanceof String || v instanceof Number) continue;
                String vid = null, vname = null;
                try { vid = (String) v.getClass().getMethod("getId").invoke(v); }
                catch (Throwable ignored) { continue; }
                try { vname = (String) v.getClass().getMethod("name").invoke(v); }
                catch (Throwable ignored) {
                    try { vname = (String) v.getClass().getMethod("getUsername").invoke(v); }
                    catch (Throwable ignored2) { }
                }
                if (vid != null && vname != null) {
                    id = vid; name = vname; userClass = v.getClass().getName();
                    break;
                }
                if (id == null) id = vid;
            }
            if (userClass != null && !userClass.equals(soulClass)) {
                soulClass = userClass;
                try { PdbMmkv.putString(SOUL_CLASS_KEY, userClass); } catch (Throwable ignored) { }
            }
            if (id != null) recordSoul("like", id, name);
        } catch (Throwable ignored) {
        }
    }

    private static org.json.JSONArray readHistory() {
        try {
            String raw = PdbMmkv.getString(HISTORY_KEY);
            if (raw != null && raw.length() > 1) return new org.json.JSONArray(raw);
        } catch (Throwable ignored) {
        }
        return new org.json.JSONArray();
    }

    /** History rows, newest first. */
    public static java.util.List<SoulRow> soulHistory() {
        java.util.List<SoulRow> out = new java.util.ArrayList<>();
        org.json.JSONArray arr = readHistory();
        for (int i = arr.length() - 1; i >= 0; i--) {
            org.json.JSONObject o = arr.optJSONObject(i);
            if (o == null) continue;
            out.add(new SoulRow(o.optString("a", "seen"),
                o.optString("id"), o.optString("n"), o.optLong("t")));
        }
        return out;
    }

    private static boolean isSoulUser(Object profile) {
        if (profile == null) return false;
        String c = soulClass;
        if (c == null) {
            try { c = PdbMmkv.getString(SOUL_CLASS_KEY); } catch (Throwable ignored) { }
            if (c != null) soulClass = c;
        }
        return c != null && c.equals(profile.getClass().getName());
    }

    /* ── palette / helpers (injected screens and Soul history) ── */

    public static boolean isNight(Context ctx) {
        long v = PdbMmkv.getNumberAnyStore("dark_mode", -1);
        if (v == 2) return true;
        if (v == 1) return false;
        int mode = ctx.getResources().getConfiguration().uiMode
            & android.content.res.Configuration.UI_MODE_NIGHT_MASK;
        return mode == android.content.res.Configuration.UI_MODE_NIGHT_YES;
    }

    public static int pageBg(Context ctx) {
        return isNight(ctx) ? 0xFF0A0A0C : 0xFFFFFFFF;
    }

    public static int cardBg(Context ctx) {
        return isNight(ctx) ? 0xFF1C1C20 : 0xFFF2F2F7;
    }

    public static int mainText(Context ctx) {
        return isNight(ctx) ? 0xFFF0F0F0 : 0xFF0F0F0F;
    }

    public static int subText(Context ctx) {
        return 0xFF8E8E93;
    }

    public static int dp(Context ctx, float value) {
        return Math.round(value * ctx.getResources().getDisplayMetrics().density);
    }

    public static LinearLayout themedCard(Context ctx) {
        LinearLayout card = new LinearLayout(ctx);
        card.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable rounded = new GradientDrawable();
        rounded.setColor(cardBg(ctx));
        rounded.setCornerRadius(dp(ctx, 8));
        card.setBackground(rounded);
        return card;
    }
}
