package dev.mozkey.bridge;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.drawable.ColorDrawable;
import android.inputmethodservice.InputMethodService;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputConnection;
import android.widget.PopupWindow;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Long-press popups set per key ("キーの長押し"). A key the user gave slots to is taken from
 * Gboard a little before its own long press would open: Gboard gets a cancel, and a popup of
 * the slots opens above the key. The finger slides to pick; released, the slot is typed.
 *
 * What a slot types is never touched by later keys: an open sentence is fixed first as it is
 * shown, then the slot's text is committed after it.
 */
final class LongPress {
    static final String ENABLED = "longpress.enabled";
    static final String KEYS = "longpress.keys";

    /** One slot: what it types, and the short name shown for it (empty: the text itself). */
    static final class Slot {
        final String text, label;
        /** "そのまま確定して入力": committed as plain text, never mixed into the open sentence. */
        final boolean asIs;
        /** A bracket pair (（）, 【】...): the cursor goes between its brackets. On unless turned off. */
        final boolean inside;

        Slot(String text, String label) {
            this(text, label, false, true);
        }

        Slot(String text, String label, boolean asIs) {
            this(text, label, asIs, true);
        }

        Slot(String text, String label, boolean asIs, boolean inside) {
            this.text = text == null ? "" : text;
            this.label = label == null ? "" : label;
            this.asIs = asIs;
            this.inside = inside;
        }

        /** Whether the cursor goes between the brackets when this slot types. */
        boolean cursorInside() {
            return inside && isBracketPair(text);
        }
    }

    // The same pairs as mozcjni.cc's kBracketPairs.
    private static final String[] PAIRS = {
        "（）", "()", "「」", "『』", "【】", "［］", "[]", "〔〕", "｛｝", "{}",
        "〈〉", "《》", "〘〙", "〖〗", "＜＞", "<>", "“”", "‘’"};

    /** [t] is exactly an opening and a closing bracket. */
    static boolean isBracketPair(String t) {
        if (t == null || t.codePointCount(0, t.length()) != 2) return false;
        for (String p : PAIRS) if (p.equals(t)) return true;
        return false;
    }

    private static final Handler main = new Handler(Looper.getMainLooper());

    private LongPress() {}

    // ------------------------------------------------------------------ storage

    private static String cachedRaw;
    private static Map<String, List<Slot>> cached = new LinkedHashMap<>();

    /** Every key's slots, in the order saved. Keys without slots are not listed. */
    static Map<String, List<Slot>> load(Context ctx) {
        String raw = Settings.prefs(ctx).getString(KEYS, "");
        if (raw.equals(cachedRaw)) return cached;
        Map<String, List<Slot>> m = new LinkedHashMap<>();
        try {
            if (!raw.isEmpty()) {
                JSONObject o = new JSONObject(raw);
                for (Iterator<String> it = o.keys(); it.hasNext(); ) {
                    String k = it.next();
                    JSONArray a = o.optJSONArray(k);
                    if (a == null) continue;
                    List<Slot> slots = new ArrayList<>();
                    for (int i = 0; i < a.length(); i++) {
                        JSONObject s = a.optJSONObject(i);
                        if (s != null) {
                            slots.add(new Slot(s.optString("t"), s.optString("l"), s.optBoolean("c", false),
                                s.optBoolean("p", true)));
                        }
                    }
                    m.put(k, slots);
                }
            }
        } catch (Throwable t) {
            MozkeyBridge.trace("longpress slots unreadable " + t);
        }
        cachedRaw = raw;
        cached = m;
        return m;
    }

    static void save(Context ctx, Map<String, List<Slot>> m) {
        try {
            JSONObject o = new JSONObject();
            for (Map.Entry<String, List<Slot>> e : m.entrySet()) {
                JSONArray a = new JSONArray();
                for (Slot s : e.getValue()) {
                    JSONObject j = new JSONObject();
                    j.put("t", s.text);
                    if (!s.label.isEmpty()) j.put("l", s.label);
                    if (s.asIs) j.put("c", true);
                    if (!s.inside) j.put("p", false);
                    a.put(j);
                }
                o.put(e.getKey(), a);
            }
            Settings.prefs(ctx).edit().putString(KEYS, o.toString()).apply();
        } catch (Throwable t) {
            MozkeyBridge.trace("longpress save failed " + t);
        }
    }

    /** The slots that type something (empty ones, still being written, are left out). */
    private static List<Slot> usable(List<Slot> slots) {
        List<Slot> out = new ArrayList<>();
        if (slots != null) for (Slot s : slots) if (!s.text.isEmpty()) out.add(s);
        return out;
    }

    /** What the popup shows for [s], and whether that is not the whole text. */
    static String shown(Slot s) {
        if (!s.label.isEmpty()) return s.label;
        String t = s.text;
        int nl = t.indexOf('\n');
        String first = nl >= 0 ? t.substring(0, nl) : t;
        if (nl < 0 && first.codePointCount(0, first.length()) <= 6) return first;
        int cut = first.offsetByCodePoints(0, Math.min(4, first.codePointCount(0, first.length())));
        return first.substring(0, cut) + "…" + (nl >= 0 ? "↵" : "");
    }

    // ------------------------------------------------------------------ touch

    private static Glide.Frame frame;
    private static View gboard;
    private static boolean armed, showing;
    private static float downX, downY, lastX, lastY;
    private static long downTime;
    private static RectF keyRect;
    private static String heldLabel;
    private static View heldView;  // Gboard's key under the popup
    private static boolean swallowing;
    private static List<Slot> slots;
    private static int sel;
    private static PopupWindow window;
    private static Popup popup;
    private static final Set<String> traced = new HashSet<>();

    /** The popup has this touch (or what is left of it). */
    static boolean holding() {
        return showing || swallowing;
    }

    static void attach(Glide.Frame f, View gboardView) {
        dismiss();
        frame = f;
        gboard = gboardView;
        try { PopupColors.prepare(gboardView); } catch (Throwable ignored) {}
    }

