package fr.josselinonduty.snapchat.tools;

import fr.josselinonduty.snapchat.Loc;
import android.app.Activity;
import android.app.Dialog;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.ColorDrawable;
import android.media.MediaMetadataRetriever;
import android.net.Uri;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.TextUtils;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.text.style.StrikethroughSpan;
import android.text.style.StyleSpan;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.VideoView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;

import fr.josselinonduty.snapchat.ModOverlay;
import fr.josselinonduty.snapchat.Prefs;
import fr.josselinonduty.snapchat.ui.BC;
import fr.josselinonduty.snapchat.ui.IconView;

/**
 * ChapChap Section 1: deleted Chat/Snap inline presentation and edit history.
 *
 * The store only keeps content Snapchat itself built for the active account, or a local saved copy
 * the user explicitly associated with a record. It never fetches, intercepts or replays anything.
 * The renderer is the same code path for the synthetic Settings preview and real conversation rows.
 */
public final class DeletedItems {
    private static final String TAG = "ChapChapDeleted";
    public static final String DEFAULT_COLOR = "#F23F43";
    public static final int DEFAULT_BRIGHTNESS = 50;
    public static final int DEFAULT_BAR_DP = 2;
    public static final int ALPHA_AT_50 = 26;
    public static final int ALPHA_AT_100 = 102;
    public static final int MAX_EDIT_VERSIONS = 10;
    public static final String FOOTER_CHAT = "This message was deleted \u00b7 Dismiss message";
    public static final String FOOTER_SNAP = "This Snap was deleted \u00b7 Dismiss Snap";

    private static final int ID_ROW_CONTAINER = 0x7f0b0640;
    private static final int ID_MESSAGE_CONTENT = 0x7f0b063c;
    private static final int ID_TEXT_VIEW = 0x7f0b1ce5;
    private static final int ID_MEDIA_CONTAINER = 0x7f0b0643;
    private static final int ID_TEXT_CARD_COLUMN = 0x7f0b07f6;
    private static final String TAG_HISTORY = "chapchap_edit_history";
    private static final String TAG_FOOTER = "chapchap_deleted_footer";
    private static final String LIVE_FOOTER_TAG = "chapchap_live_deleted_footer";
    private static final String LIVE_MEDIA_TAG = "chapchap_live_media_card";
    private static final String TAG_MEDIA_CARD = "chapchap_deleted_media_card";

    private static final Map<String, Record> MEMORY = new ConcurrentHashMap<>();
    private static final Map<View, Drawable> ORIGINAL_BG = new WeakHashMap<>();
    private static final Map<View, Integer> HIDDEN_VIEWS = new WeakHashMap<>();
    private static final Map<View, View.OnLongClickListener> ORIGINAL_LONG = new WeakHashMap<>();
    private static final Map<View, String[]> HOLD_KEY_BY_VIEW = new WeakHashMap<>();
    private static volatile View holdOwner;
    private static volatile String holdConv, holdKind;
    private static volatile long holdOrder, holdMid;
    private static volatile String lastLiveConv = "";
    private static volatile String lastLoggedLiveConv = "";

    /** BC06: conversation id of the most recently bound live chat row (for muted-thread checks). */
    public static String lastLiveChatConv() {
        return lastLiveConv;
    }

