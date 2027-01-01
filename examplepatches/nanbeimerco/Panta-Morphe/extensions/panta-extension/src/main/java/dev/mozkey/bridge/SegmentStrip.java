package dev.mozkey.bridge;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Rect;
import android.graphics.Region;
import android.graphics.drawable.GradientDrawable;
import android.inputmethodservice.InputMethodService;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Mozkey's segment strip, a row just above Gboard's keyboard.
 *
 * It shows the sentence being typed, split into Mozc's segments; segments Mozc is unsure about
 * are tinted. Tapping a segment focuses it in Gboard's session, so Gboard's own candidate bar
 * lists that segment's candidates (see mozcjni.cc, g_pending_focus).
 */
public final class SegmentStrip {
    private static final String TAG = "MozkeyBridge";
    private static final int LOW_GAP = 900;
    private static final long ANALYZE_DELAY_MS = 250;
    private static final Object ANALYZE_TOKEN = new Object();
    private static final Object COMPLETE_TOKEN = new Object();
    private static final long COMPLETE_DELAY_MS = 300;
    private static final Object TYPO_TOKEN = new Object();
    /** The completion shown after the sentence: {start, tail, key, value, reading}, or null. */
    private static String[] completion;
    // Every completion found (the first is the one shown), for the list on a long press.
    private static List<String[]> completionList = new ArrayList<>();
    private static boolean listRaised;  // Gboard's candidate bar lists the completions
    private static long listAskedAt;
    private static final Object LIST_TOKEN = new Object();

    private static final Handler main = new Handler(Looper.getMainLooper());
    private static final ExecutorService worker = Executors.newSingleThreadExecutor();

    private static FrameLayout wrapper;
    private static View gboardView;
    private static View band;  // unused when detached card is active; kept for layout safety
    private static LinearLayout strip;
    private static LinearLayout segRow;        // one line: scrolls sideways
    private static HorizontalScrollView segScroll;
    private static SegmentBand segBand;        // the segments, in segRow or in flowScroll
    private static android.widget.ScrollView flowScroll;
    private static int maxLines = 1;
    private static int dragLines = 3;  // lines the lifted panel may grow to while dragging
    private static int lines = 1;
    private static CheckButton kanaButton;
    private static LinearLayout rightColumn;  // the check button, and under it the "+" (several lines)
    private static PlusView plusView;
    private static boolean tempAscii;
    private static int stripHeight;
    private static int chipHeight;     // one line: fits Gboard's header row, so no gap above it
    private static InputMethodService service;
    /** True while an in-keyboard EditText (Translate source box, Emoji/GIF search) is active. */
    private static volatile boolean inlineEditorActive;
    /** Keyboard top in Gboard's view, from the last insets (-1: not known yet). */
    private static int keyboardTopInView = -1;
    /** Keyboard colors read off Gboard's view: {background, key, cornerPx}; null until read. */
    private static int[] keyboardColors;
    /** Measured top corner radius (px) of Gboard's docked surface, or 0 when flat. */
    private static int topCornerPx;
    private static final Object SAMPLE_TOKEN = new Object();

    // Gboard's candidate row is shown only while a segment is picked: otherwise the strip lies
    // over it (lowered), and picking a segment raises the strip off it with a spring. The strip
    // raised for a segment lies over the app, so that the app does not jump at every pick; raised
    // for longer (the row always in view, a page of Gboard's, a word being registered), it gets
    // room of its own from the app (fixInsets).
    private static boolean hideCandidates = true;
    private static boolean gboardCandidates;
    private static boolean autoShowUserDict = true;
    /** Settings.STRIP_COMPLETION: the rest of a word shown at the strip's end. */
    private static boolean completionOn = true;
    private static String typoChecked;  // the reading the last typo check was for
    private static String typoAsked;  // the reading a check is running for
    /**
     * A correction not sure enough to be made, shown after the sentence in the completion's place:
     * {letters typed, corrected reading, its changed words, "O" for a part a mark ended, the
     * sentence's reading}, or null.
     */
    private static String[] typoOffer;
    // The judgement after each beat (StockEngine.beats): a thread of its own, it takes a while and
    // is not stopped by a key.
    private static final ExecutorService beats = Executors.newSingleThreadExecutor();
    private static volatile boolean beatsQueued;
    private static String beatsFor;  // the reading it was last asked for
    private static int beatsAgain;   // how often it was asked again for that one
    /** Kana just put right, in color for a moment: {start, length, the sentence's reading up to them}. */
    private static String[] typoMark;
    private static final Object MARK_TOKEN = new Object();
    private static final int MARK_MS = 1500;
    private static boolean showTypoMark = true;  // Settings.TYPO_MARK
    private static final Object CALLBACK_TOKEN = new Object();
    private static final Object THREE_ZENZ_TOKEN = new Object();
    private static int headerHeight;   // Gboard's candidate row (0: not found)
    /** Height of the row the lowered strip lies on: the candidate row (not an emoji row over it). */
    private static int coverHeight;
    /**
     * A page of Gboard's with tabs in its top row is open (emoji, symbols, GIFs...): the strip must
     * not lie on them. The number keyboard is no such page, its top row holds the candidates.
     */
    private static boolean pageOpen;
    private static final String PAGE_VIEWS = "com.google.android.apps.inputmethod.libs.expression.";
    private static int lastRoom = -1;  // room last given above the keyboard, for the trace
    private static boolean bandOn, bandBelow;
    private static int lowTop = -1;    // strip top in the wrapper, lowered / raised
    private static int highTop = -1;
    private static float raise = 1f;   // 0 lowered .. 1 raised (springs may overshoot)
    private static boolean raised = true;
    private static android.animation.ValueAnimator raiseAnim;

    // State, main thread only.
    private static final List<String[]> segments = new ArrayList<>();  // {value, reading, focused}
    private static String analyzedReadings;  // readings joined by '|' that gaps belong to
    private static List<Integer> gaps = new ArrayList<>();
    private static int generation;
    /** Segments whose value the user picked (same readings): no longer tinted. */
    private static final java.util.Set<Integer> chosen = new java.util.HashSet<>();

    private SegmentStrip() {}

    static InputMethodService service() {
        return service;
    }

    /**
     * True while typing into an editor inside Gboard itself (such as Google Translate's source box
     * or Emoji/GIF search). SegmentStrip and SoftCommit fall back to stock Gboard composing there
     * because those inline EditTextOnKeyboard boxes do not route selection pokes through the host
     * InputMethodService.
     */
    static boolean isInlineEditorActive() {
        if (inlineEditorActive) return true;
        InputMethodService ims = service;
        if (ims != null) {
            android.view.inputmethod.EditorInfo ei = ims.getCurrentInputEditorInfo();
            if (ei != null && !Tutorial.isField(ei) && ims.getPackageName().equals(ei.packageName)) return true;
        }
        return false;
    }

    /** Letters typed with Shift, inside a Japanese sentence. Main thread. */
    static boolean shiftEnglish() {
        return tempAscii;
    }

