/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 *
 * Ported & streamlined for Melo. See the included NOTICE file for GPLv3 §7(b) terms.
 */

package app.morphe.extension.instagram.patches.reels;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.DrawableWrapper;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.ProgressBar;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.WeakHashMap;
import java.util.function.BooleanSupplier;

import app.morphe.extension.instagram.utils.Pref;
import app.morphe.extension.shared.Logger;

/**
 * Renders a crisp {@code m:ss / m:ss} timestamp label above the Reels seek bar for ordinary reels
 * (skipping ads), smooths progress updates, resets recycled bars on new reels, and draws an
 * optional circular thumb handle.
 */
final class ReelTimeLabel {
    static final String REEL_TAG_PREFIX = "clips_scrubber_";
    static final float TEXT_SP = 12f;

    private static final int TAG_REACH = 8;
    private static final int HOST_REACH = 4;
    private static final float GAP_DP = 4f;
    private static final long EASE_MAX_MS = 250L;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Map<SeekBar, WeakReference<Tracker>> TRACKERS = new WeakHashMap<>();
    private static final Map<View, Boolean> REELS = new WeakHashMap<>();
    private static final Map<View, String> BOUND = new WeakHashMap<>();
    private static final Map<ViewGroup, WeakReference<TextView>> HELD = new WeakHashMap<>();

    static final class State {
        final WeakReference<SeekBar> bar;
        String reel;
        String bound;
        int max = -1;
        int width;
        String text;
        WeakReference<ViewGroup> overlay;
        boolean described;
        boolean wanted;
        int moved;
        Drawable originalThumb;
        GradientDrawable thumb;
        int originalThumbOffset;

        State(SeekBar bar) {
            this.bar = new WeakReference<>(bar);
        }
    }

    private static final class Host {
        final ViewGroup view;
        final int barLeft;
        final int barTop;
        final boolean child;

        Host(ViewGroup view, int barLeft, int barTop, boolean child) {
            this.view = view;
            this.barLeft = barLeft;
            this.barTop = barTop;
            this.child = child;
        }
    }

    private static final class Tracker implements View.OnLayoutChangeListener,
            View.OnAttachStateChangeListener, ViewTreeObserver.OnPreDrawListener {
        final TextView label;
        final BooleanSupplier on;
        private ViewTreeObserver frames;
        private boolean queued;

        Tracker(TextView label, BooleanSupplier on) {
            this.label = label;
            this.on = on;
        }

        @Override
        public void onLayoutChange(View view, int left, int top, int right, int bottom,
                                   int oldLeft, int oldTop, int oldRight, int oldBottom) {
            queue((SeekBar) view);
        }

        @Override
        public void onViewAttachedToWindow(View view) {
            try {
                watch(view);
            } catch (Throwable failure) {
                Logger.printException(() -> "ReelTimeLabel attach failure", failure);
            }
            queue((SeekBar) view);
        }

        @Override
        public void onViewDetachedFromWindow(View view) {
            try {
                unwatch();
                SeekBar bar = (SeekBar) view;
                applyVerticalOffset(bar, false);
                updateThumb(bar, (State) label.getTag(), false);
                hide(bar, label);
            } catch (Throwable failure) {
                Logger.printException(() -> "ReelTimeLabel detach failure", failure);
                hideAfterFailure(label);
            }
            queue((SeekBar) view);
        }

        @Override
        public boolean onPreDraw() {
            try {
                SeekBar bar = barOf(label);
                if (bar != null) {
                    State state = (State) label.getTag();
                    boolean ordinary = ordinaryReel(bar);
                    applyVerticalOffset(bar, ordinary && (on.getAsBoolean() || ReelSeekBar.photoShown(reelOf(bar))));
                    updateThumb(bar, state, ReelSeekBar.thumbOn()
                            && ordinary && bar.getMax() > 0 && bar.isAttachedToWindow());
                    follow(bar, label);
                    int moved = movedBy(bar);
                    if (moved != state.moved) {
                        state.moved = moved;
                        queue(bar);
                    }
                }
            } catch (Throwable failure) {
                Logger.printException(() -> "ReelTimeLabel frame failure", failure);
                hideAfterFailure(label);
            }
            return true;
        }

        void watch(View bar) {
            if (frames != null && frames.isAlive()) return;
            frames = bar.getViewTreeObserver();
            frames.addOnPreDrawListener(this);
        }

        void unwatch() {
            if (frames != null && frames.isAlive()) frames.removeOnPreDrawListener(this);
            frames = null;
        }

        void queue(SeekBar bar) {
            if (queued) return;
            queued = true;
            MAIN.post(() -> {
                queued = false;
                update(bar, bar.getProgress(), on);
            });
        }
    }

