/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Built on icysymmetra/tiktok-patches-for-morphe (GPL-3.0).
 */
package app.morphe.extension.pinedrama.captions;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Build;
import android.view.Gravity;
import android.view.View;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.TextView;
import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.pinedrama.blockauthor.FeedVisibility;
import app.morphe.extension.pinedrama.blockauthor.Reflect;
import app.morphe.extension.pinedrama.settings.Settings;
import java.lang.ref.WeakReference;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
import java.util.WeakHashMap;

public final class CaptionTools {
    /** With no strip seen, the kept line sits this fraction of the window up, near PineDrama's own spot. */
    private static final int NO_STRIP_DIVISOR = 5;
    private static final Map<Object, String> OWNERS = new WeakHashMap<>();
    /**
     * The last line each caption view got while its video wasn't the current one. PineDrama draws a
     * video's first caption during the swipe and doesn't send it again, so dropping it would leave
     * the kept line empty until the second one. The id is kept with the line, since the renderer
     * {@link #OWNERS} is keyed by isn't the frame it draws into.
     */
    private static final Map<FrameLayout, Cue> EARLY_LINES = new WeakHashMap<>();

    /** A spoken line and the video it belongs to. A caption PineDrama hides has an empty line. */
    private static final class Cue {
        final String owner, line;

        Cue(String owner, String line) {
            this.owner = owner;
            this.line = line;
        }
    }

    /** What a test hands {@link #onCaption} in place of the renderer, which holds its frame. */
    interface RendererForTests {
        FrameLayout root();
    }

    /**
     * The kept line in Clear display, which strokes its letters in black before filling them while
     * Caption outline is on (#19), the way PineDrama's own drama caption view does.
     */
    static final class KeptLine extends TextView {
        float stroke;
        private boolean drawing;

        KeptLine(Context context) {
            super(context);
        }

        @Override protected void onDraw(android.graphics.Canvas canvas) {
            if (stroke <= 0) {
                super.onDraw(canvas);
                return;
            }
            int color = getCurrentTextColor();
            android.text.TextPaint paint = getPaint();
            drawing = true;
            try {
                paint.setStyle(android.graphics.Paint.Style.STROKE);
                paint.setStrokeWidth(stroke);
                paint.setStrokeJoin(android.graphics.Paint.Join.ROUND);
                setTextColor(CaptionStyle.OUTLINE_COLOR);
                super.onDraw(canvas);
                paint.setStyle(android.graphics.Paint.Style.FILL);
                setTextColor(color);
                super.onDraw(canvas);
            } finally {
                paint.setStyle(android.graphics.Paint.Style.FILL);
                setTextColor(color);
                drawing = false;
            }
        }

        // Swapping the color for the stroke pass asks for another frame, which would never stop.
        @Override public void invalidate() {
            if (!drawing) super.invalidate();
        }
    }

    private static WeakReference<TextView> overlay = new WeakReference<>(null);
    private static WeakReference<View> captionSource = new WeakReference<>(null);
    private static WeakReference<View> captionStrip = new WeakReference<>(null);
    private static WeakReference<View> observedDecor = new WeakReference<>(null);
    private static ViewTreeObserver.OnPreDrawListener preDrawListener;
    private static String currentId;
    private static Cue current;
    private static boolean clear;
    /**
     * The clear display signal for a video that isn't the current one yet, and what it said. With
     * clear display carried over a swipe, the incoming video is cleared just before the feed names
     * it current. The next video change takes the signal when it names that video.
     */
    private static String earlyClearId;
    private static boolean earlyClear;
    /**
     * How far above the window's bottom PineDrama's caption strip last ended, in pixels, or -1
     * before one has been seen. The kept line used to sit at a fixed 96 dp, near the bottom edge
     * and below where the reader had been looking (#141), so it takes the strip's spot now. It
     * carries over to the next video, since Automatic clear display can clear one before its
     * first caption shows.
     */
    private static int stripGap = -1;
    /** The window height {@link #stripGap} was read in. After a rotation or split screen it's left unused. */
    private static int stripGapHeight;
    /** The last frame's reading, which the next frame has to repeat before it counts. */
    private static int pendingGap = -1;
    /** The weight the kept line was last given, 0 for the font it started with. */
    private static int overlayWeight;
    /** The font the kept line started with; null is the system font. */
    private static Typeface overlayTypeface;

