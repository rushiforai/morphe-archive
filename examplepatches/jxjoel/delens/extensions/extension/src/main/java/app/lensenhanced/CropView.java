// SPDX-License-Identifier: GPL-3.0-only
package app.lensenhanced;

import android.content.Context;
import android.graphics.*;
import android.view.*;

/** The crop lives in source pixels. The display transform never changes the submitted region. */
final class CropView extends View {
    private static final int LEFT = 1, RIGHT = 2, TOP = 4, BOTTOM = 8, MOVE = 16, DRAW = 32;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final RectF photo = new RectF(), box = new RectF();
    private final Path bracket = new Path();
    private final Paint fill = new Paint(Paint.FILTER_BITMAP_FLAG);
    private final RectF background = new RectF();
    private final float density = getResources().getDisplayMetrics().density;
    private final int slop = ViewConfiguration.get(getContext()).getScaledTouchSlop();
    private Bitmap image, backdrop;
    private Rect selected, before;
    private int drag, pointer = -1;
    private float startX, startY, scale;
    private boolean moving;

    CropView(Context context) {
        super(context);
        setContentDescription("Crop image. Drag a corner to resize, the center to move, or outside to redraw.");
        setFocusable(true);
    }

    void show(Bitmap value) {
        image = value;
        backdrop = value == null ? null : Bitmap.createScaledBitmap(value, 8, 8, true);
        reset();
    }

    void reset() {
        drag = 0;
        moving = false;
        selected = image == null ? null : new Rect(0, 0, image.getWidth(), image.getHeight());
        invalidate();
    }

    void square() {
        if (image == null) return;
        int side = Math.min(image.getWidth(), image.getHeight());
        int left = (image.getWidth() - side) / 2, top = (image.getHeight() - side) / 2;
        selected = new Rect(left, top, left + side, top + side);
        invalidate();
    }

    Rect selection() { return new Rect(selected); }

    void restoreSelection(Rect crop) {
        if (selected != null && !crop.isEmpty() && selected.contains(crop)) {
            selected.set(crop);
            invalidate();
        }
    }

    private void geometry() {
        // Keep the entire photograph visible, including unusually narrow gallery screenshots.
        float w = getWidth(), h = getHeight();
        scale = Math.min(w / image.getWidth(), h / image.getHeight());
        float x = (w - image.getWidth() * scale) / 2f;
        float y = (h - image.getHeight() * scale) / 2f;
        photo.set(x, y, w - x, h - y);
        box.set(x + selected.left * scale, y + selected.top * scale,
                x + selected.right * scale, y + selected.bottom * scale);
    }

    // A soft, center-filled continuation behind the header, margins and sheet corners.
    // The foreground below remains fully visible and is the only input to the crop.
    void drawBackdrop(Canvas c, int w, int h) {
        drawBackdrop(c, w, h, 0x9906090e);
    }

    void drawBackdrop(Canvas c, int w, int h, int scrim) {
        if (backdrop == null || w <= 0 || h <= 0) return;
        float zoom = Math.max(w / (float) image.getWidth(), h / (float) image.getHeight());
        float x = (w - image.getWidth() * zoom) / 2f;
        float y = (h - image.getHeight() * zoom) / 2f;
        background.set(x, y, w - x, h - y);
        c.save();
        c.clipRect(0, 0, w, h);
        c.drawBitmap(backdrop, null, background, fill);
        c.drawColor(scrim);
        c.restore();
    }