    /** Before Glide and Gboard see [ev]: true when it is ours. Main thread. */
    static boolean onTouch(MotionEvent ev) {
        if (frame == null) return false;
        int a = ev.getActionMasked();
        if (swallowing) {  // the popup was cancelled: the rest of this touch is nobody's
            if (a == MotionEvent.ACTION_UP || a == MotionEvent.ACTION_CANCEL) swallowing = false;
            if (a != MotionEvent.ACTION_DOWN) return true;
            swallowing = false;
        }
        if (showing) {
            if (a == MotionEvent.ACTION_MOVE || a == MotionEvent.ACTION_UP) {
                // like Gboard's own popup: a finger gone well away from it cancels it, at once
                if (popup != null && !popup.near(ev.getX(), ev.getY() - popupTop, keyRect.bottom - popupTop)) {
                    close(true);
                    if (a == MotionEvent.ACTION_MOVE) swallowing = true;
                    return true;
                }
                select(ev.getX(), ev.getY());
            }
            if (a == MotionEvent.ACTION_UP) {
                Slot s = sel >= 0 && sel < slots.size() ? slots.get(sel) : null;
                close(true);
                if (s != null) insert(s.text, s.asIs, s.cursorInside());
            } else if (a == MotionEvent.ACTION_CANCEL) {
                dismiss();
            }
            return true;
        }
        switch (a) {
            case MotionEvent.ACTION_DOWN:
                disarm();
                arm(ev);
                return false;
            case MotionEvent.ACTION_MOVE:
                if (armed) {
                    lastX = ev.getX();
                    lastY = ev.getY();
                    float slop = keyRect != null ? keyRect.width() * 0.5f : dp(16);
                    if (Math.hypot(lastX - downX, lastY - downY) > slop) disarm();
                }
                return false;
            default:
                disarm();
                return false;
        }
    }

    private static void arm(MotionEvent ev) {
        Context ctx = frame.getContext();
        if (!Settings.bool(ctx, ENABLED, false) || SoftCommit.inPasswordField()) return;
        Map<String, List<Slot>> all = load(ctx);
        if (all.isEmpty()) return;
        float x = ev.getX(), y = ev.getY();
        RectF[] rect = new RectF[1];
        String label = keyAt(x, y, rect);
        if (label == null) return;
        String id = keyId(label);
        List<Slot> s = usable(all.get(id));
        if (s.isEmpty()) {
            if (MozkeyBridge.tracing() && traced.add(label)) MozkeyBridge.trace("longpress key '" + label + "' has no slots");
            return;
        }
        armed = true;
        downX = lastX = x;
        downY = lastY = y;
        downTime = ev.getDownTime();
        keyRect = rect[0];
        heldLabel = label;
        slots = s;
        main.postDelayed(FIRE, delay(ctx));
    }

    /** Cancels an armed (not yet opened) long-press, e.g. when another key gesture takes over. */
    static void cancel() {
        disarm();
    }

    private static void disarm() {
        if (!armed) return;
        armed = false;
        main.removeCallbacks(FIRE);
    }

    private static final Runnable FIRE = () -> {
        if (!armed || frame == null) return;
        armed = false;
        MozkeyBridge.trace("longpress open " + slots.size() + " slots");
        MotionEvent c = MotionEvent.obtain(downTime, SystemClock.uptimeMillis(), MotionEvent.ACTION_CANCEL, lastX, lastY, 0);
        frame.toGboard(c);
        c.recycle();
        Glide.dropTouch();
        frame.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
        show();
    };

    /** The key's id as the settings keep it: one Latin letter in lower case, else as labelled. */
    static String keyId(String label) {
        String l = label.trim();
        if (l.length() == 1 && l.charAt(0) < 0x80) return l.toLowerCase(java.util.Locale.ROOT);
        return l;
    }

    /** The label of the key at (x, y) in the frame, its bounds in [rect][0]; null: none. */
    /**
     * How far above [key]'s view the popup's panel ends: in the middle of the gap between the
     * held key's face and the face of the key above, as Gboard's looks. The key views meet; their faces are drawn inside them, so the faces
     * are found by drawing the two views. Without them: 2dp over the held key's view.
     */
    private static float marginAbove(RectF key) {
        View above = keyViewAbove(key);
        float[] held = heldView != null ? faceSpan(heldView) : null;
        float[] up = above != null ? faceSpan(above) : null;
        if (held == null) {
            MozkeyBridge.trace("longpress gap: no face found");
            return dp(2);
        }
        float faceTop = key.top + held[0];
        float gap;
        if (up != null) {
            int[] f = new int[2], p = new int[2];
            frame.getLocationInWindow(f);
            above.getLocationInWindow(p);
            gap = faceTop - (p[1] - f[1] + up[1]);
        } else {
            gap = held[0] * 2;  // the gap split evenly between the two views
        }
        gap = Math.max(0, Math.min(gap, dp(28)));
        float m = held[0] - gap * 0.5f;  // from the view's top; negative: above it
        if (MozkeyBridge.traceBuild()) {
            MozkeyBridge.trace("longpress gap " + gap / dp(1) + "dp, face " + held[0] / dp(1)
                + "dp into the view, panel " + -m / dp(1) + "dp over the view");
        }
        return -m;
    }

    /** The key view right above [key] (the nearest bottom at or over its top), or null. */
    private static View keyViewAbove(RectF key) {
        if (gboard == null || frame == null) return null;
        int[] f = new int[2], p = new int[2];
        frame.getLocationInWindow(f);
        View best = null;
        float bestB = -Float.MAX_VALUE;
        java.util.ArrayDeque<View> todo = new java.util.ArrayDeque<>();
        todo.add(gboard);
        while (!todo.isEmpty()) {
            View v = todo.poll();
            if (v.getVisibility() != View.VISIBLE || v.getWidth() <= 0 || v.getHeight() <= 0) continue;
            if (v.getClass().getSimpleName().equals("SoftKeyView")) {
                v.getLocationInWindow(p);
                float l = p[0] - f[0], b = p[1] - f[1] + v.getHeight();
                boolean over = l < key.right && l + v.getWidth() > key.left;
                if (over && b <= key.top + 1 && b > bestB) {
                    bestB = b;
                    best = v;
                }
                continue;
            }
            if (v instanceof ViewGroup) {
                ViewGroup g = (ViewGroup) v;
                for (int i = 0; i < g.getChildCount(); i++) todo.add(g.getChildAt(i));
            }
        }
        return best;
    }

