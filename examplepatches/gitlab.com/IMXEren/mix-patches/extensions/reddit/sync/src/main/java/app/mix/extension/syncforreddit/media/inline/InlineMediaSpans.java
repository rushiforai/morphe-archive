/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.media.inline;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.text.Spanned;
import android.text.style.ReplacementSpan;
import android.view.MotionEvent;
import android.view.ViewConfiguration;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

public final class InlineMediaSpans {
    private static final long HOLD_MS = 250L;
    private static final Map<Object, Video> VIDEOS = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<TextView, Touch> TOUCHES = new WeakHashMap<>();

    public interface Video {
        int width(Object span, WeakReference<?> view);
        void height(Object span, Paint.FontMetricsInt metrics);
        /** Returns the drawn width, or 0 to leave drawing to Sync. */
        int draw(Object span, Drawable image, Canvas canvas, int left, int right, int top);
        Rect bounds(Object span);
        Object preview(Object span);
        void attach(Object span, TextView view);
        void tap(TextView view, Object span);
        void hold(TextView view, Object span);
        /** On DOWN, returns whether the media's controls claim the gesture. */
        boolean controls(TextView view, Object span, MotionEvent event);
    }

    private InlineMediaSpans() {}

    public static void register(Object span, Video video) {
        VIDEOS.put(span, video);
    }

    public static boolean isInline(Object span) {
        return VIDEOS.containsKey(span) || InlineLinkedImages.isInline(span);
    }

    public static int requestWidth(Object span, WeakReference<?> view) {
        Video video = VIDEOS.get(span);
        return video == null ? InlineLinkedImages.requestWidth(span, view) : video.width(span, view);
    }

    public static int requestHeight(Object span, WeakReference<?> view, int width) {
        int height = VIDEOS.containsKey(span) ? 0 : InlineLinkedImages.requestHeight(span, view);
        return height > 0 ? height : width;
    }

    /** Whether the still fits inside its square request. One with a known box is cropped to it. */
    public static boolean fitsInside(Object span) {
        return isInline(span) && (VIDEOS.containsKey(span) || !InlineLinkedImages.decodesToBox(span));
    }

    public static void chooseHeight(Object span, Paint.FontMetricsInt metrics) {
        Video video = VIDEOS.get(span);
        if (video == null) InlineLinkedImages.chooseHeight(span, metrics);
        else video.height(span, metrics);
    }

    public static int draw(Object span, Drawable image, Canvas canvas, int left, int right, int top) {
        Video video = VIDEOS.get(span);
        return video == null ? InlineLinkedImages.draw(span, image, canvas, left, right, top)
                : video.draw(span, image, canvas, left, right, top);
    }

    public static void viewAttached(Object span, TextView view) {
        Video video = VIDEOS.get(span);
        if (video == null) InlineLinkedImages.viewAttached(span, view);
        else video.attach(span, view);
    }

    /** True when Sync's own failure display is skipped. An image that failed falls back to it. */
    public static boolean onLoadFailed(Object span) {
        if (VIDEOS.containsKey(span) || InlineLinkedImages.ignoreVideoFailure(span)) return true;
        InlineLinkedImages.loadFailed(span);
        return false;
    }

    public static void onLoaded(Object span, Drawable image, WeakReference<?> view) {
        if (!VIDEOS.containsKey(span)) InlineLinkedImages.onLoaded(span, image, view);
    }

    public static Object previewUrl(Object span, Object nativeUrl, String source) {
        Video video = VIDEOS.get(span);
        return video == null ? InlineLinkedImages.previewUrl(span, nativeUrl, source)
                : video.preview(span);
    }

    public static boolean handleTouch(TextView view, MotionEvent event) {
        int action = event.getActionMasked();
        int x = (int) event.getX() - view.getTotalPaddingLeft() + view.getScrollX();
        int y = (int) event.getY() - view.getTotalPaddingTop() + view.getScrollY();
        if (action == MotionEvent.ACTION_DOWN) {
            if (!(view.getText() instanceof Spanned)) return false;
            Spanned text = (Spanned) view.getText();
            for (ReplacementSpan span : text.getSpans(0, text.length(), ReplacementSpan.class)) {
                Video video = VIDEOS.get(span);
                Rect bounds = video == null ? InlineLinkedImages.bounds(span) : video.bounds(span);
                if (bounds == null || !bounds.contains(x, y)) continue;
                InlineMediaTrace.event(view, span, null, "text_touch_down", video == null ? 0 : 1);
                Touch touch = new Touch(span, video, event.getX(), event.getY());
                if (video != null && video.controls(view, span, event)) {
                    touch.controls = true;
                    TOUCHES.put(view, touch);
                    return true;
                }
                touch.hold = () -> {
                    if (TOUCHES.get(view) != touch || touch.cancelled) return;
                    touch.fired = true;
                    if (video == null) InlineLinkedImages.hold(view, span);
                    else video.hold(view, span);
                };
                TOUCHES.put(view, touch);
                view.postDelayed(touch.hold, HOLD_MS);
                return true;
            }
            return false;
        }
        Touch touch = TOUCHES.get(view);
        if (touch == null) return false;
        if (touch.controls) {
            if (action == MotionEvent.ACTION_UP)
                InlineMediaTrace.event(view, touch.span, null, "text_control_up", 0);
            touch.video.controls(view, touch.span, event);
            if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) TOUCHES.remove(view);
            return true;
        }
        if (action == MotionEvent.ACTION_CANCEL) {
            view.removeCallbacks(touch.hold);
            TOUCHES.remove(view);
            return false;
        }
        if (action == MotionEvent.ACTION_MOVE) {
            float dx = event.getX() - touch.x, dy = event.getY() - touch.y;
            int slop = ViewConfiguration.get(view.getContext()).getScaledTouchSlop();
            if (dx * dx + dy * dy > (float) slop * slop) {
                touch.cancelled = true;
                view.removeCallbacks(touch.hold);
                return false;
            }
            return true;
        }
        if (action != MotionEvent.ACTION_UP) return true;
        view.removeCallbacks(touch.hold);
        TOUCHES.remove(view);
        Rect bounds = touch.video == null ? InlineLinkedImages.bounds(touch.span) : touch.video.bounds(touch.span);
        if (!touch.cancelled && !touch.fired && bounds != null && bounds.contains(x, y)) {
            InlineMediaTrace.event(view, touch.span, null, "text_preview_tap", touch.video == null ? 0 : 1);
            if (touch.video == null) InlineLinkedImages.tap(view, touch.span);
            else touch.video.tap(view, touch.span);
        }
        return true;
    }

    private static final class Touch {
        final Object span;
        final Video video;
        final float x, y;
        Runnable hold;
        boolean fired, cancelled, controls;

        Touch(Object span, Video video, float x, float y) {
            this.span = span;
            this.video = video;
            this.x = x;
            this.y = y;
        }
    }
}
