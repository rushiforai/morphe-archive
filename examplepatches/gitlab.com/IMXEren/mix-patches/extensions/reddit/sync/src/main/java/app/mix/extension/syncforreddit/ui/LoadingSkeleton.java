/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.ui;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.animation.Interpolator;
import android.view.animation.PathInterpolator;
import android.widget.ImageView;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import app.mix.extension.reddit.Diagnostics;
import app.mix.extension.syncforreddit.SyncTheme;

/**
 * Outlines of the rows an empty list is loading. Once the rows arrive, each outline moves and resizes to
 * the part of the row it stands for while that fades in. Drawn over Sync's refresh layout, which holds
 * the list. Used on the main thread only.
 */
@SuppressWarnings("unused")
public final class LoadingSkeleton extends Drawable implements ViewTreeObserver.OnPreDrawListener,
        View.OnAttachStateChangeListener {
    private static final String LOG_TAG = "MixPlaceholders";
    private static final long MORPH_MS = 380;
    private static final long SHIFT_MS = 350;
    /** How long the rows may take to appear once they have loaded. */
    private static final long FILL_MS = 600;
    /** The part of the morph after which the rows start showing through. */
    private static final float REVEAL_AT = .4f;
    private static final Interpolator EASE = new PathInterpolator(.4f, 0, .2f, 1);
    /** Each skeleton belongs to the overlay of its refresh layout. */
    private static final Map<View, WeakReference<LoadingSkeleton>> ACTIVE = new WeakHashMap<>();

    private final View refresh;
    private final ViewGroup list;
    private final SkeletonRows.Kind kind;
    private final Set<View> faded = new HashSet<>();
    private final Path path = new Path();
    private List<List<SkeletonShape>> rows;
    private List<Morph> morphs;
    private boolean shown;
    /** Whether a thread loads its post along with the comments. */
    private boolean withPost;
    private final long startedAt = SystemClock.uptimeMillis();
    private long loadedAt;
    private long morphAt;
    private float top = -1;
    private float topFrom;
    private float topTo;
    private long topAt;

    private LoadingSkeleton(View refresh, ViewGroup list, SkeletonRows.Kind kind) {
        this.refresh = refresh;
        this.list = list;
        this.kind = kind;
    }

    /** Called when a screen starts or stops loading its first rows. */
    public static void loading(View refresh, boolean loading) {
        if (refresh == null) return;
        LoadingSkeleton skeleton = of(refresh);
        if (!loading) {
            if (skeleton != null && skeleton.loadedAt == 0) skeleton.loadedAt = SystemClock.uptimeMillis();
            return;
        }
        if (skeleton != null) skeleton.remove("restarted");
        SkeletonRows.Kind kind = SkeletonRows.Kind.of(refresh);
        if (kind == null) return;
        skeleton = new LoadingSkeleton(refresh, kind.list(refresh), kind);
        ACTIVE.put(refresh, new WeakReference<>(skeleton));
        ((ViewGroup) refresh).getOverlay().add(skeleton);
        refresh.getViewTreeObserver().addOnPreDrawListener(skeleton);
        refresh.addOnAttachStateChangeListener(skeleton);
        refresh.postInvalidateOnAnimation();
    }

    /** Called when something else takes the place of the rows, such as an error. */
    public static void hide(View refresh) {
        LoadingSkeleton skeleton = refresh == null ? null : of(refresh);
        if (skeleton != null) skeleton.remove("replaced");
    }

    private static LoadingSkeleton of(View refresh) {
        WeakReference<LoadingSkeleton> skeleton = ACTIVE.get(refresh);
        return skeleton == null ? null : skeleton.get();
    }

    private void remove(String reason) {
        if (Diagnostics.tracing()) {
            long now = SystemClock.uptimeMillis();
            Diagnostics.trace(LOG_TAG, "kind=" + kind.name().toLowerCase(Locale.ROOT) + " end=" + reason
                    + " shown=" + shown + " withPost=" + withPost + " rows=" + faded.size()
                    + " loadMs=" + ((loadedAt == 0 ? now : loadedAt) - startedAt)
                    + " fillMs=" + (morphAt == 0 || loadedAt == 0 ? -1 : morphAt - loadedAt));
        }
        ACTIVE.remove(refresh);
        refresh.getViewTreeObserver().removeOnPreDrawListener(this);
        refresh.removeOnAttachStateChangeListener(this);
        ((ViewGroup) refresh).getOverlay().remove(this);
        for (View row : faded) row.setAlpha(1);
        faded.clear();
        showSpinner(true);
    }

    @Override
    public boolean onPreDraw() {
        long now = SystemClock.uptimeMillis();
        if (!refresh.isShown() || refresh.getWidth() == 0) {
            if (loadedAt != 0) remove("hidden");
            return true;
        }
        setBounds(0, 0, refresh.getWidth(), refresh.getHeight());
        List<View> content = kind.content(list, withPost);
        if (morphs == null) {
            if (content.isEmpty()) {
                if (loadedAt != 0 && now - loadedAt > FILL_MS) {
                    remove("empty");
                    return true;
                }
                if (!shown) {
                    showSpinner(false);
                    withPost = !kind.hasPost(list);
                    shown = true;
                }
                followTop(now);
            } else if (shown) {
                if (list.isLayoutRequested()) return true;
                endAnimations(list);
                for (int i = 0; i < list.getChildCount(); i++) {
                    list.getChildAt(i).setAlpha(1);
                    list.getChildAt(i).setTranslationY(0);
                }
                morphs = morphs(content);
                morphAt = now;
            } else if (loadedAt != 0) {
                remove("kept");
                return true;
            }
        }
        if (morphs != null) {
            float progress = (now - morphAt) / (float) MORPH_MS;
            if (progress >= 1) {
                remove("filled");
                return true;
            }
            float opacity = Math.max(0, (progress - REVEAL_AT) / (1 - REVEAL_AT));
            for (View row : content) {
                faded.add(row);
                row.setAlpha(opacity);
            }
        }
        refresh.postInvalidateOnAnimation();
        return true;
    }

    /** The outlines start below whatever is above the rows, and move with it. */
    private void followTop(long now) {
        float target = list.getTop() + kind.contentTop(list, withPost);
        if (top < 0) {
            top = topFrom = topTo = target;
        } else if (target != topTo) {
            topFrom = top;
            topTo = target;
            topAt = now;
        }
        float progress = Math.min(1, (now - topAt) / (float) SHIFT_MS);
        top = topFrom + (topTo - topFrom) * EASE.getInterpolation(progress);
    }

    @Override
    public void draw(Canvas canvas) {
        if (!shown || refresh.getWidth() == 0) return;
        int color = SyncTheme.text(refresh.getContext(), false);
        path.rewind();
        canvas.save();
        if (morphs == null) {
            if (rows == null) rows = kind.rows(refresh, withPost);
            canvas.clipRect(0, top, refresh.getWidth(), refresh.getHeight());
            canvas.drawColor(SyncTheme.background());
            for (List<SkeletonShape> row : rows) for (SkeletonShape shape : row) shape.addTo(path, 0, top);
            Shimmer.draw(canvas, color, path, refresh.getWidth(), 1);
        } else {
            float progress = Math.min(1, (SystemClock.uptimeMillis() - morphAt) / (float) MORPH_MS);
            float moved = EASE.getInterpolation(progress);
            for (Morph morph : morphs) morph.addTo(path, moved);
            canvas.clipRect(0, list.getTop() + kind.contentTop(list, withPost), refresh.getWidth(), refresh.getHeight());
            Shimmer.draw(canvas, color, path, refresh.getWidth(),
                    1 - Math.max(0, (progress - REVEAL_AT) / (1 - REVEAL_AT)));
        }
        canvas.restore();
    }

    private List<Morph> morphs(List<View> content) {
        if (rows == null) rows = kind.rows(refresh, withPost);
        List<Morph> all = new ArrayList<>();
        for (int i = 0; i < Math.max(rows.size(), content.size()); i++) {
            if (i >= content.size()) {
                // Outlines without a row end up below the last one.
                View last = content.get(content.size() - 1);
                float below = SkeletonShape.bottom(rows.get(content.size() - 1));
                for (SkeletonShape shape : rows.get(i)) {
                    all.add(new Morph(shape.moved(top), shape.moved(last.getHeight() - below), last));
                }
                continue;
            }
            View row = content.get(i);
            List<SkeletonShape> parts = SkeletonShape.partsOf(row);
            if (i >= rows.size()) {
                for (SkeletonShape part : parts) all.add(new Morph(null, part, row));
                continue;
            }
            pair(rows.get(i), parts, row, all);
        }
        return all;
    }

    /** Pairs outlines with parts of the same type in order. Any left over split from or join the nearest. */
    private void pair(List<SkeletonShape> outlines, List<SkeletonShape> parts, View row, List<Morph> all) {
        if (parts.isEmpty()) return;
        List<SkeletonShape> left = new ArrayList<>(parts);
        for (SkeletonShape outline : outlines) {
            SkeletonShape match = null;
            for (SkeletonShape part : left) {
                if (part.type == outline.type) {
                    match = part;
                    break;
                }
            }
            if (match != null) left.remove(match);
            else match = outline.nearest(parts);
            all.add(new Morph(outline.moved(top), match, row));
        }
        for (SkeletonShape part : left) all.add(new Morph(part.nearest(outlines).moved(top), part, row));
    }

    private void showSpinner(boolean show) {
        ViewGroup group = (ViewGroup) refresh;
        for (int i = 0; i < group.getChildCount(); i++) {
            if (group.getChildAt(i) instanceof ImageView) group.getChildAt(i).setAlpha(show ? 1 : 0);
        }
    }

    @Override
    public void onViewAttachedToWindow(View view) {
    }

    @Override
    public void onViewDetachedFromWindow(View view) {
        remove("closed");
    }

    @Override
    public void setAlpha(int alpha) {
    }

    @Override
    public void setColorFilter(ColorFilter filter) {
    }

    @SuppressWarnings("deprecation") // Abstract in Drawable, so it must be implemented.
    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }

    /** Replaced by the patch: finishes the list's own animations at once, as they would move the rows. */
    private static void endAnimations(ViewGroup list) {
        throw new IllegalStateException();
    }

    /** An outline on its way to a part of a row, which can itself be moving. */
    private final class Morph {
        private final SkeletonShape from;
        private final SkeletonShape to;
        private final View row;

        Morph(SkeletonShape from, SkeletonShape to, View row) {
            this.from = from;
            this.to = to;
            this.row = row;
        }

        void addTo(Path path, float progress) {
            float x = list.getLeft() + row.getLeft();
            float y = list.getTop() + row.getTop();
            if (from == null) {
                to.addTo(path, x, y);
                return;
            }
            RectF a = from.bounds;
            RectF b = to.bounds;
            float radius = mix(from.radius, to.radius, progress);
            path.addRoundRect(mix(a.left, b.left + x, progress), mix(a.top, b.top + y, progress),
                    mix(a.right, b.right + x, progress), mix(a.bottom, b.bottom + y, progress),
                    radius, radius, Path.Direction.CW);
        }

        private float mix(float start, float end, float progress) {
            return start + (end - start) * progress;
        }
    }
}