    private ReelTimeLabel() {
    }

    static void bind(Object container, boolean ad, BooleanSupplier on) {
        if (!(container instanceof View)) return;
        try {
            View view = (View) container;
            Boolean before;
            synchronized (REELS) {
                before = REELS.put(view, !ad);
            }
            boolean stillOrdinary = !ad && Boolean.TRUE.equals(before);
            for (SeekBar bar : barsIn(view)) {
                Tracker tracker = trackerOf(bar);
                if (tracker != null) {
                    State state = (State) tracker.label.getTag();
                    if (ad) updateThumb(bar, state, false);
                    if (!stillOrdinary || !Objects.equals(state.reel, reelOf(bar))) hide(bar, tracker.label);
                    if (!ad && (on.getAsBoolean() || ReelSeekBar.thumbOn() || ReelSeekBar.photoShown(reelOf(bar)))) {
                        startOver(bar, state);
                    }
                    tracker.queue(bar);
                } else if (!ad && (on.getAsBoolean() || ReelSeekBar.thumbOn() || ReelSeekBar.photoShown(reelOf(bar)))) {
                    MAIN.post(() -> update(bar, bar.getProgress(), on));
                }
            }
        } catch (Throwable failure) {
            Logger.printException(() -> "ReelTimeLabel bind failure", failure);
        }
    }

    static void bindReel(Object container, @Nullable String id) {
        if (!(container instanceof View)) return;
        synchronized (REELS) {
            if (id == null || id.isEmpty()) BOUND.remove(container);
            else BOUND.put((View) container, REEL_TAG_PREFIX + id);
        }
    }

    private static void startOver(SeekBar bar, State state) {
        String reel = reelOf(bar);
        if (reel == null || reel.equals(state.bound)) return;
        state.bound = reel;
        if (bar.getProgress() != 0 && !bar.isPressed()) {
            bar.setProgress(0);
        }
    }

    static void update(SeekBar bar, int progress, BooleanSupplier on) {
        if (bar == null) return;
        TextView label = null;
        try {
            Tracker tracker = trackerOf(bar);
            label = tracker == null ? null : tracker.label;
            ViewParent parent = bar.getParent();
            if (!(parent instanceof ViewGroup) || !ordinaryReel(bar)) {
                applyVerticalOffset(bar, false);
                if (label != null) remove(bar, label);
                ease(bar, false);
                return;
            }
            int max = bar.getMax();
            boolean labelOn = on.getAsBoolean() || ReelSeekBar.photoShown(reelOf(bar));
            applyVerticalOffset(bar, labelOn && max > 0);
            boolean thumbOn = ReelSeekBar.thumbOn() && max > 0 && bar.isAttachedToWindow();
            if (tracker == null && thumbOn) tracker = track(bar, on);
            if (tracker != null) {
                label = tracker.label;
                State state = (State) label.getTag();
                if (state.bound == null) state.bound = reelOf(bar);
                updateThumb(bar, state, thumbOn);
            }
            ease(bar, (labelOn || ReelSeekBar.thumbOn()) && max > 0);
            if (!labelOn || max <= 0) {
                if (label != null) hide(bar, label);
                return;
            }
            if (tracker == null) tracker = track(bar, on);
            label = tracker.label;
            if (!bar.isAttachedToWindow()) {
                remove(bar, label);
                return;
            }
            show(bar, (ViewGroup) parent, label, progress, max);
        } catch (Throwable failure) {
            Logger.printException(() -> "ReelTimeLabel update failure", failure);
            hideAfterFailure(label);
        }
    }

