package app.southstar21.extension.instagram.liquidglass;

import android.content.Context;
import android.graphics.Canvas;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewStub;

/**
 * Draws the two header button rows above Instagram's header. The rows stay in
 * Instagram's tree at alpha 0. {@link View#draw(Canvas)} ignores that alpha and the
 * row's own translation, so the proxy still paints them. Touches pass through unless
 * they hit a visible child of a row.
 */
final class HeaderButtonsOverlay extends View {
    private static final float TOUCH_PROGRESS = 0.5f;

    private View left, right, gestureRow;
    private float leftX, leftY, rightX, rightY, progress;
    private float pageLeftX, pageLeftY, pageRightX, pageRightY;

    HeaderButtonsOverlay(Context context) {
        super(context);
        setWillNotDraw(false);
        setClickable(false);
        setLongClickable(false);
        setFocusable(false);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        setOutlineProvider(null);
    }

    /** Page-local row origins, already including the spring offset. */
    boolean setRows(View left, float leftX, float leftY, View right, float rightX, float rightY,
            float progress) {
        boolean changed = this.left != left || this.right != right
                || Math.abs(pageLeftX - leftX) >= 0.5f || Math.abs(pageLeftY - leftY) >= 0.5f
                || Math.abs(pageRightX - rightX) >= 0.5f || Math.abs(pageRightY - rightY) >= 0.5f
                || Math.abs(this.progress - progress) >= 0.0001f;
        this.left = left;
        this.right = right;
        pageLeftX = leftX;
        pageLeftY = leftY;
        pageRightX = rightX;
        pageRightY = rightY;
        this.progress = progress;
        place();
        if (changed) invalidate();
        return changed;
    }

    void clearRows() {
        if (left == null && right == null && gestureRow == null) return;
        left = right = gestureRow = null;
        progress = 0f;
        invalidate();
    }

    private void place() {
        float ox = getLeft() + getTranslationX();
        float oy = getTop() + getTranslationY();
        leftX = pageLeftX - ox;
        leftY = pageLeftY - oy;
        rightX = pageRightX - ox;
        rightY = pageRightY - oy;
    }

    /** The rows it draws, so it never draws itself (see {@link RenderLoop}). */
    private final RenderLoop.Recording loop = new RenderLoop.Recording("header button rows");

    @Override
    protected void onDraw(Canvas canvas) {
        place();
        loop.begin();
        RenderLoop.recorded(left);
        RenderLoop.recorded(right);
        loop.end();
        if (!loop.drawIn(this)) return;
        drawRow(canvas, left, leftX, leftY);
        drawRow(canvas, right, rightX, rightY);
    }

    /** Re-records the row's children, including one that has its own render node. */
    private static void drawRow(Canvas canvas, View row, float x, float y) {
        if (row == null || !row.isAttachedToWindow()) return;
        // The circle is larger than the icon. Clip to the button and the ring disappears.
        unclipRow(row);
        int save = canvas.save();
        try {
            canvas.translate(x, y);
            row.draw(canvas);
        } catch (Throwable ignored) {
        } finally {
            canvas.restoreToCount(save);
        }
    }

    private static void unclipRow(View row) {
        if (!(row instanceof ViewGroup)) return;
        ViewGroup group = (ViewGroup) row;
        group.setClipChildren(false);
        group.setClipToPadding(false);
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (!(child instanceof ViewGroup)) continue;
            ViewGroup nested = (ViewGroup) child;
            nested.setClipChildren(false);
            nested.setClipToPadding(false);
        }
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent event) {
        return route(event);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        return false;
    }

    private boolean route(MotionEvent event) {
        place();
        int action = event.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            gestureRow = null;
            if (progress >= TOUCH_PROGRESS) return false;
            if (hitsRow(left, leftX, leftY, event.getX(), event.getY())) gestureRow = left;
            else if (hitsRow(right, rightX, rightY, event.getX(), event.getY())) gestureRow = right;
            if (gestureRow == null) return false;
        }
        View row = gestureRow;
        if (row == null || !row.isAttachedToWindow()) {
            gestureRow = null;
            return false;
        }
        float ox = row == left ? leftX : rightX;
        float oy = row == left ? leftY : rightY;
        if (row != left && row != right) {
            gestureRow = null;
            return false;
        }
        MotionEvent copy = MotionEvent.obtain(event);
        try {
            copy.offsetLocation(-ox, -oy);
            row.dispatchTouchEvent(copy);
        } catch (Throwable ignored) {
        } finally {
            copy.recycle();
        }
        invalidate();
        if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) gestureRow = null;
        return true;
    }

    private static boolean hitsRow(View row, float rowX, float rowY, float x, float y) {
        if (!(row instanceof ViewGroup) || row.getVisibility() != VISIBLE) return false;
        ViewGroup group = (ViewGroup) row;
        float localX = x - rowX;
        float localY = y - rowY;
        for (int i = group.getChildCount() - 1; i >= 0; i--) {
            View child = group.getChildAt(i);
            if (child.getVisibility() != VISIBLE || child instanceof ViewStub) continue;
            if (child.getWidth() <= 0 || child.getHeight() <= 0) continue;
            float dx = localX - child.getLeft() - child.getTranslationX();
            float dy = localY - child.getTop() - child.getTranslationY();
            float sx = child.getScaleX();
            float sy = child.getScaleY();
            if (sx != 1f) dx = child.getPivotX() + (dx - child.getPivotX()) / (sx == 0f ? 1f : sx);
            if (sy != 1f) dy = child.getPivotY() + (dy - child.getPivotY()) / (sy == 0f ? 1f : sy);
            if (dx >= 0f && dy >= 0f && dx < child.getWidth() && dy < child.getHeight()) return true;
        }
        return false;
    }
}