    /**
     * Where [v] paints its key face, {top, bottom} in its own pixels, found by drawing it: the
     * first and last rows painted at a quarter and at three quarters of its width (away from the
     * label). Null when nothing is painted there (a theme with no key faces).
     */
    private static float[] faceSpan(View v) {
        int w = v.getWidth(), h = v.getHeight();
        if (w < 4 || h < 4) return null;
        android.graphics.Bitmap b = null;
        try {
            b = android.graphics.Bitmap.createBitmap(w, h, android.graphics.Bitmap.Config.ARGB_8888);
            v.draw(new Canvas(b));
            int top = -1, bottom = -1;
            for (int x : new int[] {w / 4, w * 3 / 4}) {
                for (int y = 0; y < h; y++) {
                    if ((b.getPixel(x, y) >>> 24) > 60) {
                        if (top < 0 || y < top) top = y;
                        break;
                    }
                }
                for (int y = h - 1; y >= 0; y--) {
                    if ((b.getPixel(x, y) >>> 24) > 60) {
                        if (y > bottom) bottom = y + 1;
                        break;
                    }
                }
            }
            return top < 0 || bottom <= top ? null : new float[] {top, bottom};
        } catch (Throwable t) {
            return null;
        } finally {
            if (b != null) b.recycle();
        }
    }

    private static String keyAt(float x, float y, RectF[] rect) {
        if (gboard == null || !gboard.isAttachedToWindow()) return null;
        int[] f = new int[2], p = new int[2];
        frame.getLocationInWindow(f);
        java.util.ArrayDeque<View> todo = new java.util.ArrayDeque<>();
        todo.add(gboard);
        while (!todo.isEmpty()) {
            View v = todo.poll();
            if (v.getVisibility() != View.VISIBLE || v.getWidth() <= 0 || v.getHeight() <= 0) continue;
            if (v.getClass().getSimpleName().equals("SoftKeyView")) {
                v.getLocationInWindow(p);
                RectF r = new RectF(p[0] - f[0], p[1] - f[1], p[0] - f[0] + v.getWidth(), p[1] - f[1] + v.getHeight());
                if (r.contains(x, y)) {
                    rect[0] = r;
                    heldView = v;
                    String l = label(v);
                    return l.isEmpty() ? null : l;
                }
                continue;
            }
            if (v instanceof ViewGroup) {
                ViewGroup g = (ViewGroup) v;
                for (int i = 0; i < g.getChildCount(); i++) todo.add(g.getChildAt(i));
            }
        }
        return null;
    }

    /** The key's text as drawn (its own TextView first: the description can be a word). */
    private static String label(View v) {
        String t = text(v);
        if (!t.isEmpty()) return t;
        CharSequence cd = v.getContentDescription();
        return cd == null ? "" : cd.toString();
    }