    /** True while the foreground activity is showing live chat message rows. */
    public static boolean isChatScreenActive() {
        try {
            android.app.Activity a = fr.josselinonduty.snapchat.ModOverlay.getCurrentActivity();
            if (a == null || a.getWindow() == null) return false;
            android.view.View decor = a.getWindow().getDecorView();
            return decor != null && decor.findViewById(ID_MESSAGE_CONTENT) != null;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static View findLongClickCandidate(View root, View exclude, int depth) {
        if (root == null || root == exclude || depth > 8) return null;
        if (readLongClick(root) != null) return root;
        if (root instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) root;
            for (int i = 0; i < g.getChildCount(); i++) {
                View c = g.getChildAt(i);
                if (c == exclude) continue;
                View found = findLongClickCandidate(c, exclude, depth + 1);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static void installHoldTracker(final View v, final Record rec) {
        if (v == null || rec == null) return;
        HOLD_KEY_BY_VIEW.put(v, new String[]{rec.conv, Long.toString(rec.orderKey), Long.toString(rec.messageId), rec.kind});
        if (ORIGINAL_LONG.containsKey(v)) return;
        final View.OnLongClickListener prev = readLongClick(v);
        ORIGINAL_LONG.put(v, prev);
        v.setOnLongClickListener(view -> {
            String[] key = HOLD_KEY_BY_VIEW.get(view);
            if (key != null && key.length >= 4) {
                holdOwner = view;
                holdConv = key[0];
                holdOrder = Long.parseLong(key[1]);
                holdMid = Long.parseLong(key[2]);
                holdKind = key[3];
            }
            boolean handled = prev != null && prev.onLongClick(view);
            if (!handled) {
                // Our injected card/wrap is not a native Snapchat row view; forward the long
                // press to the nearest ancestor that owns Snapchat's native hold-sheet listener.
                try {
                    ViewParent parent = view.getParent();
                    int depth = 0;
                    while (parent instanceof View && depth < 10) {
                        View pv = (View) parent;
                        View.OnLongClickListener pl = readLongClick(pv);
                        if (pl != null) {
                            handled = pv.performLongClick();
                                    break;
                        }
                        parent = pv.getParent();
                        depth++;
                    }
                    if (!handled) {
                        View searchRoot = null;
                        ViewParent pp = view.getParent();
                        while (pp instanceof View) {
                            View pv = (View) pp;
                            String cn = pv.getClass().getName();
                            if (cn.contains("SwipeableMessageLinearLayout") || cn.endsWith("RecyclerView")) {
                                searchRoot = pv;
                                break;
                            }
                            pp = pv.getParent();
                        }
                        if (searchRoot == null && view.getParent() instanceof View) searchRoot = (View) view.getParent();
                        View cand = searchRoot == null ? null : findLongClickCandidate(searchRoot, view, 0);
                        if (cand != null) {
                            handled = cand.performLongClick();
                        } else {
                            showHoldSheet(view, liveActivity(view.getContext()));
                        }
                    }
                } catch (Throwable t) {
                    Log.w(TAG, "hold forward failed", t);
                }
            }
            return true;
        });
    }

    private static View.OnLongClickListener readLongClick(View v) {
        try {
            Object info = View.class.getMethod("getListenerInfo").invoke(v);
            if (info == null) return null;
            Field f = info.getClass().getDeclaredField("mOnLongClickListener");
            f.setAccessible(true);
            Object o = f.get(info);
            return o instanceof View.OnLongClickListener ? (View.OnLongClickListener) o : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static boolean hasDismissableHoldTarget() {
        return holdOwner != null && holdConv != null && !holdConv.isEmpty();
    }

    public static String holdDismissLabel() {
        return "photo".equals(holdKind) || "video".equals(holdKind) ? "Dismiss deleted Snap" : "Dismiss deleted message";
    }

    public static void dismissHoldTarget() {
        if (!hasDismissableHoldTarget()) return;
        dismiss(holdConv, holdOrder, holdMid);
        View owner = holdOwner;
        holdOwner = null;
        if (owner != null) {
            try {
                View rowRoot = owner;
                ViewParent p = owner.getParent();
                int guard = 0;
                while (p instanceof View && guard++ < 12) {
                    View pv = (View) p;
                    String cn = pv.getClass().getName();
                    if (cn.endsWith("RecyclerView")) break;
                    rowRoot = pv;
                    if (cn.contains("SwipeableMessageLinearLayout")) break;
                    p = pv.getParent();
                }
                removeTaggedLive(rowRoot, LIVE_FOOTER_TAG);
                removeTaggedLive(rowRoot, LIVE_MEDIA_TAG);
                cleanDecor(rowRoot);
                if (rowRoot instanceof LinearLayout
                        && !rowRoot.getClass().getName().contains("SwipeableMessageLinearLayout")) {
                    try { ((LinearLayout) rowRoot).setOrientation(LinearLayout.HORIZONTAL); } catch (Throwable ignored) {}
                }
                try { rowRoot.requestLayout(); } catch (Throwable ignored) {}
                if (owner != rowRoot) {
                    try { owner.requestLayout(); } catch (Throwable ignored) {}
                }
            } catch (Throwable ignored) {
            }
        }
    }

    private static void showHoldSheet(final View owner, final Activity activity) {
        if (activity == null || activity.isFinishing()) return;
        try {
            final Dialog dlg = new Dialog(activity);
            dlg.requestWindowFeature(Window.FEATURE_NO_TITLE);
            Window w = dlg.getWindow();
            if (w != null) {
                w.setBackgroundDrawable(new ColorDrawable(0x00000000));
                w.setGravity(Gravity.BOTTOM);
                w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                w.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
                WindowManager.LayoutParams lp = w.getAttributes();
                lp.dimAmount = 0.55f;
                w.setAttributes(lp);
            }
            LinearLayout panel = new LinearLayout(activity);
            panel.setOrientation(LinearLayout.VERTICAL);
            panel.setPadding(dp(activity, 12f), dp(activity, 10f), dp(activity, 12f), dp(activity, 18f));
            panel.setBackground(BC.round(BC.card(), BC.dpf(activity, 20f), BC.stroke(), BC.dpf(activity, 1f)));
            // Dismiss this local presentation only; the native notice stays intact.
            addHoldSheetRow(activity, panel, "eye-off", holdDismissLabel(), () -> {
                try { dlg.dismiss(); } catch (Throwable ignored) {}
                try { dismissHoldTarget(); } catch (Throwable ignored) {}
            });
            addHoldSheetRow(activity, panel, "archive", "Message vault", () -> {
                try { dlg.dismiss(); } catch (Throwable ignored) {}
                try { new MessageVaultDialog(activity).show(); } catch (Throwable ignored) {}
            });
            try {
                if (MessageTools.hasCurrent()) {
                    addHoldSheetRow(activity, panel, "wrench", "Tools", () -> {
                        try { dlg.dismiss(); } catch (Throwable ignored) {}
                        try { MessageTools.show(activity); } catch (Throwable ignored) {}
                    });
                }
            } catch (Throwable ignored) {}
            addHoldSheetRow(activity, panel, "sparkles", "SnapTweaks", () -> {
                try { dlg.dismiss(); } catch (Throwable ignored) {}
                try { ModOverlay.openPanel(activity, "home"); } catch (Throwable ignored) {}
            });
            dlg.setContentView(panel);
            dlg.show();
        } catch (Throwable t) {
            Log.w(TAG, "showHoldSheet failed", t);
        }
    }

    private static void addHoldSheetRow(Activity activity, LinearLayout parent, String glyph,
                                        String label, final Runnable onClick) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setClickable(true);
        row.setFocusable(true);
        row.setBackground(BC.pressable(new ColorDrawable(0x00000000), BC.alpha(0xFFFFFFFF, 0.10f)));
        row.setPadding(dp(activity, 14f), dp(activity, 14f), dp(activity, 14f), dp(activity, 14f));
        row.setContentDescription(Loc.t(label));
        View icon = new IconView(activity, glyph, 22, BC.text());
        LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(dp(activity, 26f), dp(activity, 26f));
        ilp.rightMargin = dp(activity, 14f);
        row.addView(icon, ilp);
        TextView tv = BC.text(activity, label, 15.5f, BC.text(), true);
        row.addView(tv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        row.setOnClickListener(v -> {
            if (onClick != null) onClick.run();
        });
        parent.addView(row, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }
    private static final Set<String> EXPANDED = Collections.synchronizedSet(new HashSet<String>());
    private static SQLiteDatabase db;
    private static boolean dbTried;

    private DeletedItems() {}

    public static final class Record {
        public String uniq = "";
        public String conv = "";
        public long orderKey;
        public long messageId;
        public String sender = "";
        public String kind = "unknown"; // chat, photo, video, unknown
        public String body = "";
        public long createdAt;
        public boolean deleted;
        public boolean dismissed;
        public boolean editsRemoved;
        public String savedPath = "";
        public String savedMime = "";
        public long savedDurationMs;
        public long updatedAt;
        public final ArrayList<String> history = new ArrayList<>();

        public boolean hasBody() {
            return body != null && !body.trim().isEmpty();
        }
    }

    // ------------------------------------------------------------------ preferences / tokens

    public static String normalizeConv(String conv) {
        if (conv == null) return "";
        StringBuilder sb = new StringBuilder(conv.length());
        for (int i = 0; i < conv.length(); i++) {
            char c = Character.toLowerCase(conv.charAt(i));
            if ((c >= '0' && c <= '9') || (c >= 'a' && c <= 'f')) sb.append(c);
        }
        return sb.toString();
    }

    public static String accountKey() {
        try {
            String key = AccountIdentity.currentKey();
            if (key != null && !key.trim().isEmpty()) return key;
        } catch (Throwable ignored) {
        }
        try {
            String own = Prefs.getString(Prefs.OWN_SENDER_HEX, "");
            if (own != null && !own.trim().isEmpty()) return normalizeConv(own);
        } catch (Throwable ignored) {
        }
        return "local";
    }

    public static String cardKindForContentType(String ct, byte[] bytes) {
        if (ct == null) return "unknown";
        if ("CHAT".equals(ct)) return "chat";
        if ("STATUS".equals(ct)) return "unknown";
        if ("SNAP".equals(ct) || "TINY_SNAP".equals(ct) || "EXTERNAL_MEDIA".equals(ct)) {
            if (bytes != null && bytes.length > 0) {
                int n = Math.min(bytes.length, 512);
                StringBuilder sb = new StringBuilder(n);
                for (int i = 0; i < n; i++) {
                    int b = bytes[i] & 0xff;
                    if (b >= 32 && b < 127) sb.append((char) b);
                }
                String s = sb.toString().toLowerCase(Locale.US);
                if (s.contains("video/") || s.contains("mp4") || s.contains("video")) return "video";
            }
            return "photo";
        }
        return "unknown";
    }

    public static int highlightColor() {
        String raw = Prefs.getString(Prefs.BC_HIGHLIGHT_COLOR, DEFAULT_COLOR);
        try {
            if (raw == null || !raw.startsWith("#")) raw = DEFAULT_COLOR;
            int c = Color.parseColor(raw);
            return 0xFF000000 | (c & 0x00FFFFFF);
        } catch (Throwable ignored) {
            return 0xFFF23F43;
        }
    }

    public static int brightness() {
        return Math.max(0, Math.min(100, Prefs.getInt(Prefs.BC_HIGHLIGHT_BRIGHTNESS, DEFAULT_BRIGHTNESS)));
    }

    public static int barDp() {
        int dp = Prefs.getInt(Prefs.BC_HIGHLIGHT_BAR_DP, DEFAULT_BAR_DP);
        return (dp == 0 || dp == 2 || dp == 4 || dp == 6 || dp == 8) ? dp : DEFAULT_BAR_DP;
    }

    public static boolean tintOnly() {
        return Prefs.getBool(Prefs.BC_HIGHLIGHT_TINT_ONLY, false);
    }

    /** 0 -> 0, 50 -> 26, 100 -> 102, linear in each half, nearest integer. */
    public static int alphaForBrightness(int value) {
        int b = Math.max(0, Math.min(100, value));
        if (b <= 50) return (int) Math.round((b * (double) ALPHA_AT_50) / 50.0);
        return (int) Math.round(ALPHA_AT_50 + ((b - 50) * (double) (ALPHA_AT_100 - ALPHA_AT_50)) / 50.0);
    }

    public static int fillColor() {
        return (alphaForBrightness(brightness()) << 24) | (highlightColor() & 0x00FFFFFF);
    }

    public static String fillHex() {
        return String.format(Locale.US, "#%08X", fillColor());
    }

    public static boolean isKindVisible(String kind) {
        if ("photo".equals(kind)) return Prefs.getBool(Prefs.BC_DELETED_PHOTO_VISIBLE, true);
        if ("video".equals(kind)) return Prefs.getBool(Prefs.BC_DELETED_VIDEO_VISIBLE, true);
        if ("chat".equals(kind)) return Prefs.getBool(Prefs.BC_DELETED_CHAT_VISIBLE, true);
        return Prefs.getBool(Prefs.BC_DELETED_CHAT_VISIBLE, true);
    }

    public static boolean editHistoryVisible() {
        return Prefs.getBool(Prefs.BC_EDIT_HISTORY_VISIBLE, true);
    }

    public static void resetAppearance() {
        Prefs.setString(Prefs.BC_HIGHLIGHT_COLOR, DEFAULT_COLOR);
        Prefs.setInt(Prefs.BC_HIGHLIGHT_BRIGHTNESS, DEFAULT_BRIGHTNESS);
        Prefs.setInt(Prefs.BC_HIGHLIGHT_BAR_DP, DEFAULT_BAR_DP);
        Prefs.setBool(Prefs.BC_HIGHLIGHT_TINT_ONLY, false);
    }

    // ------------------------------------------------------------------ SQLite store

    private static Context appContext() {
        try {
            return ModOverlay.getAppContext();
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static synchronized SQLiteDatabase db() {
        if (db != null && db.isOpen()) return db;
        if (dbTried && db == null) return null;
        dbTried = true;
        Context ctx = appContext();
        if (ctx == null) return null;
        try {
            db = ctx.openOrCreateDatabase("chapchap_deleted.db", Context.MODE_PRIVATE, null);
            db.execSQL("CREATE TABLE IF NOT EXISTS deleted_items ("
                    + "account TEXT NOT NULL, uniq TEXT NOT NULL, conv TEXT, order_key INTEGER, "
                    + "message_id INTEGER, sender TEXT, kind TEXT, body TEXT, created_at INTEGER, "
                    + "deleted INTEGER DEFAULT 0, dismissed INTEGER DEFAULT 0, edits_removed INTEGER DEFAULT 0, "
                    + "saved_path TEXT, saved_mime TEXT, saved_duration INTEGER DEFAULT 0, "
                    + "updated_at INTEGER, PRIMARY KEY(account, uniq))");
            db.execSQL("CREATE TABLE IF NOT EXISTS edit_history ("
                    + "account TEXT NOT NULL, uniq TEXT NOT NULL, seq INTEGER NOT NULL, body TEXT, "
                    + "PRIMARY KEY(account, uniq, seq))");
        } catch (Throwable t) {
            Log.w(TAG, "db open failed", t);
            db = null;
        }
        return db;
    }

    private static String memKey(String account, String uniq) {
        return account + "|" + uniq;
    }

    private static Record load(String account, String uniq) {
        if (uniq == null || uniq.isEmpty()) return null;
        Record mem = MEMORY.get(memKey(account, uniq));
        if (mem != null) return mem;
        SQLiteDatabase d = db();
        if (d == null) return null;
        Cursor c = null;
        try {
            c = d.rawQuery("SELECT conv,order_key,message_id,sender,kind,body,created_at,deleted,dismissed,"
                            + "edits_removed,saved_path,saved_mime,saved_duration,updated_at FROM deleted_items "
                            + "WHERE account=? AND uniq=? LIMIT 1",
                    new String[]{account, uniq});
            if (!c.moveToFirst()) return null;
            Record r = new Record();
            r.uniq = uniq;
            r.conv = c.isNull(0) ? "" : c.getString(0);
            r.orderKey = c.getLong(1);
            r.messageId = c.getLong(2);
            r.sender = c.isNull(3) ? "" : c.getString(3);
            r.kind = c.isNull(4) ? "unknown" : c.getString(4);
            r.body = c.isNull(5) ? "" : c.getString(5);
            r.createdAt = c.getLong(6);
            r.deleted = c.getInt(7) == 1;
            r.dismissed = c.getInt(8) == 1;
            r.editsRemoved = c.getInt(9) == 1;
            r.savedPath = c.isNull(10) ? "" : c.getString(10);
            r.savedMime = c.isNull(11) ? "" : c.getString(11);
            r.savedDurationMs = c.getLong(12);
            r.updatedAt = c.getLong(13);
            loadHistory(d, account, uniq, r);
            MEMORY.put(memKey(account, uniq), r);
            return r;
        } catch (Throwable t) {
            return null;
        } finally {
            if (c != null) try { c.close(); } catch (Throwable ignored) {}
        }
    }

    private static void loadHistory(SQLiteDatabase d, String account, String uniq, Record r) {
        r.history.clear();
        if (r.editsRemoved || d == null) return;
        Cursor c = null;
        try {
            c = d.rawQuery("SELECT body FROM edit_history WHERE account=? AND uniq=? ORDER BY seq ASC LIMIT "
                    + MAX_EDIT_VERSIONS, new String[]{account, uniq});
            while (c.moveToNext()) {
                String s = c.isNull(0) ? "" : c.getString(0);
                if (!s.isEmpty()) r.history.add(s);
            }
        } catch (Throwable ignored) {
        } finally {
            if (c != null) try { c.close(); } catch (Throwable ignored) {}
        }
    }

    private static void persist(final Record r) {
        if (r == null || r.uniq == null || r.uniq.isEmpty()) return;
        final String account = accountKey();
        r.updatedAt = System.currentTimeMillis();
        MEMORY.put(memKey(account, r.uniq), r);
        final SQLiteDatabase d = db();
        if (d == null) return;
        try {
            ContentValues cv = new ContentValues();
            cv.put("account", account);
            cv.put("uniq", r.uniq);
            cv.put("conv", r.conv);
            cv.put("order_key", r.orderKey);
            cv.put("message_id", r.messageId);
            cv.put("sender", r.sender);
            cv.put("kind", r.kind);
            cv.put("body", r.body);
            cv.put("created_at", r.createdAt);
            cv.put("deleted", r.deleted ? 1 : 0);
            cv.put("dismissed", r.dismissed ? 1 : 0);
            cv.put("edits_removed", r.editsRemoved ? 1 : 0);
            cv.put("saved_path", r.savedPath);
            cv.put("saved_mime", r.savedMime);
            cv.put("saved_duration", r.savedDurationMs);
            cv.put("updated_at", r.updatedAt);
            d.insertWithOnConflict("deleted_items", null, cv, SQLiteDatabase.CONFLICT_REPLACE);
            d.execSQL("DELETE FROM edit_history WHERE account=? AND uniq=?", new Object[]{account, r.uniq});
            if (!r.editsRemoved) {
                for (int i = 0; i < Math.min(MAX_EDIT_VERSIONS, r.history.size()); i++) {
                    ContentValues hv = new ContentValues();
                    hv.put("account", account);
                    hv.put("uniq", r.uniq);
                    hv.put("seq", i);
                    hv.put("body", r.history.get(i));
                    d.insertWithOnConflict("edit_history", null, hv, SQLiteDatabase.CONFLICT_REPLACE);
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "persist failed", t);
        }
    }

    public static Record find(String conv, long orderKey, long messageId) {
        String c = normalizeConv(conv);
        if (c.isEmpty()) return null;
        String account = accountKey();
        String uniq = c + ":" + orderKey;
        Record r = load(account, uniq);
        if (r != null) return r;
        if (messageId != 0L) {
            SQLiteDatabase d = db();
            if (d != null) {
                Cursor cur = null;
                try {
                    cur = d.rawQuery("SELECT uniq FROM deleted_items WHERE account=? AND conv=? AND message_id=? LIMIT 1",
                            new String[]{account, c, Long.toString(messageId)});
                    if (cur.moveToFirst()) {
                        String u = cur.getString(0);
                        return load(account, u);
                    }
                } catch (Throwable ignored) {
                } finally {
                    if (cur != null) try { cur.close(); } catch (Throwable ignored) {}
                }
            }
            synchronized (MEMORY) {
                for (Map.Entry<String, Record> e : MEMORY.entrySet()) {
                    if (!e.getKey().startsWith(account + "|")) continue;
                    Record x = e.getValue();
                    if (x != null && c.equals(x.conv) && x.messageId == messageId) return x;
                }
            }
        }
        return null;
    }

    // ------------------------------------------------------------------ lifecycle hooks

    /** Called from MessageVault when Snapchat builds a normal message or an edited version. */
    public static void onOriginalBuilt(String convHex, long orderKey, long messageId, String senderHex,
                                       String contentType, String text, long createdAt, byte[] bytes) {
        onOriginalBuilt(convHex, orderKey, messageId, senderHex, contentType, text, createdAt, bytes, null);
    }

    public static void onOriginalBuilt(String convHex, long orderKey, long messageId, String senderHex,
                                       String contentType, String text, long createdAt, byte[] bytes,
                                       String detectedKind) {
        try {
            String conv = normalizeConv(convHex);
            if (conv.isEmpty()) return;
            String kind = detectedKind != null && !detectedKind.isEmpty()
                    ? detectedKind : cardKindForContentType(contentType, bytes);
            String uniq = conv + ":" + orderKey;
            String account = accountKey();
            Record r = load(account, uniq);
            if (r == null) {
                r = new Record();
                r.uniq = uniq;
                r.conv = conv;
                r.orderKey = orderKey;
                r.messageId = messageId;
                r.sender = senderHex == null ? "" : senderHex;
                r.kind = kind;
                r.createdAt = createdAt;
                r.body = "chat".equals(kind) && text != null ? text : "";
                persist(r);
                return;
            }
            r.messageId = messageId != 0L ? messageId : r.messageId;
            r.sender = senderHex == null ? r.sender : senderHex;
            if (r.kind == null || r.kind.isEmpty() || "unknown".equals(r.kind)) r.kind = kind;
            if (!"chat".equals(kind) && "photo".equals(r.kind) && "video".equals(kind)) r.kind = "video";
            if (createdAt > 0) r.createdAt = createdAt;
            if ("chat".equals(kind) && text != null) {
                if (r.hasBody() && !r.body.equals(text) && !r.editsRemoved) {
                    // Only keep an earlier copy if it currently differs; duplicate delivery is idempotent.
                    if (!r.history.contains(r.body)) r.history.add(r.body);
                    while (r.history.size() > MAX_EDIT_VERSIONS) r.history.remove(0);
                }
                r.body = text;
            }
            persist(r);
        } catch (Throwable t) {
            Log.w(TAG, "onOriginalBuilt", t);
        }
    }

    /** Called from MessageVault when Snapchat builds a deleted/erased placeholder. */
    public static Record markDeleted(String convHex, long orderKey, long messageId, String senderHex,
                                     long createdAt, String placeholderType) {
        try {
            String conv = normalizeConv(convHex);
            if (conv.isEmpty()) return null;
            String account = accountKey();
            String uniq = conv + ":" + orderKey;
            Record r = find(conv, orderKey, messageId);
            if (r == null) {
                r = new Record();
                r.uniq = uniq;
                r.conv = conv;
                r.orderKey = orderKey;
                r.messageId = messageId;
                r.sender = senderHex == null ? "" : senderHex;
                r.kind = "unknown";
                r.createdAt = createdAt;
            }
            r.messageId = messageId != 0L ? messageId : r.messageId;
            r.sender = senderHex == null ? r.sender : senderHex;
            if (createdAt > 0) r.createdAt = createdAt;
            r.deleted = true;
            persist(r);
            return r;
        } catch (Throwable t) {
            Log.w(TAG, "markDeleted", t);
            return null;
        }
    }

    public static void dismiss(String convHex, long orderKey, long messageId) {
        Record r = find(convHex, orderKey, messageId);
        if (r == null) {
            r = new Record();
            r.conv = normalizeConv(convHex);
            r.orderKey = orderKey;
            r.messageId = messageId;
            r.uniq = r.conv + ":" + orderKey;
            r.deleted = true;
        }
        if (r.dismissed) return; // repeated taps are harmless
        r.dismissed = true;
        persist(r);
    }

    public static void restorePresentation(String convHex, long orderKey, long messageId) {
        Record r = find(convHex, orderKey, messageId);
        if (r == null) return;
        r.dismissed = false;
        persist(r);
    }

    public static List<String> historyFor(String convHex, long orderKey, long messageId) {
        Record r = find(convHex, orderKey, messageId);
        if (r == null || r.editsRemoved || !editHistoryVisible()) return Collections.emptyList();
        return new ArrayList<>(r.history);
    }

    public static void removeEditHistory(String convHex, long orderKey, long messageId) {
        Record r = find(convHex, orderKey, messageId);
        if (r == null) return;
        r.history.clear();
        r.editsRemoved = true;
        persist(r);
    }

    public static void setSavedCopy(String convHex, long orderKey, long messageId, String path, String mime, long durationMs) {
        String conv = normalizeConv(convHex);
        if (conv.isEmpty()) return;
        Record r = find(conv, orderKey, messageId);
        if (r == null) {
            r = new Record();
            r.conv = conv;
            r.orderKey = orderKey;
            r.messageId = messageId;
            r.uniq = conv + ":" + orderKey;
        }
        r.savedPath = path == null ? "" : path;
        r.savedMime = mime == null ? "" : mime;
        r.savedDurationMs = Math.max(0L, durationMs);
        persist(r);
    }

    public static void clearSavedCopy(String convHex, long orderKey, long messageId) {
        String conv = normalizeConv(convHex);
        if (conv.isEmpty()) return;
        Record r = find(conv, orderKey, messageId);
        if (r == null) return;
        r.savedPath = "";
        r.savedMime = "";
        r.savedDurationMs = 0L;
        persist(r);
    }

    /** Local saved copy is usable only while it is still readable; stale paths are ignored. */
    public static boolean savedCopyAvailable(Record r) {
        if (r == null || r.savedPath == null || r.savedPath.trim().isEmpty()) return false;
        String p = r.savedPath.trim();
        try {
            if (p.startsWith("content://")) {
                Context ctx = appContext();
                if (ctx == null) return false;
                try (android.content.res.AssetFileDescriptor afd = ctx.getContentResolver().openAssetFileDescriptor(Uri.parse(p), "r")) {
                    return afd != null;
                }
            }
            return new File(p).isFile() && new File(p).length() > 0;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static void clearHistoryOnly() {
        SQLiteDatabase d = db();
        if (d != null) {
            try {
                d.execSQL("DELETE FROM edit_history");
            } catch (Throwable ignored) {
            }
        }
        for (Record r : MEMORY.values()) {
            if (r != null) {
                r.history.clear();
                r.editsRemoved = true;
            }
        }
    }

    public static int[] counts() {
        int total = 0, deleted = 0, history = 0;
        SQLiteDatabase d = db();
        if (d == null) return new int[]{0, 0, 0};
        Cursor c = null;
        try {
            c = d.rawQuery("SELECT COUNT(*), SUM(CASE WHEN deleted=1 THEN 1 ELSE 0 END) FROM deleted_items WHERE account=?",
                    new String[]{accountKey()});
            if (c.moveToFirst()) {
                total = c.getInt(0);
                deleted = c.isNull(1) ? 0 : c.getInt(1);
            }
            if (c != null) c.close();
            c = d.rawQuery("SELECT COUNT(*) FROM edit_history WHERE account=?", new String[]{accountKey()});
            if (c.moveToFirst()) history = c.getInt(0);
        } catch (Throwable ignored) {
        } finally {
            if (c != null) try { c.close(); } catch (Throwable ignored) {}
        }
        return new int[]{total, deleted, history};
    }

    public static void clearForgetAll() {
        MEMORY.clear();
        SQLiteDatabase d = db();
        if (d != null) {
            try {
                d.execSQL("DELETE FROM deleted_items");
                d.execSQL("DELETE FROM edit_history");
            } catch (Throwable ignored) {
            }
        }
    }

    // ------------------------------------------------------------------ highlight drawable

    public static Drawable newHighlightDrawable(Context c) {
        return new HighlightDrawable(c, highlightColor(), brightness(), barDp(), tintOnly());
    }

    public static final class HighlightDrawable extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final int rgb;
        private final int alpha;
        private final float barPx;
        private final boolean configRtl;

        public HighlightDrawable(Context c, int rgb, int brightness, int barDp, boolean tintOnly) {
            this.rgb = rgb & 0x00FFFFFF;
            this.alpha = alphaForBrightness(brightness);
            this.barPx = tintOnly || barDp <= 0 ? 0f : barDp * c.getResources().getDisplayMetrics().density;
            this.configRtl = c.getResources().getConfiguration().getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            if (b.isEmpty()) return;
            boolean rtl = configRtl || getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
            if (alpha > 0) {
                paint.setColor((alpha << 24) | rgb);
                paint.setStyle(Paint.Style.FILL);
                canvas.drawRect(b, paint);
            }
            if (barPx > 0f) {
                paint.setColor(0xFF000000 | rgb);
                paint.setStyle(Paint.Style.FILL);
                if (rtl) canvas.drawRect(b.right - barPx, b.top, b.right, b.bottom, paint);
                else canvas.drawRect(b.left, b.top, b.left + barPx, b.bottom, paint);
            }
        }

        @Override public void setAlpha(int a) {}
        @Override public void setColorFilter(ColorFilter colorFilter) {}
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    // ------------------------------------------------------------------ shared view renderers

    private static int dp(Context c, float v) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, c.getResources().getDisplayMetrics()));
    }

    public static View buildFooter(final Context c, final String kind, final Runnable onDismiss) {
        final boolean snap = "photo".equals(kind) || "video".equals(kind);
        final String footer = snap ? FOOTER_SNAP : FOOTER_CHAT;
        final String action = snap ? "Dismiss Snap" : "Dismiss message";
        LinearLayout row = new LinearLayout(c);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.TOP);
        row.setTag(TAG_FOOTER);
        row.setPadding(0, dp(c, 4f), 0, 0);

        View eye = new EyeOffView(c, dp(c, 14f), BC.dim());
        eye.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        eye.setContentDescription(Loc.t(null));
        eye.setOnClickListener(v -> openFeatureSettings(c));
        row.addView(eye, new LinearLayout.LayoutParams(dp(c, 16f), dp(c, 18f)));

        TextView tv = new TextView(c);
        SpannableString sp = new SpannableString(footer);
        int start = footer.indexOf(action);
        if (start >= 0) {
            final Runnable click = onDismiss == null ? () -> {} : onDismiss;
            sp.setSpan(new ClickableSpan() {
                @Override public void onClick(View widget) { click.run(); }
                @Override public void updateDrawState(TextPaint ds) {
                    ds.setColor(BC.accent(widgetContext(c)));
                    ds.setUnderlineText(false);
                }
            }, start, start + action.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            sp.setSpan(new StyleSpan(Typeface.BOLD), start, start + action.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        tv.setText(sp);
        tv.setMovementMethod(LinkMovementMethod.getInstance());
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        tv.setTextColor(BC.dim());
        tv.setTypeface(BC.typeface(c, false));
        tv.setIncludeFontPadding(false);
        tv.setLineSpacing(dp(c, 2f), 1.08f);
        tv.setLinkTextColor(BC.accent(c));
        tv.setContentDescription((snap ? "Deleted Snap. " : "Deleted message. ") + footer);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lp.leftMargin = dp(c, 5f);
        row.addView(tv, lp);
        return row;
    }

    private static Context widgetContext(Context c) { return c; }

    private static void openFeatureSettings(Context c) {
        try {
            Activity a = findActivity(c);
            if (a != null) ModOverlay.openPanel(a, "deleted_settings");
        } catch (Throwable ignored) {
        }
    }

    private static Activity findActivity(Context ctx) {
        if (ctx instanceof Activity) return (Activity) ctx;
        Context cur = ctx;
        while (cur instanceof android.content.ContextWrapper) {
            if (cur instanceof Activity) return (Activity) cur;
            Context base = ((android.content.ContextWrapper) cur).getBaseContext();
            if (base == null || base == cur) break;
            cur = base;
        }
        try {
            return ModOverlay.getCurrentActivity();
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static View buildHistoryBlock(final Context c, final String conv, final long orderKey,
                                         final long messageId, final List<String> history,
                                         final boolean forceExpanded, final Runnable onChanged) {
        if (history == null || history.isEmpty()) return null;
        final String key = normalizeConv(conv) + ":" + orderKey;
        final boolean expanded = forceExpanded || EXPANDED.contains(key);
        LinearLayout box = new LinearLayout(c);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setTag(TAG_HISTORY);
        box.setPadding(0, 0, 0, dp(c, 4f));

        if (!expanded) {
            TextView toggle = new TextView(c);
            toggle.setText(Loc.t("Edited \u00b7 ") + history.size() + (history.size() == 1 ? " earlier version" : " earlier versions"));
            toggle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
            toggle.setTextColor(BC.dim());
            toggle.setTypeface(BC.typeface(c, false));
            toggle.setIncludeFontPadding(false);
            toggle.setPadding(0, dp(c, 2f), 0, dp(c, 2f));
            toggle.setContentDescription(Loc.t("Show earlier versions"));
            toggle.setOnClickListener(v -> {
                if (forceExpanded) return;
                EXPANDED.add(key);
                if (onChanged != null) onChanged.run();
            });
            box.addView(toggle);
            return box;
        }

        LinearLayout quote = new LinearLayout(c);
        quote.setOrientation(LinearLayout.VERTICAL);
        quote.setBackground(BC.round(BC.chip(), BC.dpf(c, 8f)));
        quote.setPadding(dp(c, 8f), dp(c, 5f), dp(c, 8f), dp(c, 5f));
        int start = Math.max(0, history.size() - MAX_EDIT_VERSIONS);
        for (int i = start; i < history.size(); i++) {
            String old = history.get(i);
            if (old == null || old.isEmpty()) continue;
            SpannableString ss = new SpannableString(old);
            ss.setSpan(new StrikethroughSpan(), 0, ss.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            ss.setSpan(new StyleSpan(Typeface.ITALIC), 0, ss.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            TextView line = new TextView(c);
            line.setText(ss);
            line.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
            line.setTextColor(BC.dim());
            line.setTypeface(BC.typeface(c, false));
            line.setIncludeFontPadding(false);
            line.setLineSpacing(dp(c, 1.5f), 1.06f);
            line.setPadding(0, dp(c, 1f), 0, dp(c, 1f));
            line.setTextIsSelectable(false);
            box.addView(line);
        }
        quote.setAlpha(0.78f);
        box.addView(quote);
        TextView remove = new TextView(c);
        remove.setText(Loc.t("Remove edit history"));
        remove.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
        remove.setTextColor(BC.accent(c));
        remove.setTypeface(BC.typeface(c, false));
        remove.setIncludeFontPadding(false);
        remove.setPadding(0, dp(c, 4f), 0, dp(c, 1f));
        remove.setClickable(true);
        remove.setOnClickListener(v -> {
            removeEditHistory(conv, orderKey, messageId);
            EXPANDED.remove(key);
            if (onChanged != null) onChanged.run();
            else if (c instanceof Activity) ((Activity) c).recreate();
        });
        box.addView(remove);
        return box;
    }

    // ------------------------------------------------------------------ media card

    private static final class EyeOffView extends View {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        EyeOffView(Context c, int size, int color) {
            super(c);
            p.setColor(color);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(Math.max(1.2f, size * 0.085f));
            p.setStrokeCap(Paint.Cap.ROUND);
        }
        @Override protected void onDraw(Canvas canvas) {
            float w = getWidth(), h = getHeight();
            float cx = w / 2f, cy = h / 2f;
            float rx = w * 0.40f, ry = h * 0.25f;
            RectF oval = new RectF(cx - rx, cy - ry, cx + rx, cy + ry);
            canvas.drawOval(oval, p);
            canvas.drawCircle(cx, cy, Math.min(w, h) * 0.10f, p);
            canvas.drawLine(w * 0.14f, h * 0.84f, w * 0.86f, h * 0.16f, p);
        }
    }

    private static final class MediaGlyphView extends View {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final boolean video;
        MediaGlyphView(Context c, int color, boolean video) {
            super(c);
            this.video = video;
            p.setColor(color);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(Math.max(1.4f, c.getResources().getDisplayMetrics().density * 1.6f));
            p.setStrokeJoin(Paint.Join.ROUND);
            p.setStrokeCap(Paint.Cap.ROUND);
        }
        @Override protected void onDraw(Canvas canvas) {
            float w = getWidth(), h = getHeight();
            float l = w * 0.10f, t = h * 0.18f, r = w * 0.90f, b = h * 0.82f;
            canvas.drawRoundRect(l, t, r, b, w * 0.10f, w * 0.10f, p);
            if (video) {
                p.setStyle(Paint.Style.FILL);
                android.graphics.Path tri = new android.graphics.Path();
                tri.moveTo(w * 0.42f, h * 0.36f);
                tri.lineTo(w * 0.66f, h * 0.50f);
                tri.lineTo(w * 0.42f, h * 0.64f);
                tri.close();
                canvas.drawPath(tri, p);
            } else {
                canvas.drawCircle(w * 0.34f, h * 0.38f, w * 0.06f, p);
                android.graphics.Path m = new android.graphics.Path();
                m.moveTo(l + w * 0.06f, b - h * 0.08f);
                m.lineTo(w * 0.40f, h * 0.46f);
                m.lineTo(w * 0.56f, h * 0.62f);
                m.lineTo(w * 0.72f, h * 0.42f);
                m.lineTo(r - w * 0.06f, b - h * 0.08f);
                canvas.drawPath(m, p);
            }
        }
    }

    private static Bitmap syntheticSavedBitmap(Context c) {
        int w = dp(c, 96), h = dp(c, 96);
        Bitmap bmp = Bitmap.createBitmap(Math.max(1, w), Math.max(1, h), Bitmap.Config.ARGB_8888);
        Canvas cv = new Canvas(bmp);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setShader(new LinearGradient(0, 0, w, h, new int[]{0xFF2A4A6B, 0xFF7C5CFF, 0xFFFFC46B}, null, Shader.TileMode.CLAMP));
        cv.drawRect(0, 0, w, h, p);
        p.setShader(null);
        p.setColor(0x33FFFFFF);
        cv.drawCircle(w * 0.72f, h * 0.28f, w * 0.14f, p);
        p.setColor(0x5520253A);
        cv.drawRect(0, h * 0.70f, w, h, p);
        return bmp;
    }

    /**
     * Builds the compact deleted Snap card used by both preview and conversation rows.
     * synthetic=true gives the preview its fictional saved photo; a real row only loads a verified
     * local saved copy and ignores a missing/stale file.
     */
    public static View buildMediaCard(final Context c, final Record rec, final boolean synthetic, final boolean allowTap) {
        final String kind = rec == null ? "unknown" : rec.kind;
        final boolean video = "video".equals(kind);
        final boolean photo = "photo".equals(kind);
        final boolean saved = rec != null && (savedCopyAvailable(rec) || (synthetic && photo));
        final boolean outgoing = rec != null && rec.sender != null && !rec.sender.isEmpty()
                && rec.sender.equalsIgnoreCase(accountKey());
        LinearLayout card = new LinearLayout(c);
        card.setTag(TAG_MEDIA_CARD);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        int pad = dp(c, 10f);
        card.setPadding(pad, pad, pad, pad);
        card.setBackground(BC.round(BC.cardAlt(), BC.dpf(c, 16f), 0x22FFFFFF, BC.dpf(c, 1f)));
        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
                Math.min(dp(c, 280f), (int) (c.getResources().getDisplayMetrics().widthPixels * 0.68f)),
                ViewGroup.LayoutParams.WRAP_CONTENT);
        cardLp.gravity = outgoing ? Gravity.END : Gravity.START;
        card.setLayoutParams(cardLp);

        if (saved) {
            final int thumb = dp(c, 64f);
            final ImageView image = new ImageView(c);
            image.setScaleType(ImageView.ScaleType.CENTER_CROP);
            image.setBackground(BC.round(0xFF1B1E27, BC.dpf(c, 10f)));
            image.setClipToOutline(true);
            final String path = rec == null ? "" : rec.savedPath;
            if (synthetic) {
                image.setImageBitmap(syntheticSavedBitmap(c));
            } else {
                Bitmap bmp = loadLocalThumb(c, path, thumb, video);
                if (bmp == null) {
                    // Stale thumbnail disappears instead of presenting a blank playable card.
                    return buildUnavailableCard(c, rec, outgoing);
                }
                image.setImageBitmap(bmp);
            }
            image.setContentDescription(Loc.t("Saved copy") + (video ? " video" : " photo"));
            card.addView(image, new LinearLayout.LayoutParams(thumb, thumb));
            if (video) {
                FrameLayout overlay = new FrameLayout(c);
                View play = new MediaGlyphView(c, 0xFFFFFFFF, true);
                FrameLayout.LayoutParams playLp = new FrameLayout.LayoutParams(dp(c, 26f), dp(c, 26f));
                playLp.gravity = Gravity.CENTER;
                overlay.addView(play, playLp);
                overlay.setLayoutParams(new LinearLayout.LayoutParams(thumb, thumb));
                card.addView(overlay, new LinearLayout.LayoutParams(thumb, thumb));
            }
            final String mediaPath = path;
            final View.OnClickListener open = v -> {
                if (!allowTap) return;
                if (video) playSavedVideo(c, card, rec, synthetic, image, mediaPath);
                else showSavedImage(c, rec, synthetic, image, mediaPath);
            };
            card.setClickable(allowTap);
            card.setFocusable(allowTap);
            card.setOnClickListener(open);
            if (video) image.setOnClickListener(open);
        } else {
            View glyphBox = new FrameLayout(c);
            View glyph = new MediaGlyphView(c, BC.dim(), video);
            FrameLayout.LayoutParams glp = new FrameLayout.LayoutParams(dp(c, 24f), dp(c, 24f));
            glp.gravity = Gravity.CENTER;
            ((FrameLayout) glyphBox).addView(glyph, glp);
            glyphBox.setBackground(BC.round(BC.chip(), BC.dpf(c, 12f)));
            card.addView(glyphBox, new LinearLayout.LayoutParams(dp(c, 46f), dp(c, 46f)));
        }

        LinearLayout texts = new LinearLayout(c);
        texts.setOrientation(LinearLayout.VERTICAL);
        int textPad = dp(c, saved ? 10f : 0f);
        texts.setPadding(textPad, 0, 0, 0);
        String title = photo ? "Photo Snap" : video ? "Video Snap" : "Deleted item";
        TextView titleView = new TextView(c);
        titleView.setText(title);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        titleView.setTextColor(BC.text());
        titleView.setTypeface(BC.typeface(c, true));
        titleView.setIncludeFontPadding(false);
        texts.addView(titleView);

        StringBuilder sub = new StringBuilder();
        if (saved) sub.append("Saved copy");
        else sub.append("No saved copy");
        if (video && rec != null && rec.savedDurationMs > 0 && saved) {
            long sec = Math.max(1L, Math.round(rec.savedDurationMs / 1000.0));
            sub.append(" \u00b7 ").append(sec).append("s");
        } else if (video && saved) {
            sub.append(" \u00b7 Tap to play");
        } else if (saved) {
            sub.append(" \u00b7 Tap to open");
        }
        TextView subView = new TextView(c);
        subView.setText(sub.toString());
        subView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        subView.setTextColor(BC.dim());
        subView.setTypeface(BC.typeface(c, false));
        subView.setIncludeFontPadding(false);
        subView.setPadding(0, dp(c, 3f), 0, 0);
        texts.addView(subView);
        card.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        card.setContentDescription(title + Loc.t(", ") + (saved ? "Saved copy" : "No saved copy"));
        return card;
    }

    private static View buildUnavailableCard(Context c, Record rec, boolean outgoing) {
        Record none = new Record();
        none.kind = rec == null ? "unknown" : rec.kind;
        none.sender = rec == null ? "" : rec.sender;
        none.savedPath = "";
        View card = buildMediaCard(c, none, false, false);
        return card;
    }

    private static Bitmap loadLocalThumb(Context c, String path, int size, boolean video) {
        try {
            if (path == null || path.trim().isEmpty()) return null;
            Bitmap src = video ? loadVideoFrame(c, path) : loadImageBitmap(c, path);
            if (src == null) return null;
            Bitmap out = Bitmap.createScaledBitmap(src, Math.max(1, size), Math.max(1, size), true);
            if (out != src) src.recycle();
            return out;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Bitmap loadImageBitmap(Context c, String path) {
        try {
            if (path.startsWith("content://")) {
                try (java.io.InputStream in = c.getContentResolver().openInputStream(Uri.parse(path))) {
                    return in == null ? null : android.graphics.BitmapFactory.decodeStream(in);
                }
            }
            File f = new File(path);
            if (!f.isFile() || f.length() <= 0) return null;
            return android.graphics.BitmapFactory.decodeFile(path);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Bitmap loadVideoFrame(Context c, String path) {
        MediaMetadataRetriever r = new MediaMetadataRetriever();
        try {
            if (path.startsWith("content://")) r.setDataSource(c, Uri.parse(path));
            else {
                File f = new File(path);
                if (!f.isFile() || f.length() <= 0) return null;
                r.setDataSource(path);
            }
            return r.getFrameAtTime(0L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC);
        } catch (Throwable ignored) {
            return null;
        } finally {
            try { r.release(); } catch (Throwable ignored) {}
        }
    }

    private static Activity activityFrom(Context c) {
        Context x = c;
        int guard = 0;
        while (x != null && guard++ < 8) {
            if (x instanceof Activity) return (Activity) x;
            if (x instanceof android.content.ContextWrapper) x = ((android.content.ContextWrapper) x).getBaseContext();
            else break;
        }
        return null;
    }

    private static Activity liveActivity(Context c) {
        Activity a = activityFrom(c);
        if (a != null && !a.isFinishing() && !a.isDestroyed()) return a;
        try {
            a = ModOverlay.getCurrentActivity();
            if (a != null && !a.isFinishing() && !a.isDestroyed()) return a;
        } catch (Throwable ignored) {}
        try {
            a = ModOverlay.getResumedActivity();
            if (a != null && !a.isFinishing() && !a.isDestroyed()) return a;
        } catch (Throwable ignored) {}
        return null;
    }

    private static void showSavedImage(Context c, Record rec, boolean synthetic, ImageView fallback, String path) {
        Activity ui = liveActivity(c);
        Context view = ui != null ? ui : c;
        try {
            Bitmap bmp = synthetic ? syntheticSavedBitmap(view) : loadLocalThumb(view, path, dp(view, 420f), false);
            if (bmp == null) {
                Toast.makeText(view, Loc.t("Saved copy is no longer available"), Toast.LENGTH_SHORT).show();
                return;
            }
            Dialog d = new Dialog(view);
            LinearLayout box = new LinearLayout(view);
            box.setOrientation(LinearLayout.VERTICAL);
            box.setPadding(dp(view, 12f), dp(view, 12f), dp(view, 12f), dp(view, 12f));
            box.setBackgroundColor(BC.bg());
            ImageView iv = new ImageView(view);
            iv.setAdjustViewBounds(true);
            iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
            iv.setImageBitmap(bmp);
            iv.setContentDescription(Loc.t("Saved copy"));
            box.addView(iv, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            TextView label = new TextView(view);
            label.setText(Loc.t("Saved copy"));
            label.setTextColor(BC.dim());
            label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
            label.setPadding(0, dp(view, 8f), 0, 0);
            box.addView(label);
            d.setContentView(box);
            d.show();
        } catch (Throwable t) {
            Log.w(TAG, "saved copy open failed: " + t);
            Toast.makeText(view, Loc.t("Could not open saved copy"), Toast.LENGTH_SHORT).show();
        }
    }

    private static void playSavedVideo(Context c, LinearLayout card, Record rec, boolean synthetic, ImageView image, String path) {
        if (synthetic) {
            Toast.makeText(c, Loc.t("Preview: saved video plays only after tap"), Toast.LENGTH_SHORT).show();
            return;
        }
        if (path == null || path.trim().isEmpty()) {
            Toast.makeText(c, Loc.t("Saved copy is no longer available"), Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            final VideoView video = new VideoView(c);
            video.setContentDescription(Loc.t("Saved copy video, playing"));
            LinearLayout.LayoutParams vlp = new LinearLayout.LayoutParams(Math.max(image.getWidth(), dp(c, 150f)), Math.max(image.getHeight(), dp(c, 150f)));
            card.addView(video, 0, vlp);
            image.setVisibility(View.GONE);
            if (path.startsWith("content://")) video.setVideoURI(Uri.parse(path));
            else video.setVideoPath(path);
            video.setOnPreparedListener(mp -> {
                mp.setLooping(false);
                video.start();
            });
            video.setOnCompletionListener(mp -> {
                try { card.removeView(video); } catch (Throwable ignored) {}
                image.setVisibility(View.VISIBLE);
            });
            video.setOnErrorListener((mp, what, extra) -> {
                try { card.removeView(video); } catch (Throwable ignored) {}
                image.setVisibility(View.VISIBLE);
                Toast.makeText(c, Loc.t("Could not play saved video"), Toast.LENGTH_SHORT).show();
                return true;
            });
            video.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                @Override public void onViewAttachedToWindow(View v) {}
                @Override public void onViewDetachedFromWindow(View v) {
                    try { video.stopPlayback(); } catch (Throwable ignored) {}
                }
            });
        } catch (Throwable t) {
            Toast.makeText(c, Loc.t("Could not play saved video"), Toast.LENGTH_SHORT).show();
        }
    }

    // ------------------------------------------------------------------ conversation row hook

    /** Called at the tail of gy61.p(hy0, hy0, rns) after the row's own binder ran. */
    /** Decorate a deleted-Snap ERASE status row (qjs/rjs) in place with the shared media card. */
    private static void decorateStatusMediaRow(final View itemView, final Record rec, final ModelInfo info) {
        try {
            final Context c = itemView.getContext();
            final boolean showHighlight = brightness() > 0 || (!tintOnly() && barDp() > 0);
            final String fConv = info.conv;
            final long fOrder = info.orderKey;
            final long fMid = info.messageId;
            final Runnable redismiss = () -> {
                dismiss(fConv, fOrder, fMid);
                removeTaggedLive(itemView, LIVE_FOOTER_TAG);
                removeTaggedLive(itemView, LIVE_MEDIA_TAG);
                try {
                    if (itemView instanceof LinearLayout) ((LinearLayout) itemView).setOrientation(LinearLayout.HORIZONTAL);
                } catch (Throwable ignored) {}
                cleanDecor(itemView);
                try { itemView.requestLayout(); } catch (Throwable ignored) {}
            };
            if (itemView instanceof ViewGroup) {
                ViewGroup g = (ViewGroup) itemView;
                for (int i = 0; i < g.getChildCount(); i++) {
                    View ch = g.getChildAt(i);
                    if (ch != null && !LIVE_MEDIA_TAG.equals(ch.getTag())) hideLiveView(ch);
                }
            }
            if (itemView instanceof LinearLayout) ((LinearLayout) itemView).setOrientation(LinearLayout.VERTICAL);
            boolean outgoing = info.sender != null && !info.sender.isEmpty() && info.sender.equalsIgnoreCase(accountKey());
            LinearLayout wrap = new LinearLayout(c);
            wrap.setOrientation(LinearLayout.VERTICAL);
            wrap.setTag(LIVE_MEDIA_TAG);
            wrap.setPadding(0, dp(c, 2f), 0, 0);
            View card = buildMediaCard(c, rec, false, true);
            int side = dp(c, 8f);
            if (card != null) {
                ViewGroup.LayoutParams clp = card.getLayoutParams();
                if (clp instanceof LinearLayout.LayoutParams) {
                    LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) clp;
                    lp.leftMargin = side;
                    lp.rightMargin = side;
                    wrap.addView(card, lp);
                } else {
                    wrap.addView(card, new LinearLayout.LayoutParams(
                            Math.min(dp(c, 280f), (int) (c.getResources().getDisplayMetrics().widthPixels * 0.68f)),
                            ViewGroup.LayoutParams.WRAP_CONTENT));
                }
            }
            View footer = buildFooter(c, rec.kind, redismiss);
            footer.setTag(LIVE_FOOTER_TAG);
            alignFooter(footer, outgoing);
            LinearLayout.LayoutParams flp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            flp.leftMargin = side;
            flp.rightMargin = side;
            wrap.addView(footer, flp);
            if (showHighlight) wrap.setBackground(newHighlightDrawable(c));
            if (itemView instanceof ViewGroup) {
                ((ViewGroup) itemView).addView(wrap, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            }
            installHoldTracker(wrap, rec);
            if (card != null) installHoldTracker(card, rec);
            try { itemView.requestLayout(); } catch (Throwable ignored) {}
        } catch (Throwable t) {
            Log.w(TAG, "decorateStatusMediaRow", t);
        }
    }

    public static void onMessageRowBind(Object binder, Object currentModel, Object previousModel) {
        try {
            if (binder == null || currentModel == null) return;
            View itemView = null;
            try {
                Object a = getFieldAny(binder, "a");
                if (a instanceof View) itemView = (View) a;
            } catch (Throwable ignored) {
            }
            if (itemView == null) {
                Object v = callNoArg(binder, "v");
                if (v instanceof View) itemView = (View) v;
            }
            if (itemView == null) return;
            try {
                if (itemView instanceof LinearLayout && itemView.getClass().getName().contains("SwipeableMessageLinearLayout")) {
                    ((LinearLayout) itemView).setOrientation(LinearLayout.HORIZONTAL);
                }
            } catch (Throwable ignored) {}
            removeTaggedLive(itemView, LIVE_FOOTER_TAG);
            removeTaggedLive(itemView, LIVE_MEDIA_TAG);
            // Current chat rows use SwipeableMessageLinearLayout (id 0x7f0b063c) as the swipe
            // container, not a vertical content container. Decorating it from gy61.p puts a second
            // footer beside the bubble (off-screen) and stretches the row to full height. Delegate
            // those rows to the live StackDraw/Valdi holder hook instead.
            try {
                View messageContent = itemView.findViewById(ID_MESSAGE_CONTENT);
                if (messageContent != null && messageContent.getClass().getName().contains("SwipeableMessageLinearLayout")) {
                    cleanDecor(itemView);
                    if (Prefs.getBool(Prefs.BC_DELETED_INLINE, true)) onLiveMessageRowBind(binder, currentModel);
                    return;
                }
            } catch (Throwable ignored) {
            }
            cleanDecor(itemView);
            if (!Prefs.getBool(Prefs.BC_DELETED_INLINE, true)) return;
            if (!Prefs.getBool(Prefs.KEEP_DELETED_MSGS, true) && false) return;

            ModelInfo info = readModel(currentModel);
            if (info == null || info.conv.isEmpty()) return;
            try {
                EditTextOverride.noteConversation(info.conv);
                MessageTools.attachRow(itemView, info.conv, info.orderKey, info.messageId,
                        info.sender == null ? "" : MessageVault.shortId(info.sender), info.createdAt, info.edited,
                        info.reactions);
            } catch (Throwable ignored) {
            }
            Record rec = find(info.conv, info.orderKey, info.messageId);
            if (rec == null || !rec.deleted) {
                try {
                    MessageTools.applyRowHighlights(itemView, info.conv);
                    MessageTools.applyRowSpoiler(itemView, info.conv, info.orderKey, info.messageId);
                    MessageTools.applyRowLinkLabels(itemView, info.conv);
                } catch (Throwable ignored) {
                }
            }
            if (rec == null) return;
            boolean visible = isKindVisible(rec.kind);
            boolean isMedia = "photo".equals(rec.kind) || "video".equals(rec.kind) || "unknown".equals(rec.kind);
            if (visible && rec.deleted && !rec.dismissed && isMedia && findContentContainer(itemView) == null) {
                // Deleted Snap messages arrive in the current chat list as ERASE/status label rows
                // (qjs/rjs: "YOU DELETED A SNAP") with no generic content container. Replace the
                // label row in place with the shared compact media card + exact Snap footer.
                decorateStatusMediaRow(itemView, rec, info);
                return;
            }
            boolean expandedChanged = decorate(itemView, rec, info, visible);
            if (expandedChanged) {
                // Re-run once if a listener changed history state; normally false.
            }
        } catch (Throwable t) {
            Log.w(TAG, "onMessageRowBind", t);
        }
    }

    private static final class ModelInfo {
        String conv = "";
        long orderKey;
        long messageId;
        long createdAt;
        String sender = "";
        String contentType = "";
        boolean edited;
        ArrayList<String> reactions = new ArrayList<>();
    }

    private static ArrayList<String> readReactions(Object src) {
        ArrayList<String> out = new ArrayList<>();
        try {
            Object list = callNoArg(src, "p");
            if (!(list instanceof List)) return out;
            for (Object item : (List<?>) list) {
                if (item == null) continue;
                Object reaction = callNoArg(item, "getReaction");
                Object rc = reaction == null ? null : callNoArg(reaction, "getReactionContent");
                Object emoji = rc == null ? null : callNoArg(rc, "getEmoji");
                Object uid = callNoArg(item, "getUserId");
                String user = "";
                if (uid != null) {
                    Object id = callNoArg(uid, "getId");
                    if (id instanceof byte[]) {
                        StringBuilder sb = new StringBuilder();
                        for (byte b : (byte[]) id) sb.append(String.format(Locale.US, "%02x", b & 0xff));
                        user = sb.toString();
                    }
                }
                if (emoji != null || reaction != null) {
                    out.add((emoji == null ? "reaction" : String.valueOf(emoji)) + "|" + user);
                }
            }
        } catch (Throwable ignored) {
        }
        return out;
    }

    private static void removeTaggedLive(View v, String tag) {
        if (v == null) return;
        try {
            if (tag.equals(v.getTag())) {
                if (v.getParent() instanceof ViewGroup) {
                    try { ((ViewGroup) v.getParent()).removeView(v); } catch (Throwable ignored) {}
                }
                return;
            }
            if (v instanceof ViewGroup) {
                ViewGroup g = (ViewGroup) v;
                for (int i = g.getChildCount() - 1; i >= 0; i--) removeTaggedLive(g.getChildAt(i), tag);
            }
        } catch (Throwable ignored) {}
    }

    private static final Map<View, android.graphics.drawable.Drawable> LIVE_ORIGINAL_BG = new java.util.WeakHashMap<>();

    /**
     * ChapChap Section 1 for the current live chat list (tap0.w(i721, i721) tail hook).
     * The row content is a StackDrawLayout holder (rap0) inside SwipeableMessageLinearLayout;
     * decorate in place with highlight background and exact footer + local Dismiss action.
     */
    private static void hideLiveView(View v) {
        if (v == null) return;
        try {
            if (!HIDDEN_VIEWS.containsKey(v)) HIDDEN_VIEWS.put(v, v.getVisibility());
            v.setVisibility(View.GONE);
        } catch (Throwable ignored) {
        }
    }

    private static final Map<Class<?>, java.lang.reflect.Method> LIVE_REBIND_METHODS =
            new java.util.concurrent.ConcurrentHashMap<>();

    /** Calls the native row binder's 2-arg w(model, holder) again so StackDraw text re-runs hooks. */
    private static Runnable makeLiveRebind(final Object binder, final Object model, final Object holder) {
        if (binder == null || model == null) return null;
        final java.lang.reflect.Method m;
        try {
            Class<?> cls = binder.getClass();
            java.lang.reflect.Method found = LIVE_REBIND_METHODS.get(cls);
            if (found == null) {
                for (Class<?> c = cls; c != null && c != Object.class && found == null; c = c.getSuperclass()) {
                    for (java.lang.reflect.Method cand : c.getDeclaredMethods()) {
                        if ("w".equals(cand.getName()) && cand.getParameterTypes().length == 2) {
                            found = cand;
                            break;
                        }
                    }
                }
                if (found != null) {
                    found.setAccessible(true);
                    LIVE_REBIND_METHODS.put(cls, found);
                }
            }
            m = found;
        } catch (Throwable ignored) {
            return null;
        }
        if (m == null) return null;
        return () -> {
            try {
                m.invoke(binder, model, holder);
            } catch (Throwable t) {
                Log.w(TAG, "live row rebind failed", t);
            }
        };
    }

    public static void onLiveMessageRowBind(Object binder, Object model) {
        onLiveMessageRowBindInternal(binder, model, null, false);
    }

    public static void onLiveMessageRowBind(Object binder, Object model, Object rowHolder) {
        onLiveMessageRowBindInternal(binder, model, rowHolder, true);
    }

    private static void onLiveMessageRowBindInternal(Object binder, Object model, Object rowHolder, boolean allowRebind) {
        try {
            if (binder == null || model == null) return;
            View frame = null;
            Object frameObj = getFieldAny(binder, "n0");
            if (frameObj instanceof View) frame = (View) frameObj;
            View itemRoot = null;
            try {
                Object vv = callNoArg(binder, "v");
                if (vv instanceof View) itemRoot = (View) vv;
            } catch (Throwable ignored) {}
            if (itemRoot == null && frame != null) {
                itemRoot = frame.getParent() instanceof View ? (View) frame.getParent() : frame;
            }
            if (itemRoot == null) return;
            try {
                if (allowRebind) {
                    Runnable liveRebind = makeLiveRebind(binder, model, rowHolder);
                    if (liveRebind != null) MessageTools.registerLiveRowRebind(itemRoot, liveRebind);
                }
            } catch (Throwable ignored) {
            }
            View layout = null;
            Object layoutObj = getFieldAny(binder, "m0");
            if (layoutObj instanceof View) layout = (View) layoutObj;
            if (layout != null) {
                try {
                    if (layout.getVisibility() != View.VISIBLE) layout.setVisibility(View.VISIBLE);
                } catch (Throwable ignored) {}
            }
            removeTaggedLive(itemRoot, LIVE_FOOTER_TAG);
            removeTaggedLive(itemRoot, LIVE_MEDIA_TAG);
            cleanDecor(itemRoot);
            if (layout != null && LIVE_ORIGINAL_BG.containsKey(layout)) {
                try { layout.setBackground(LIVE_ORIGINAL_BG.remove(layout)); } catch (Throwable ignored) {}
            }
            Object src = getFieldAny(model, "Y");
            if (src == null || callNoArg(src, "getConversationId") == null) src = model;
            Object convObj = callNoArg(src, "getConversationId");
            String conv = normalizeConv(convObj == null ? null : String.valueOf(convObj));
            if (conv.isEmpty()) return;
            lastLiveConv = conv;
            if (!conv.equals(lastLoggedLiveConv)) {
                lastLoggedLiveConv = conv;
                android.util.Log.i("SnapTweaksKeyword", "live chat conv=" + conv);
            }
            long orderKey = 0L, messageId = 0L;
            Object ok = callNoArg(src, "g");
            if (ok instanceof Number) orderKey = ((Number) ok).longValue();
            Object mid = callNoArg(src, "G");
            if (mid instanceof Number) messageId = ((Number) mid).longValue();
            Record rec = find(conv, orderKey, messageId);
            try {
                ModelInfo mtInfo = readModel(model);
                if (mtInfo != null && !mtInfo.conv.isEmpty()) {
                    final String mtSender = mtInfo.sender == null ? "" : mtInfo.sender;
                    MessageTools.attachRow(itemRoot, mtInfo.conv, mtInfo.orderKey, mtInfo.messageId,
                            mtSender.isEmpty() ? "" : MessageVault.shortId(mtSender), mtInfo.createdAt,
                            mtInfo.edited, mtInfo.reactions, rec == null ? null : rec.body);
                }
            } catch (Throwable ignored) {
            }
            try {
                MessageTools.onLiveRowBound(itemRoot, conv, orderKey, messageId,
                        rec == null || rec.body == null ? "" : rec.body);
            } catch (Throwable ignored) {
            }
            if (!Prefs.getBool(Prefs.BC_DELETED_INLINE, true)) return;
            if (rec == null) return;
            boolean deletedActive = rec.deleted && !rec.dismissed;
            boolean hasHistory = !rec.history.isEmpty() && editHistoryVisible() && !rec.editsRemoved
                    && !(rec.deleted && rec.dismissed);
            if (!deletedActive && !hasHistory) return;
            if (!isKindVisible(rec.kind)) return;
            boolean isMedia = "photo".equals(rec.kind) || "video".equals(rec.kind) || "unknown".equals(rec.kind);
            if (isMedia && !deletedActive) return;
            if (deletedActive && !isMedia && layout != null) {
                try {
                    ViewGroup.LayoutParams lp = layout.getLayoutParams();
                    if (lp != null && lp.height == ViewGroup.LayoutParams.MATCH_PARENT) {
                        lp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
                        layout.setLayoutParams(lp);
                    }
                } catch (Throwable ignored) {}
            }
            Context c = itemRoot.getContext();
            boolean showHighlight = deletedActive && (brightness() > 0 || (!tintOnly() && barDp() > 0));
            final View rootView = itemRoot;
            final View layoutView = layout;
            final String fConv = conv;
            final long fOrder = orderKey;
            final long fMid = messageId;
            final boolean fTextRow = !isMedia;
            final Runnable redismiss = () -> {
                dismiss(fConv, fOrder, fMid);
                removeTaggedLive(rootView, LIVE_FOOTER_TAG);
                removeTaggedLive(rootView, LIVE_MEDIA_TAG);
                cleanDecor(rootView);
                if (layoutView != null) {
                    if (LIVE_ORIGINAL_BG.containsKey(layoutView)) {
                        try { layoutView.setBackground(LIVE_ORIGINAL_BG.remove(layoutView)); } catch (Throwable ignored) {}
                    }
                    // The live body was restored from MessageVault for this deleted row; once dismissed
                    // locally, hide it immediately so the native blank/deleted state shows without a reopen.
                    if (fTextRow) {
                        try { layoutView.setVisibility(View.GONE); } catch (Throwable ignored) {}
                    }
                }
                try { rootView.requestLayout(); } catch (Throwable ignored) {}
            };
            String sender = rec.sender == null ? "" : rec.sender;
            boolean outgoing = !sender.isEmpty() && sender.equalsIgnoreCase(accountKey());
            if (!fTextRow) {
                // Live photo/video/unknown Snap rows: replace the native media/plugin content with
                // the shared compact media card + exact Snap footer while keeping the outer row.
                View mediaHost = null;
                View z0 = null;
                Object z0Obj = getFieldAny(binder, "z0");
                if (z0Obj instanceof View) z0 = (View) z0Obj;
                boolean rootHost = false;
                if (z0 != null) {
                    Object t0Obj = getFieldAny(binder, "t0");
                    View t0 = t0Obj instanceof View ? (View) t0Obj : null;
                    if (t0 != null) {
                        View p = t0.getParent() instanceof View ? (View) t0.getParent() : t0;
                        View pluginHide = (p != null && p != z0) ? p : t0;
                        hideLiveView(pluginHide);
                    }
                    View inner = z0.findViewById(ID_TEXT_CARD_COLUMN);
                    mediaHost = inner instanceof ViewGroup ? inner : z0;
                } else {
                    View holder = layout;
                    View swipe = null;
                    if (holder != null && holder.getParent() instanceof View
                            && holder.getParent().getClass().getName().contains("SwipeableMessageLinearLayout")) {
                        swipe = (View) holder.getParent();
                    }
                    View hide = swipe != null ? swipe : (holder != null ? holder : frame);
                    if (hide != null) hideLiveView(hide);
                    mediaHost = itemRoot;
                    rootHost = true;
                }
                if (mediaHost instanceof ViewGroup) {
                    LinearLayout wrap = new LinearLayout(c);
                    wrap.setOrientation(LinearLayout.VERTICAL);
                    wrap.setTag(LIVE_MEDIA_TAG);
                    wrap.setPadding(0, dp(c, 2f), 0, 0);
                    View card = buildMediaCard(c, rec, false, true);
                    int side = rootHost ? 0 : dp(c, 8f);
                    if (card != null) {
                        ViewGroup.LayoutParams clp = card.getLayoutParams();
                        if (clp instanceof LinearLayout.LayoutParams) {
                            LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) clp;
                            lp.leftMargin = side;
                            lp.rightMargin = side;
                            wrap.addView(card, lp);
                        } else {
                            wrap.addView(card, new LinearLayout.LayoutParams(
                                    Math.min(dp(c, 280f), (int) (c.getResources().getDisplayMetrics().widthPixels * 0.68f)),
                                    ViewGroup.LayoutParams.WRAP_CONTENT));
                        }
                    }
                    View footer = buildFooter(c, rec.kind, redismiss);
                    footer.setTag(LIVE_FOOTER_TAG);
                    alignFooter(footer, outgoing);
                    LinearLayout.LayoutParams flp = new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    flp.leftMargin = side;
                    flp.rightMargin = side;
                    wrap.addView(footer, flp);
                    if (showHighlight) wrap.setBackground(newHighlightDrawable(c));
                    LinearLayout.LayoutParams wlp = new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    if (rootHost) {
                        wlp.leftMargin = dp(c, 8f);
                        wlp.rightMargin = dp(c, 8f);
                    }
                    ((ViewGroup) mediaHost).addView(wrap, wlp);
                    installHoldTracker(wrap, rec);
                    if (card != null) installHoldTracker(card, rec);
                    try { itemRoot.requestLayout(); } catch (Throwable ignored) {}
                }
                return;
            }
            if (hasHistory && itemRoot instanceof ViewGroup) {
                View hist = buildHistoryBlock(c, conv, orderKey, messageId, rec.history, false,
                        () -> onLiveMessageRowBind(binder, model));
                if (hist != null) {
                    LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    hlp.leftMargin = dp(c, 8f);
                    hlp.rightMargin = dp(c, 8f);
                    ((ViewGroup) itemRoot).addView(hist, 0, hlp);
                }
            }
            if (deletedActive) {
                if (showHighlight && layout != null) {
                    LIVE_ORIGINAL_BG.put(layout, layout.getBackground());
                    layout.setBackground(newHighlightDrawable(c));
                }
                View footer = buildFooter(c, rec.kind, redismiss);
                footer.setTag(LIVE_FOOTER_TAG);
                alignFooter(footer, outgoing);
                if (itemRoot instanceof ViewGroup) {
                    ((ViewGroup) itemRoot).addView(footer, new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                }
                installHoldTracker(layout != null ? layout : itemRoot, rec);
            }
            try { itemRoot.requestLayout(); } catch (Throwable ignored) {}
        } catch (Throwable t) {
            Log.w(TAG, "onLiveMessageRowBind", t);
        }
    }

    private static ModelInfo readModel(Object model) {
        try {
            Object p471 = getFieldAny(model, "Y");
            Object src = p471 != null ? p471 : model;
            ModelInfo mi = new ModelInfo();
            Object conv = callNoArg(src, "getConversationId");
            mi.conv = normalizeConv(conv == null ? null : String.valueOf(conv));
            Object ok = callNoArg(src, "g");
            if (ok instanceof Number) mi.orderKey = ((Number) ok).longValue();
            Object mid = callNoArg(src, "G");
            if (mid instanceof Number) mi.messageId = ((Number) mid).longValue();
            Object created = callNoArg(src, "c");
            if (created instanceof Number) mi.createdAt = ((Number) created).longValue();
            Object sender = callNoArg(src, "a0");
            if (sender != null) mi.sender = normalizeConv(String.valueOf(sender));
            Object ct = callNoArg(src, "f");
            if (ct instanceof Enum) mi.contentType = ((Enum<?>) ct).name();
            else if (ct != null) mi.contentType = String.valueOf(ct);
            Object ed = callNoArg(src, "R");
            if (ed instanceof Boolean) mi.edited = (Boolean) ed;
            mi.reactions = readReactions(src);
            return mi;
        } catch (Throwable t) {
            return null;
        }
    }

    private static boolean decorate(final View itemView, final Record rec, final ModelInfo info, boolean visible) {
        if (!visible) return false;
        final Context c = itemView.getContext();
        final boolean deleted = rec.deleted && !rec.dismissed;
        final boolean showFooter = deleted;
        final boolean showHighlight = deleted && (brightness() > 0 || (!tintOnly() && barDp() > 0));
        final boolean isMedia = "photo".equals(rec.kind) || "video".equals(rec.kind) || "unknown".equals(rec.kind);
        final View content = findContentContainer(itemView);
        final boolean outgoing = info.sender != null && !info.sender.isEmpty() && info.sender.equalsIgnoreCase(accountKey());

        if (showHighlight && content != null) {
            View rowContainer = itemView.findViewById(ID_ROW_CONTAINER);
            if (rowContainer == null && itemView instanceof ViewGroup && ((ViewGroup) itemView).getChildCount() > 0) {
                rowContainer = ((ViewGroup) itemView).getChildAt(0);
            }
            if (rowContainer != null && !ORIGINAL_BG.containsKey(rowContainer)) {
                ORIGINAL_BG.put(rowContainer, rowContainer.getBackground());
            }
            if (rowContainer != null) rowContainer.setBackground(newHighlightDrawable(c));
        }

        final Runnable redismiss = () -> {
            dismiss(info.conv, info.orderKey, info.messageId);
            cleanDecor(itemView);
        };

        if (deleted) {
            installHoldTracker(itemView, rec);
            installHoldTracker(content, rec);
        }

        if (content instanceof ViewGroup) {
            ViewGroup cc = (ViewGroup) content;
            final Runnable rerender = () -> {
                cleanDecor(itemView);
                decorate(itemView, rec, info, true);
            };
            if (deleted && isMedia) {
                // Hide native placeholder content so the compact card is the only presentation,
                // while keeping the native row, author, side and timestamp untouched.
                hideChildren(cc);
                View card = buildMediaCard(c, rec, false, true);
                cc.addView(card);
                View footer = buildFooter(c, rec.kind, redismiss);
                alignFooter(footer, outgoing);
                cc.addView(footer);
            } else {
                boolean hasHistory = !rec.history.isEmpty() && editHistoryVisible() && !rec.editsRemoved;
                if (hasHistory) {
                    View hist = buildHistoryBlock(c, info.conv, info.orderKey, info.messageId, rec.history, false, rerender);
                    if (hist != null) {
                        int idx = 0;
                        View textView = cc.findViewById(ID_TEXT_VIEW);
                        if (textView != null && textView.getParent() == cc) {
                            idx = cc.indexOfChild(textView);
                        }
                        cc.addView(hist, idx, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                    }
                }
                if (showFooter) {
                    View footer = buildFooter(c, rec.kind, redismiss);
                    alignFooter(footer, outgoing);
                    cc.addView(footer);
                }
            }
        }
        return false;
    }

    private static void alignFooter(View footer, boolean outgoing) {
        if (footer instanceof LinearLayout) {
            ((LinearLayout) footer).setGravity((outgoing ? Gravity.END : Gravity.START) | Gravity.TOP);
        }
        ViewGroup.LayoutParams lp = footer.getLayoutParams();
        if (lp instanceof LinearLayout.LayoutParams) {
            ((LinearLayout.LayoutParams) lp).gravity = outgoing ? Gravity.END : Gravity.START;
            footer.setLayoutParams(lp);
        }
    }

    private static void hideChildren(ViewGroup group) {
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child == null || TAG_HISTORY.equals(child.getTag()) || TAG_FOOTER.equals(child.getTag()) || TAG_MEDIA_CARD.equals(child.getTag())) continue;
            if (!HIDDEN_VIEWS.containsKey(child)) HIDDEN_VIEWS.put(child, child.getVisibility());
            child.setVisibility(View.GONE);
        }
    }

    private static void cleanDecor(View itemView) {
        if (itemView == null) return;
        try {
            removeTagged(itemView, TAG_HISTORY);
            removeTagged(itemView, TAG_FOOTER);
            removeTagged(itemView, TAG_MEDIA_CARD);
            removeTagged(itemView, "chapchap_spoiler");
            removeTagged(itemView, "chapchap_link_label");
            // Restore any hidden native children.
            for (Map.Entry<View, Integer> e : new ArrayList<>(HIDDEN_VIEWS.entrySet())) {
                View v = e.getKey();
                if (v == null) continue;
                if (isDescendantOf(v, itemView)) {
                    v.setVisibility(e.getValue() == null ? View.VISIBLE : e.getValue());
                    HIDDEN_VIEWS.remove(v);
                }
            }
            View rowContainer = itemView.findViewById(ID_ROW_CONTAINER);
            if (rowContainer == null && itemView instanceof ViewGroup && ((ViewGroup) itemView).getChildCount() > 0) {
                rowContainer = ((ViewGroup) itemView).getChildAt(0);
            }
            if (rowContainer != null && ORIGINAL_BG.containsKey(rowContainer)) {
                rowContainer.setBackground(ORIGINAL_BG.get(rowContainer));
            }
        } catch (Throwable ignored) {
        }
    }

    private static boolean isDescendantOf(View v, View root) {
        ViewParent p = v.getParent();
        int guard = 0;
        while (p != null && guard++ < 40) {
            if (p == root) return true;
            if (!(p instanceof View)) return false;
            p = ((View) p).getParent();
        }
        return false;
    }

    private static void removeTagged(View root, String tag) {
        if (root == null) return;
        if (tag.equals(root.getTag())) {
            ViewParent p = root.getParent();
            if (p instanceof ViewGroup) {
                try { ((ViewGroup) p).removeView(root); } catch (Throwable ignored) {}
            }
            return;
        }
        if (root instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) root;
            for (int i = g.getChildCount() - 1; i >= 0; i--) removeTagged(g.getChildAt(i), tag);
        }
    }

    private static View findContentContainer(View itemView) {
        View v = itemView.findViewById(ID_MESSAGE_CONTENT);
        if (v != null) return v;
        v = itemView.findViewById(ID_TEXT_VIEW);
        if (v != null && v.getParent() instanceof View) return (View) v.getParent();
        return null;
    }

    // ------------------------------------------------------------------ preview (same renderer)

    public static View buildPreview(final Context c) {
        LinearLayout root = new LinearLayout(c);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackground(BC.round(BC.bg(), BC.dpf(c, 16f), BC.divider(), BC.dpf(c, 1f)));
        root.setPadding(dp(c, 10f), dp(c, 10f), dp(c, 10f), dp(c, 10f));
        root.setTag("chapchap_deleted_preview");

        if (Prefs.getBool(Prefs.APP_LOCK, false)) {
            TextView locked = new TextView(c);
            locked.setText(Loc.t("Preview hidden while App Lock is on"));
            locked.setTextColor(BC.dim());
            locked.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
            locked.setPadding(dp(c, 8f), dp(c, 16f), dp(c, 8f), dp(c, 16f));
            root.addView(locked);
            return root;
        }

        root.addView(previewBubble(c, "Wynie", "Are we still on for coffee?", false, false, null));
        Record edited = new Record();
        edited.kind = "chat";
        edited.conv = "preview";
        edited.orderKey = 2;
        edited.body = "Meet at 4 by the station";
        edited.history.add("Meet at 3");
        edited.history.add("Meet at 3:30");
        root.addView(previewBubble(c, "You", edited.body, true, false, edited));

        Record delText = new Record();
        delText.kind = "chat";
        delText.conv = "preview";
        delText.orderKey = 3;
        delText.body = "I left the keys under the blue pot";
        root.addView(previewBubble(c, "Wynie", delText.body, false, true, delText));

        root.addView(previewMediaRow(c, "photo", true, "Saved copy", 0L));
        root.addView(previewMediaRow(c, "video", false, "No saved copy", 12_000L));
        root.addView(previewBubble(c, "You", "See you there!", false, false, null));
        return root;
    }

    private static View previewBubble(final Context c, String author, String body, boolean edited,
                                      boolean deleted, final Record rec) {
        LinearLayout outer = new LinearLayout(c);
        outer.setOrientation(LinearLayout.VERTICAL);
        boolean outgoing = "You".equals(author);
        outer.setGravity((outgoing ? Gravity.END : Gravity.START));
        outer.setPadding(dp(c, 8f), dp(c, 6f), dp(c, 8f), dp(c, 6f));
        if (deleted) outer.setBackground(newHighlightDrawable(c));

        boolean showHistory = edited && rec != null && rec.history != null && !rec.history.isEmpty() && editHistoryVisible();
        if (showHistory) {
            LinearLayout bubbleCol = new LinearLayout(c);
            bubbleCol.setOrientation(LinearLayout.VERTICAL);
            bubbleCol.setGravity(outgoing ? Gravity.END : Gravity.START);
            bubbleCol.setBackground(BC.round(BC.cardAlt(), BC.dpf(c, 16f), BC.divider(), BC.dpf(c, 1f)));
            bubbleCol.setPadding(dp(c, 10f), dp(c, 7f), dp(c, 10f), dp(c, 7f));
            View hist = buildHistoryBlock(c, "preview", rec.orderKey, 0L, rec.history, true, null);
            if (hist != null) bubbleCol.addView(hist);
            TextView latest = new TextView(c);
            latest.setText(body);
            latest.setTextColor(BC.text());
            latest.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
            latest.setTypeface(BC.typeface(c, false));
            latest.setIncludeFontPadding(false);
            bubbleCol.addView(latest);
            outer.addView(bubbleCol);
            return outer;
        }

        LinearLayout col = new LinearLayout(c);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setGravity(outgoing ? Gravity.END : Gravity.START);
        TextView bubble = new TextView(c);
        bubble.setText(body);
        bubble.setTextColor(BC.text());
        bubble.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        bubble.setTypeface(BC.typeface(c, false));
        bubble.setIncludeFontPadding(false);
        bubble.setPadding(dp(c, 12f), dp(c, 8f), dp(c, 12f), dp(c, 8f));
        bubble.setBackground(BC.round(outgoing ? BC.alpha(BC.accent(c), 0.20f) : BC.cardAlt(), BC.dpf(c, 16f)));
        bubble.setMaxWidth((int) (c.getResources().getDisplayMetrics().widthPixels * 0.72f));
        col.addView(bubble);
        if (edited) {
            TextView mark = new TextView(c);
            mark.setText(Loc.t("Edited"));
            mark.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
            mark.setTextColor(BC.dim());
            mark.setPadding(0, dp(c, 2f), 0, 0);
            col.addView(mark);
        }
        if (deleted) {
            View footer = buildFooter(c, "chat", () -> {
                try { Toast.makeText(c, Loc.t("Preview: Dismiss is local-only"), Toast.LENGTH_SHORT).show(); } catch (Throwable ignored) {}
            });
            col.addView(footer);
        }
        outer.addView(col);
        return outer;
    }

    private static View previewMediaRow(Context c, final String kind, boolean saved, String label, long durationMs) {
        Record rec = new Record();
        rec.kind = kind;
        rec.deleted = true;
        if (saved) {
            rec.savedPath = "preview:" + kind;
            rec.savedDurationMs = durationMs;
        }
        LinearLayout outer = new LinearLayout(c);
        outer.setOrientation(LinearLayout.VERTICAL);
        outer.setGravity(Gravity.START);
        outer.setPadding(dp(c, 8f), dp(c, 6f), dp(c, 8f), dp(c, 6f));
        outer.setBackground(newHighlightDrawable(c));
        View card = buildMediaCard(c, rec, true, true);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                Math.min(dp(c, 280f), (int) (c.getResources().getDisplayMetrics().widthPixels * 0.68f)),
                ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.gravity = Gravity.START;
        outer.addView(card, lp);
        View footer = buildFooter(c, kind, () -> {
            try { Toast.makeText(c, Loc.t("Preview: Dismiss is local-only"), Toast.LENGTH_SHORT).show(); } catch (Throwable ignored) {}
        });
        outer.addView(footer);
        return outer;
    }

    // ------------------------------------------------------------------ synthetic self-test

    private static final class TestSink {
        final List<String> lines = new ArrayList<>();
        int pass, fail;
        void check(String name, boolean ok) {
            if (ok) pass++; else fail++;
            lines.add((ok ? "PASS " : "FAIL ") + name);
        }
    }

    /** Pure synthetic checks; never creates a conversation message or network action. */
    public static String runSyntheticSelfTest(Context c) {
        TestSink t = new TestSink();
        try {
            t.check("alpha_0", alphaForBrightness(0) == 0);
            t.check("alpha_25", alphaForBrightness(25) == 13);
            t.check("alpha_50", alphaForBrightness(50) == 26);
            t.check("alpha_75", alphaForBrightness(75) == 64);
            t.check("alpha_100", alphaForBrightness(100) == 102);
            t.check("default_fill_1AF23F43", ((alphaForBrightness(50) << 24) | 0x00F23F43) == 0x1AF23F43);
            t.check("default_color_F23F43", highlightColor() == 0xFFF23F43 || !DEFAULT_COLOR.equals(Prefs.getString(Prefs.BC_HIGHLIGHT_COLOR, DEFAULT_COLOR)));
            t.check("footer_chat_exact", FOOTER_CHAT.equals("This message was deleted \u00b7 Dismiss message"));
            t.check("footer_snap_exact", FOOTER_SNAP.equals("This Snap was deleted \u00b7 Dismiss Snap"));

            // Synthetic record lifecycle in memory/DB under a dedicated test conversation id.
            final String conv = "chapchap-selftest-thread";
            long order = 990001L;
            long mid = 880001L;
            onOriginalBuilt(conv, order, mid, "other", "CHAT", "First version", 1000L, null);
            onOriginalBuilt(conv, order, mid, "other", "CHAT", "Second version", 1001L, null);
            onOriginalBuilt(conv, order, mid, "other", "CHAT", "Second version", 1002L, null); // duplicate delivery
            Record r = find(conv, order, mid);
            t.check("edit_history_captured", r != null && r.history.size() == 1 && "First version".equals(r.history.get(0)));
            t.check("duplicate_delivery_idempotent", r != null && "Second version".equals(r.body));
            Record d1 = markDeleted(conv, order, mid, "other", 1003L, "STATUS");
            Record d2 = markDeleted(conv, order, mid, "other", 1003L, "STATUS");
            t.check("duplicate_deletion_single_record", d1 == d2 && d1 != null && d1.deleted && d1.history.size() == 1);
            dismiss(conv, order, mid);
            dismiss(conv, order, mid);
            t.check("dismiss_repeated_harmless", find(conv, order, mid).dismissed);
            restorePresentation(conv, order, mid);
            removeEditHistory(conv, order, mid);
            Record after = find(conv, order, mid);
            t.check("remove_edit_history_keeps_latest", after != null && after.history.isEmpty() && "Second version".equals(after.body));

            if (c != null) {
                View preview = buildPreview(c);
                t.check("preview_built_with_six_rows", preview instanceof ViewGroup && ((ViewGroup) preview).getChildCount() >= 6);
                t.check("preview_uses_same_highlight", countTagged(preview, "chapchap_deleted_footer") >= 3);
            } else {
                t.check("preview_context_available", false);
            }

            // Clean the synthetic test record so no fixture reaches a real conversation list.
            SQLiteDatabase d = db();
            if (d != null) {
                try {
                    d.delete("deleted_items", "account=? AND conv=?", new String[]{accountKey(), normalizeConv(conv)});
                    d.delete("edit_history", "account=? AND uniq LIKE ?", new String[]{accountKey(), normalizeConv(conv) + ":%"});
                } catch (Throwable ignored) {
                }
            }
            MEMORY.remove(memKey(accountKey(), normalizeConv(conv) + ":" + order));
        } catch (Throwable e) {
            t.check("selftest_exception_" + e.getClass().getSimpleName(), false);
        }
        StringBuilder sb = new StringBuilder();
        sb.append("SUMMARY passed=").append(t.pass).append(" failed=").append(t.fail)
                .append(" total=").append(t.pass + t.fail).append('\n');
        for (String l : t.lines) sb.append(l).append('\n');
        String out = sb.toString();
        Log.i(TAG, out.replace('\n', ' '));
        return out;
    }

    private static int countTagged(View v, String tag) {
        if (v == null) return 0;
        int n = tag.equals(v.getTag()) ? 1 : 0;
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) n += countTagged(g.getChildAt(i), tag);
        }
        return n;
    }

    // ------------------------------------------------------------------ reflection helpers

    private static Object getFieldAny(Object owner, String name) {
        if (owner == null) return null;
        for (Class<?> cls = owner.getClass(); cls != null && cls != Object.class; cls = cls.getSuperclass()) {
            try {
                Field f = cls.getDeclaredField(name);
                f.setAccessible(true);
                return f.get(owner);
            } catch (NoSuchFieldException ignored) {
            } catch (Throwable t) {
                return null;
            }
        }
        return null;
    }

    private static Object callNoArg(Object owner, String name) {
        if (owner == null) return null;
        try {
            Method m = owner.getClass().getMethod(name);
            m.setAccessible(true);
            return m.invoke(owner);
        } catch (Throwable ignored) {
            return null;
        }
    }
}