    @Override protected void onDraw(Canvas c) {
        if (image == null || getWidth() == 0 || getHeight() == 0) return;
        geometry();
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.WHITE);
        c.drawRect(photo, paint);
        c.drawBitmap(image, null, photo, paint);
        paint.setColor(0x9003070d);
        c.drawRect(photo.left, photo.top, photo.right, box.top, paint);
        c.drawRect(photo.left, box.bottom, photo.right, photo.bottom, paint);
        c.drawRect(photo.left, box.top, box.left, box.bottom, paint);
        c.drawRect(box.right, box.top, photo.right, box.bottom, paint);

        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(density);
        paint.setColor(0x86ffffff);
        if (moving) {
            for (int i = 1; i <= 2; i++) {
                float x = box.left + box.width() * i / 3, y = box.top + box.height() * i / 3;
                c.drawLine(x, box.top, x, box.bottom, paint);
                c.drawLine(box.left, y, box.right, y, paint);
            }
        }
        // Draw the brackets just inside the crop so a full-frame selection still has four grips.
        float inset = Math.min(2.5f * density, Math.min(box.width(), box.height()) / 8f);
        float length = Math.min(29 * density, (Math.min(box.width(), box.height()) - 2 * inset) * .4f);
        float radius = Math.min(length * .65f, 14 * density);
        box.inset(inset, inset);
        c.drawRoundRect(box, radius, radius, paint);
        bracket.reset();
        for (int dx = -1; dx <= 1; dx += 2) for (int dy = -1; dy <= 1; dy += 2) {
            float x = dx > 0 ? box.left : box.right, y = dy > 0 ? box.top : box.bottom;
            bracket.moveTo(x + dx * length, y);
            bracket.lineTo(x + dx * radius, y);
            bracket.quadTo(x, y, x, y + dy * radius);
            bracket.lineTo(x, y + dy * length);
        }
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setColor(0x64000000);
        paint.setStrokeWidth(5 * density);
        c.drawPath(bracket, paint);
        paint.setColor(Color.WHITE);
        paint.setStrokeWidth(3 * density);
        c.drawPath(bracket, paint);
    }

    private int hit(float x, float y) {
        float target = 24 * density;
        if (x < box.left - target || x > box.right + target ||
                y < box.top - target || y > box.bottom + target) return DRAW;
        float hx = Math.min(target, box.width() / 3), hy = Math.min(target, box.height() / 3);
        int sides = x <= box.left + hx ? LEFT : x >= box.right - hx ? RIGHT : 0;
        sides |= y <= box.top + hy ? TOP : y >= box.bottom - hy ? BOTTOM : 0;
        if (sides != 0) return sides;
        return selected.width() == image.getWidth() && selected.height() == image.getHeight() ? DRAW : MOVE;
    }

    private static int clamp(int value, int lo, int hi) { return Math.max(lo, Math.min(value, hi)); }

    private void adjust(float x, float y) {
        if (!moving && Math.hypot(x - startX, y - startY) < slop) return;
        moving = true;
        int dx = Math.round((x - startX) / scale), dy = Math.round((y - startY) / scale);
        int w = image.getWidth(), h = image.getHeight();
        selected.set(before);
        if (drag == MOVE) {
            selected.offsetTo(clamp(before.left + dx, 0, w - before.width()),
                    clamp(before.top + dy, 0, h - before.height()));
        } else if (drag == DRAW) {
            int x0 = clamp(Math.round((startX - photo.left) / scale), 0, w);
            int y0 = clamp(Math.round((startY - photo.top) / scale), 0, h);
            int x1 = clamp(x0 + dx, 0, w), y1 = clamp(y0 + dy, 0, h);
            if (Math.abs(x1 - x0) >= 4 && Math.abs(y1 - y0) >= 4) {
                selected.set(Math.min(x0, x1), Math.min(y0, y1), Math.max(x0, x1), Math.max(y0, y1));
            }
        } else {
            int minW = Math.min(4, before.width()), minH = Math.min(4, before.height());
            if ((drag & LEFT) != 0) selected.left = clamp(before.left + dx, 0, before.right - minW);
            if ((drag & RIGHT) != 0) selected.right = clamp(before.right + dx, before.left + minW, w);
            if ((drag & TOP) != 0) selected.top = clamp(before.top + dy, 0, before.bottom - minH);
            if ((drag & BOTTOM) != 0) selected.bottom = clamp(before.bottom + dy, before.top + minH, h);
        }
    }

    @Override public boolean onTouchEvent(MotionEvent event) {
        if (!isEnabled() || image == null || getWidth() == 0 || getHeight() == 0) return false;
        int action = event.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            geometry();
            startX = event.getX();
            startY = event.getY();
            if (!photo.contains(startX, startY)) return false;
            pointer = event.getPointerId(0);
            before = selection();
            moving = false;
            drag = hit(startX, startY);
            return true;
        }
        if (drag == 0) return false;
        int index = event.findPointerIndex(pointer);
        if (action == MotionEvent.ACTION_CANCEL || index < 0) {
            selected.set(before);
            drag = 0;
        } else if (action == MotionEvent.ACTION_MOVE || action == MotionEvent.ACTION_UP ||
                (action == MotionEvent.ACTION_POINTER_UP && event.getActionIndex() == index)) {
            adjust(event.getX(index), event.getY(index));
            if (action != MotionEvent.ACTION_MOVE) {
                drag = 0;
                if (!moving) performClick();
            }
        }
        if (drag == 0) moving = false;
        invalidate();
        return true;
    }

    @Override public boolean performClick() { super.performClick(); return true; }
}