    static void refreshInlineEditor() {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            updateInlineEditorOnMain();
        } else {
            main.post(SegmentStrip::updateInlineEditorOnMain);
        }
    }

    private static boolean updateInlineEditorOnMain() {
        boolean active = false;
        InputMethodService ims = service;
        if (ims != null) {
            android.view.inputmethod.EditorInfo ei = ims.getCurrentInputEditorInfo();
            if (ei != null && !Tutorial.isField(ei) && ims.getPackageName().equals(ei.packageName)) active = true;
        }
        if (!active && gboardView != null && gboardView.isAttachedToWindow()
                && gboardView.getVisibility() == View.VISIBLE) {
            active = hasVisibleInlineEditText(gboardView);
        }
        boolean prev = inlineEditorActive;
        inlineEditorActive = active;
        if (active && !prev) {
            MozkeyBridge.trace("strip inline editor active: fallback to stock Gboard");
            segments.clear();
            tempAscii = false;
            if (strip != null) strip.setVisibility(View.INVISIBLE);
            if (band != null) band.setVisibility(View.GONE);
        } else if (!active && prev) {
            MozkeyBridge.trace("strip inline editor closed");
        }
        return active;
    }

    private static boolean hasVisibleInlineEditText(View view) {
        if (view == null || view.getVisibility() != View.VISIBLE) return false;
        if (view instanceof android.widget.EditText) {
            return view.isShown();
        }
        if (view instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) view;
            for (int i = 0; i < g.getChildCount(); i++) {
                if (hasVisibleInlineEditText(g.getChildAt(i))) return true;
            }
        }
        return false;
    }

    // ------------------------------------------------------------------ hooks

    /** Called from the patched LatinIME.setInputView: puts the strip over Gboard's view. */
    public static View wrap(InputMethodService ims, View gboardView) {
        try {
            if (gboardView == null) return null;
            service = ims;
            SegmentStrip.gboardView = gboardView;
            ViewParent parent = gboardView.getParent();
            if (wrapper != null && parent == wrapper) return wrapper;
            if (parent instanceof ViewGroup) ((ViewGroup) parent).removeView(gboardView);
            keyboardColors = null;  // a new view: maybe a new theme
            topCornerPx = 0;
            build(gboardView.getContext());
            ViewGroup.LayoutParams lp = gboardView.getLayoutParams();
            wrapper.addView(gboardView, lp != null ? new FrameLayout.LayoutParams(lp)
                : new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            wrapper.addView(band, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, stripHeight, Gravity.TOP));
            wrapper.addView(strip, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, stripHeight, Gravity.TOP));
            render();
            Glide.attach((Glide.Frame) wrapper, gboardView);
            FitKeyboard.attach((Glide.Frame) wrapper, gboardView);
            GlassLayer.attach((Glide.Frame) wrapper, gboardView);
            Log.i(TAG, "segment strip attached");
            return wrapper;
        } catch (Throwable t) {
            Log.e(TAG, "segment strip failed; using Gboard's view only", t);
            return gboardView;
        }
    }

    /** Called at the end of Gboard's onComputeInsets: place the strip above the keyboard. */
    public static void fixInsets(InputMethodService ims, InputMethodService.Insets insets) {
        try {
            if (strip == null || wrapper == null || !wrapper.isAttachedToWindow()) return;
            Tutorial.covered(0);
            int edge = insets.contentTopInsets;  // PixelBoard moves it under the inverted corners
            int notch = notch(edge);
            if (GlassLayer.active()) {  // on Panta's own screens too, where the strip keeps away
                int[] at = new int[2];
                wrapper.getLocationInWindow(at);
                int top = edge + notch - at[1];
                if (top < 0 || top >= wrapper.getHeight() - 2) top = -1;
                if (top != glassTop) {
                    glassTop = top;
                    GlassLayer.changed();
                }
            }
            int[] loc = new int[2];
            wrapper.getLocationInWindow(loc);
            int keyboardTop = insets.contentTopInsets;
            boolean docked = isDockedInsets(keyboardTop, loc[1], wrapper.getHeight());
            lastDocked = docked;
            if (updateInlineEditorOnMain()) {
                strip.setVisibility(View.INVISIBLE);
                if (band != null) band.setVisibility(View.GONE);
                if (docked) clearFloatingDocked();
                return;
            }
            if (strip.getParent() != wrapper && docked) restoreStrip();
            if (placeFloating(insets, loc, keyboardTop)) return;
            keyboardTop += notch;
            boolean page = pageOpen;
            int header = hideCandidates ? findHeaderHeight(keyboardTop) : 0;
            if (!hideCandidates) pageOpen = false;  // the strip is above the row anyway
            if (keyboardTop - loc[1] != keyboardTopInView) {
                keyboardTopInView = keyboardTop - loc[1];
                scheduleSample(0);
            }
            if (header != headerHeight) {
                headerHeight = header;
                MozkeyBridge.trace("strip header=" + header + " stripHeight=" + stripHeight);
                main.post(SegmentStrip::render);  // the strip's height follows the header row
                scheduleSample(0);
            }
            if (page != pageOpen) {
                MozkeyBridge.trace("strip page with tabs " + (pageOpen ? "open" : "closed"));
                main.post(SegmentStrip::render);  // raised off the tabs, or lowered again
            }
            // Expressive rounded top (topCornerPx > 0): Option C detached card 6dp above Gboard.
            // Flat keyboard (Expressive OFF): classic v1.3.2 flush layout right above Gboard.
            boolean rounded = expressiveRounded();
            int cardGap = rounded ? dp(wrapper.getContext(), CARD_GAP_DP) : 0;
            int high = keyboardTop - stripHeight - cardGap;
            int low = header > 0 ? keyboardTop + header - stripHeight : high;
            if (high < loc[1]) return;  // no room above (full screen keyboards etc.)
            highTop = high - loc[1];
            lowTop = low - loc[1];
            bandBelow = low > keyboardTop;
            if (rounded) {
                bandOn = false;
            } else {
                band.setTranslationY(Math.min(low, keyboardTop) - loc[1]);
                int bandHeight = Math.abs(keyboardTop - low);
                if (band.getLayoutParams().height != bandHeight) {
                    band.getLayoutParams().height = bandHeight;
                    band.requestLayout();
                }
                bandOn = header > 0 && bandHeight > 0;
            }
            applyRaise();
            int top = (raised ? highTop : lowTop) + loc[1];  // touchable from the strip's resting place
            // Room above the keyboard only while the strip shows something: idle, the part of
            // the strip taller than Gboard's toolbar row was still taken from the app, a blank
            // band (the IME window's color) that cut off the app's last line.
            boolean idle = strip.getVisibility() != View.VISIBLE;
            // The whole strip where it rests, unless it is only raised for a segment.
            boolean whole = header == 0 || pageOpen || WordOffer.editing();
            insets.contentTopInsets = idle ? edge : Math.min(whole ? top : low, keyboardTop);
            int room = idle ? 0 : keyboardTop - insets.contentTopInsets;
            if (room != lastRoom) {
                lastRoom = room;
                MozkeyBridge.trace("strip room=" + lastRoom + " of " + stripHeight + (raised ? " raised" : " lowered"));
            }
            if (notch > 0 && !idle) {
                // The app goes down to the strip, not to the corners over it. PixelBoard makes room
                // for them only where the insets end at their top: not so then.
                if (insets.contentTopInsets == edge) insets.contentTopInsets--;
                insets.visibleTopInsets = insets.contentTopInsets;
                if (insets.touchableInsets == InputMethodService.Insets.TOUCHABLE_INSETS_REGION && top > edge) {
                    insets.touchableRegion.op(loc[0], edge, loc[0] + wrapper.getWidth(),
                        Math.min(top, keyboardTop), Region.Op.DIFFERENCE);
                }
            }
            insets.visibleTopInsets = Math.min(insets.visibleTopInsets, insets.contentTopInsets);
            boolean needTouch = strip.getVisibility() == View.VISIBLE && top < keyboardTop;
            Tutorial.covered(idle ? 0 : Math.max(0, insets.contentTopInsets - top));
            if (needTouch) {
                Rect area = new Rect(loc[0], top, loc[0] + wrapper.getWidth(), keyboardTop);
                if (insets.touchableInsets == InputMethodService.Insets.TOUCHABLE_INSETS_REGION) {
                    insets.touchableRegion.op(area, Region.Op.UNION);
                } else {
                    insets.touchableRegion.setEmpty();
                    insets.touchableRegion.set(loc[0], top, loc[0] + wrapper.getWidth(), loc[1] + wrapper.getHeight());
                    insets.touchableInsets = InputMethodService.Insets.TOUCHABLE_INSETS_REGION;
                }
            }
        } catch (Throwable t) {
            Log.e(TAG, "fixInsets", t);
        }
    }

    /**
     * How far Gboard's rows start under the keyboard's top edge: PixelBoard's inverted corners
     * (28dp) are a padding over them, which it takes off the insets after fixInsets. Without it
     * the strip took the padding for the candidate row and left the real one in view.
     */
    private static int notch(int edge) {
        if (gboardView == null) return 0;
        Context ctx = gboardView.getContext();
        int min = dp(ctx, 20), max = dp(ctx, 44), body = dp(ctx, 120), width = gboardView.getWidth();
        java.util.ArrayDeque<View> todo = new java.util.ArrayDeque<>();
        todo.add(gboardView);
        int[] at = new int[2];
        while (!todo.isEmpty()) {
            View v = todo.poll();
            if (v.getVisibility() != View.VISIBLE || !(v instanceof ViewGroup)) continue;
            v.getLocationInWindow(at);
            if (at[1] > edge + 2) continue;
            int pad = v.getPaddingTop();
            if (at[1] >= edge - 2 && v.getWidth() >= width * 9 / 10 && v.getHeight() >= body
                    && pad >= min && pad <= max) {
                return pad;
            }
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) todo.add(g.getChildAt(i));
        }
        return 0;
    }

    /** Width of the floating keyboard the strip sits on, or 0 when the keyboard is docked. */
    private static int floatingWidth;
    private static Rect lastStripArea;  // what the floating strip added to the touchable region
    private static String lastFloatTrace = "";

    /**
     * Gboard's floating keyboard leaves the app its whole window (the insets end at the bottom),
     * so the strip, placed above the insets, was off screen. Find where the keyboard is drawn and
     * put the strip on its top edge, as wide as it. False when the keyboard is docked.
     */
    private static boolean placeFloating(InputMethodService.Insets insets, int[] loc, int keyboardTop) {
        Context ctx = wrapper.getContext();
        // Floating, Gboard gives the app its whole window and lets touches through everywhere
        // but on the keyboard: its touchable region is where the keyboard is drawn (the views
        // keep their docked places). Leave out what the strip added to it last time.
        boolean open = keyboardTop >= loc[1] + wrapper.getHeight() - 2
            && insets.touchableInsets == InputMethodService.Insets.TOUCHABLE_INSETS_REGION
            && gboardView != null && gboardView.getVisibility() == View.VISIBLE;
        Rect kb = null;
        if (open) {
            Region r = new Region(insets.touchableRegion);
            if (lastStripArea != null) r.op(lastStripArea, Region.Op.DIFFERENCE);
            if (!r.isEmpty()) kb = r.getBounds();
        }
        boolean floating = kb != null && kb.width() > dp(ctx, 100) && kb.height() > dp(ctx, 100);
        // Not found here: the keys may float in a window of their own (placed from there).
        // Gboard's views move to the floating place after this, sometimes in another window:
        // watch every window of the process (this one too) as it draws, and place from there.
        boolean atBottom = keyboardTop >= loc[1] + wrapper.getHeight() - 2;
        watchRoots(atBottom && !floating);
        if (atBottom && !floating) {
            if (floatHost == wrapper.getRootView() && !floatArea.isEmpty()
                    && strip.getVisibility() == View.VISIBLE) {
                if (insets.touchableInsets == InputMethodService.Insets.TOUCHABLE_INSETS_REGION) {
                    insets.touchableRegion.op(floatArea, Region.Op.UNION);
                }
            }
            return true;
        }
        String t = "strip float=" + floating + " kb=" + kb + " insetTop=" + keyboardTop + " wrapper="
            + loc[0] + "," + loc[1] + "+" + wrapper.getWidth() + "x" + wrapper.getHeight()
            + " touch=" + insets.touchableInsets;
        if (!t.equals(lastFloatTrace)) {
            lastFloatTrace = t;
            MozkeyBridge.trace(t);
        }
        FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) strip.getLayoutParams();
        if (!floating) {
            lastStripArea = null;
            if (floatingWidth != 0) {  // docked again
                floatingWidth = 0;
                lp.width = ViewGroup.LayoutParams.MATCH_PARENT;
                strip.setLayoutParams(lp);
                strip.setTranslationX(0);
                main.post(SegmentStrip::render);
            }
            return false;
        }
        if (floatingWidth != kb.width()) {
            floatingWidth = kb.width();
            lp.width = kb.width();
            lp.gravity = Gravity.TOP | Gravity.START;
            strip.setLayoutParams(lp);
            main.post(SegmentStrip::render);
        }
        strip.setTranslationX(kb.left - loc[0]);
        if (kb.top - loc[1] != keyboardTopInView) {
            keyboardTopInView = kb.top - loc[1];
            scheduleSample(0);
        }
        if (headerHeight != 0) {  // the strip stays above the floating keyboard's own rows
            headerHeight = 0;
            main.post(SegmentStrip::render);
        }
        int top = kb.top - stripHeight;
        if (top < loc[1]) top = kb.bottom;  // no room above: under the keyboard
        highTop = lowTop = top - loc[1];
        bandOn = false;
        applyRaise();
        Rect area = new Rect(kb.left, top, kb.right, top + stripHeight);
        lastStripArea = new Rect(area);
        if (insets.touchableInsets == InputMethodService.Insets.TOUCHABLE_INSETS_REGION) {
            insets.touchableRegion.op(area, Region.Op.UNION);
        } else {
            insets.touchableRegion.set(kb);
            insets.touchableRegion.op(area, Region.Op.UNION);
            insets.touchableInsets = InputMethodService.Insets.TOUCHABLE_INSETS_REGION;
        }
        return true;
    }

    // ---- floating keyboard in a window of its own
    // Floating, Gboard hides the IME window's keyboard and draws the keys in another
    // full-screen window of this process. The strip moves into that window, above the keys.

    private static final java.util.Map<View, android.view.ViewTreeObserver.OnPreDrawListener> watched =
        new java.util.HashMap<>();
    private static View floatHost;  // the window the strip was moved into, or null
    private static boolean lastDocked;  // true when the latest fixInsets saw a docked keyboard
    private static final Rect floatSeen = new Rect();
    private static final java.util.Map<View, String> lastRows = new java.util.HashMap<>();
    private static String lastWindowsTrace = "";

    @SuppressWarnings("unchecked")
    private static List<View> processRoots() {
        try {
            Class<?> g = Class.forName("android.view.WindowManagerGlobal");
            Object wmg = g.getMethod("getInstance").invoke(null);
            java.lang.reflect.Field f = g.getDeclaredField("mViews");
            f.setAccessible(true);
            Object lock = null;
            try {
                java.lang.reflect.Field lf = g.getDeclaredField("mLock");
                lf.setAccessible(true);
                lock = lf.get(wmg);
            } catch (Throwable ignored) {}
            if (lock != null) {
                synchronized (lock) { return new ArrayList<>((List<View>) f.get(wmg)); }
            }
            return new ArrayList<>((List<View>) f.get(wmg));
        } catch (Throwable t) {
            MozkeyBridge.trace("strip windows failed " + t);
            return new ArrayList<>();
        }
    }

    /** Watches this process's other windows for the floating keys (on = the keyboard floats). */
    private static void watchRoots(boolean on) {
        View own = wrapper != null ? wrapper.getRootView() : null;
        List<View> roots = on ? processRoots() : new ArrayList<>();
        StringBuilder b = new StringBuilder("strip windows");
        int[] p = new int[2];
        java.util.Set<View> keep = new java.util.HashSet<>();
        for (View r : roots) {
            if (r == null) continue;
            r.getLocationOnScreen(p);
            b.append(" | ").append(r.getClass().getSimpleName()).append(" vis=").append(r.getVisibility())
                .append(" scr=").append(p[0]).append(',').append(p[1]).append(' ')
                .append(r.getWidth()).append('x').append(r.getHeight()).append(r == own ? "(own)" : "");
            if (!(r instanceof ViewGroup)) continue;
            keep.add(r);
            if (!watched.containsKey(r)) {
                final View root = r;
                android.view.ViewTreeObserver.OnPreDrawListener l = () -> {
                    onRootDraw(root);
                    return true;
                };
                watched.put(r, l);
                r.getViewTreeObserver().addOnPreDrawListener(l);
                onRootDraw(r);
            }
        }
        for (java.util.Iterator<java.util.Map.Entry<View, android.view.ViewTreeObserver.OnPreDrawListener>> it =
                 watched.entrySet().iterator(); it.hasNext(); ) {
            java.util.Map.Entry<View, android.view.ViewTreeObserver.OnPreDrawListener> e = it.next();
            if (keep.contains(e.getKey())) continue;
            try { e.getKey().getViewTreeObserver().removeOnPreDrawListener(e.getValue()); } catch (Throwable ignored) {}
            it.remove();
        }
        if (on) {
            String t = b.toString();
            if (!t.equals(lastWindowsTrace)) {
                lastWindowsTrace = t;
                MozkeyBridge.trace(t);
            }
        } else {
            restoreStrip();
        }
    }

    private static void onRootDraw(View root) {
        try {
            if (watched.isEmpty() || strip == null) return;
            Rect k = rootKeyboardOnScreen(root);
            String kt = String.valueOf(k);
            if (!kt.equals(lastRows.get(root))) {
                lastRows.put(root, kt);
                MozkeyBridge.trace("strip float rows " + root.getClass().getSimpleName()
                    + (root == wrapper.getRootView() ? "(own)" : "") + " k=" + kt);
            }
            // Full width, or the IME's own window is docked (e.g. one-handed mode is narrower
            // than the screen): not a floating keyboard.
            if (!isFloatingRootCandidate(root == wrapper.getRootView(), lastDocked,
                    k != null ? k.width() : 0, wrapper.getWidth())) return;
            // Placed again when the keys move, or when the strip's height changes (lines).
            if (root == floatHost && k.equals(floatSeen) && stripHeight == placedHeight) return;
            floatSeen.set(k);
            placedHeight = stripHeight;
            placeIn((ViewGroup) root, k);
        } catch (Throwable t) {
            MozkeyBridge.trace("strip float place failed " + t);
        }
    }

    /** Puts the strip into floating window [host], above the keys at [kb] (screen). */
    private static void placeIn(ViewGroup host, Rect kb) {
        if (host == wrapper.getRootView()) {
            // The keys float inside the IME window: the strip stays in the wrapper, moved over
            // them, and the insets (fixInsets) make it touchable.
            restoreStrip();
            floatHost = host;
            FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) strip.getLayoutParams();
            if (lp.width != kb.width()) {
                lp.width = kb.width();
                lp.gravity = Gravity.TOP | Gravity.START;
                strip.setLayoutParams(lp);
            }
            if (floatingWidth != kb.width()) {
                floatingWidth = kb.width();
                main.post(SegmentStrip::render);
            }
            int[] w = new int[2];
            wrapper.getLocationOnScreen(w);
            int[] inWin = new int[2];
            wrapper.getLocationInWindow(inWin);
            int left = kb.left - w[0];
            int gap = dp(strip.getContext(), FLOAT_GAP_DP);
            int top = kb.top - stripHeight - gap - w[1];
            if (top < 0) top = kb.bottom + gap - w[1];
            if (kb.top - w[1] != keyboardTopInView || left != sampleX0) {
                keyboardTopInView = kb.top - w[1];
                sampleX0 = left;
                sampleX1 = left + kb.width();
                scheduleSample(0);
            }
            strip.setTranslationX(left);
            headerHeight = 0;
            highTop = lowTop = top;
            bandOn = false;
            applyRaise();
            floatArea.set(left + inWin[0], top + inWin[1], left + inWin[0] + kb.width(), top + inWin[1] + stripHeight);
            wrapper.requestLayout();  // new insets with the strip touchable
            return;
        }
        if (strip.getParent() != host) {
            ViewParent old = strip.getParent();
            if (old instanceof ViewGroup) ((ViewGroup) old).removeView(strip);
            host.addView(strip, new FrameLayout.LayoutParams(kb.width(), stripHeight, Gravity.TOP | Gravity.START));
            floatHost = host;
            MozkeyBridge.trace("strip moved into floating window kb=" + kb);
        } else if (strip.getLayoutParams().width != kb.width()) {
            strip.getLayoutParams().width = kb.width();
            strip.requestLayout();
        }
        if (floatingWidth != kb.width()) {
            floatingWidth = kb.width();
            main.post(SegmentStrip::render);
        }
        int[] p = new int[2];
        host.getLocationOnScreen(p);
        strip.setTranslationX(kb.left - p[0]);
        int top = kb.top - stripHeight - p[1];
        if (top < 0) top = kb.bottom - p[1];
        headerHeight = 0;
        highTop = lowTop = top;
        bandOn = false;
        applyRaise();
    }

    private static final Rect floatArea = new Rect();   // the strip over keys floating in the IME window
    private static final float FLOAT_RADIUS_DP = 18;     // Gboard's floating keyboard corners (measured)
    private static final float FLOAT_GAP_DP = 6;
    private static final float CARD_RADIUS_DP = 22;      // detached floating card above docked Expressive Gboard
    private static final float CARD_GAP_DP = 6;
    private static final float CARD_SIDE_DP = 0;         // full width, flush with Gboard edges
    private static final float CARD_ELEVATION_DP = 4;
    private static int sampleX0 = -1, sampleX1 = -1;
    private static int placedHeight = -1;  // the strip's height when last placed over floating keys     // the floating keyboard's columns in the view

    /** Pure decision: whether insets place the keyboard docked at the bottom of the IME window. */
    static boolean isDockedInsets(int keyboardTop, int wrapperTop, int wrapperHeight) {
        return wrapperHeight > 0 && keyboardTop < wrapperTop + wrapperHeight - 2;
    }

    /**
     * Pure decision: whether a keyboard rect found inside [root] by onRootDraw is a floating
     * keyboard. When the IME's own window is docked (e.g. one-handed mode is narrower than the
     * screen), never mistake it for floating.
     */
    static boolean isFloatingRootCandidate(boolean isOwnRoot, boolean docked,
            int kbWidth, int wrapperWidth) {
        if (isOwnRoot && docked) return false;
        return kbWidth > 0 && kbWidth < wrapperWidth - 2;
    }

    /** Clears any floating-keyboard watcher and state once the IME is docked again. */
    private static void clearFloatingDocked() {
        boolean wasFloating = floating();
        lastStripArea = null;
        if (!watched.isEmpty() || floatHost != null || (strip != null && strip.getParent() != wrapper)) {
            watchRoots(false);
        }
        if (floatingWidth != 0 && strip != null) {
            floatingWidth = 0;
            ViewGroup.LayoutParams rawLp = strip.getLayoutParams();
            if (rawLp instanceof FrameLayout.LayoutParams) {
                FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) rawLp;
                lp.width = ViewGroup.LayoutParams.MATCH_PARENT;
                strip.setLayoutParams(lp);
            }
            strip.setTranslationX(0);
            main.post(SegmentStrip::render);
        }
        if (wasFloating && !floating()) {
            MozkeyBridge.trace("strip floating cleared (docked)");
            if (wrapper != null) wrapper.invalidate();
            if (GlassLayer.active()) GlassLayer.changed();
        }
    }

    /** Back into the IME window (docked again). */
    private static void restoreStrip() {
        if (strip == null || wrapper == null) return;
        if (strip.getParent() == wrapper) {
            if (floatHost != null && floatHost == wrapper.getRootView() && !watched.containsKey(floatHost)) {
                // Docked again after floating inside the IME window.
                floatHost = null;
                floatArea.setEmpty();
                floatSeen.setEmpty();
                sampleX0 = sampleX1 = -1;
                keyboardTopInView = -1;  // docked insets set it again and sample the colors
                FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) strip.getLayoutParams();
                lp.width = ViewGroup.LayoutParams.MATCH_PARENT;
                strip.setLayoutParams(lp);
                strip.setTranslationX(0);
                floatingWidth = 0;
                main.post(SegmentStrip::render);
            }
            return;
        }
        ViewParent old = strip.getParent();
        if (old instanceof ViewGroup) ((ViewGroup) old).removeView(strip);
        wrapper.addView(strip, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, stripHeight, Gravity.TOP));
        strip.setTranslationX(0);
        floatHost = null;
        floatSeen.setEmpty();
        floatingWidth = 0;
        main.post(SegmentStrip::render);
        MozkeyBridge.trace("strip back in IME window");
    }

    /** Where the keyboard rows inside [root] are on screen, or null if it shows none. */
    private static Rect rootKeyboardOnScreen(View root) {
        if (root == null || !root.isAttachedToWindow() || root.getVisibility() != View.VISIBLE) return null;
        Rect rows = null;
        java.util.ArrayDeque<View> todo = new java.util.ArrayDeque<>();
        todo.add(root);
        int[] p = new int[2];
        while (!todo.isEmpty()) {
            View v = todo.poll();
            if (v == strip || v == band) continue;
            if (v.getVisibility() != View.VISIBLE || v.getWidth() <= 0 || v.getHeight() <= 0) continue;
            String name = v.getClass().getSimpleName();
            if (name.equals("KeyboardViewHolder") || name.equals("SoftKeyboardView")
                    || name.equals("KeyboardHolder")) {
                v.getLocationOnScreen(p);
                Rect r = new Rect(p[0], p[1], p[0] + v.getWidth(), p[1] + v.getHeight());
                if (rows == null) rows = r; else rows.union(r);
                continue;
            }
            if (v instanceof ViewGroup) {
                ViewGroup g = (ViewGroup) v;
                for (int i = 0; i < g.getChildCount(); i++) todo.add(g.getChildAt(i));
            }
        }
        return rows;
    }

    /**
     * Gboard's header row (candidates, or the toolbar in the same slot): the tallest
     * full-width view that starts at the keyboard's top and is header-sized.
     */
    private static int findHeaderHeight(int keyboardTop) {
        if (gboardView == null) return 0;
        Context ctx = gboardView.getContext();
        int min = dp(ctx, 32), max = dp(ctx, 72), width = gboardView.getWidth();
        int best = 0;
        // Some editors (X, notes apps) get an extra row (emoji suggestions...) over the
        // candidates: then the header ends where the keys start, below both.
        int bodyTop = Integer.MAX_VALUE, bodyMin = dp(ctx, 120), slack = dp(ctx, 16), far = dp(ctx, 160);
        boolean page = false;
        StringBuilder why = new StringBuilder();
        java.util.ArrayDeque<View> todo = new java.util.ArrayDeque<>();
        todo.add(gboardView);
        int[] loc = new int[2];
        while (!todo.isEmpty()) {
            View v = todo.poll();
            if (v.getVisibility() != View.VISIBLE) continue;
            v.getLocationInWindow(loc);
            int h = v.getHeight();
            boolean wide = v.getWidth() >= width * 9 / 10;
            if (wide && Math.abs(loc[1] - keyboardTop) <= 2 && h >= min && h <= max) {
                best = Math.max(best, h);
            }
            int rel = loc[1] - keyboardTop;
            if (rel >= -2 && rel < max && h > 0 && v.getClass().getName().startsWith(PAGE_VIEWS)) page = true;
            if (wide && h >= bodyMin && rel > slack && rel <= far) bodyTop = Math.min(bodyTop, rel);
            if (wide && rel >= -2 && rel <= far && h > 0 && why.length() < 1500) {
                why.append(' ').append(v.getClass().getSimpleName()).append('@').append(rel).append('+').append(h);
            }
            if (v instanceof ViewGroup && loc[1] <= keyboardTop + far) {
                ViewGroup g = (ViewGroup) v;
                for (int i = 0; i < g.getChildCount(); i++) todo.add(g.getChildAt(i));
            }
        }
        int result = bodyTop != Integer.MAX_VALUE && bodyTop > best ? bodyTop : best;
        if (result != headerHeight) MozkeyBridge.trace("strip views" + why + " body=" + bodyTop + " row=" + best);
        // Two rows over the keys (Gboard's emoji row over the candidates): the strip lies on
        // the candidate row only, and the emoji row stays in view (Gboard's setting).
        boolean twoRows = bodyTop != Integer.MAX_VALUE && bodyTop - best >= min && bodyTop - best <= max;
        coverHeight = twoRows ? bodyTop - best : result;
        pageOpen = page;
        return result;
    }

    private static boolean expressiveRounded() {
        return floatingWidth == 0 && topCornerPx > 0;
    }

    private static boolean isDetachedCard() {
        return expressiveRounded() && (!hideCandidates || headerHeight == 0 || raised);
    }

    private static void applyRaise() {
        if (strip == null || lowTop < 0) return;
        float stripTop = lowTop + (highTop - lowTop) * raise;
        if (GlassLayer.active() && stripTop != strip.getTranslationY()) reglass();
        strip.setTranslationY(stripTop);
        // Show the strip only while there is active content (no blank idle band).
        boolean hasContent = tempAscii || !segments.isEmpty() || glidePreview != null || offering() || noticing();
        boolean show = !inlineEditorActive && hasContent;
        int vis = show ? View.VISIBLE : View.INVISIBLE;
        if (strip.getVisibility() != vis) {
            strip.setVisibility(vis);
            GlassLayer.redraw();
            if (wrapper != null) wrapper.requestLayout();  // update touchableRegion immediately
        }
        if (band != null) {
            boolean b = show && bandOn && !bandBelow && topCornerPx == 0;
            band.setVisibility(b ? View.VISIBLE : View.GONE);
        }
    }

    /** The glass shows what lies under it: drawn again where it moved. */
    static void reglass() {
        if (strip == null) return;
        strip.invalidate();
        GlassLayer.redraw();
        if (segBand != null) segBand.invalidate();
        if (kanaButton != null) kanaButton.invalidate();
        if (plusView != null) plusView.invalidate();
    }

    /** The glass look's picture is another one: the strip's colours come from it. */
    static void onGlassReady() {
        keyboardColors = null;
        scheduleSample(0);
        if (strip != null) {
            reglass();
            render();
        }
    }

    private static int glassTop = -1;  // the docked keyboard's, as the last insets had it

    /** Where Gboard's keyboard is drawn in the wrapper; null: not known (yet). */
    static Rect keyboardArea() {
        if (wrapper == null) return null;
        if (floating()) {
            if (floatHost != wrapper.getRootView() || floatSeen.isEmpty()) return null;
            int[] w = new int[2];
            wrapper.getLocationOnScreen(w);
            Rect r = new Rect(floatSeen);
            r.offset(-w[0], -w[1]);
            return r;
        }
        int top = glassTop >= 0 ? glassTop : keyboardTopInView;
        return top < 0 ? null : new Rect(0, top, wrapper.getWidth(), wrapper.getHeight());
    }

    /** The keyboard's upper corners, px (Expressive Look), or all of the floating one's. */
    static int corner() {
        return floating() ? dp(wrapper.getContext(), FLOAT_RADIUS_DP) : topCornerPx;
    }

    /** Raise the strip off Gboard's candidate row (a segment is picked) or lower it over it. */
    private static void setRaised(boolean up) {
        if (!hideCandidates || headerHeight == 0) up = true;
        if (up == raised) return;
        raised = up;
        if (raiseAnim != null) raiseAnim.cancel();
        // Material 3 Expressive motion: a fast spatial spring (bouncy) to show, no bounce to hide.
        Spring spring = up ? new Spring(0.6f, 800f) : new Spring(1f, 800f);
        raiseAnim = android.animation.ValueAnimator.ofFloat(raise, up ? 1f : 0f);
        raiseAnim.setDuration(spring.durationMs());
        raiseAnim.setInterpolator(spring);
        raiseAnim.addUpdateListener(a -> {
            raise = (float) a.getAnimatedValue();
            applyRaise();
        });
        raiseAnim.start();
        if (wrapper != null) wrapper.requestLayout();  // touchable area follows the strip
    }

    /** A damped spring (damping ratio, stiffness) from 0 to 1, as a time interpolator. */
    static final class Spring implements android.animation.TimeInterpolator {
        private final double z, w, seconds;

        Spring(float damping, float stiffness) {
            z = damping;
            w = Math.sqrt(stiffness);
            seconds = Math.log(500) / (z * w);  // until within 0.2% of rest
        }

        long durationMs() {
            return Math.round(seconds * 1000);
        }

        @Override
        public float getInterpolation(float x) {
            if (x >= 1f) return 1f;
            double t = x * seconds;
            if (z < 1) {
                double wd = w * Math.sqrt(1 - z * z);
                return (float) (1 - Math.exp(-z * w * t) * (Math.cos(wd * t) + z * w / wd * Math.sin(wd * t)));
            }
            return (float) (1 - (1 + w * t) * Math.exp(-w * t));
        }
    }

    /** Gboard changed the sentence (any thread). */
    static void onSentenceChanged() {
        if (isInlineEditorActive()) return;
        main.post(SegmentStrip::refresh);
    }

    /** The sentence was committed or abandoned (any thread). */
    static void onSentenceClosed() {
        scheduleSample(400);  // between sentences: catches a theme change for the next one
        main.post(() -> {
            main.removeCallbacksAndMessages(THREE_ZENZ_TOKEN);
            if (!segments.isEmpty()) {
                StringBuilder r = new StringBuilder(), v = new StringBuilder();
                for (String[] s : segments) {
                    v.append(s[0]);
                    r.append(s[1]);
                }
                GlideLog.sentence(r.toString(), v.toString());
            }
            generation++;
            segments.clear();
            longest = "";
            completion = null;
            main.removeCallbacksAndMessages(COMPLETE_TOKEN);
            main.removeCallbacksAndMessages(TYPO_TOKEN);
            typoChecked = null;
            typoOffer = null;
            typoMark = null;
            beatsFor = null;
            analyzedReadings = null;
            chosen.clear();
            tempAscii = false;
            render();
            Tutorial.closed();
        });
    }

    /** The tutorial's sentence is set to the segments its lesson begins with. */
    static void setSentence(String spec) {
        onSegmentsChosen(spec, 0, "tutorial sets its sentence");
    }

    /** The tutorial shows something else to touch. */
    static void guideChanged() {
        if (segBand != null) segBand.invalidate();
        if (kanaButton != null) kanaButton.invalidate();
    }

    // ------------------------------------------------------------------ word register

    private static WordOfferView offerView;
    private static String longest = "";  // the longest reading the open sentence had

    /** The open sentence's segments as last shown. Main thread. */
    static List<String[]> shown() {
        return new ArrayList<>(segments);
    }

    static String longestReading() {
        return longest;
    }

    /** The register button (WordOffer) came, changed or went. Main thread. */
    static void showOffer() {
        if (strip == null) return;
        render();
        if (wrapper != null) wrapper.requestLayout();
    }

    /** The open sentence is put aside while a word is registered from it: not in the strip. */
    static void putAside() {
        generation++;
        segments.clear();
        completion = null;
        typoOffer = null;
        typoMark = null;
        for (Object t : new Object[] {COMPLETE_TOKEN, TYPO_TOKEN, CALLBACK_TOKEN, THREE_ZENZ_TOKEN, ANALYZE_TOKEN}) {
            main.removeCallbacksAndMessages(t);
        }
        callbackDue = 0;
        analyzedReadings = null;
        chosen.clear();
    }

    private static int selectAgain = -1;

    /** Segment [index] is selected again once the sentence is back. */
    static void selectAgain(int index) {
        selectAgain = index;
    }

    private static TutorialNotice noticeView;

    /** Nothing in the strip. */
    static boolean idle() {
        return strip != null && !tempAscii && segments.isEmpty() && glidePreview == null && !WordOffer.showing();
    }

    private static boolean noticing() {
        return TutorialNotice.showing() && idle();
    }

    /** (x, y) of the wrapper lies on the strip as it shows. */
    static boolean onStrip(float x, float y) {
        if (strip == null || strip.getVisibility() != View.VISIBLE) return false;
        float left = strip.getX(), top = strip.getY();
        return x >= left && x < left + strip.getWidth() && y >= top && y < top + strip.getHeight();
    }

    private static boolean offering() {
        return WordOffer.showing() && segments.isEmpty() && glidePreview == null;
    }

    // ------------------------------------------------------------------ logic

    private static void refresh() {
        if (WordOffer.capturing()) return;  // what is composed is a field's, not a sentence
        if (selectAgain >= 0) {
            final int again = selectAgain;
            selectAgain = -1;
            main.post(() -> {
                if (again < segments.size() && !"1".equals(segments.get(again)[2])) onSegmentTapped(again);
            });
        }
        int gen = ++generation;
        List<String[]> now = parseSegments(MozkeyBridge.segments());
        tempAscii = MozkeyBridge.temporaryAscii();
        boolean fromThreeZenz = MozkeyBridge.takeThreeZenzApplied();
        if (readingsOf(now).equals(readingsOf(segments))) {
            if (!fromThreeZenz) {
                for (int i = 0; i < now.size(); i++) {
                    if (!now.get(i)[0].equals(segments.get(i)[0])) chosen.add(i);
                }
            }
        } else {
            chosen.clear();
        }
        segments.clear();
        segments.addAll(now);
        takeMarks();
        if (currentReading().length() > longest.length()) longest = currentReading();
        if (completion != null && !completion[4].equals(currentReading())) completion = null;
        if (typoOffer != null && !typoOffer[4].equals(currentReading())) typoOffer = null;
        render();
        Tutorial.strip(segments);
        scheduleComplete(gen);
        scheduleTypo();
        scheduleBeats();
        scheduleCallback();
        scheduleThreeZenz();
        main.removeCallbacksAndMessages(ANALYZE_TOKEN);
        main.postAtTime(() -> analyze(gen), ANALYZE_TOKEN, SystemClock.uptimeMillis() + ANALYZE_DELAY_MS);
    }

    /**
     * The engine asked for a command after a delay (zenz live correction polls for its result).
     * After the delay, a cursor move is poked into Gboard; the bridge runs the command on it,
     * so Gboard shows the engine's answer.
     */
    private static void scheduleCallback() {
        int delay = MozkeyBridge.takeCallbackDelay();
        if (delay < 0) return;
        long now = SystemClock.uptimeMillis();
        long due = now + Math.max(0, delay);
        // Live conversion delay counts from the first key not converted yet, not from the last
        // one: a key typed while a callback is waiting does not push it back. The bridge runs
        // the engine's latest request, so what was typed since is converted too.
        if (callbackDue > now && callbackDue <= due) return;
        callbackDue = due;
        main.removeCallbacksAndMessages(CALLBACK_TOKEN);
        main.postAtTime(() -> {
            callbackDue = 0;
            if (service == null) return;
            // Zenz corrects a sentence typed to its end: not while the cursor is inside it
            // (a poke there would also move the cursor the user just put there).
            boolean inside = MozkeyBridge.cursorInside();
            MozkeyBridge.trace("callback due delay=" + delay + " inside=" + inside
                + " displayCursor=" + MozkeyBridge.displayCursor());
            if (inside) return;
            MozkeyBridge.requestCallback(true);
            if (!SoftCommit.pokeEnd(service)) {
                MozkeyBridge.trace("callback poke failed");
                MozkeyBridge.requestCallback(false);
                return;
            }
            // The answer may change nothing on screen (no refresh): look for the next request.
            main.postAtTime(SegmentStrip::scheduleCallback, CALLBACK_TOKEN, SystemClock.uptimeMillis() + 80);
        }, CALLBACK_TOKEN, due);
    }

    private static long callbackDue;  // when the waiting engine callback runs (0: none)

    /**
     * Three-layer Stage 2: after idle delay, runs Zenz on mutable Japanese suffix
     * segments off the main thread; if Zenz improves them, pokes Gboard to apply
     * the updated suffix while keeping the cursor where it is.
     */
    private static void scheduleThreeZenz() {
        int delay = MozkeyBridge.takeThreeZenzDelay();
        if (delay == -2) {
            main.removeCallbacksAndMessages(THREE_ZENZ_TOKEN);
            return;
        }
        if (delay < 0) return;
        long due = SystemClock.uptimeMillis() + Math.max(0, delay);
        main.removeCallbacksAndMessages(THREE_ZENZ_TOKEN);
        main.postAtTime(() -> {
            if (service == null) return;
            worker.execute(() -> {
                if (!MozkeyBridge.runThreeZenz()) return;
                main.post(() -> {
                    if (service == null) return;
                    if (!MozkeyBridge.armThreeZenzCallback()) return;
                    if (!SoftCommit.pokeEnd(service)) {
                        MozkeyBridge.requestCallback(false);
                    }
                });
            });
        }, THREE_ZENZ_TOKEN, due);
    }

    /**
     * After a pause in typing, or a mark (Gboard's own auto-correction settings, StockEngine):
     * a typo in the sentence is corrected by itself. Gboard's
     * engine and the checks run on the worker thread; the engine takes the correction on the
     * poke, if the sentence is still the one checked.
     */
    private static void scheduleTypo() {
        main.removeCallbacksAndMessages(TYPO_TOKEN);
        if (service == null || segments.isEmpty() || tempAscii || Tutorial.active() || !StockEngine.on(service)) return;
        for (String[] s : segments) if ("1".equals(s[2])) return;  // a segment is picked
        final String reading = currentReading();
        if (reading.equals(typoChecked) || reading.equals(typoAsked)) return;
        final boolean byBeats = StockEngine.beatsOn(service);
        // Corrected at once: then a pause is no reason to correct anything, only a mark is.
        final boolean pause = !byBeats || StockEngine.delayMs(service) > 0;
        main.postAtTime(() -> {
            Context ctx = service;
            if (ctx == null) return;
            typoAsked = reading;
            (byBeats ? beats : worker).execute(() -> {
                String r = StockEngine.correct(ctx, pause);
                main.post(() -> {
                    if (reading.equals(typoAsked)) typoAsked = null;
                    if (!reading.equals(currentReading())) return;
                    if ("\u0018".equals(r)) {  // a key or a move came meanwhile
                        scheduleTypo();
                        return;
                    }
                    typoChecked = reading;
                    if (r.isEmpty()) return;
                    if (r.startsWith("?\t")) {
                        String[] f = r.split("\t", -1);
                        if (f.length < 4 || f[3].isEmpty()) return;
                        MozkeyBridge.trace("strip typo offered " + r);
                        typoOffer = new String[] {f[1], f[2], f[3], f.length > 4 ? f[4] : "", reading};
                        render();
                        return;
                    }
                    correctTypo(r);
                });
            });
        }, TYPO_TOKEN, SystemClock.uptimeMillis()
            + (reading.matches(".*[、。，．！？!?]") ? 0 : StockEngine.delayMs(service)));
    }

    /** After each key: the letters typed so far are judged again at each beat (Settings.TYPO_BEATS). */
    private static void scheduleBeats() {
        if (service == null || segments.isEmpty() || tempAscii || Tutorial.active() || !StockEngine.beatsOn(service)) {
            beatsFor = null;
            return;
        }
        for (String[] s : segments) if ("1".equals(s[2])) return;  // a segment is picked
        String reading = currentReading();
        if (reading.equals(beatsFor)) return;
        beatsFor = reading;
        beatsAgain = 0;
        askBeats();
    }

    private static void askBeats() {
        if (beatsQueued) return;  // it goes by the letters there are when it runs
        beatsQueued = true;
        beats.execute(() -> {
            beatsQueued = false;
            String r = StockEngine.beats();
            int line = r.indexOf('\n');
            if (line <= 0) return;
            main.post(() -> {
                if (service == null || segments.isEmpty()) return;
                correctTypo(r.substring(0, line));
                // Not made (a key came first): the next key asks again; this looks once more itself.
                main.postDelayed(() -> {
                    if (service != null && currentReading().equals(beatsFor) && beatsAgain++ < 2) askBeats();
                }, 300);
            });
        });
    }

    /** The sentence begins later, its first segments fixed by themselves, or kana were just put right. */
    private static void takeMarks() {
        String[] m = MozkeyBridge.takeMarks();
        String head = m[0];
        if (!head.isEmpty()) {
            typoMark = without(head, typoMark);
            typoChecked = without(head, typoChecked);
            beatsFor = without(head, beatsFor);
            String rest = without(head, longest);
            longest = rest == null ? "" : rest;
        }
        if (m.length < 4 || !showTypoMark || !currentReading().startsWith(m[3])) return;
        typoMark = new String[] {m[1], m[2], m[3]};
        main.removeCallbacksAndMessages(MARK_TOKEN);
        main.postAtTime(() -> {
            typoMark = null;
            showMark();
        }, MARK_TOKEN, SystemClock.uptimeMillis() + MARK_MS);
    }

    /** [reading] of the sentence without its first kana [head]; null when it did not begin so. */
    static String without(String head, String reading) {
        return reading == null || !reading.startsWith(head) ? null : reading.substring(head.length());
    }

    /** The kana colored, in the sentence without its first ones [head]; null when they are of these. */
    static String[] without(String head, String[] mark) {
        String upTo = mark == null ? null : without(head, mark[2]);
        if (upTo == null) return null;
        int start = Integer.parseInt(mark[0]) - head.codePointCount(0, head.length());
        return start < 0 ? null : new String[] {"" + start, mark[1], upTo};
    }

    private static void showMark() {
        if (segBand == null) return;
        String[] m = typoMark;
        if (m == null || !currentReading().startsWith(m[2])) {
            segBand.setMark(-1, 0);
        } else {
            segBand.setMark(Integer.parseInt(m[0]), Integer.parseInt(m[1]));
        }
    }

    /** [correction] (StockEngine.correct) is made in the open sentence. */
    private static void correctTypo(String correction) {
        MozkeyBridge.trace("strip typo correction " + correction);
        MozkeyBridge.requestSegments("T\t" + correction);
        // At the end, where the cursor is: a poke left over moves it nowhere.
        if (!SoftCommit.pokeEnd(service)) {
            MozkeyBridge.requestSegments("T");
            return;
        }
        main.postDelayed(SegmentStrip::refresh, 60);
        main.postDelayed(SegmentStrip::refresh, 250);
    }

    /** After a short pause in typing: the completion for the sentence's end (worker thread). */
    private static void scheduleComplete(int gen) {
        main.removeCallbacksAndMessages(COMPLETE_TOKEN);
        if (!completionOn || segments.isEmpty() || tempAscii || Tutorial.active()) return;
        for (String[] s : segments) if ("1".equals(s[2])) return;  // a segment is picked
        final String reading = currentReading();
        if (completion != null && completion[4].equals(reading)) return;
        main.postAtTime(() -> worker.execute(() -> {
            String r = MozkeyBridge.complete();
            if ("\u0018".equals(r)) return;  // a key came: the next refresh asks again
            main.post(() -> {
                if (gen != generation || !reading.equals(currentReading())) return;
                List<String[]> list = new ArrayList<>();
                for (String line : r.split("\n")) {
                    String[] f = line.split("\t", -1);
                    if (f.length >= 5 && f[4].equals(reading)) list.add(f);
                }
                completionList = list;
                completion = completionOn && !list.isEmpty() ? list.get(0) : null;
                if (completion != null) MozkeyBridge.trace("strip completion " + completion[3]);
                render();
            });
        }), COMPLETE_TOKEN, SystemClock.uptimeMillis() + COMPLETE_DELAY_MS);
    }

    /**
     * The completion as shown: {text, "1" when it replaces the end}. The rest of the word
     * when the end, as shown, is where the word starts; else the whole word (it changes what
     * is shown: 気まぐれお -> 気まぐれオレンジロード), after an arrow.
     */
    private static String[] completionShown() {
        if (completion == null || segments.isEmpty() || tempAscii) return null;
        int start;
        try { start = Integer.parseInt(completion[0]); } catch (NumberFormatException e) { return null; }
        if (start < 0 || start >= segments.size()) return null;
        StringBuilder shown = new StringBuilder();
        for (int i = start; i < segments.size(); i++) {
            if ("1".equals(segments.get(i)[2])) return null;
            shown.append(segments.get(i)[0]);
        }
        String value = completion[3];
        String end = shown.toString();
        if (value.equals(end)) return null;
        if (value.startsWith(end)) return new String[] {value.substring(end.length()), "0", null};
        // It replaces the end (気まぐれ -> きまぐれオレンジ☆ロード): the part of the word for
        // what is typed goes first, small (the head), then the rest as a plain completion.
        int split = untypedStart(value, completion[2].substring(Math.min(completion[2].length(), completion[1].length())));
        // The end in kanji (めぞん一刻: っこく is not in it): the head is found from the start.
        if (split <= 0) split = typedEnd(value, completion[1]);
        if (split <= 0) return new String[] {value, "1", null};
        return new String[] {value.substring(split), "1", value.substring(0, split)};
    }

    /**
     * Where in [value] the part for [untyped] (the reading not typed yet) starts: matched from
     * the end, kana for kana (katakana as hiragana), symbols (☆, ・) passed over. -1 when the
     * end of the word is not written in kana (東京 for とうきょう...).
     */
    static int untypedStart(String value, String untyped) {
        int[] want = untyped.codePoints().toArray();
        int j = want.length - 1;
        if (j < 0) return -1;
        int i = value.length();
        while (i > 0) {
            int cp = value.codePointBefore(i);
            int at = i - Character.charCount(cp);
            int h = (cp >= 0x30A1 && cp <= 0x30F6) ? cp - 0x60 : cp;
            if (h == want[j]) {
                if (--j < 0) return at;
            } else if (Character.isLetterOrDigit(cp)) {
                return -1;
            }
            i = at;
        }
        return -1;
    }

    /**
     * Where in [value] the part for [typed] (the reading typed so far) ends, matched from the
     * start kana for kana (katakana as hiragana): めぞんい in めぞん一刻 ends after 一, the
     * character whose reading is being typed. -1 when the start does not match.
     */
    static int typedEnd(String value, String typed) {
        int[] have = typed.codePoints().toArray();
        if (have.length == 0) return -1;
        int i = 0, j = 0;
        while (i < value.length()) {
            int cp = value.codePointAt(i);
            int h = (cp >= 0x30A1 && cp <= 0x30F6) ? cp - 0x60 : cp;
            if (h == have[j]) {
                i += Character.charCount(cp);
                if (++j == have.length) return i;
            } else if (j > 0 && Character.isLetter(cp) && !(h >= 0x3041 && h <= 0x309F)) {
                // A kanji (or Latin) character: the rest of what is typed is part of its reading.
                return i + Character.charCount(cp);
            } else {
                return -1;
            }
        }
        return -1;
    }

    /**
     * The completion was pressed long: Gboard's candidate bar lists every completion found
     * (the strip is raised off it); the one picked there is taken as a tap on it would be.
     */
    private static void onCompletionLongPressed() {
        if (typoOffer != null) return;
        if (service == null || completion == null || completionList.isEmpty() || segments.isEmpty()) return;
        StringBuilder spec = new StringBuilder();
        for (String[] c : completionList) spec.append(c[2]).append('\t').append(c[3]).append('\n');
        int offset = 0;
        for (int k = 0; k < segments.size() - 1; k++) offset += segments.get(k)[0].length();
        MozkeyBridge.trace("strip completion long press: " + completionList.size());
        if (!MozkeyBridge.requestCompletionList(spec.toString())) return;
        if (!SoftCommit.pokeCursor(service, offset)) {
            MozkeyBridge.requestCompletionList(null);
            return;
        }
        listRaised = true;
        listAskedAt = SystemClock.uptimeMillis();
        render();
        main.removeCallbacksAndMessages(LIST_TOKEN);
        main.postAtTime(SegmentStrip::watchCompletionList, LIST_TOKEN, SystemClock.uptimeMillis() + 150);
    }

    /** While the list is up: take the completion picked in it, or lower the strip when it is gone. */
    private static void watchCompletionList() {
        int pick = MozkeyBridge.takeCompletionPick();
        List<String[]> list = completionList;
        if (pick >= 0 && pick < list.size()) {
            listRaised = false;
            completion = list.get(pick);
            MozkeyBridge.trace("strip completion picked from the list " + completion[3]);
            onCompletionTapped();
            render();
            return;
        }
        // Not up yet: Gboard's move for the poke may still be on its way.
        if (MozkeyBridge.completionListShown() || SystemClock.uptimeMillis() - listAskedAt < 1000) {
            main.postAtTime(SegmentStrip::watchCompletionList, LIST_TOKEN, SystemClock.uptimeMillis() + 150);
            return;
        }
        listRaised = false;
        render();
    }

    /** The completion was tapped: type the rest of its reading and set the end to it. */
    private static void onCompletionTapped() {
        if (typoOffer != null) {
            String[] o = typoOffer;
            typoOffer = null;
            if (service == null || !o[4].equals(currentReading())) return;
            correctTypo(o[0] + "\t" + o[1] + (o[3].isEmpty() ? "" : "\t" + o[3]));
            return;
        }
        String[] c = completion;
        if (c == null || service == null || !c[4].equals(currentReading())) return;
        int start;
        try { start = Integer.parseInt(c[0]); } catch (NumberFormatException e) { return; }
        if (start < 0 || start > segments.size() || !c[2].startsWith(c[1])) return;
        StringBuilder spec = new StringBuilder();
        spec.append("C\t").append(c[2].substring(c[1].length())).append('\t').append(c[4]).append('\n');
        for (int i = 0; i < start; i++) {
            String[] seg = segments.get(i);
            if (chosen.contains(i)) spec.append("K\t").append(seg[1]).append('\t').append(seg[0]).append('\n');
            else spec.append("A\t").append(seg[1]).append('\n');
        }
        spec.append("K\t").append(c[2]).append('\t').append(c[3]).append('\n');
        completion = null;
        onSegmentsChosen(spec.toString(), 0, "strip completion taken " + c[3]);
    }

    private static void analyze(int gen) {
        if (segments.isEmpty()) return;
        String readings = readingsOf(segments);
        if (readings.equals(analyzedReadings)) return;
        worker.execute(() -> {
            String result = MozkeyBridge.analyze();
            // Cancelled mid-flight by a new keystroke: do not record analyzedReadings as unanalyzable.
            if ("\u0018".equals(result)) return;
            main.post(() -> {
                if (gen != generation) return;
                List<Integer> g = new ArrayList<>();
                List<String[]> segs = new ArrayList<>();
                for (String line : result.split("\n")) {
                    if (line.isEmpty()) continue;
                    String[] f = line.split("\t", -1);
                    if (f.length < 3) continue;
                    segs.add(new String[] {f[0], f[1], "0"});
                    int gap;
                    try { gap = Integer.parseInt(f[2]); } catch (NumberFormatException e) { gap = Integer.MAX_VALUE; }
                    g.add(gap);
                }
                // When the sentence is not analyzable, remember it anyway: no retry for it.
                analyzedReadings = readings;
                gaps = !segs.isEmpty() && readingsOf(segs).equals(readings) ? g : new ArrayList<>();
                render();
            });
        });
    }

    private static boolean analyzed() {
        return analyzedReadings != null && analyzedReadings.equals(readingsOf(segments))
            && gaps.size() == segments.size();
    }

    private static boolean isLow(int i) {
        return analyzed() && !chosen.contains(i) && gaps.get(i) < LOW_GAP;
    }

    private static int lastTapIndex = -1;
    private static long lastTapAt;
    private static final long DOUBLE_TAP_MS = 350;

    /** requestCursorEnd's index for "close the selection, cursor back where it was" (mozcjni.cc). */
    private static final int CURSOR_BACK = 1 << 20;

    /**
     * Focus segment [i] in Gboard, which then lists its candidates in its own bar. A tap on the
     * segment that is selected (or a second tap soon after) closes the selection instead, the
     * cursor going back where it was before.
     */
    private static void onSegmentTapped(int i) {
        if (service == null || i < 0 || i >= segments.size()) return;
        int offset = 0;
        for (int k = 0; k < i; k++) offset += segments.get(k)[0].length();
        long now = android.os.SystemClock.uptimeMillis();
        boolean twice = (i == lastTapIndex && now - lastTapAt < DOUBLE_TAP_MS)
            || "1".equals(segments.get(i)[2]);
        MozkeyBridge.trace("strip tap segment " + i + (twice ? " (close)" : "") + " offset " + offset);
        lastTapIndex = twice ? -1 : i;
        lastTapAt = now;
        if (twice) {
            MozkeyBridge.requestFocus(-1);
            MozkeyBridge.requestCursorEnd(CURSOR_BACK);
            if (!SoftCommit.pokeCursor(service, offset)) MozkeyBridge.requestCursorEnd(-1);
            return;
        }
        MozkeyBridge.requestFocus(i);
        if (!SoftCommit.pokeCursor(service, offset)) MozkeyBridge.requestFocus(-1);
    }

    // Gboard's own settings: "Vibrate on keypress" and its strength (ms; system default if unset).
    private static final String GBOARD_VIBRATE = "enable_vibrate_on_keypress";
    private static final String GBOARD_VIBRATION_MS = "vibration_duration";
    private static String lastHapticPrefs = "";

    /** The vibration of a key press, as Gboard's settings ask, for the strip's own buttons. */
    static void keyHaptic(View v) {
        try {
            Context ctx = v.getContext();
            String name = ctx.getPackageName() + "_preferences";
            java.util.Map<String, ?> de = ctx.createDeviceProtectedStorageContext()
                .getSharedPreferences(name, Context.MODE_PRIVATE).getAll();
            java.util.Map<String, ?> ce = ctx.getSharedPreferences(name, Context.MODE_PRIVATE).getAll();
            Object on = de.containsKey(GBOARD_VIBRATE) ? de.get(GBOARD_VIBRATE) : ce.get(GBOARD_VIBRATE);
            Object ms = de.containsKey(GBOARD_VIBRATION_MS) ? de.get(GBOARD_VIBRATION_MS) : ce.get(GBOARD_VIBRATION_MS);
            StringBuilder seen = new StringBuilder("on=" + on + " ms=" + ms + " keys=");
            for (java.util.Map<String, ?> m : java.util.Arrays.asList(de, ce)) {
                for (java.util.Map.Entry<String, ?> e : m.entrySet()) {
                    String k = e.getKey().toLowerCase(java.util.Locale.ROOT);
                    if (k.contains("vibrat") || k.contains("haptic")) seen.append(e.getKey()).append('=').append(e.getValue()).append(',');
                }
            }
            if (!seen.toString().equals(lastHapticPrefs)) {
                lastHapticPrefs = seen.toString();
                MozkeyBridge.trace("strip haptic prefs " + lastHapticPrefs);
            }
            if (on != null && "false".equals(on.toString())) return;
            int d = -1;
            if (ms != null) {
                try { d = (int) Float.parseFloat(ms.toString()); } catch (NumberFormatException ignored) {}
            }
            if (d > 0) {
                android.os.Vibrator vib = (android.os.Vibrator) ctx.getSystemService(Context.VIBRATOR_SERVICE);
                if (vib != null && vib.hasVibrator()) {
                    vib.vibrate(android.os.VibrationEffect.createOneShot(d, android.os.VibrationEffect.DEFAULT_AMPLITUDE));
                    return;
                }
            }
            v.performHapticFeedback(android.view.HapticFeedbackConstants.KEYBOARD_TAP,
                android.view.HapticFeedbackConstants.FLAG_IGNORE_GLOBAL_SETTING);
        } catch (Throwable t) {
            Log.w(TAG, "strip haptic", t);
        }
    }

    /** "あ": leave Shift-English and go on with the same sentence in Japanese. */
    private static void onKanaTapped() {
        if (service == null) return;
        MozkeyBridge.trace("strip tap kana");
        MozkeyBridge.requestHiragana(true);
        if (!SoftCommit.pokeCursor(service, 0)) {
            MozkeyBridge.requestHiragana(false);
            return;
        }
        main.post(SegmentStrip::refresh);
    }

    /** "✓": fix the sentence as it is, without a new line. */
    private static void onCommitTapped() {
        if (service == null) return;
        MozkeyBridge.trace("strip tap commit");
        MozkeyBridge.requestSubmit(true);
        if (!SoftCommit.pokeCursor(service, 0)) MozkeyBridge.requestSubmit(false);
    }

    /** The button tapped with a segment selected: a word is registered from it. */
    private static boolean registerSelected() {
        if (service == null || !WordOffer.canRegister()) return false;
        for (int i = 0; i < segments.size(); i++) {
            if ("1".equals(segments.get(i)[2])) {
                WordOffer.registerFrom(i, segments.get(i));
                return true;
            }
        }
        return false;
    }

    /**
     * A long-press slot typed at the end of the open sentence as a fixed segment of its own
     * (mozcjni.cc reads the "I" line; \u0001 stands for the reading the text gets). False when
     * the strip has no sentence to build the request from.
     */
    static boolean insertFixed(String text, boolean pair) {
        if (service == null || segments.isEmpty() || listRaised) return false;
        StringBuilder spec = new StringBuilder();
        // "P": a bracket pair, the cursor between its brackets (mozcjni.cc InsertAsPair)
        spec.append("I\t").append(text).append('\t').append(currentReading())
            .append(pair ? "\tP" : "").append('\n');
        for (int i = 0; i < segments.size(); i++) {
            String[] seg = segments.get(i);
            if (chosen.contains(i)) spec.append("K\t").append(seg[1]).append('\t').append(seg[0]).append('\n');
            else spec.append("A\t").append(seg[1]).append('\n');
        }
        spec.append("K\t\u0001\t").append(text).append('\n');
        completion = null;
        onSegmentsChosen(spec.toString(), 0, "strip long-press insert");
        return true;
    }

    /** A boundary was tapped or dragged (or undone) in the strip: segment the sentence so. */
    private static void onSegmentsChosen(String spec, int offset, String trace) {
        if (service == null) return;
        MozkeyBridge.trace(trace);
        MozkeyBridge.requestSegments(spec);
        if (!SoftCommit.pokeCursor(service, offset)) {
            MozkeyBridge.requestSegments(null);
            if (segBand != null) segBand.answered();
            return;
        }
        // The text may come out the same (only the boundaries moved): Gboard then sends no
        // update, so read the engine's segments again here.
        main.postDelayed(SegmentStrip::readSegments, 60);
        main.postDelayed(SegmentStrip::readSegments, 250);
    }

    private static void readSegments() {
        final boolean taken = MozkeyBridge.pokeState() == 0;
        refresh();
        if (taken && segBand != null) segBand.answered();
    }

    static List<String[]> parseSegments(String s) {
        List<String[]> out = new ArrayList<>();
        for (String line : s.split("\n")) {
            if (line.isEmpty()) continue;
            String[] f = line.split("\t", -1);
            if (f.length >= 2) out.add(new String[] {f[0], f[1], f.length >= 3 ? f[2] : "0"});
        }
        return out;
    }

    /** The open sentence's reading, as the strip last showed it (main thread). */
    static String currentReading() {
        StringBuilder b = new StringBuilder();
        for (String[] s : segments) b.append(s[1]);
        return b.toString();
    }

    private static String readingsOf(List<String[]> segs) {
        StringBuilder b = new StringBuilder();
        for (String[] s : segs) b.append(s[1]).append('|');
        return b.toString();
    }

    // ------------------------------------------------------------------ views

    private static boolean dark(Context ctx) {
        return (ctx.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
            == Configuration.UI_MODE_NIGHT_YES;
    }

    private static int dp(Context ctx, float v) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, ctx.getResources().getDisplayMetrics()));
    }

    // ------------------------------------------------------------------ colors

    /** Reads the keyboard's colors again after [delayMs], off the typing path. */
    private static void scheduleSample(long delayMs) {
        main.removeCallbacksAndMessages(SAMPLE_TOKEN);
        main.postAtTime(() -> {
            int[] c = sampleKeyboard();
            if (c == null) return;
            int corner = c.length > 2 ? c[2] : 0;
            boolean cornerChanged = corner != topCornerPx;
            boolean changed = keyboardColors == null || c[0] != keyboardColors[0]
                || c[1] != keyboardColors[1] || cornerChanged;
            keyboardColors = c;
            topCornerPx = corner;
            if (changed) {
                MozkeyBridge.trace(String.format("strip colors bg=%08x key=%08x corner=%d", c[0], c[1], corner));
                render();
                if (cornerChanged && wrapper != null) wrapper.requestLayout();
            }
        }, SAMPLE_TOKEN, SystemClock.uptimeMillis() + delayMs);
    }

    /**
     * The keyboard's colors, read off a quarter-size drawing of Gboard's view: the background
     * is the commonest color of the header row (the strip lies over it), the key color the
     * commonest other color below it. Works for any theme, Material You and pictures included.
     */
    private static int[] sampleKeyboard() {
        // Floating: the keys may lie outside Gboard's view; draw the whole window (it starts
        // where the wrapper does).
        View v = sampleX0 >= 0 && floatHost != null ? floatHost : gboardView;
        if (v == null || keyboardTopInView < 0 || !v.isAttachedToWindow()) return null;
        int w = v.getWidth(), h = v.getHeight();
        if (w <= 0 || h <= keyboardTopInView) return null;
        if (GlassLayer.active()) {  // Gboard's view has no colours of its own then
            int[] p = Glass.palette();
            Context ctx = v.getContext();
            return new int[] {p[0], p[1], sampleX0 >= 0 ? 0
                : detectOutlineCorner(v, keyboardTopInView, dp(ctx, 4), dp(ctx, 36), dp(ctx, 24))};
        }
        final float s = 0.25f;
        int bw = Math.max(1, Math.round(w * s)), bh = Math.max(1, Math.round(h * s));
        Bitmap b = null;
        try {
            b = Bitmap.createBitmap(bw, bh, Bitmap.Config.ARGB_8888);
            Canvas c = new Canvas(b);
            c.scale(s, s);
            v.draw(c);
            Context ctx = v.getContext();
            int top = Math.round(keyboardTopInView * s);
            int header = Math.round((headerHeight > 0 ? Math.min(headerHeight, dp(ctx, 72)) : dp(ctx, 44)) * s);
            int x0 = sampleX0 >= 0 ? Math.round(sampleX0 * s) : 0;
            int x1 = sampleX0 >= 0 ? Math.min(bw, Math.round(sampleX1 * s)) : bw;
            int bottom = sampleX0 >= 0 ? Math.min(bh, top + Math.round(dp(ctx, 260) * s)) : bh;
            int bg = commonest(b, top + 1, Math.min(bh, top + header - 1), 0, false, x0, x1);
            if (bg == 0) return null;
            int key = commonest(b, Math.min(bh, top + header + 1), bottom, bg, true, x0, x1);
            int corner = 0;
            if (sampleX0 < 0) {
                corner = detectOutlineCorner(v, keyboardTopInView, dp(ctx, 4), dp(ctx, 36), dp(ctx, 24));
                if (corner == 0) {
                    corner = measureTopCorner(b, top, bh, bw, s, dp(ctx, 8), dp(ctx, 36));
                }
            }
            return new int[] {bg, key, corner};
        } catch (Throwable t) {
            Log.w(TAG, "keyboard colors", t);
            return null;
        } finally {
            if (b != null) b.recycle();
        }
    }

    /**
     * Reads the top-corner radius from Gboard's hardware ViewOutlineProvider (software View.draw
     * ignores clipToOutline). Falls back to drawable corner radii or [fallbackPx] for path outlines.
     */
    private static int detectOutlineCorner(View root, int kbTopInRoot, int minPx, int maxPx, int fallbackPx) {
        if (root == null || root.getWidth() <= 0) return 0;
        int minW = root.getWidth() * 9 / 10;
        int tol = minPx * 4;
        int[] rootLoc = new int[2];
        int[] vLoc = new int[2];
        root.getLocationInWindow(rootLoc);
        android.graphics.Outline outline = new android.graphics.Outline();
        java.util.ArrayDeque<View> todo = new java.util.ArrayDeque<>();
        todo.add(root);
        int best = 0;
        boolean pathClipped = false;
        while (!todo.isEmpty()) {
            View cur = todo.poll();
            if (cur == null || cur.getVisibility() != View.VISIBLE) continue;
            if (cur.getWidth() >= minW && cur.getHeight() > 0) {
                cur.getLocationInWindow(vLoc);
                int relTop = vLoc[1] - rootLoc[1];
                if (relTop <= kbTopInRoot + tol && relTop + cur.getHeight() > kbTopInRoot + minPx) {
                    if (cur.getClipToOutline() && cur.getOutlineProvider() != null) {
                        try {
                            outline.setEmpty();
                            cur.getOutlineProvider().getOutline(cur, outline);
                            float r = outline.getRadius();
                            if (r >= minPx) {
                                int px = Math.min(maxPx, Math.round(r));
                                if (px > best) best = px;
                            } else if (!outline.isEmpty()) {
                                pathClipped = true;
                            }
                        } catch (Throwable ignored) {}
                    }
                    android.graphics.drawable.Drawable d = cur.getBackground();
                    if (d instanceof GradientDrawable) {
                        GradientDrawable gd = (GradientDrawable) d;
                        float r = gd.getCornerRadius();
                        if (r < minPx) {
                            float[] radii = gd.getCornerRadii();
                            if (radii != null && radii.length >= 4) {
                                r = Math.min(radii[0], radii[2]);
                            }
                        }
                        if (r >= minPx) {
                            int px = Math.min(maxPx, Math.round(r));
                            if (px > best) best = px;
                        }
                    }
                }
            }
            if (cur instanceof ViewGroup) {
                ViewGroup g = (ViewGroup) cur;
                for (int i = 0; i < g.getChildCount(); i++) todo.add(g.getChildAt(i));
            }
        }
        if (best > 0) return best;
        return pathClipped ? fallbackPx : 0;
    }

    /** Measures symmetric transparent rounded top corners on Gboard's drawn bitmap, or 0 if flat. */
    private static int measureTopCorner(Bitmap b, int top, int bh, int bw, float s, int minPx, int maxPx) {
        if (bw < 16 || bh <= 0) return 0;
        int y = -1;
        int yEnd = Math.min(bh - 1, Math.max(0, top) + 4);
        for (int r = Math.max(0, top); r <= yEnd; r++) {
            if ((b.getPixel(bw / 2, r) >>> 24) >= 0xF0) {
                y = r;
                break;
            }
        }
        if (y < 0) return 0;
        int maxScan = Math.min(bw / 4, Math.max(1, Math.round(maxPx * s)));
        int left = 0;
        while (left < maxScan && (b.getPixel(left, y) >>> 24) < 0x80) left++;
        int right = 0;
        while (right < maxScan && (b.getPixel(bw - 1 - right, y) >>> 24) < 0x80) right++;
        int hGap = Math.min(left, right);
        if (hGap <= 0) return 0;
        int maxVScan = Math.min(bh - y, maxScan);
        int vLeft = 0;
        while (vLeft < maxVScan && (b.getPixel(0, y + vLeft) >>> 24) < 0xE0) vLeft++;
        int vRight = 0;
        while (vRight < maxVScan && (b.getPixel(bw - 1, y + vRight) >>> 24) < 0xE0) vRight++;
        int vGap = Math.min(vLeft, vRight);
        int px = Math.min(maxPx, Math.round(Math.max(hGap, vGap) / s));
        return px >= minPx ? px : 0;
    }

    /** The commonest opaque color in rows [y0, y1); [exclude]: skip colors close to [other]. */
    private static int commonest(Bitmap b, int y0, int y1, int other, boolean exclude, int x0, int x1) {
        java.util.HashMap<Integer, int[]> count = new java.util.HashMap<>();
        int best = 0, bestN = 0;
        for (int y = Math.max(0, y0); y < y1; y++) {
            for (int x = Math.max(0, x0); x < Math.min(x1, b.getWidth()); x += 2) {
                int p = b.getPixel(x, y);
                if ((p >>> 24) < 0xF0) continue;
                if (exclude && distance(p, other) < 20) continue;
                int[] n = count.computeIfAbsent(p & 0xFFF8F8F8, k -> new int[1]);
                if (++n[0] > bestN) {
                    bestN = n[0];
                    best = p | 0xFF000000;
                }
            }
        }
        return best;
    }

    private static int distance(int a, int b) {
        return Math.abs(((a >> 16) & 0xFF) - ((b >> 16) & 0xFF)) + Math.abs(((a >> 8) & 0xFF) - ((b >> 8) & 0xFF))
            + Math.abs((a & 0xFF) - (b & 0xFF));
    }

    private static double luminance(int c) {
        return (0.2126 * ((c >> 16) & 0xFF) + 0.7152 * ((c >> 8) & 0xFF) + 0.0722 * (c & 0xFF)) / 255.0;
    }

    /** [a] moved toward [b] by [t] (0..1). */
    private static int mix(int a, int b, float t) {
        int r = Math.round(((a >> 16) & 0xFF) * (1 - t) + ((b >> 16) & 0xFF) * t);
        int g = Math.round(((a >> 8) & 0xFF) * (1 - t) + ((b >> 8) & 0xFF) * t);
        int bl = Math.round((a & 0xFF) * (1 - t) + (b & 0xFF) * t);
        return 0xFF000000 | (r << 16) | (g << 8) | bl;
    }

    /** The Science themes' own accents (background, key -> accent), as designed. */
    private static final int[][] THEME_ACCENTS = {
        {0xFF1C3177, 0xFF2E4488, 0xFFF7BB25},  // Science
        {0xFFF2F4F9, 0xFFFFFFFF, 0xFF1C3177},  // Science Light
        {0xFFFFFFFF, 0xFFE9EDF6, 0xFFF2A900},  // Science Paper
        {0xFF0D1838, 0xFF1B2A57, 0xFF7F96C2},  // Science Midnight
        {0xFF070B18, 0xFF151D36, 0xFFF7BB25},  // Science Ink
    };

    /** The keyboard's own colors are known (read off it, outside Panta's own screens). */
    static boolean sampled() {
        return keyboardColors != null;
    }

    /** For the glide's drawing: the strip's palette, Gboard's top in the wrapper, its header row. */
    static int[] colors(Context ctx) {
        return palette(ctx);
    }

    static int mixColor(int a, int b, float t) {
        return mix(a, b, t);
    }

    static double luminanceOf(int c) {
        return luminance(c);
    }

    static void toHsl(int c, float[] out) {
        rgbToHsl(c, out);
    }

    static int fromHsl(float h, float s, float l) {
        return hslToColor(h, s, l);
    }

    static void runOffMain(Runnable r) {
        worker.execute(r);
    }

    static int keyboardTop() {
        return floating() ? -1 : keyboardTopInView;
    }

    /**
     * Gboard's floating keyboard is shown. Not the same as keyboardTop() < 0: the place of a docked
     * one is not known either until it was opened outside Panta's own screens once.
     */
    static boolean floating() {
        return floatingWidth != 0 || floatHost != null;
    }

    static int header() {
        return headerHeight;
    }

    /** The strip's colors: {background, chip, text, unsure chip, unsure text, accent}. */
    private static int[] palette(Context ctx) {
        int[] k = keyboardColors;
        if (k == null) {  // not read yet: neutral colors for the system theme
            return dark(ctx)
                ? new int[] {0xFF1B1C21, 0xFF2D2F36, 0xFFE3E3E8, 0xFF5C4718, 0xFFFFD98A, 0xFFA8C7FA, 0xFF1B1C21}
                : new int[] {0xFFEEF0F4, 0xFFFFFFFF, 0xFF1F1F23, 0xFFFFE3A3, 0xFF5A4100, 0xFF0B57D0, 0xFFFFFFFF};
        }
        int bg = k[0];
        boolean dk = luminance(bg) < 0.5;
        // Keys the same as the background (borderless themes): chips a step off it.
        int chip = k[1] != 0 && distance(k[1], bg) >= 12 ? k[1] : mix(bg, dk ? 0xFFFFFFFF : 0xFF000000, dk ? 0.10f : 0.06f);
        int text = dk ? mix(0xFFFFFFFF, bg, 0.06f) : mix(0xFF000000, bg, 0.12f);
        int accent = 0;
        for (int[] t : THEME_ACCENTS) {
            if (distance(t[0], bg) < 12 && distance(t[1], chip) < 12) accent = t[2];
        }
        if (accent == 0) {
            float[] hsl = new float[3];
            rgbToHsl(bg, hsl);
            accent = hsl[1] >= 0.12f
                ? hslToColor(hsl[0], dk ? 0.70f : 0.75f, dk ? 0.78f : 0.38f)
                : (dk ? 0xFFA8C7FA : 0xFF0B57D0);
        }
        int lowBg = dk ? mix(chip, 0xFFF7BB25, 0.32f) : mix(chip, 0xFFFFC94D, 0.45f);
        int lowText = dk ? 0xFFFFDC8F : 0xFF5A4100;
        int onAccent = bg;
        if (GlassLayer.active()) {
            int ink = Glass.ink();
            return new int[] {bg, chip, ink, lowBg, ink, Glass.accent(), ink};
        }
        // Gboard's own long-press popup colours, once read: its highlight is the accent
        int[] g = PopupColors.cachedFor(bg, chip);
        if (g != null) {
            accent = g[1];
            onAccent = g[3];
        }
        return new int[] {bg, chip, text, lowBg, lowText, accent, onAccent};
    }

    private static void rgbToHsl(int c, float[] out) {
        float r = ((c >> 16) & 0xFF) / 255f, g = ((c >> 8) & 0xFF) / 255f, b = (c & 0xFF) / 255f;
        float max = Math.max(r, Math.max(g, b)), min = Math.min(r, Math.min(g, b)), d = max - min;
        float l = (max + min) / 2f, h, s;
        if (d == 0) {
            h = s = 0f;
        } else {
            if (max == r) h = ((g - b) / d) % 6f;
            else if (max == g) h = (b - r) / d + 2f;
            else h = (r - g) / d + 4f;
            s = d / (1f - Math.abs(2f * l - 1f));
        }
        h = (h * 60f) % 360f;
        if (h < 0) h += 360f;
        out[0] = h;
        out[1] = Math.max(0f, Math.min(1f, s));
        out[2] = l;
    }

    private static int hslToColor(float h, float s, float l) {
        float c = (1f - Math.abs(2 * l - 1f)) * s, m = l - 0.5f * c, x = c * (1f - Math.abs((h / 60f % 2f) - 1f));
        int hi = (int) h / 60;
        float r, g, b;
        switch (hi) {
            case 0: r = c; g = x; b = 0; break;
            case 1: r = x; g = c; b = 0; break;
            case 2: r = 0; g = c; b = x; break;
            case 3: r = 0; g = x; b = c; break;
            case 4: r = x; g = 0; b = c; break;
            default: r = c; g = 0; b = x; break;
        }
        return 0xFF000000 | (Math.round((r + m) * 255) << 16) | (Math.round((g + m) * 255) << 8) | Math.round((b + m) * 255);
    }

    // ------------------------------------------------------------------ build

    private static void build(Context ctx) {
        chipHeight = dp(ctx, 48);
        stripHeight = chipHeight + dp(ctx, 8);  // room for ruby above the segments
        lines = 1;
        coverHeight = 0;
        loadSettings(ctx);
        raised = !hideCandidates;
        raise = raised ? 1f : 0f;
        wrapper = new Glide.Frame(ctx);
        band = new View(ctx);
        band.setVisibility(View.GONE);
        wrapper.setClipChildren(false);
        strip = new LinearLayout(ctx);
        strip.setOrientation(LinearLayout.HORIZONTAL);
        strip.setGravity(Gravity.CENTER_VERTICAL);
        strip.setPadding(dp(ctx, 6), 0, dp(ctx, 6), 0);
        strip.setVisibility(View.INVISIBLE);
        segScroll = new HorizontalScrollView(ctx);
        segScroll.setHorizontalScrollBarEnabled(false);
        segRow = new LinearLayout(ctx);
        segRow.setGravity(Gravity.CENTER_VERTICAL);
        // As tall as the strip, so the chips sit in its middle (equal space above and below).
        segScroll.addView(segRow, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.MATCH_PARENT));
        // The shadows of the segments and of the check button go a little beyond them. So the views
        // around them reach into the strip's own padding, and pad themselves by as much: nothing moves.
        int room = dp(ctx, SHADOW_DP);
        strip.setClipToPadding(false);
        segRow.setClipChildren(false);
        segScroll.setClipChildren(false);
        segScroll.setClipToPadding(false);
        segScroll.setPadding(room, 0, 0, 0);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
        slp.leftMargin = -room;
        strip.addView(segScroll, slp);
        flowScroll = new android.widget.ScrollView(ctx);
        flowScroll.setVerticalScrollBarEnabled(false);
        flowScroll.setPadding(room, dp(ctx, 4), room, dp(ctx, 4));
        flowScroll.setClipChildren(false);
        flowScroll.setClipToPadding(false);
        segBand = new SegmentBand(ctx, new SegmentBand.Host() {
            @Override
            public void tapSegment(int index) {
                onSegmentTapped(index);
            }

            @Override
            public void sendSegments(String spec, int offset, String trace) {
                onSegmentsChosen(spec, offset, trace);
            }

            @Override
            public void bandResized() {
                if (flowScroll != null) flowScroll.requestLayout();
            }

            @Override
            public void tapGhost() {
                onCompletionTapped();
            }

            @Override
            public void longPressGhost() {
                onCompletionLongPressed();
            }
        });
        LinearLayout.LayoutParams flp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
        flp.leftMargin = -room;
        flp.rightMargin = -room;
        strip.addView(flowScroll, flp);
        kanaButton = new CheckButton(ctx);
        kanaButton.setOnClickListener(x -> {
            keyHaptic(x);
            if (tempAscii) onKanaTapped();
            else if (!registerSelected()) onCommitTapped();
        });
        rightColumn = new LinearLayout(ctx);
        rightColumn.setOrientation(LinearLayout.VERTICAL);
        rightColumn.setGravity(Gravity.CENTER);
        rightColumn.addView(kanaButton);
        plusView = new PlusView(ctx);
        plusView.setVisibility(View.GONE);
        plusView.setContentDescription("区切りを足す");
        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(dp(ctx, 48), dp(ctx, 40));
        plp.topMargin = dp(ctx, 6);
        rightColumn.addView(plusView, plp);
        rightColumn.setClipChildren(false);
        rightColumn.setClipToPadding(false);
        rightColumn.setPadding(room, 0, room, 0);
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.MATCH_PARENT);
        clp.rightMargin = -room;
        strip.addView(rightColumn, clp);
        offerView = WordOffer.view(ctx);
        offerView.setVisibility(View.GONE);
        strip.addView(offerView, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        noticeView = new TutorialNotice(ctx);
        noticeView.setVisibility(View.GONE);
        strip.addView(noticeView, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
    }

    /** Reads the strip's settings (see {@link Settings}). */
    private static void loadSettings(Context ctx) {
        hideCandidates = Settings.bool(ctx, Settings.STRIP_HIDE_CANDIDATES, true);
        autoShowUserDict = Settings.bool(ctx, Settings.STRIP_AUTO_SHOW_USER_DICT, true);
        gboardCandidates = Settings.bool(ctx, Settings.GBOARD_CANDIDATES, false);
        MozkeyBridge.rowState(hideCandidates, autoShowUserDict);
        StockEngine.startForCandidates(ctx);
        showTypoMark = Settings.bool(ctx, Settings.TYPO_MARK, true);
        completionOn = Settings.bool(ctx, Settings.STRIP_COMPLETION, true);
        if (!completionOn) {
            completion = null;
            main.removeCallbacksAndMessages(COMPLETE_TOKEN);
        }
        maxLines = Math.max(1, Math.min(4, Settings.integer(ctx, Settings.STRIP_MAX_LINES, 2)));
        dragLines = Math.max(1, Math.min(6, Settings.integer(ctx, Settings.STRIP_DRAG_LINES, 3)));
    }

    /** A setting changed (any thread): the strip follows at once. */
    static void onSettingsChanged() {
        main.post(() -> {
            if (strip == null) return;
            loadSettings(strip.getContext());
            if (!hideCandidates) setRaised(true);
            render();
            if (wrapper != null) wrapper.requestLayout();
        });
    }

    private static final Object LINES_TOKEN = new Object();
    private static final int FEWER_LINES_MS = 1500;
    private static int linesReading = -1;  // the reading's length when the strip's lines were last needed
    private static int linesWidth;
    private static long shorterSince;

    /**
     * The strip's lines for a sentence that needs [want]. More come at once, but near a line's end
     * a letter or a completion takes one and the next key gives it back, and the app moves with the
     * strip each time (fixInsets): while typing goes on the lines stay. They go when the sentence
     * got shorter, after a moment.
     */
    private static int steadyLines(int want, int width) {
        main.removeCallbacksAndMessages(LINES_TOKEN);
        int reading = 0;
        for (String[] s : segments) reading += s[1].length();
        boolean fresh = linesReading < 0 || width != linesWidth;
        linesWidth = width;
        if (reading == 0) {
            linesReading = -1;
            shorterSince = 0;
            return want;
        }
        if (fresh || want >= lines || lines > maxLines) {
            linesReading = reading;
            shorterSince = 0;
            return want;
        }
        if (reading >= linesReading) {
            shorterSince = 0;
            return lines;
        }
        long now = android.os.SystemClock.uptimeMillis();
        if (shorterSince == 0) shorterSince = now;
        if (segBand.dragging()) shorterSince = now;  // not under the finger
        if (now - shorterSince >= FEWER_LINES_MS) {
            linesReading = reading;
            shorterSince = 0;
            return want;
        }
        main.postAtTime(SegmentStrip::render, LINES_TOKEN, shorterSince + FEWER_LINES_MS);
        return lines;
    }

    /**
     * Several lines when the sentence needs them, up to the setting; one line when it fits.
     * Lines beyond that scroll, keeping the picked segment (or the end, where typing goes) in view.
     */
    private static void fitLines(Context ctx, boolean multi, int focused) {
        boolean detached = isDetachedCard();
        int want = !multi && maxLines > 1 && offering() && WordOffer.editing() ? 2 : 1;
        if (multi && wrapper != null && wrapper.getWidth() > 0) {
            int sideMargin = detached ? dp(ctx, CARD_SIDE_DP) * 2 : 0;
            int avail = (floatingWidth > 0 ? floatingWidth : wrapper.getWidth() - sideMargin)
                - strip.getPaddingLeft() - strip.getPaddingRight() - dp(ctx, 48 + 6);
            want = steadyLines(Math.min(maxLines, segBand.countLines(avail)), avail);
        } else {
            linesReading = -1;
        }
        int margin;
        if (detached) {
            margin = dp(ctx, 12);  // symmetric 6dp top & bottom inside detached card
        } else if (expressiveRounded() && want == 1 && hideCandidates && !raised
                && coverHeight > 0 && coverHeight <= dp(ctx, 72)) {
            // Fit lowered 1-line strip cleanly into Gboard's rounded header row so it never overhangs.
            margin = Math.max(dp(ctx, 4), coverHeight - chipHeight);
        } else {
            margin = maxLines == 1 && chipHeight < dp(ctx, 48) ? dp(ctx, 4) : dp(ctx, 8);
        }
        int height = margin + want * chipHeight + (want - 1) * dp(ctx, 4);
        float density = ctx.getResources().getDisplayMetrics().density;
        segBand.setRoom(Math.min(SHADOW_DP, margin / 2f / density));
        buttonRoom = Math.min(SHADOW_DP, (height / density - 36) / 2);
        if (want != lines || height != stripHeight) {
            lines = want;
            stripHeight = height;
            ViewGroup.LayoutParams lp = strip.getLayoutParams();
            if (lp != null) {
                lp.height = height;
                strip.requestLayout();
            }
            if (wrapper != null) wrapper.requestLayout();  // insets follow the new height
        }
        if (multi && !segBand.dragging()) {
            final int target = focused >= 0 ? focused : segments.size() - 1;
            flowScroll.post(() -> {
                int top = segBand.lineTop(target);
                if (top < 0) return;
                int y = top - (flowScroll.getHeight() - chipHeight) / 2;
                flowScroll.smoothScrollTo(0, Math.max(0, y));
            });
        }
    }

    private static void applyCardStyle(Context ctx, int bg) {
        boolean detached = isDetachedCard();
        ViewGroup.LayoutParams rawLp = strip.getLayoutParams();
        if (rawLp instanceof FrameLayout.LayoutParams) {
            FrameLayout.LayoutParams flp = (FrameLayout.LayoutParams) rawLp;
            int side = detached ? dp(ctx, CARD_SIDE_DP) : 0;
            if (flp.leftMargin != side || flp.rightMargin != side) {
                flp.leftMargin = side;
                flp.rightMargin = side;
                strip.setLayoutParams(flp);
            }
        }
        if (floatingWidth > 0) {
            // Over a floating keyboard: a card of its own, rounded like it.
            GradientDrawable card = new GradientDrawable();
            card.setColor(bg);
            card.setCornerRadius(dp(ctx, FLOAT_RADIUS_DP));
            strip.setBackground(card);
            strip.setClipToOutline(true);
            strip.setElevation(0f);
            strip.setPadding(dp(ctx, 6), 0, dp(ctx, 6), 0);
            if (segBand != null) segBand.setCornerRadius(dp(ctx, 14));
        } else if (detached) {
            // Option C: independent floating card detached 6dp above Gboard's rounded top corners.
            GradientDrawable card = new GradientDrawable();
            card.setColor(bg);
            card.setCornerRadius(dp(ctx, CARD_RADIUS_DP));
            strip.setBackground(card);
            strip.setClipToOutline(true);
            strip.setElevation(dp(ctx, CARD_ELEVATION_DP));
            int pad = dp(ctx, 6);
            strip.setPadding(pad, 0, pad, 0);
            if (segBand != null) segBand.setCornerRadius(dp(ctx, CARD_RADIUS_DP - 6));
        } else if (topCornerPx > 0) {
            // Lowered flush over Gboard's Expressive header: match Gboard's exact top corner radius.
            GradientDrawable topBg = new GradientDrawable();
            topBg.setColor(bg);
            topBg.setCornerRadii(new float[] {
                topCornerPx, topCornerPx, topCornerPx, topCornerPx,
                0f, 0f, 0f, 0f
            });
            strip.setBackground(topBg);
            strip.setClipToOutline(true);
            strip.setElevation(0f);
            int hPad = dp(ctx, 10);
            strip.setPadding(hPad, 0, hPad, 0);
            if (segBand != null) {
                segBand.setCornerRadius(Math.max(dp(ctx, 14), Math.min(dp(ctx, 20), topCornerPx - hPad)));
            }
        } else {
            strip.setBackgroundColor(bg);
            strip.setClipToOutline(false);
            strip.setElevation(0f);
            strip.setPadding(dp(ctx, 6), 0, dp(ctx, 6), 0);
            if (segBand != null) segBand.setCornerRadius(dp(ctx, 16));
        }
        if (band != null) band.setBackgroundColor(bg);
        if (GlassLayer.active()) {
            float up = floatingWidth > 0 ? dp(ctx, FLOAT_RADIUS_DP) : detached ? dp(ctx, CARD_RADIUS_DP) : topCornerPx;
            strip.setBackground(new GlassLayer.Ground(strip, up, floatingWidth > 0 || detached ? up : 0));
            if (band != null) band.setBackground(new GlassLayer.Ground(band, 0, 0));
        }
    }

    private static void render() {
        if (strip == null) return;
        Context ctx = strip.getContext();
        boolean offer = offering();
        boolean notice = noticing();
        if (keyboardColors == null && (!segments.isEmpty() || offer || notice)) scheduleSample(0);
        int[] pal = palette(ctx);
        int bg = pal[0], chip = pal[1], text = pal[2], lowBg = pal[3], lowText = pal[4], accent = pal[5];
        int onAccent = pal.length > 6 ? pal[6] : bg;
        int focusedNow = -1;
        for (int i = 0; i < segments.size(); i++) if ("1".equals(segments.get(i)[2])) focusedNow = i;
        boolean userDictHit = autoShowUserDict && UserDictTracker.matches(ctx, segments);
        if (gboardCandidates && !autoShowUserDict) UserDictTracker.sync(ctx);
        setRaised(focusedNow >= 0 || userDictHit || listRaised || pageOpen || WordOffer.converting());
        boolean detached = isDetachedCard();
        // Fit chip height: 44dp inside detached Expressive card, header-matched when lowered in
        // Expressive mode, or classic v1.3.2 sizing (48dp / 1-line header fit) when flat.
        int chipH = detached ? dp(ctx, 44) : dp(ctx, 48);
        if (expressiveRounded() && !detached && hideCandidates && coverHeight > 0 && coverHeight <= dp(ctx, 72)) {
            chipH = Math.max(dp(ctx, 40), Math.min(dp(ctx, 44), coverHeight - dp(ctx, 8)));
        } else if (!expressiveRounded() && maxLines == 1 && hideCandidates && coverHeight > 0 && coverHeight <= dp(ctx, 72)) {
            chipH = Math.max(dp(ctx, 40), Math.min(dp(ctx, 48), coverHeight - dp(ctx, 4)));
        }
        chipHeight = chipH;
        applyCardStyle(ctx, bg);
        segBand.setColors(pal, dark(ctx));
        offerView.setVisibility(offer ? View.VISIBLE : View.GONE);
        WordOffer.fill(offerView, pal, dark(ctx));
        noticeView.setVisibility(notice ? View.VISIBLE : View.GONE);
        if (notice) noticeView.show(pal);
        else noticeView.show(TutorialNotice.NONE, pal);
        rightColumn.setVisibility(offer || notice ? View.GONE : View.VISIBLE);
        if (notice) {
            segScroll.setVisibility(View.GONE);
            flowScroll.setVisibility(View.GONE);
            segBand.setData(segments, new boolean[0], chipH, false);
            fitLines(ctx, false, -1);
            applyRaise();
            return;
        }
        if (offer) {
            segScroll.setVisibility(View.GONE);
            flowScroll.setVisibility(View.GONE);
            segBand.setData(segments, new boolean[0], chipH, false);
            offerView.setButtonHeight(chipH, maxLines > 1 && WordOffer.editing() ? dp(ctx, 4) : -1);
            fitLines(ctx, false, -1);
            applyRaise();
            return;
        }
        if (glidePreview != null) {
            if (segBand.getParent() instanceof ViewGroup) ((ViewGroup) segBand.getParent()).removeView(segBand);
            segRow.removeAllViews();
            renderGlidePreview(ctx, text);
            return;
        }
        boolean multi = maxLines > 1;
        segScroll.setVisibility(multi ? View.GONE : View.VISIBLE);
        flowScroll.setVisibility(multi ? View.VISIBLE : View.GONE);
        ViewGroup row = multi ? flowScroll : segRow;
        if (segBand.getParent() != row) {
            if (segBand.getParent() instanceof ViewGroup) ((ViewGroup) segBand.getParent()).removeView(segBand);
            segRow.removeAllViews();
            if (multi) {
                flowScroll.addView(segBand, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
            } else {
                segRow.addView(segBand, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.MATCH_PARENT));
            }
        } else if (!multi && segRow.getChildCount() > 1) {
            for (int i = segRow.getChildCount() - 1; i >= 0; i--) {
                if (segRow.getChildAt(i) != segBand) segRow.removeViewAt(i);
            }
        }
        applyRaise();
        boolean[] lowFlags = new boolean[segments.size()];
        for (int i = 0; i < segments.size(); i++) lowFlags[i] = isLow(i);
        segBand.setDragLines(Math.max(dragLines, maxLines));
        String[] ghost = focusedNow >= 0 ? null : typoOffer != null && !segments.isEmpty()
            ? new String[] {typoOffer[2], "1", "もしかして "} : completionShown();
        segBand.setGhost(ghost == null ? null : ghost[2], ghost == null ? null : ghost[0]);
        segBand.setData(segments, lowFlags, chipH, multi);
        showMark();
        fitLines(ctx, multi, focusedNow);
        if (plusView != null) {
            plusView.setVisibility(multi && segBand.plusOutside() ? View.VISIBLE : View.GONE);
            plusView.invalidate();
        }
        if (kanaButton != null) {
            // Shift-English: back to Japanese. Otherwise: fix the sentence (no new line).
            TextView k = chip(ctx, tempAscii ? "\u3042" : "\u2713", accent, onAccent, 0);
            ((GradientDrawable) k.getBackground()).setCornerRadius(dp(ctx, 18));
            kanaButton.setText(k.getText());
            kanaButton.setTextColor(onAccent);
            kanaButton.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
            kanaButton.setGravity(Gravity.CENTER);
            // The chip's padding is for text chips: here it would cut off the glyph's bottom.
            kanaButton.setPadding(0, 0, 0, 0);
            kanaButton.setIncludeFontPadding(false);
            if (!tempAscii) kanaButton.setText("");
            if (!GlassLayer.active()) kanaButton.setBackground(k.getBackground());
            if (GlassLayer.active()) {
                if (glassButton == null || glassFor != kanaButton) {
                    glassFor = kanaButton;
                    glassButton = new GlassLayer.Button(kanaButton, dp(ctx, 18), accent, Glass.TINTED);
                }
                glassButton.colour(accent, Glass.TINTED);
                glassButton.room(buttonRoom);
                if (kanaButton.getBackground() != glassButton) kanaButton.setBackground(glassButton);
            }
            // With a segment selected: a word that is not among its candidates is added.
            boolean adds = !tempAscii && focusedNow >= 0 && WordOffer.canRegister();
            kanaButton.icon(tempAscii ? -1 : adds ? LucideIcon.BOOK_PLUS : LucideIcon.CHECK, onAccent);
            // A round pill (Material 3 Expressive): 48x36dp, fully rounded.
            kanaButton.setLayoutParams(new LinearLayout.LayoutParams(dp(ctx, 48), dp(ctx, 36)));
            kanaButton.setVisibility(tempAscii || !segments.isEmpty() ? View.VISIBLE : View.GONE);
        }
    }

    /** The strip's padding at its sides (at least), and the gap between the segments and the check button. */
    private static final int SHADOW_DP = 6;
    private static float buttonRoom = SHADOW_DP;
    private static GlassLayer.Button glassButton;  // the check button's, kept: it moves
    private static View glassFor;

    /** The "+" under the check button (several lines, when it would not fit after the sentence). */
    static final class PlusView extends View {
        private final android.graphics.Paint paint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);

        PlusView(Context ctx) {
            super(ctx);
        }

        @Override
        protected void onDraw(Canvas c) {
            SegmentBand b = segBand;
            if (b == null) return;
            float cx = getWidth() / 2f, cy = getHeight() / 2f, r = dp(getContext(), 12);
            boolean on = b.splitPressed();
            if (GlassLayer.active()) {
                b.glassPlus(this, c, cx, cy, on);
                return;
            }
            paint.setStyle(on ? android.graphics.Paint.Style.FILL : android.graphics.Paint.Style.STROKE);
            paint.setStrokeWidth(dp(getContext(), 1.5f));
            paint.setColor(on ? b.splitTonalColor() : b.splitColor());
            c.drawCircle(cx, cy, r - dp(getContext(), 1) / 2f, paint);
            LucideIcon plus = new LucideIcon(LucideIcon.PLUS, b.splitColor());
            int s = dp(getContext(), 15);
            plus.setBounds(Math.round(cx - s / 2f), Math.round(cy - s / 2f), Math.round(cx + s / 2f), Math.round(cy + s / 2f));
            plus.draw(c);
        }

        @Override
        public boolean onTouchEvent(android.view.MotionEvent e) {
            if (segBand == null) return false;
            if (e.getActionMasked() == android.view.MotionEvent.ACTION_DOWN && getParent() != null) {
                getParent().requestDisallowInterceptTouchEvent(true);
            }
            boolean r = segBand.plusTouch(e);
            invalidate();
            return r;
        }
    }

    /** While a glide is drawn: the reading a release would type, faint, from the left edge. */
    private static String glidePreview;

    static void glidePreview(String reading) {
        String r = reading == null ? null : reading;
        if (r != null && r.equals(glidePreview)) return;
        glidePreview = r;
        render();
    }

    private static void renderGlidePreview(Context ctx, int text) {
        segScroll.setVisibility(View.VISIBLE);
        flowScroll.setVisibility(View.GONE);
        if (kanaButton != null) kanaButton.setVisibility(View.GONE);
        if (plusView != null) plusView.setVisibility(View.GONE);
        applyRaise();
        TextView t = new TextView(ctx);
        t.setText(glidePreview.isEmpty() ? "…" : glidePreview);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
        t.setTextColor((text & 0xFFFFFF) | 0x8C000000);  // faint: what a release would type
        t.setSingleLine(true);
        t.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
        t.setPadding(dp(ctx, 10), 0, dp(ctx, 10), 0);
        segRow.addView(t, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.MATCH_PARENT));
        segScroll.post(() -> segScroll.fullScroll(View.FOCUS_RIGHT));
    }

    private static TextView chip(Context ctx, String label, int fill, int fg, int stroke) {
        TextView v = new TextView(ctx);
        v.setText(label);
        v.setTextColor(fg);
        v.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
        v.setSingleLine(true);
        v.setGravity(Gravity.CENTER);
        int h = dp(ctx, 10);
        v.setPadding(h, 0, h, 0);
        GradientDrawable d = new GradientDrawable();
        d.setColor(fill);
        d.setCornerRadius(dp(ctx, 10));
        if (stroke != 0) d.setStroke(dp(ctx, 2), stroke);
        v.setBackground(d);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(ctx, 34));
        lp.setMarginEnd(dp(ctx, 4));
        v.setLayoutParams(lp);
        return v;
    }
}