    private static String text(View v) {
        if (v instanceof TextView) return String.valueOf(((TextView) v).getText()).trim();
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) {
                String s = text(g.getChildAt(i));
                if (!s.isEmpty()) return s;
            }
        }
        return "";
    }

    private static String lastDelayTrace = "";

    /**
     * A little before Gboard's own long press: its "long press delay" setting, read from its
     * preferences (any key that names the long press and holds a number of ms), 300 ms if none.
     */
    private static long delay(Context ctx) {
        int ms = 300;
        String found = "none";
        try {
            String name = ctx.getPackageName() + "_preferences";
            Map<String, ?> de = ctx.createDeviceProtectedStorageContext().getSharedPreferences(name, Context.MODE_PRIVATE).getAll();
            Map<String, ?> ce = ctx.getSharedPreferences(name, Context.MODE_PRIVATE).getAll();
            for (Map<String, ?> m : new Map[] {ce, de}) {
                for (Map.Entry<String, ?> e : m.entrySet()) {
                    if (!e.getKey().contains("long_press")) continue;
                    try {
                        int v = Integer.parseInt(String.valueOf(e.getValue()).trim());
                        if (v >= 100 && v <= 2000) {
                            ms = v;
                            found = e.getKey() + "=" + v;
                        }
                    } catch (NumberFormatException ignored) {}
                }
            }
        } catch (Throwable ignored) {}
        if (!found.equals(lastDelayTrace)) {
            lastDelayTrace = found;
            MozkeyBridge.trace("longpress gboard delay " + found);
        }
        return Math.max(120, ms - 35);
    }

    // ------------------------------------------------------------------ typing

    /** Types [text]: an open sentence is fixed first, as shown, so nothing joins the slot's text. */
    static void insert(String text, boolean asIs, boolean inside) {
        InputMethodService ims = SegmentStrip.service();
        if (ims == null || text.isEmpty()) return;
        // as is: the sentence is fixed and the text committed plainly, so editing it later
        // re-splits or converts nothing
        if (!asIs && SoftCommit.sentenceOpen() && text.indexOf('\n') < 0 && text.indexOf('\t') < 0) {
            MozkeyBridge.takeInsertResult();  // a stale answer
            if (SegmentStrip.insertFixed(text, inside)) {
                watchInsert(text, inside, SystemClock.uptimeMillis());
                return;
            }
        }
        submitThenCommit(text, inside);
    }

    /** The insert into the sentence was refused (the cursor inside it): fix it, then commit. */
    private static void watchInsert(String text, boolean inside, long since) {
        main.postDelayed(() -> {
            int r = MozkeyBridge.takeInsertResult();
            if (r > 0) return;
            if (r < 0) {
                MozkeyBridge.trace("longpress: insert refused, sentence fixed first");
                submitThenCommit(text, inside);
                return;
            }
            if (SystemClock.uptimeMillis() - since < 800) watchInsert(text, inside, since);
            else MozkeyBridge.trace("longpress: insert got no answer");
        }, 20);
    }

    private static void submitThenCommit(String text, boolean inside) {
        InputMethodService ims = SegmentStrip.service();
        if (ims == null) return;
        if (SoftCommit.sentenceOpen()) {
            MozkeyBridge.requestSubmit(true);
            if (SoftCommit.pokeCursor(ims, 0)) {
                MozkeyBridge.trace("longpress: sentence fixed first");
                long now = SystemClock.uptimeMillis();
                commitAfterSubmit(text, inside, now, now + SUBMIT_WAIT_MS);
                return;
            }
            MozkeyBridge.requestSubmit(false);
        }
        commit(text, inside);
    }

    private static final int SUBMIT_WAIT_MS = 600;
    private static final int SUBMIT_BUSY_MS = 2000;

    /** [until]: how long the sentence may still be open; longer while the engine is at work. */
    private static void commitAfterSubmit(String text, boolean inside, long since, long until) {
        main.postDelayed(() -> {
            if (SoftCommit.sentenceOpen()) {
                long now = SystemClock.uptimeMillis();
                long end = MozkeyBridge.pokeState() < 0
                    ? Math.min(since + SUBMIT_BUSY_MS, Math.max(until, now + 150)) : until;
                if (now < end) {
                    commitAfterSubmit(text, inside, since, end);
                    return;
                }
                // Typed now, the text would take the sentence's place. The request must not wait
                // on either: the user's next tap would fix the sentence.
                MozkeyBridge.trace("longpress: the sentence stays open, nothing typed");
                MozkeyBridge.requestSubmit(false);
                return;
            }
            commit(text, inside);
        }, 16);
    }

    private static void commit(String text, boolean inside) {
        InputMethodService ims = SegmentStrip.service();
        InputConnection ic = ims != null ? ims.getCurrentInputConnection() : null;
        if (ic == null) return;
        MozkeyBridge.trace("longpress commit " + text.length() + " chars" + (inside ? ", cursor inside" : ""));
        // a mark left from an earlier commit (Enter in Gboard's search box) must not act on this
        SoftCommit.dropCommitMarks();
        ic.beginBatchEdit();
        // Gboard's own composing text would be replaced by the slot's: it is fixed as shown first.
        if (InputMode.simple()) ic.finishComposingText();
        if (inside) {
            // the opening bracket, then the closing one with the cursor left before it
            int split = text.offsetByCodePoints(0, 1);
            ic.commitText(text.substring(0, split), 1);
            ic.commitText(text.substring(split), 0);
        } else {
            ic.commitText(text, 1);
        }
        ic.endBatchEdit();
    }

    // ------------------------------------------------------------------ placement

    /** Where the cells go: their left and right edges, and their row (0: the one nearest the finger). */
    static final class Placement {
        float[][] x;
        int[] row;
        int rows;
        float left, right;  // the panel's edges, padding included
    }

    /**
     * The popup's layout, the same in the keyboard and in the settings' preview, after Gboard's
     * own: the first slot (picked when the finger is just lifted) right over the key, the others
     * by turns to its right and to its left, nearest first (2 right, 3 left, 4 right...); a side
     * at the frame's edge leaves the rest to the other. A full row (8, or no room either side)
     * goes on in the row above, again from over the key. [widths] are the cells' widths, [keyCx]
     * the key's centre, all in a frame [width] wide.
     */
    static Placement place(float[] widths, float keyCx, float width, float d) {
        float pad = 8 * d, margin = 4 * d;
        float lo = margin + pad, hi = width - margin - pad;  // where cells may go
        int n = widths.length;
        Placement p = new Placement();
        p.x = new float[n][2];
        p.row = new int[n];
        if (n == 0) {
            p.rows = 1;
            p.left = keyCx - pad;
            p.right = keyCx + pad;
            return p;
        }
        int row = -1, inRow = 0;
        float left = 0, right = 0;  // the row's ends
        boolean toRight = true;  // the side the next cell tries first
        float minX = Float.MAX_VALUE, maxX = -Float.MAX_VALUE;
        for (int i = 0; i < n; i++) {
            float w = Math.min(widths[i], hi - lo);
            boolean placed = false;
            if (row >= 0 && inRow < 8) {
                boolean roomR = right + w <= hi + 0.5f, roomL = left - w >= lo - 0.5f;
                boolean goRight = toRight ? roomR || !roomL : !roomL && roomR;
                if (roomR || roomL) {
                    if (goRight) {
                        p.x[i][0] = right;
                        p.x[i][1] = right + w;
                        right += w;
                    } else {
                        p.x[i][0] = left - w;
                        p.x[i][1] = left;
                        left -= w;
                    }
                    toRight = !goRight;
                    placed = true;
                }
            }
            if (!placed) {  // a new row, starting over the key
                row++;
                inRow = 0;
                float l = Math.max(lo, Math.min(keyCx - w / 2, hi - w));
                p.x[i][0] = l;
                p.x[i][1] = l + w;
                left = l;
                right = l + w;
                toRight = true;
            }
            p.row[i] = row;
            inRow++;
            minX = Math.min(minX, p.x[i][0]);
            maxX = Math.max(maxX, p.x[i][1]);
        }
        p.rows = row + 1;
        p.left = minX - pad;
        p.right = maxX + pad;
        return p;
    }

    // ------------------------------------------------------------------ popup

    /*
     * Material 3 Expressive, after Gboard's own popup: the keyboard dims, the held key rounds
     * and swells in the accent's container colour, the panel (the key colour) rises out of the
     * key on a spring that overshoots a little and its items pop in one after another. The
     * picked item sits on a shape that springs after the finger, a pill while it moves and a
     * rounded square when it rests. On release the item swells once and the panel shrinks back
     * into the key. More than fits in a row (or 8) wraps: the first items nearest the finger, in
     * the bottom row.
     */
    private static Scrim scrim;
    private static PopupWindow closingWindow;
    private static float popupTop;  // the popup's top in the frame

    private static void show() {
        Context ctx = frame.getContext();
        showing = true;
        sel = 0;
        RectF shaped = FitKeyboard.place(keyRect);
        if (shaped != null) {  // the key is drawn elsewhere
            keyRect = shaped;
            heldView = null;
        }
        int[] pal = SegmentStrip.colors(ctx);
        int[] g = null;
        try { g = PopupColors.get(gboard, pal); } catch (Throwable ignored) {}
        dropClosing();
        scrim = new Scrim(ctx, pal, keyRect, heldView, frame);
        frame.addView(scrim, new android.widget.FrameLayout.LayoutParams(-1, -1));

        popup = new Popup(ctx, slots, pal, g);
        int w = frame.getWidth();
        popup.arrange(w, keyRect);
        window = new PopupWindow(popup, w, popup.height);
        window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        window.setTouchable(false);
        window.setFocusable(false);
        window.setClippingEnabled(false);
        window.setAnimationStyle(0);
        int[] f = new int[2];
        frame.getLocationInWindow(f);
        // as Gboard's (measured): the panel ends in the gap between the rows, about 10dp above
        // the held key, 6dp under the row above, over none of the held key's row
        popupTop = keyRect.top - popup.panelBottom() - marginAbove(keyRect);
        try {
            window.showAtLocation(frame, Gravity.NO_GRAVITY, f[0], f[1] + Math.round(popupTop));
        } catch (Throwable t) {
            MozkeyBridge.trace("longpress popup failed " + t);
            close(false);
            return;
        }
        popup.enter();
    }

    private static void select(float x, float y) {
        if (popup == null) return;
        popup.finger(x);
        int s = popup.cellAt(x, y - popupTop);
        if (s != sel) {
            sel = s;
            popup.setSelected(s);
        }
    }

    /** Touches are Gboard's again at once; with [animate], the popup goes back into the key. */
    private static void close(boolean animate) {
        showing = false;
        disarm();
        dropClosing();
        PopupWindow w = window;
        Popup p = popup;
        Scrim sc = scrim;
        window = null;
        popup = null;
        scrim = null;
        if (sc != null) sc.leave(animate);
        if (w == null) return;
        if (!animate || p == null) {
            try { w.dismiss(); } catch (Throwable ignored) {}
            return;
        }
        closingWindow = w;
        p.leave(() -> {
            if (closingWindow == w) dropClosing();
        });
    }

    private static void dropClosing() {
        if (closingWindow != null) {
            try { closingWindow.dismiss(); } catch (Throwable ignored) {}
        }
        closingWindow = null;
    }

    private static void dismiss() {
        close(false);
    }

    private static float dp(float v) {
        Context c = frame != null ? frame.getContext() : null;
        return c == null ? v * 3 : TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, c.getResources().getDisplayMetrics());
    }

    /** The spatial spring of M3 Expressive, approximated: a little overshoot, then rest. */
    static float spring(float t) {
        if (t <= 0f) return 0f;
        if (t >= 1f) return 1f;
        return (float) (1 - Math.exp(-6.5 * t) * Math.cos(8.5 * t));
    }

    private static float clamp01(float t) {
        return Math.max(0f, Math.min(1f, t));
    }

    private static float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }

    /** The dimmed keyboard, the held key drawn flat over it (its label only), as in Gboard. */
    static final class Scrim extends View {
        private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final int dim, keyboardBg;
        private final RectF key;
        // the held key's own label and icon views, drawn again over its covered background
        private final List<View> marks = new ArrayList<>();
        private final List<float[]> at = new ArrayList<>();
        private final long t0 = SystemClock.uptimeMillis();
        private long leftAt;

        Scrim(Context ctx, int[] p, RectF key, View held, View frame) {
            super(ctx);
            keyboardBg = p[0];
            dim = (Math.round(0.58f * 255) << 24) | (p[0] & 0xFFFFFF);
            this.key = new RectF(key);
            if (held != null && frame != null) collect(held, frame);
            setWillNotDraw(false);
        }

        private void collect(View v, View frame) {
            if (v.getVisibility() != View.VISIBLE || v.getWidth() <= 0 || v.getHeight() <= 0) return;
            if (v instanceof TextView || v instanceof android.widget.ImageView) {
                int[] f = new int[2], q = new int[2];
                frame.getLocationInWindow(f);
                v.getLocationInWindow(q);
                marks.add(v);
                at.add(new float[] {q[0] - f[0], q[1] - f[1]});
                return;
            }
            if (v instanceof ViewGroup) {
                ViewGroup g = (ViewGroup) v;
                for (int i = 0; i < g.getChildCount(); i++) collect(g.getChildAt(i), frame);
            }
        }

        void leave(boolean animate) {
            if (!animate) {
                remove();
                return;
            }
            leftAt = SystemClock.uptimeMillis();
            invalidate();
        }

        private void remove() {
            if (getParent() instanceof ViewGroup) ((ViewGroup) getParent()).removeView(this);
        }

        @Override
        protected void onDraw(Canvas c) {
            long now = SystemClock.uptimeMillis();
            float in = clamp01((now - t0) / 90f);
            float out = leftAt > 0 ? clamp01((now - leftAt) / 150f) : 0f;
            if (out >= 1f) {
                post(this::remove);
                return;
            }
            float a = in * (1f - out);
            // as Gboard does: the held key loses its key shape, its label stays where it was
            int layer = c.saveLayerAlpha(key.left, key.top, key.right, key.bottom, Math.round(255 * a));
            fill.setColor(keyboardBg);
            fill.setAlpha(255);
            if (!marks.isEmpty() && GlassLayer.active() && Glass.ready() && c.isHardwareAccelerated()) {
                float[] on = GlassLayer.on(this);  // back to the picture
                android.graphics.Path p = new android.graphics.Path();
                p.addRect(key, android.graphics.Path.Direction.CW);
                Glass.ground(getContext(), c, p, on[0], on[1], 0);
            } else if (!marks.isEmpty()) c.drawRect(key, fill);  // none (FitKeyboard's): the key stays as it is
            for (int i = 0; i < marks.size(); i++) {
                c.save();
                c.translate(at.get(i)[0], at.get(i)[1]);
                try {
                    marks.get(i).draw(c);
                } catch (Throwable ignored) {
                }
                c.restore();
            }
            c.restoreToCount(layer);
            fill.setColor(dim);
            fill.setAlpha(Math.round(Color.alpha(dim) * a));
            // The keyboard alone: the frame may reach far over it, across the app.
            android.graphics.Rect k = SegmentStrip.keyboardArea();
            if (k == null || k.isEmpty()) {
                c.drawRect(0, 0, getWidth(), getHeight(), fill);
            } else {
                float r = SegmentStrip.corner();
                c.save();
                c.clipRect(k.left, k.top, k.right, SegmentStrip.floating() ? k.bottom : getHeight());
                c.drawRoundRect(k.left, k.top, k.right, getHeight() + r, r, r, fill);
                c.restore();
            }
            if (now - t0 < 200 || leftAt > 0) postInvalidateOnAnimation();
        }
    }

    /** The rows of slots and, over them, the whole text of the one picked when a row shows less. */
    static final class Popup extends View {
        private final List<Slot> slots;
        private final float d;
        private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final TextPaint text = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        private final TextPaint small = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        private final RectF panel = new RectF();
        private final List<RectF> cells = new ArrayList<>();
        private final List<Integer> rowOf = new ArrayList<>();
        private final List<float[]> rows = new ArrayList<>();  // {top, bottom} of each row
        private final List<StaticLayout> bubbles = new ArrayList<>();
        private final int bg, onBg, sub, accent, onAccent;
        private final LucideIcon mark;
        private float bubbleMaxH, pivotX;
        int height;
        private int selected;
        // the accent shape: where it springs from, where to, and since when
        private final RectF hiFrom = new RectF(), hiTo = new RectF();
        private long selAt, enterAt, leaveAt, bubbleAt;
        private Runnable onLeft;
        // the glass look's: a lens over the choice, which goes after the finger
        private GlassLens lens;
        private float fingerX = Float.NaN;
        private int[] hot;             // for each item, its letters in the lens
        private float[] litAt;         // where the popup was when that was found out, and on which picture
        private int litOn;

        Popup(Context ctx, List<Slot> slots, int[] p, int[] g) {
            super(ctx);
            this.slots = slots;
            d = ctx.getResources().getDisplayMetrics().density;
            if (GlassLayer.active()) {
                bg = Glass.palette()[0];
                accent = Glass.accent();
                onBg = onAccent = Glass.ink();
                lens = new GlassLens(d);
            } else if (g != null) {  // Gboard's own popup colours for this theme
                bg = g[0];
                accent = g[1];
                onBg = g[2];
                onAccent = g[3];
            } else {  // not read: the key colour, its label and the theme's accent
                bg = p[1];
                onBg = p[2];
                accent = p[5];
                onAccent = SegmentStrip.luminanceOf(accent) > 0.5
                    ? SegmentStrip.mixColor(accent, 0xFF000000, 0.85f) : 0xFFFFFFFF;
            }
            sub = SegmentStrip.mixColor(onBg, bg, 0.35f);
            float sd = ctx.getResources().getDisplayMetrics().scaledDensity;
            text.setTextSize(20 * sd);
            small.setTextSize(14 * sd);
            stroke.setStyle(Paint.Style.STROKE);
            stroke.setStrokeWidth(d);
            mark = new LucideIcon(LucideIcon.ARROW_UP_RIGHT, onBg);
        }

        private boolean labelled(Slot s) {
            return !s.label.isEmpty();
        }

        private float cellWidth(Slot s) {
            String t = shown(s);
            float w;
            w = text.measureText(t) + (labelled(s) ? 12 * d : 0);
            return Math.max(44 * d, w + 20 * d);
        }

        /** Lays the rows out over [key] in a frame [width] wide; sets [height]. */
        void arrange(int width, RectF key) {
            float pad = 8 * d, h = 48 * d, gap = 4 * d;
            float[] widths = new float[slots.size()];
            for (int i = 0; i < widths.length; i++) widths[i] = cellWidth(slots.get(i));
            Placement pl = place(widths, key.centerX(), width, d);
            float bubbleW = Math.min(width - 16 * d, 300 * d);
            bubbleMaxH = 0;
            for (Slot s : slots) {
                StaticLayout l = null;
                if (!shown(s).equals(s.text)) {
                    l = StaticLayout.Builder.obtain(s.text, 0, s.text.length(), small, Math.round(bubbleW - 32 * d))
                        .setMaxLines(6).setEllipsize(android.text.TextUtils.TruncateAt.END).build();
                    bubbleMaxH = Math.max(bubbleMaxH, l.getHeight() + small.getTextSize() * 1.4f + 24 * d);
                }
                bubbles.add(l);
            }
            float top = bubbleMaxH > 0 ? bubbleMaxH + 8 * d : lens != null ? 8 * d : 0;  // room for the lens
            float ph = pad * 2 + pl.rows * h + (pl.rows - 1) * gap;
            panel.set(pl.left, top, pl.right, top + ph);
            for (int ri = 0; ri < pl.rows; ri++) {
                float y = panel.bottom - pad - h - ri * (h + gap);
                rows.add(new float[] {y, y + h});
            }
            for (int i = 0; i < slots.size(); i++) {
                float[] r = rows.get(pl.row[i]);
                cells.add(new RectF(pl.x[i][0], r[0], pl.x[i][1], r[1]));
                rowOf.add(pl.row[i]);
            }
            height = Math.round(panel.bottom + (lens != null ? 16 : 2) * d);
            pivotX = key.centerX();
            hiFrom.set(cells.get(0));
            hiTo.set(cells.get(0));
        }

        float panelBottom() {
            return panel.bottom;
        }

        /** Whether (x, y) is close enough to the popup (or the held key under it) to pick from it. */
        boolean near(float x, float y, float keyBottom) {
            return x >= panel.left - 40 * d && x <= panel.right + 40 * d
                && y >= panel.top - 48 * d && y <= Math.max(panel.bottom, keyBottom) + 40 * d;
        }

        /** The item under the finger at (x, y) in this view: the nearest row, then along it. */
        int cellAt(float x, float y) {
            int row = 0;
            float best = Float.MAX_VALUE;
            for (int ri = 0; ri < rows.size(); ri++) {
                float c = (rows.get(ri)[0] + rows.get(ri)[1]) / 2;
                // the finger starts on the key below: rows count from a little lower
                float dd = Math.abs(y - 12 * d - c);
                if (dd < best) {
                    best = dd;
                    row = ri;
                }
            }
            // along the row (which may run right to left): the cell under x, else the nearest
            int pick = 0;
            float near = Float.MAX_VALUE;
            for (int i = 0; i < cells.size(); i++) {
                if (rowOf.get(i) != row) continue;
                RectF r = cells.get(i);
                float dd = x < r.left ? r.left - x : x > r.right ? x - r.right : 0;
                if (dd < near) {
                    near = dd;
                    pick = i;
                }
            }
            return pick;
        }

        private final android.graphics.Path sheetShape = new android.graphics.Path();

        /** [r] in [fill]'s colour, or as a calm ground, [alpha] of 255 there. */
        private void sheet(Canvas c, RectF r, float radius, int alpha) {
            if (lens == null) {
                c.drawRoundRect(r, radius, radius, fill);
                return;
            }
            int layer = alpha >= 255 ? -1
                : c.saveLayerAlpha(r.left - 16 * d, r.top - 16 * d, r.right + 16 * d, r.bottom + 16 * d, alpha);
            c.save();
            sheetShape.reset();
            sheetShape.addRoundRect(r, radius, radius, android.graphics.Path.Direction.CW);
            c.clipOutPath(sheetShape);
            stroke.setStyle(Paint.Style.FILL);
            stroke.setColor(0xFF000000);
            stroke.setShadowLayer(9 * d, 0, 4 * d, 0x66000000);
            c.drawPath(sheetShape, stroke);
            c.restore();
            GlassPane.calm(this, c, r, radius, GlassLayer.on(this));
            if (layer >= 0) c.restoreToCount(layer);
        }

        void finger(float x) {
            if (lens == null || x == fingerX) return;
            fingerX = x;
            invalidate();
        }

        void enter() {
            enterAt = SystemClock.uptimeMillis();
            bubbleAt = enterAt;
            RectF first = cells.get(selected);
            if (lens != null) lens.put(first.centerX(), first.centerY(), first.width(), enterAt);
            invalidate();
        }

        void leave(Runnable done) {
            leaveAt = SystemClock.uptimeMillis();
            onLeft = done;
            invalidate();
        }

        void setSelected(int i) {
            hiFrom.set(currentHi(SystemClock.uptimeMillis()));
            hiTo.set(cells.get(i));
            selected = i;
            selAt = SystemClock.uptimeMillis();
            bubbleAt = selAt;
            invalidate();
        }

        private RectF currentHi(long now) {
            float e = selAt == 0 ? 1f : spring((now - selAt) / 340f);
            return new RectF(lerp(hiFrom.left, hiTo.left, e), lerp(hiFrom.top, hiTo.top, e),
                lerp(hiFrom.right, hiTo.right, e), lerp(hiFrom.bottom, hiTo.bottom, e));
        }

        /** One item, as it pops in and out. */
        private void cell(Canvas c, int i, long now, int a8, int fg, boolean bold) {
            Slot s = slots.get(i);
            RectF r = cells.get(i);
            float ci = spring((now - enterAt - i * 18) / 300f);
            if (ci <= 0f) return;
            float sc = 0.4f + 0.6f * ci;
            if (leaveAt > 0 && i == selected) {
                float t = clamp01((now - leaveAt) / 150f);
                sc *= 1f + 0.14f * (float) Math.sin(Math.PI * t);
            }
            int ta = Math.round(a8 * clamp01(ci * 1.4f));
            c.save();
            c.scale(sc, sc, r.centerX(), r.centerY());
            String t = shown(s);
            text.setColor(fg);
            text.setAlpha(ta);
            text.setFakeBoldText(bold);
            float tw = text.measureText(t);
            float extra = labelled(s) ? 12 * d : 0;
            float x0 = r.centerX() - (tw + extra) / 2;
            Paint.FontMetrics fm = text.getFontMetrics();
            float base = r.centerY() - (fm.ascent + fm.descent) / 2;
            c.drawText(t, x0, base, text);
            if (labelled(s)) {
                int sz = Math.round(11 * d);
                int mx = Math.round(x0 + tw + 1 * d), my = Math.round(base + fm.ascent * 0.8f);
                mark.setColor(fg);
                mark.setAlpha(ta);
                mark.setBounds(mx, my, mx + sz, my + sz);
                mark.draw(c);
            }
            c.restore();
        }

        /**
         * The items with the lens over the choice. Letters are the accent's just where the lens lies
         * on them, larger there; the glass itself has the picture alone. True: still moving.
         */
        private boolean glassy(Canvas c, long now, int a8) {
            float move = Glass.look(getContext()).pull;
            RectF to = cells.get(selected);
            float tx = Float.isNaN(fingerX) ? to.centerX()
                : GlassLens.drawn(fingerX, to.centerX(), to.width() / 2 + 2 * d, move);
            boolean on = lens.step(now, tx, to.centerY(), to.width(), leaveAt == 0, move);
            lens.form(48 * d, 10 * d, 10 * d, 22 * d, 1.16f, move);
            float[] at = GlassLayer.on(this);
            if (litAt == null || litAt[0] != at[0] || litAt[1] != at[1] || litOn != Glass.drawn()) {
                RectF all = new RectF(panel);  // one for the whole row: it is not to flicker on the way
                all.offset(at[0], at[1]);
                lens.g.milk = Glass.milk(getContext());
                lens.g.dense = Glass.dense(getContext(), all, 0, true, true);
                hot = new int[cells.size()];
                for (int i = 0; i < hot.length; i++) {
                    RectF one = new RectF(cells.get(i));
                    one.offset(at[0], at[1]);
                    hot[i] = Glass.accentInk(getContext(), one, lens.g.dense);
                }
                litAt = at;
                litOn = Glass.drawn();
            }
            c.save();
            c.clipOutPath(lens.shape);
            for (int i = 0; i < cells.size(); i++) cell(c, i, now, a8, onBg, false);
            c.restore();
            RectF b = lens.g.box;
            int in = Math.round(a8 * clamp01((now - enterAt) / 120f));
            int layer = in >= 255 ? -1 : c.saveLayerAlpha(b.left - 8 * d, b.top - 8 * d, b.right + 8 * d, b.bottom + 8 * d, in);
            lens.draw(getContext(), c, at);
            if (layer >= 0) c.restoreToCount(layer);
            c.save();
            lens.into(c, lens.y);
            for (int i = 0; i < cells.size(); i++) cell(c, i, now, a8, hot[i], false);
            c.restore();
            return on;
        }

        @Override
        protected void onDraw(Canvas c) {
            long now = SystemClock.uptimeMillis();
            boolean anim = false;
            float e = spring((now - enterAt) / 380f);
            float alpha = clamp01((now - enterAt) / 110f);
            float sx = 0.55f + 0.45f * e, sy = 0.4f + 0.6f * e;
            float out = 0f;
            if (leaveAt > 0) {
                float t = clamp01((now - leaveAt) / 150f);
                out = t * t;  // accelerate
                sx *= 1f - 0.3f * out;
                sy *= 1f - 0.5f * out;
                alpha *= 1f - out;
                if (t >= 1f) {
                    Runnable r = onLeft;
                    onLeft = null;
                    if (r != null) post(r);
                    return;
                }
            }
            if (now - enterAt < 700 || leaveAt > 0 || now - selAt < 500) anim = true;
            int a8 = Math.round(255 * alpha);

            c.save();
            c.scale(sx, sy, pivotX, panel.bottom);
            fill.setColor(bg);
            fill.setAlpha(a8);
            sheet(c, panel, 28 * d, a8);

            RectF hi = currentHi(now);
            if (lens != null) {
                if (glassy(c, now, a8)) anim = true;
            } else {
                // the accent shape: a pill while it moves, a rounded square at rest
                float since = selAt == 0 ? 1000 : now - selAt;
                float morph = since < 200 ? clamp01(since / 60f) : 1f - clamp01((since - 200) / 140f);
                float shrink = 3 * d * morph;
                hi.inset(0, shrink);
                float rad = lerp(16 * d, hi.height() / 2, morph);
                float pop = spring((now - enterAt - 40) / 300f);
                fill.setColor(accent);
                fill.setAlpha(Math.round(a8 * clamp01(pop)));
                c.drawRoundRect(hi, rad, rad, fill);

                for (int i = 0; i < cells.size(); i++) {
                    RectF r = cells.get(i);
                    float cover = Math.max(0f, Math.min(r.right, hi.right) - Math.max(r.left, hi.left)) / r.width()
                        * (Math.min(r.bottom, hi.bottom) > Math.max(r.top, hi.top) ? 1f : 0f);
                    cell(c, i, now, a8, SegmentStrip.mixColor(onBg, onAccent, clamp01(cover)), i == selected);
                }
            }
            c.restore();

            // the whole text of the picked slot, when its cell shows less of it
            StaticLayout l = selected >= 0 && selected < bubbles.size() ? bubbles.get(selected) : null;
            if (l != null && leaveAt == 0) {
                Slot s = slots.get(selected);
                float bin = spring((now - Math.max(bubbleAt, enterAt + 120)) / 260f);
                if (bin > 0f) {
                    float w = 0;
                    for (int i = 0; i < l.getLineCount(); i++) w = Math.max(w, l.getLineWidth(i));
                    String head = labelled(s) ? s.label : "全文";
                    w = Math.max(w, small.measureText(head));
                    float bw = w + 32 * d;
                    float bh = l.getHeight() + small.getTextSize() * 1.4f + 24 * d;
                    float bl = Math.max(4 * d, Math.min(hi.left - 8 * d, getWidth() - 4 * d - bw));
                    float lift = (1f - bin) * 10 * d;
                    RectF b = new RectF(bl, bubbleMaxH - bh + lift, bl + bw, bubbleMaxH + lift);
                    int ba = Math.round(255 * clamp01(bin));
                    c.save();
                    float bs = 0.92f + 0.08f * bin;
                    c.scale(bs, bs, b.left, b.bottom);
                    fill.setColor(bg);
                    fill.setAlpha(ba);
                    sheet(c, b, 20 * d, ba);
                    Paint.FontMetrics fm = small.getFontMetrics();
                    small.setColor(sub);
                    small.setAlpha(ba);
                    c.drawText(head, b.left + 16 * d, b.top + 12 * d - fm.ascent, small);
                    c.translate(b.left + 16 * d, b.top + 14 * d + small.getTextSize() * 1.4f);
                    small.setColor(onBg);
                    small.setAlpha(ba);
                    l.draw(c);
                    c.restore();
                    if (bin < 1f || now - bubbleAt < 600) anim = true;
                }
            }
            if (anim) postInvalidateOnAnimation();
        }
    }
}
