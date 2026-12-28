/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/commit/1d456c1
 * https://github.com/MorpheApp/morphe-patches/commit/ee26db0
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.extension.youtube.patches;

import android.animation.ValueAnimator;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.text.Layout;
import android.view.View;
import android.view.ViewTreeObserver;
import android.view.animation.AnimationUtils;
import android.widget.EditText;

import androidx.annotation.RequiresApi;

import app.morphe.extension.youtube.settings.Settings;

/** Draw after the text in both YouTube's custom field and the framework SearchView used by RVX. */
public final class SearchCursor extends Drawable implements View.OnAttachStateChangeListener,
        ViewTreeObserver.OnPreDrawListener {
    private final EditText field;
    private final Runnable nextFrame;
    private final SearchCursorMotion motion = new SearchCursorMotion();
    private final Rect padding = new Rect();
    private Drawable systemCursor;
    private Drawable cursor;
    private int originalAlpha;
    private int overlayAlpha = 255;

    public static void install(View view) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q || !(view instanceof EditText field)) return;

        SearchCursor overlay = new SearchCursor(field);
        field.addOnAttachStateChangeListener(overlay);
        if (field.isAttachedToWindow()) overlay.onViewAttachedToWindow(field);
    }

    private SearchCursor(EditText field) {
        this.field = field;
        nextFrame = field::invalidate;
    }

    @Override
    public void onViewAttachedToWindow(View view) {
        view.getViewTreeObserver().addOnPreDrawListener(this);
    }

    @Override
    public void onViewDetachedFromWindow(View view) {
        view.getViewTreeObserver().removeOnPreDrawListener(this);
        stop();
    }

    private boolean shouldAnimate() {
        return field.isFocused() && field.hasWindowFocus() && field.isShown()
                && field.getWindowVisibility() == View.VISIBLE && field.isCursorVisible()
                && field.getSelectionEnd() >= 0 && field.getSelectionStart() == field.getSelectionEnd()
                && field.getLayout() != null && Settings.ANIMATE_SEARCH_CURSOR.get()
                && Settings.ANIMATE_SEARCH_CURSOR.isAvailable() && ValueAnimator.areAnimatorsEnabled();
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    @Override
    public boolean onPreDraw() {
        Drawable drawable = shouldAnimate() ? field.getTextCursorDrawable() : null;
        if (drawable == systemCursor) return true;

        stop();
        if (drawable == null || drawable.getIntrinsicWidth() <= 0) return true;

        // Leave custom cursors that cannot be copied to Android. Never change the system cursor's bounds.
        ConstantState state = drawable.getConstantState();
        if (state == null) return true;

        cursor = state.newDrawable(field.getResources(), field.getContext().getTheme()).mutate();
        cursor.setState(drawable.getState());
        cursor.getPadding(padding);
        systemCursor = drawable.mutate();
        originalAlpha = systemCursor.getAlpha();
        systemCursor.setAlpha(0);
        field.getOverlay().add(this);
        field.invalidate();
        return true;
    }

    private void stop() {
        if (systemCursor == null) return;

        field.removeCallbacks(nextFrame);
        field.getOverlay().remove(this);
        systemCursor.setAlpha(originalAlpha);
        systemCursor = null;
        cursor = null;
        motion.reset();
        field.invalidate();
    }

    @Override
    public void draw(Canvas canvas) {
        Layout layout = field.getLayout();
        int offset = field.getSelectionEnd();
        if (layout == null || offset < 0 || offset > layout.getText().length()) return;

        int line = layout.getLineForOffset(offset);
        int top = field.getTotalPaddingTop();
        int left = field.getScrollX() + field.getCompoundPaddingLeft();
        int right = field.getScrollX() + field.getWidth() - field.getCompoundPaddingRight();
        int width = cursor.getIntrinsicWidth() - padding.left - padding.right;
        int target = Math.round(field.getTotalPaddingLeft() + layout.getPrimaryHorizontal(offset));
        int visibleTarget = Math.max(left, Math.min(right - width, target));
        motion.update(AnimationUtils.currentAnimationTimeMillis(), offset, visibleTarget);

        cursor.setBounds(0, top + layout.getLineTop(line) - padding.top,
                cursor.getIntrinsicWidth(), top + layout.getLineBottom(line) + padding.bottom);
        cursor.setAlpha(motion.alpha * originalAlpha * overlayAlpha / (255 * 255));
        int save = canvas.save();
        canvas.clipRect(left, 0, right, field.getHeight());
        canvas.translate(motion.x - padding.left, 0);
        cursor.draw(canvas);
        canvas.restoreToCount(save);

        // Text changes and Android's own blink may draw us before the pending animation frame.
        field.removeCallbacks(nextFrame);
        field.postOnAnimationDelayed(nextFrame, motion.delay);
    }

    @Override
    public void setAlpha(int alpha) {
        overlayAlpha = alpha;
        invalidateSelf();
    }

    @Override
    public void setColorFilter(ColorFilter filter) {
        if (cursor != null) cursor.setColorFilter(filter);
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
