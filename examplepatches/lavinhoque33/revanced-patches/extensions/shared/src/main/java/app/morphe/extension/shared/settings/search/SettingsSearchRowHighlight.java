/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04
 * Written by lavin33, 2026-12-04
 */

package app.morphe.extension.shared.settings.search;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.os.SystemClock;
import android.preference.Preference;
import android.view.View;
import android.widget.ListAdapter;
import android.widget.ListView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/** Draws above the native list, never on a child view that ListView can recycle. */
@SuppressWarnings("deprecation")
final class SettingsSearchRowHighlight extends Drawable implements Runnable, View.OnAttachStateChangeListener {
    private static final long SETTLE_MS = 160;
    private static final long SHOW_MS = 2_400;
    private static final long TIMEOUT_MS = 5_000;

    @Nullable
    private static SettingsSearchRowHighlight activeHighlight;

    private final ListView list;
    private final Preference preference;
    private final int position;
    private final boolean animate;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Rect rowBounds = new Rect();
    private final Rect viewport = new Rect();
    private final float density;

    @Nullable
    private View stableRow;
    private long stableSince;
    private long started;
    private int strength;

    SettingsSearchRowHighlight(ListView list, Preference preference, int position, boolean animate, int color) {
        this.list = list;
        this.preference = preference;
        this.position = position;
        this.animate = animate;
        density = list.getResources().getDisplayMetrics().density;
        paint.setColor(color);
        paint.setStrokeWidth(2 * density);
    }

    boolean isTargetFullyVisible() {
        return targetRow() != null;
    }

    void start() {
        if (!list.isAttachedToWindow()) return;
        if (activeHighlight != null) activeHighlight.stop();
        activeHighlight = this;
        started = SystemClock.uptimeMillis();
        // The overlay draws at list coordinates, not the coordinates of a recycled preference row.
        setBounds(0, 0, list.getWidth(), list.getHeight());
        list.getOverlay().add(this);
        list.addOnAttachStateChangeListener(this);
        run();
    }

    private void stop() {
        if (activeHighlight == this) activeHighlight = null;
        list.removeCallbacks(this);
        list.removeOnAttachStateChangeListener(this);
        list.getOverlay().remove(this);
        stableRow = null;
        strength = 0;
    }

    @Override
    public void run() {
        long now = SystemClock.uptimeMillis();
        boolean focused = list.hasWindowFocus();
        if (!focused) {
            // A newly opened settings dialog may lay out before its window is in front.
            stableRow = null;
            strength = 0;
        }

        if (now - started >= TIMEOUT_MS || (focused && !advance(now))) {
            stop();
            return;
        }
        setBounds(0, 0, list.getWidth(), list.getHeight());
        invalidateSelf();
        list.postOnAnimation(this);
    }

    boolean advance(long now) {
        View row = targetRow();
        if (row == null) {
            // Before the selection or smooth scroll completes, the row may not have been laid out yet.
            boolean wasVisible = strength > 0;
            stableRow = null;
            strength = 0;
            return !wasVisible;
        }

        if (!hasStableBounds(row)) {
            stableRow = row;
            rowBounds.set(row.getLeft(), row.getTop(), row.getRight(), row.getBottom());
            viewport.set(list.getPaddingLeft(), list.getPaddingTop(),
                    list.getWidth() - list.getPaddingRight(), list.getHeight() - list.getPaddingBottom());
            stableSince = now;
            strength = 0;
            return true;
        }

        long elapsed = now - stableSince - SETTLE_MS;
        if (elapsed < 0) return true;
        if (elapsed >= SHOW_MS) return false;

        // Wall-clock timing keeps the outline visible when the system animator scale is zero.
        strength = 255;
        if (animate) {
            double pulse = (1 + Math.cos(Math.PI * elapsed / 450)) / 2;
            strength = 175 + (int) (80 * pulse);
            long fade = SHOW_MS - elapsed;
            if (fade < 320) strength = (int) (strength * fade / 320);
        }
        return true;
    }

    @Override
    public void draw(@NonNull Canvas canvas) {
        if (strength == 0) return;
        View row = targetRow();
        if (row == null || !hasStableBounds(row)) return;

        int saved = canvas.save();
        canvas.clipRect(viewport);
        float left = rowBounds.left + 4 * density;
        float right = rowBounds.right - 4 * density;
        float top = rowBounds.top + 2 * density;
        float bottom = rowBounds.bottom - 2 * density;

        paint.setStyle(Paint.Style.FILL);
        paint.setAlpha(strength / 5);
        canvas.drawRoundRect(left, top, right, bottom, 9 * density, 9 * density, paint);
        paint.setStyle(Paint.Style.STROKE);
        paint.setAlpha(strength);
        canvas.drawRoundRect(left, top, right, bottom, 9 * density, 9 * density, paint);
        canvas.restoreToCount(saved);
    }

    @Nullable
    private View targetRow() {
        ListAdapter adapter = list.getAdapter();
        int childIndex = position - list.getFirstVisiblePosition();
        if (adapter == null || childIndex < 0 || position >= adapter.getCount()
                || adapter.getItem(position) != preference) return null;

        View row = list.getChildAt(childIndex);
        if (row == null) return null;

        int top = list.getPaddingTop();
        int bottom = list.getHeight() - list.getPaddingBottom();
        boolean fullyVisible = row.getTop() >= top && row.getBottom() <= bottom;
        boolean fillsViewport = row.getTop() <= top + 4 * density && row.getBottom() >= bottom;
        return fullyVisible || fillsViewport ? row : null;
    }

    private boolean hasStableBounds(View row) {
        return stableRow == row
                && rowBounds.left == row.getLeft() && rowBounds.top == row.getTop()
                && rowBounds.right == row.getRight() && rowBounds.bottom == row.getBottom()
                && viewport.left == list.getPaddingLeft() && viewport.top == list.getPaddingTop()
                && viewport.right == list.getWidth() - list.getPaddingRight()
                && viewport.bottom == list.getHeight() - list.getPaddingBottom();
    }

    @Override
    public void onViewAttachedToWindow(View view) {
    }

    @Override
    public void onViewDetachedFromWindow(View view) {
        stop();
    }

    @Override
    public void setAlpha(int alpha) {
    }

    @Override
    public void setColorFilter(@Nullable ColorFilter colorFilter) {
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
