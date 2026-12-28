/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.shared.settings.preference;

import android.animation.ValueAnimator;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.StateListDrawable;
import android.os.SystemClock;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.widget.ListAdapter;
import android.widget.ListView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * Touch feedback of the rows of a settings list.
 * <p>
 * The list selector and the ripple of a row are lit by the pressed and focused states that the list gives them,
 * and stay lit for as long as the list does not clear those states, which some devices fail to do after a tap.
 * This highlight follows the touches of the list instead: it lights the row under the finger, and fades out by
 * its own clock once the finger lifts, moves away or the touch is cancelled, so it can never stay lit.
 * <p>
 * It draws above the list, never on a row view that the list can recycle. The selector of the list is only
 * shown for keyboard navigation, where the row with the focus has to stay lit.
 */
final class PreferenceRowHighlight extends Drawable implements Runnable, View.OnKeyListener {
    private static final long ENTER_MS = 60;
    private static final long EXIT_MS = 180;
    /** Alpha of the highlight over the row, on the foreground color of the theme. */
    private static final int TINT_ALPHA = 0x20;

    private final ListView list;
    private final Paint paint = new Paint();
    private final int touchSlop;
    private final Runnable showCallback = this::show;

    /** Row under the finger, or null if no row is pressed or lit. */
    @Nullable
    private View row;
    private float downX;
    private float downY;
    /** If the row is lit once the finger has stayed on it, as a touch that starts a scroll lights nothing. */
    private boolean showPending;
    private boolean animate;
    /** Time the row was lit at, or 0 if it's not lit. */
    private long shownAt;
    /** Time the fade out starts at, or 0 while the finger is on the row. */
    private long releasedAt;
    /** If the last input of the list was a touch. The selector of the list is hidden then. */
    private boolean touched;

    private PreferenceRowHighlight(ListView list, int foregroundColor) {
        this.list = list;
        paint.setColor(foregroundColor | 0xFF000000);
        touchSlop = ViewConfiguration.get(list.getContext()).getScaledTouchSlop();
    }

    /**
     * Gives the list this highlight as its only touch feedback.
     *
     * @param foregroundColor Color of the text of the rows.
     * @param touchListener   Listener of the list, which gets every touch after the highlight.
     */
    static void attach(ListView list, int foregroundColor, View.OnTouchListener touchListener) {
        PreferenceRowHighlight highlight = new PreferenceRowHighlight(list, foregroundColor);
        list.setSelector(highlight.new FocusSelector());
        list.setOnKeyListener(highlight);
        list.setOnTouchListener((view, event) -> {
            highlight.onTouch(event);
            return touchListener.onTouch(view, event);
        });
    }

    private void onTouch(MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN -> press(event);
            case MotionEvent.ACTION_MOVE -> {
                if (row != null && (Math.abs(event.getX() - downX) > touchSlop
                        || Math.abs(event.getY() - downY) > touchSlop)) {
                    release(false);
                }
            }
            // A tap can end before the row is lit.
            case MotionEvent.ACTION_UP -> release(true);
            case MotionEvent.ACTION_POINTER_DOWN, MotionEvent.ACTION_CANCEL -> release(false);
        }
    }

    private void press(MotionEvent event) {
        if (!touched) {
            touched = true;
            list.invalidate();
        }
        stop();

        ListAdapter adapter = list.getAdapter();
        final int position = list.pointToPosition((int) event.getX(), (int) event.getY());
        if (adapter == null || position == ListView.INVALID_POSITION || !adapter.isEnabled(position)) {
            return;
        }

        row = list.getChildAt(position - list.getFirstVisiblePosition());
        if (row == null) {
            return;
        }
        animate = ValueAnimator.areAnimatorsEnabled();
        downX = event.getX();
        downY = event.getY();
        showPending = true;
        list.postDelayed(showCallback, ViewConfiguration.getTapTimeout());
    }

    /**
     * @param lightPendingRow If a row that is not lit yet is lit before it fades out.
     */
    private void release(boolean lightPendingRow) {
        if (!animate) {
            stop();
            return;
        }

        if (showPending) {
            list.removeCallbacks(showCallback);
            showPending = false;
            if (lightPendingRow) {
                show();
            }
        }

        if (shownAt == 0) {
            row = null;
        } else if (releasedAt == 0) {
            // A row that was just lit stays lit long enough to be seen.
            releasedAt = Math.max(SystemClock.uptimeMillis(), shownAt + ENTER_MS);
            run();
        }
    }

    private void show() {
        showPending = false;
        if (row == null || row.getParent() != list || !list.isAttachedToWindow()) {
            row = null;
            return;
        }

        shownAt = SystemClock.uptimeMillis();
        releasedAt = 0;
        setBounds(0, 0, list.getWidth(), list.getHeight());
        list.getOverlay().add(this);
        run();
    }

    private void stop() {
        list.removeCallbacks(showCallback);
        list.removeCallbacks(this);
        if (shownAt != 0) {
            list.getOverlay().remove(this);
        }
        showPending = false;
        shownAt = 0;
        releasedAt = 0;
        row = null;
    }

    /** Keep the release deadline independent of list state and changes to the system animation scale. */
    @Override
    public void run() {
        if (shownAt == 0) {
            return;
        }

        final long now = SystemClock.uptimeMillis();
        if (row == null || row.getParent() != list || !list.isAttachedToWindow()
                || (releasedAt != 0 && now - releasedAt >= EXIT_MS)) {
            stop();
            return;
        }

        invalidateSelf();
        list.removeCallbacks(this);
        // Nothing changes while the finger rests on a row that is fully lit.
        if (animate && (releasedAt != 0 || now - shownAt < ENTER_MS)) {
            list.postOnAnimation(this);
        }
    }

    @Override
    public void draw(@NonNull Canvas canvas) {
        View litRow = row;
        if (shownAt == 0 || litRow == null || litRow.getParent() != list) {
            return;
        }

        final long now = SystemClock.uptimeMillis();
        float strength = animate ? Math.min(1f, (now - shownAt) / (float) ENTER_MS) : 1f;
        if (releasedAt != 0 && now > releasedAt) {
            strength *= Math.max(0f, 1f - (now - releasedAt) / (float) EXIT_MS);
        }
        if (strength <= 0) {
            return;
        }

        paint.setAlpha((int) (TINT_ALPHA * strength));
        final int save = canvas.save();
        canvas.clipRect(list.getPaddingLeft(), list.getPaddingTop(),
                list.getWidth() - list.getPaddingRight(), list.getHeight() - list.getPaddingBottom());
        canvas.drawRect(litRow.getLeft(), litRow.getTop(), litRow.getRight(), litRow.getBottom(), paint);
        canvas.restoreToCount(save);
    }

    @Override
    public boolean onKey(View view, int keyCode, KeyEvent event) {
        if (touched) {
            touched = false;
            list.invalidate();
        }
        return false;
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

    /**
     * Selector of the list, which lights the row that has the focus of the keyboard.
     * It is not drawn after a touch, whatever state the list gives it.
     */
    private final class FocusSelector extends StateListDrawable {
        FocusSelector() {
            final int tint = (paint.getColor() & 0x00FFFFFF) | (TINT_ALPHA << 24);
            addState(new int[]{android.R.attr.state_focused}, new ColorDrawable(tint));
            addState(new int[0], new ColorDrawable(0));
        }

        @Override
        public void draw(@NonNull Canvas canvas) {
            if (!touched) {
                super.draw(canvas);
            }
        }
    }
}