    /**
     * Puts every static back to a fresh process's state. {@code onVideoChanged(null)} is not that:
     * it returns early when the id has not changed, so a null id after a null id clears nothing
     * and the next test inherits the last one's overlay, listener and cue. Three caption tests
     * only ever passed because of what ran before them in the same fork.
     */
    static void resetForTests() {
        Utils.runOnMainThreadNowOrLater(() -> {
            detachOverlay();
            OWNERS.clear();
            EARLY_LINES.clear();
            captionSource = new WeakReference<>(null);
            captionStrip = new WeakReference<>(null);
            stripGap = -1;
            stripGapHeight = 0;
            pendingGap = -1;
            currentId = null;
            current = null;
            clear = false;
            earlyClearId = null;
            earlyClear = false;
        });
    }

    public static void onVideoChanged(String id) {
        Utils.runOnMainThreadNowOrLater(() -> {
            if (Objects.equals(currentId, id)) return;
            currentId = id;
            current = null;
            captionSource = new WeakReference<>(null);
            clear = id != null && id.equals(earlyClearId) && earlyClear;
            earlyClearId = null;
            takeEarlyLine(id);
            refresh();
            DramaCaption.onClearChanged();
        });
    }

    /** Picks up what the new video's caption view was given before the video became current. */
    private static void takeEarlyLine(String id) {
        if (id == null) return;
        FrameLayout root = null;
        Cue line = null;
        for (Iterator<Map.Entry<FrameLayout, Cue>> early = EARLY_LINES.entrySet().iterator(); early.hasNext();) {
            Map.Entry<FrameLayout, Cue> entry = early.next();
            FrameLayout candidate = entry.getKey();
            if (candidate == null || !id.equals(entry.getValue().owner)) continue;
            if (root == null || candidate.isAttachedToWindow()) {
                root = candidate;
                line = entry.getValue();
            }
            early.remove();
        }
        if (root != null) keep(root, line);
    }

    private static void keep(FrameLayout root, Cue line) {
        captionSource = new WeakReference<>(root);
        captionStrip = new WeakReference<>(CaptionStyle.strip(root));
        current = line;
        if (Settings.KEEP_CAPTIONS_CLEAR_DISPLAY.get()) attach(root);
    }

    /** Subtitle tools calls this as PineDrama starts or ends clear display on a video. */
    public static void onClear(Object aweme, boolean enabled) {
        String id = Reflect.string(aweme, "getAid", "aid");
        Utils.runOnMainThreadNowOrLater(() -> {
            if (id != null && !id.equals(currentId)) {
                earlyClearId = id;
                earlyClear = enabled;
            } else if (id != null) {
                // PineDrama hasn't hidden its strip yet, so it still sits where the reader saw it.
                View decor = observedDecor.get();
                if (enabled && !clear && decor != null) noteStrip(decor, true);
                clear = enabled;
                refresh();
                DramaCaption.onClearChanged();
            }
        });
    }

    /** Whether the video on screen is in clear display. */
    static boolean isClear() {
        return clear;
    }

    /** Applies the clear-display switch immediately, without waiting for another caption cue. */
    public static void onSettingChanged() {
        Utils.runOnMainThreadNowOrLater(() -> {
            DramaCaption.onClearChanged();
            if (!Settings.KEEP_CAPTIONS_CLEAR_DISPLAY.get()) {
                detachOverlay();
                return;
            }
            View source = captionSource.get();
            if (source != null) attach(source);
            refresh();
        });
    }