    static void sizeBars(String tag, int length) {
        if (Looper.myLooper() != Looper.getMainLooper()) {
            MAIN.post(() -> sizeBars(tag, length));
            return;
        }
        List<View> containers = new ArrayList<>(1);
        synchronized (REELS) {
            for (Map.Entry<View, Boolean> reel : REELS.entrySet()) {
                if (Boolean.TRUE.equals(reel.getValue()) && tag.equals(reelOfContainer(reel.getKey()))) {
                    containers.add(reel.getKey());
                }
            }
        }
        for (View container : containers) {
            for (SeekBar bar : barsIn(container)) {
                if (bar.getMax() != length && !bar.isPressed()) bar.setMax(length);
            }
        }
    }

    static TextView labelOf(SeekBar bar) {
        Tracker tracker = trackerOf(bar);
        return tracker == null ? null : tracker.label;
    }

    private static void updateThumb(SeekBar bar, State state, boolean wanted) {
        float density = bar.getResources().getDisplayMetrics().density;
        int diameter = Math.min(Math.round(10 * density), bar.getHeight());
        if (!wanted || diameter <= 0) {
            if (state.thumb != null && bar.getThumb() == state.thumb) {
                bar.setThumb(state.originalThumb);
                bar.setThumbOffset(state.originalThumbOffset);
            }
            state.thumb = null;
            state.originalThumb = null;
            return;
        }
        if (state.thumb == null || bar.getThumb() != state.thumb || state.thumb.getIntrinsicWidth() != diameter) {
            if (state.thumb == null || bar.getThumb() != state.thumb) {
                state.originalThumb = bar.getThumb();
                state.originalThumbOffset = bar.getThumbOffset();
            }
            GradientDrawable thumb = new Thumb();
            thumb.setShape(GradientDrawable.OVAL);
            thumb.setColor(Color.WHITE);
            thumb.setStroke(Math.max(1, Math.round(density)), Color.BLACK);
            thumb.setSize(diameter, diameter);
            state.thumb = thumb;
            if (bar.getThumb() == null) bar.setThumb(new GradientDrawable());
            bar.setThumb(thumb);
            thumb.setTintList(null);
        }
        Rect bounds = state.thumb.getBounds();
        int top = Math.max(-bar.getPaddingTop(),
                Math.min(bounds.top, bar.getHeight() - bar.getPaddingTop() - diameter));
        if (bounds.top != top) state.thumb.setBounds(bounds.left, top, bounds.right, top + diameter);
    }

    private static void ease(SeekBar bar, boolean wanted) {
        Drawable track = bar.getProgressDrawable();
        if (!(track instanceof LayerDrawable)) return;
        LayerDrawable layers = (LayerDrawable) track;
        Drawable line = layers.findDrawableByLayerId(android.R.id.progress);
        if (line == null) return;
        if (wanted == (line instanceof EasedLine)) return;
        if (wanted) {
            layers.mutate();
            line = layers.findDrawableByLayerId(android.R.id.progress);
            if (line == null) return;
            int level = line.getLevel();
            EasedLine eased = new EasedLine();
            layers.setDrawableByLayerId(android.R.id.progress, eased);
            eased.setLevel(level);
            eased.setDrawable(line);
        } else {
            layers.setDrawableByLayerId(android.R.id.progress, ((EasedLine) line).release());
        }
    }

    private static final class Ease {
        private float from;
        private int to;
        private long start;
        private long length;
        private long movedAt = -1L;

        void follow(Drawable line, int level) {
            int spot = spot(line, level);
            if (spot == to && movedAt >= 0L) return;
            long now = SystemClock.uptimeMillis();
            float shown = shown(now);
            long since = movedAt < 0L ? Long.MAX_VALUE : now - movedAt;
            movedAt = now;
            start = now;
            to = spot;
            if (spot < shown || since > EASE_MAX_MS) {
                from = spot;
                length = 0L;
            } else {
                from = shown;
                length = since;
            }
        }

        float shown(long now) {
            if (length <= 0L || now >= start + length) return to;
            return from + (to - from) * ((now - start) / (float) length);
        }

        boolean moving(long now) {
            return now < start + length;
        }

