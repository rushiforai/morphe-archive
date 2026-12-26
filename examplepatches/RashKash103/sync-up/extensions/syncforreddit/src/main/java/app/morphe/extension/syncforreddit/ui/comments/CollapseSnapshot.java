package app.morphe.extension.syncforreddit.ui.comments;

import android.animation.ValueAnimator;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import app.morphe.extension.shared.Logger;

/**
 * The body of a comment being collapsed, kept on the screen while the fold closes over it.
 *
 * <p>With Sync's *Collapse parent comment* on, collapsing takes the tapped comment's own body
 * away in the layout pass itself, before any animator runs, so the space it leaves is empty from
 * the first frame while the rows below take the fold to close it. Where the body is a picture
 * that is a screen-high blank. Nothing can animate the body itself: the row has already been
 * bound again without it.
 *
 * <p>So a picture is taken of the comments the moment Sync says a collapse is about to happen,
 * while the row still shows its body, and for the length of the fold that picture is drawn in
 * the gaps between the rows, and nowhere else. In each gap it is moved with the row below it,
 * so what is drawn just above a row is always what used to be just above that row: the body
 * going up under the comment it belonged to as the rows rise, and at the end nothing but the
 * gutter that is really there. Nothing is ever switched off part way, which is what made the
 * gutter appear in a single frame when the picture stood still and stopped below a size.
 */
public final class CollapseSnapshot {
    private CollapseSnapshot() {}

    /** How long Sync's fold runs, before the animator scale. */
    private static final long FOLD_MS = 180;

    public static boolean isPatchIncluded() {
        return false;
    }

    /** Asked as a thread is about to collapse a comment, before anything is laid out again. */
    public static void collapsing(Object fragment) {
        if (!isPatchIncluded()) return;
        try {
            View list = recyclerOf(fragment);
            if (list == null || list.getWidth() <= 0 || list.getHeight() <= 0
                    || !list.isAttachedToWindow()) {
                return;
            }
            Bitmap picture = Bitmap.createBitmap(list.getWidth(), list.getHeight(),
                    Bitmap.Config.ARGB_8888);
            list.draw(new Canvas(picture));
            Curtain curtain = new Curtain(list, picture);
            if (list instanceof ViewGroup) {
                ViewGroup rows = (ViewGroup) list;
                for (int at = 0; at < rows.getChildCount(); at++) {
                    View row = rows.getChildAt(at);
                    curtain.was.put(row, Math.round(row.getTop() + row.getTranslationY()));
                }
            }
            curtain.start();
        } catch (Throwable ex) {
            Logger.printInfo(() -> "comments: could not keep the collapsing body: " + ex);
        }
    }

    @Nullable
    private static View recyclerOf(Object fragment) {
        for (Class<?> on = fragment.getClass(); on != null; on = on.getSuperclass()) {
            try {
                Field field = on.getDeclaredField("mRecyclerView");
                field.setAccessible(true);
                Object value = field.get(fragment);
                return value instanceof View ? (View) value : null;
            } catch (NoSuchFieldException ignored) {
                // Further up.
            } catch (Throwable ex) {
                return null;
            }
        }
        return null;
    }

    /** The picture, drawn over the list in its gaps for the length of one fold. */
    private static final class Curtain extends Drawable {
        private final View list;
        private final Bitmap picture;
        private final List<Rect> gaps = new ArrayList<>();
        private final List<Integer> shifts = new ArrayList<>();
        /** Where each row's top was drawn as the picture was taken. */
        final java.util.Map<View, Integer> was = new java.util.IdentityHashMap<>();
        private final long until;
        private boolean done;
        private ViewTreeObserver.OnPreDrawListener listening;

        Curtain(View list, Bitmap picture) {
            this.list = list;
            this.picture = picture;
            float scale = Build.VERSION.SDK_INT >= 33 ? ValueAnimator.getDurationScale() : 1f;
            this.until = SystemClock.uptimeMillis() + (long) (FOLD_MS * 3 * Math.max(1f, scale))
                    + 150;
            setBounds(0, 0, list.getWidth(), list.getHeight());
        }

        void start() {
            list.getOverlay().add(this);
            listening = () -> {
                try {
                    if (!done) measure();
                } catch (Throwable ex) {
                    finish();
                }
                return true;
            };
            list.getViewTreeObserver().addOnPreDrawListener(listening);
        }

        /** Finds the gaps between the rows as they are drawn this frame, and the row below each. */
        private void measure() {
            gaps.clear();
            shifts.clear();
            if (SystemClock.uptimeMillis() > until || !(list instanceof ViewGroup)) {
                finish();
                return;
            }
            ViewGroup rows = (ViewGroup) list;
            List<int[]> drawn = new ArrayList<>();
            for (int at = 0; at < rows.getChildCount(); at++) {
                View row = rows.getChildAt(at);
                if (row.getVisibility() != View.VISIBLE || row.getAlpha() < 0.05f) continue;
                int whole = Math.round(row.getTop() + row.getTranslationY());
                int top = whole;
                int bottom = top + row.getHeight();
                Rect clip = row.getClipBounds();
                if (clip != null) {
                    bottom = top + clip.bottom;
                    top = top + clip.top;
                }
                Integer then = was.get(row);
                // How far the row has moved since the picture was taken; a row the picture
                // never saw has nothing above it to draw.
                int moved = then == null || clip != null ? Integer.MIN_VALUE : whole - then;
                if (bottom > top) drawn.add(new int[] {top, bottom, moved});
            }
            Collections.sort(drawn, (a, b) -> Integer.compare(a[0], b[0]));
            int reach = Integer.MIN_VALUE;
            for (int[] span : drawn) {
                if (reach != Integer.MIN_VALUE && span[0] > reach && span[2] != Integer.MIN_VALUE) {
                    gaps.add(new Rect(0, reach, list.getWidth(), span[0]));
                    shifts.add(span[2]);
                }
                reach = Math.max(reach, span[1]);
            }
            invalidateSelf();
            list.invalidate();
        }

        private void finish() {
            if (done) return;
            done = true;
            gaps.clear();
            shifts.clear();
            try {
                list.getOverlay().remove(this);
                list.getViewTreeObserver().removeOnPreDrawListener(listening);
            } catch (Throwable ignored) {
                // The list has gone with its window.
            }
            list.post(picture::recycle);
        }

        @Override
        public void draw(@NonNull Canvas canvas) {
            if (done || picture.isRecycled()) return;
            for (int at = 0; at < gaps.size(); at++) {
                canvas.save();
                canvas.clipRect(gaps.get(at));
                canvas.drawBitmap(picture, 0, shifts.get(at), null);
                canvas.restore();
            }
        }

        @Override public void setAlpha(int alpha) { }
        @Override public void setColorFilter(@Nullable ColorFilter filter) { }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }
}