    private static void attach(View source) {
        Activity activity = activity(source.getContext());
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        View decor = activity.getWindow().getDecorView();
        TextView existing = overlay.get();
        if (existing != null && existing.getParent() != null
                && existing.getRootView() == decor && observedDecor.get() == decor) return;
        detachOverlay();
        if (!(decor instanceof FrameLayout)) return;
        TextView text = new KeptLine(activity);
        overlayTypeface = text.getTypeface();
        text.setTextColor(Color.WHITE);
        text.setGravity(Gravity.CENTER);
        // In pixels, so on a 3x screen this was about 0.7dp of blur. It is what separates white
        // caption text from the video when the reader picks the transparent background.
        float density = activity.getResources().getDisplayMetrics().density;
        text.setShadowLayer(2 * density, 0, density, Color.BLACK);
        text.setClickable(false);
        text.setFocusable(false);
        int padding = Math.round(12 * text.getResources().getDisplayMetrics().density);
        text.setPadding(padding, padding / 2, padding, padding / 2);
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        params.bottomMargin = fallbackMargin(text);
        params.leftMargin = params.rightMargin = padding * 2;
        text.setVisibility(View.GONE);
        ((FrameLayout) decor).addView(text, params);
        overlay = new WeakReference<>(text);
        ViewTreeObserver.OnPreDrawListener draw = () -> {
            if (!clear) noteStrip(decor, false);
            refresh();
            return true;
        };
        observedDecor = new WeakReference<>(decor);
        preDrawListener = draw;
        decor.getViewTreeObserver().addOnPreDrawListener(draw);
        text.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override public void onViewAttachedToWindow(View view) { }
            @Override public void onViewDetachedFromWindow(View view) {
                if (overlay.get() == view) detachOverlay();
            }
        });
    }

    private static void detachOverlay() {
        TextView text = overlay.get();
        View decor = observedDecor.get();
        ViewTreeObserver.OnPreDrawListener draw = preDrawListener;
        overlay = new WeakReference<>(null);
        observedDecor = new WeakReference<>(null);
        preDrawListener = null;
        overlayWeight = 0;
        if (decor != null && draw != null && decor.getViewTreeObserver().isAlive()) {
            decor.getViewTreeObserver().removeOnPreDrawListener(draw);
        }
        if (text != null) {
            text.setVisibility(View.GONE);
            if (text.getParent() instanceof android.view.ViewGroup) {
                ((android.view.ViewGroup) text.getParent()).removeView(text);
            }
        }
    }

    static void refresh() {
        if (!Settings.KEEP_CAPTIONS_CLEAR_DISPLAY.get()) {
            detachOverlay();
            return;
        }
        TextView text = overlay.get();
        if (text == null) return;
        View decor = observedDecor.get();
        Activity activity = activity(text.getContext());
        View source = captionSource.get();
        String cue = current == null ? "" : current.line;
        boolean visible = clear && !cue.isEmpty()
                && current.owner.equals(currentId) && source != null && source.isAttachedToWindow()
                && activity != null && !activity.isFinishing() && !activity.isDestroyed()
                && activity.hasWindowFocus() && FeedVisibility.isOnFeed(activity)
                // It draws on the window's own view, above the daily hold's panel.
                && !app.morphe.extension.pinedrama.wellbeing.SessionBudget.isLocked()
                // And above the comment sheet, which shares the feed's window.
                && !FeedVisibility.isCommentSheetVisible(activity);
        if (visible) {
            if (!cue.contentEquals(text.getText())) text.setText(cue);
            int size = CaptionStyle.size();
            float wanted = android.util.TypedValue.applyDimension(android.util.TypedValue.COMPLEX_UNIT_SP,
                    size == 0 ? 18 : size, text.getResources().getDisplayMetrics());
            if (text.getTextSize() != wanted) text.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, wanted);
            int weight = CaptionStyle.fontWeight();
            if (weight != overlayWeight) {
                weigh(text, overlayTypeface, weight);
                overlayWeight = weight;
            }
            int color = CaptionStyle.backgroundColor();
            if (!Objects.equals(text.getTag(), color)) { text.setBackgroundColor(color); text.setTag(color); }
            int chosen = CaptionStyle.textColor();
            int textColor = chosen != 0 ? chosen : Color.WHITE;
            if (text.getCurrentTextColor() != textColor) text.setTextColor(textColor);
            if (text instanceof KeptLine) {
                float stroke = CaptionStyle.outlinePx(text.getResources().getDisplayMetrics());
                if (((KeptLine) text).stroke != stroke) {
                    ((KeptLine) text).stroke = stroke;
                    text.invalidate();
                }
            }
            place(text, decor);
        }
        int visibility = visible ? View.VISIBLE : View.GONE;
        if (text.getVisibility() != visibility) text.setVisibility(visibility);
    }

    /**
     * Notes where PineDrama's caption strip ends while clear display is off. Each frame's reading
     * counts only once the next frame repeats it, so a strip sliding away in a swipe, or sliding
     * back after clear display, isn't caught partway. {@code settled} skips that wait for the
     * moment clear display starts. A strip in the window's top half isn't where the feed draws
     * captions, so it's left out.
     */
    private static void noteStrip(View decor, boolean settled) {
        View strip = captionStrip.get();
        int height = decor.getHeight();
        int gap = -1;
        if (strip != null && height != 0 && strip.getHeight() != 0 && strip.isShown()
                && strip.getRootView() == decor) {
            int[] at = new int[2];
            strip.getLocationInWindow(at);
            // Caption height's lift is left out, so the kept line starts from PineDrama's own spot.
            gap = height - at[1] - strip.getHeight() - CaptionStyle.liftOf(captionSource.get());
            if (gap >= height / 2) gap = -1;
        }
        if (gap >= 0 && (settled || gap == pendingGap)) {
            stripGap = gap;
            stripGapHeight = height;
        }
        pendingGap = gap;
    }

    /**
     * Lines the kept caption's bottom up with the strip's, or the old spot before one was seen,
     * then lifts it by the Clear display height, upright or sideways: the landscape height is
     * PineDrama's own caption's. Clear display carried over from the last video can mean no strip
     * is ever seen, and the line then sits near where PineDrama's would.
     */
    private static void place(TextView text, View decor) {
        if (!(text.getLayoutParams() instanceof FrameLayout.LayoutParams)) return;
        FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) text.getLayoutParams();
        int spot;
        if (decor == null) spot = fallbackMargin(text);
        else if (stripGap < 0) spot = Math.max(fallbackMargin(text), decor.getHeight() / NO_STRIP_DIVISOR);
        else if (decor.getHeight() != stripGapHeight) spot = fallbackMargin(text);
        else spot = Math.max(0, stripGap - decor.getPaddingBottom());
        // A height below zero lowers the line, down to the window's bottom edge.
        int margin = Math.max(0, spot + CaptionStyle.heightPx(text, Settings.CAPTION_CLEAR_DISPLAY_OFFSET));
        if (params.bottomMargin == margin) return;
        params.bottomMargin = margin;
        text.setLayoutParams(params);
    }

    /**
     * Gives a line Caption boldness's weight, built on the font the line started with ({@code base},
     * null for the system's), and PineDrama default puts that font back.
     */
    static void weigh(TextView text, Typeface base, int weight) {
        if (weight == 0) {
            // Clearing the variation rebuilds the paint's font from the current one, so it goes
            // first and the starting font itself is what stays.
            if (Build.VERSION.SDK_INT >= 26) text.setFontVariationSettings(null);
            text.setTypeface(base);
            return;
        }
        if (Build.VERSION.SDK_INT >= 28) text.setTypeface(Typeface.create(base, weight, false));
        // Asked for the normal style, a text view keeps a bold font as it is, so the font is made first.
        else text.setTypeface(Typeface.create(base, weight >= 600 ? Typeface.BOLD : Typeface.NORMAL));
        if (Build.VERSION.SDK_INT >= 26) text.setFontVariationSettings("'wght' " + weight);
    }

    private static int fallbackMargin(View text) {
        return Math.round(12 * text.getResources().getDisplayMetrics().density) * 8;
    }

    private static Activity activity(Context context) {
        while (context instanceof ContextWrapper) {
            if (context instanceof Activity) return (Activity) context;
            Context next = ((ContextWrapper) context).getBaseContext();
            if (next == context) break;
            context = next;
        }
        return null;
    }

    /**
     * Restyles the caption PineDrama just drew (its size, height and background come from
     * CaptionStyle) and notes the line for Clear display. Subtitle tools calls this at each return
     * of the caption render with the renderer, the video id, the caption state and the line. The
     * id is null when the renderer still draws the last video it was given.
     */
    public static void onCaption(Object renderer, String id, Object state, String text) {
        try {
            FrameLayout root = rootOf(renderer);
            if (root == null) return;
            CaptionStyle.apply(root);
            if (id != null) OWNERS.put(renderer, id);
            String owner = OWNERS.get(renderer);
            if (owner == null) return;
            boolean shown = text != null && "EXPANDED".equals(String.valueOf(state));
            Cue line = new Cue(owner, shown ? text : "");
            if (!owner.equals(currentId)) {
                EARLY_LINES.put(root, line);
                return;
            }
            EARLY_LINES.remove(root);
            keep(root, line);
            refresh();
        } catch (RuntimeException error) {
            Logger.printException(() -> "Could not update the caption", error);
        }
    }

    // Subtitle tools replaces this body with a read of the renderer's caption frame.
    private static FrameLayout rootOf(Object renderer) {
        if (renderer instanceof RendererForTests) return ((RendererForTests) renderer).root();
        return renderer instanceof FrameLayout ? (FrameLayout) renderer : null;
    }
}