        private static int spot(Drawable line, int level) {
            Drawable.Callback up = line.getCallback();
            if (up instanceof Drawable) up = ((Drawable) up).getCallback();
            if (!(up instanceof ProgressBar)) return level;
            ProgressBar bar = (ProgressBar) up;
            int range = bar.getMax() - bar.getMin();
            if (range <= 0) return level;
            return Math.round((bar.getProgress() - bar.getMin()) * 10000f / range);
        }
    }

    static final class EasedLine extends DrawableWrapper {
        private final Ease ease = new Ease();

        EasedLine() {
            super(null);
        }

        @Override
        public void draw(Canvas canvas) {
            Drawable line = getDrawable();
            if (line == null) return;
            long now = SystemClock.uptimeMillis();
            line.setLevel(Math.round(ease.shown(now)));
            line.draw(canvas);
            if (ease.moving(now)) invalidateSelf();
        }

        @Override
        protected boolean onLevelChange(int level) {
            ease.follow(this, level);
            invalidateSelf();
            return true;
        }

        float behind(long now) {
            return (ease.shown(now) - getLevel()) / 10000f;
        }

        Drawable release() {
            Drawable line = getDrawable();
            setDrawable(null);
            if (line != null) line.setLevel(getLevel());
            return line;
        }
    }

    static final class Thumb extends GradientDrawable {
        @Override
        public void draw(Canvas canvas) {
            float shift = shift();
            if (shift == 0f) {
                super.draw(canvas);
                return;
            }
            int saved = canvas.save();
            canvas.translate(shift, 0f);
            super.draw(canvas);
            canvas.restoreToCount(saved);
        }

        float shift() {
            if (!(getCallback() instanceof SeekBar)) return 0f;
            SeekBar bar = (SeekBar) getCallback();
            Drawable track = bar.getProgressDrawable();
            if (!(track instanceof LayerDrawable)) return 0f;
            Drawable line = ((LayerDrawable) track).findDrawableByLayerId(android.R.id.progress);
            if (!(line instanceof EasedLine)) return 0f;
            float behind = ((EasedLine) line).behind(SystemClock.uptimeMillis());
            if (behind == 0f) return 0f;
            int room = bar.getWidth() - bar.getPaddingLeft() - bar.getPaddingRight()
                    - getIntrinsicWidth() + 2 * bar.getThumbOffset();
            float shift = behind * room;
            return bar.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL ? -shift : shift;
        }
    }

    static String time(long milliseconds) {
        long seconds = Math.max(0L, milliseconds) / 1000L;
        long hours = seconds / 3600L;
        long minutes = seconds / 60L % 60L;
        Locale locale = Locale.getDefault();
        return hours > 0
                ? String.format(locale, "%d:%02d:%02d", hours, minutes, seconds % 60L)
                : String.format(locale, "%d:%02d", minutes, seconds % 60L);
    }

    static String text(int progress, int max) {
        return time(played(progress, max)) + " / " + time(max);
    }

    private static int played(int progress, int max) {
        return Math.max(0, Math.min(progress, max));
    }

    private static Tracker trackerOf(SeekBar bar) {
        synchronized (TRACKERS) {
            WeakReference<Tracker> held = TRACKERS.get(bar);
            return held == null ? null : held.get();
        }
    }

    private static boolean ordinaryReel(View bar) {
        View container = containerOf(bar);
        if (container == null) return false;
        synchronized (REELS) {
            return Boolean.TRUE.equals(REELS.get(container));
        }
    }

    private static View containerOf(View bar) {
        ViewParent parent = bar.getParent();
        synchronized (REELS) {
            for (int i = 0; i < TAG_REACH && parent instanceof View; i++) {
                if (REELS.containsKey(parent)) return (View) parent;
                parent = parent.getParent();
            }
        }
        return null;
    }

    private static List<SeekBar> barsIn(View container) {
        List<SeekBar> bars = new ArrayList<>(1);
        collectBars(container, TAG_REACH, bars);
        List<SeekBar> own = new ArrayList<>(bars.size());
        for (SeekBar bar : bars) {
            if (containerOf(bar) == container) own.add(bar);
        }
        return own;
    }

    private static void collectBars(View view, int depth, List<SeekBar> bars) {
        if (depth <= 0 || !(view instanceof ViewGroup)) return;
        ViewGroup group = (ViewGroup) view;
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child instanceof SeekBar) bars.add((SeekBar) child);
            else collectBars(child, depth - 1, bars);
        }
    }

    private static Tracker track(SeekBar bar, BooleanSupplier on) {
        Tracker tracker = new Tracker(create(bar), on);
        ((State) tracker.label.getTag()).bound = reelOf(bar);
        synchronized (TRACKERS) {
            TRACKERS.put(bar, new WeakReference<>(tracker));
        }
        bar.addOnLayoutChangeListener(tracker);
        bar.addOnAttachStateChangeListener(tracker);
        if (bar.isAttachedToWindow()) tracker.watch(bar);
        return tracker;
    }

    private static TextView create(SeekBar bar) {
        Context context = bar.getContext();
        float density = context.getResources().getDisplayMetrics().density;
        int gap = Math.round(GAP_DP * density);
        TextView label = new TextView(context);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, TEXT_SP);
        label.setTypeface(Typeface.DEFAULT_BOLD);
        label.setTextColor(Color.WHITE);
        label.setShadowLayer(2f * density, 0f, 0.5f * density, 0x99000000);
        label.setSingleLine(true);
        label.setIncludeFontPadding(false);
        label.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        label.setPadding(gap, gap / 2, gap, gap / 2);
        label.setClickable(false);
        label.setLongClickable(false);
        label.setFocusable(false);
        label.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_YES);
        label.setVisibility(View.GONE);
        label.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        label.setTag(new State(bar));
        return label;
    }

    private static SeekBar barOf(TextView label) {
        return ((State) label.getTag()).bar.get();
    }

    private static void show(SeekBar bar, ViewGroup parent, TextView label, int progress, int max) {
        State state = (State) label.getTag();
        String reel = reelOf(bar);
        if (max != state.max || !Objects.equals(reel, state.reel)) {
            state.max = max;
            state.reel = reel;
            state.text = null;
            state.width = widthFor(label, max);
        }
        String text = text(progress, max);
        boolean changed = !text.equals(state.text);
        if (changed) {
            state.text = text;
            label.setText(text);
            label.setContentDescription(String.format(Locale.getDefault(), "%s of %s", time(played(progress, max)), time(max)));
        }
        Host host = bar.getWidth() > 0 && bar.getHeight() > 0 ? hostFor(bar, parent, label, state.width) : null;
        if (host == null || !claim(host.view, label)) {
            hide(bar, label);
            return;
        }
        attach(host, label, state);
        if (state.overlay == null) {
            if (state.described) undescribe(bar, state);
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && (changed || !state.described)) {
            bar.setStateDescription(label.getContentDescription());
            state.described = true;
        }
        place(bar, host, label, state);
        state.wanted = true;
        follow(bar, label);
    }

    private static void follow(SeekBar bar, TextView label) {
        State state = (State) label.getTag();
        ViewGroup holder = holderOf(label);
        if (holder == null) return;
        if (!under(bar, holder) || !ordinaryReel(bar)) {
            remove(bar, label);
            return;
        }
        float alpha = alphaUpTo(bar, holder);
        boolean visible = state.wanted && bar.isShown() && !bar.isPressed() && alpha > 0f;
        int visibility = visible ? View.VISIBLE : View.GONE;
        if (label.getVisibility() != visibility) label.setVisibility(visibility);
        if (visible && label.getAlpha() != alpha) label.setAlpha(alpha);
    }

    private static ViewGroup holderOf(TextView label) {
        State state = (State) label.getTag();
        ViewParent parent = label.getParent();
        if (parent == null) return null;
        if (state.overlay != null) return state.overlay.get();
        return parent instanceof ViewGroup ? (ViewGroup) parent : null;
    }

    private static boolean under(View bar, ViewGroup holder) {
        ViewParent parent = bar.getParent();
        for (int i = 0; i <= HOST_REACH && parent != null; i++) {
            if (parent == holder) return true;
            parent = parent.getParent();
        }
        return false;
    }

    private static float alphaUpTo(View bar, ViewGroup holder) {
        float alpha = 1f;
        View view = bar;
        while (view != null && view != holder) {
            alpha *= view.getAlpha();
            ViewParent parent = view.getParent();
            view = parent instanceof View ? (View) parent : null;
        }
        return alpha;
    }

    private static boolean claim(ViewGroup host, TextView label) {
        TextView other;
        synchronized (HELD) {
            WeakReference<TextView> held = HELD.get(host);
            other = held == null ? null : held.get();
        }
        if (other != null && other != label && holderOf(other) == host) {
            SeekBar otherBar = barOf(other);
            boolean showing = ((State) other.getTag()).wanted && otherBar != null && otherBar.isShown()
                    && under(otherBar, host);
            if (showing) return false;
            remove(otherBar, other);
        }
        return true;
    }

    private static Host hostFor(SeekBar bar, ViewGroup parent, TextView label, int width) {
        label.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        int needed = label.getMeasuredHeight() + Math.round(GAP_DP * bar.getResources().getDisplayMetrics().density);
        int left = bar.getLeft();
        int top = bar.getTop() + Math.round(bar.getTranslationY());
        ViewGroup view = parent;
        for (int i = 0; i < HOST_REACH; i++) {
            int room = top + bar.getPaddingTop() - view.getScrollY();
            if (i == 0 && view instanceof FrameLayout && room - view.getPaddingTop() >= needed) {
                return new Host(view, left, top, true);
            }
            if (room >= needed) return new Host(view, left, top, false);
            ViewParent up = view.getParent();
            if (!(up instanceof ViewGroup)) return null;
            left += view.getLeft() + Math.round(view.getTranslationX()) - view.getScrollX();
            top += view.getTop() + Math.round(view.getTranslationY()) - view.getScrollY();
            view = (ViewGroup) up;
        }
        return null;
    }

    private static int movedBy(SeekBar bar) {
        int moved = Math.round(bar.getTranslationY());
        ViewParent parent = bar.getParent();
        for (int i = 0; i < HOST_REACH && parent instanceof View; i++) {
            View view = (View) parent;
            moved += Math.round(view.getTranslationY()) - view.getScrollY();
            parent = view.getParent();
        }
        return moved;
    }

    static void applyVerticalOffset(SeekBar bar, boolean active) {
        if (bar == null) return;
        int offsetDp = active ? Pref.reelSeekBarOffsetDp() : 0;
        float shiftPx = offsetDp == 0 ? 0f : -offsetDp * bar.getResources().getDisplayMetrics().density;
        if (shiftPx != 0f) unclipAncestors(bar, 2);
        if (bar.getTranslationY() != shiftPx) bar.setTranslationY(shiftPx);
    }

    private static void unclipAncestors(View view, int depth) {
        ViewParent parent = view.getParent();
        for (int i = 0; i < depth && parent instanceof ViewGroup; i++) {
            ViewGroup group = (ViewGroup) parent;
            if (group.getClipChildren()) group.setClipChildren(false);
            if (group.getClipToPadding()) group.setClipToPadding(false);
            parent = group.getParent();
        }
    }

    private static void attach(Host host, TextView label, State state) {
        if (host.child) {
            if (label.getParent() != host.view || state.overlay != null) {
                detach(label, state);
                host.view.addView(label, new FrameLayout.LayoutParams(
                        state.width, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM | Gravity.END));
            }
        } else {
            ViewGroup current = state.overlay == null ? null : state.overlay.get();
            if (current != host.view || label.getParent() == null) {
                detach(label, state);
                label.setLayoutParams(new ViewGroup.LayoutParams(state.width, ViewGroup.LayoutParams.WRAP_CONTENT));
                host.view.getOverlay().add(label);
                state.overlay = new WeakReference<>(host.view);
            }
        }
        synchronized (HELD) {
            HELD.put(host.view, new WeakReference<>(label));
        }
    }

    private static void detach(TextView label, State state) {
        ViewGroup holder = holderOf(label);
        ViewGroup host = state.overlay == null ? null : state.overlay.get();
        if (host != null) host.getOverlay().remove(label);
        state.overlay = null;
        ViewParent current = label.getParent();
        if (current instanceof ViewGroup) ((ViewGroup) current).removeView(label);
        if (holder != null) {
            synchronized (HELD) {
                WeakReference<TextView> held = HELD.get(holder);
                if (held != null && held.get() == label) HELD.remove(holder);
            }
        }
    }

    private static void remove(SeekBar bar, TextView label) {
        State state = (State) label.getTag();
        if (bar != null) updateThumb(bar, state, false);
        state.text = null;
        state.wanted = false;
        label.setVisibility(View.GONE);
        if (bar != null && state.described) undescribe(bar, state);
        detach(label, state);
    }

    private static void place(SeekBar bar, Host host, TextView label, State state) {
        int gap = Math.round(GAP_DP * bar.getResources().getDisplayMetrics().density);
        boolean rtl = bar.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
        if (host.child) {
            ViewGroup parent = host.view;
            FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) label.getLayoutParams();
            int bottom = (parent.getHeight() - parent.getPaddingBottom() - bar.getBottom())
                    + bar.getHeight() - bar.getPaddingTop() + gap;
            int end = rtl
                    ? bar.getLeft() + bar.getPaddingLeft() - parent.getPaddingLeft()
                    : parent.getWidth() - parent.getPaddingRight() - bar.getRight() + bar.getPaddingRight();
            end = Math.max(0, end);
            bottom = Math.max(0, bottom);
            if (params.width != state.width || params.bottomMargin != bottom || params.getMarginEnd() != end
                    || params.gravity != (Gravity.BOTTOM | Gravity.END)) {
                params.width = state.width;
                params.bottomMargin = bottom;
                params.setMarginEnd(end);
                params.gravity = Gravity.BOTTOM | Gravity.END;
                label.setLayoutParams(params);
            }
            if (label.getTranslationY() != bar.getTranslationY()) {
                label.setTranslationY(bar.getTranslationY());
            }
            return;
        }
        if (label.getTranslationY() != 0f) label.setTranslationY(0f);
        ViewGroup.LayoutParams params = label.getLayoutParams();
        if (params != null && params.width != state.width) {
            params.width = state.width;
            label.setLayoutParams(params);
        }
        label.measure(View.MeasureSpec.makeMeasureSpec(state.width, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        int height = label.getMeasuredHeight();
        int left = rtl
                ? host.barLeft + bar.getPaddingLeft()
                : host.barLeft + bar.getWidth() - bar.getPaddingRight() - state.width;
        int top = Math.max(0, host.barTop + bar.getPaddingTop() - gap - height);
        label.layout(left, top, left + state.width, top + height);
    }

    private static int widthFor(TextView label, int max) {
        String longest = text(max, max);
        Paint paint = label.getPaint();
        float width = paint.measureText(longest);
        for (char digit = '0'; digit <= '9'; digit++) {
            width = Math.max(width, paint.measureText(withDigits(longest, digit)));
        }
        return (int) Math.ceil(width) + label.getPaddingLeft() + label.getPaddingRight() + 1;
    }

    private static String withDigits(String text, char digit) {
        StringBuilder out = new StringBuilder(text.length());
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            out.append(Character.isDigit(c) ? digit : c);
        }
        return out.toString();
    }

    static String reelOf(View bar) {
        return reelOfContainer(containerOf(bar));
    }

    @Nullable
    static String reelOfContainer(@Nullable View container) {
        if (container == null) return null;
        synchronized (REELS) {
            String bound = BOUND.get(container);
            if (bound != null) return bound;
        }
        Object tag = container.getTag();
        return tag instanceof String && ((String) tag).startsWith(REEL_TAG_PREFIX) ? (String) tag : null;
    }

    private static void hide(SeekBar bar, TextView label) {
        State state = (State) label.getTag();
        state.text = null;
        state.wanted = false;
        label.setVisibility(View.GONE);
        if (state.described) undescribe(bar, state);
    }

    private static void undescribe(SeekBar bar, State state) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) bar.setStateDescription(null);
        state.described = false;
    }

    private static void hideAfterFailure(TextView label) {
        if (label == null) return;
        try {
            State state = (State) label.getTag();
            SeekBar bar = state.bar.get();
            if (bar != null) updateThumb(bar, state, false);
            state.wanted = false;
            label.setVisibility(View.GONE);
        } catch (RuntimeException alsoFailed) {
            Logger.printException(() -> "ReelTimeLabel hideAfterFailure", alsoFailed);
        }
    }
}
