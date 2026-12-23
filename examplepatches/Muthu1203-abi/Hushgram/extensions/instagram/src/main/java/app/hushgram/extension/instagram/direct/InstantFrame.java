/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 *
 * The framing follows Melo's Upload instants from gallery by vippium. See NOTICE.
 * https://github.com/kuntal-devrat/Melo
 */
package app.hushgram.extension.instagram.direct;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;

/**
 * The square of a gallery photo an Instant sends: how far it's zoomed and which part shows. The photo
 * always covers the square, so a drag stops at its edges.
 */
final class InstantFrame {
    /** How far a pinch can zoom in. */
    static final float MAX_ZOOM = 4f;

    /** The longest side of the photo sent. A larger square is made smaller. */
    static final int MAX_SIDE = 1440;

    private final int width;
    private final int height;
    /** 1 when the photo's short side fills the square. */
    private float zoom = 1f;
    /** The middle of what shows, as a part of the photo's width and height. */
    private float middleX = 0.5f;
    private float middleY = 0.5f;

    InstantFrame(int width, int height) {
        this.width = width;
        this.height = height;
    }

    /** The side of the square of the photo that shows, in the photo's own pixels. */
    float side() {
        return Math.min(width, height) / zoom;
    }

    /** The left edge of what shows, in the photo's own pixels. */
    float left() {
        return middleX * width - side() / 2f;
    }

    /** The top edge of what shows, in the photo's own pixels. */
    float top() {
        return middleY * height - side() / 2f;
    }

    /** Moves the photo by a drag of [dx] and [dy], each a part of the square's side on screen. */
    void drag(float dx, float dy) {
        middleX -= dx * side() / width;
        middleY -= dy * side() / height;
        hold();
    }

    /**
     * Zooms by [factor] around the point [x], [y] of the square, each from 0 to 1, so what's under the
     * fingers stays under them.
     */
    void pinch(float factor, float x, float y) {
        float before = side();
        zoom = Math.max(1f, Math.min(MAX_ZOOM, zoom * factor));
        float change = before - side();
        middleX += (x - 0.5f) * change / width;
        middleY += (y - 0.5f) * change / height;
        hold();
    }

    /** Back to the middle of the photo, as large a square as it holds. */
    void reset() {
        zoom = 1f;
        middleX = 0.5f;
        middleY = 0.5f;
    }

    /** Keeps the square inside the photo. */
    private void hold() {
        float halfX = side() / 2f / width;
        float halfY = side() / 2f / height;
        middleX = Math.max(halfX, Math.min(1f - halfX, middleX));
        middleY = Math.max(halfY, Math.min(1f - halfY, middleY));
    }

    /** The square that shows, as whole pixels inside the photo. */
    Rect square() {
        int side = Math.max(1, Math.min(Math.min(width, height), Math.round(side())));
        int left = Math.max(0, Math.min(width - side, Math.round(left())));
        int top = Math.max(0, Math.min(height - side, Math.round(top())));
        return new Rect(left, top, left + side, top + side);
    }

    /** What shows of [photo], as a picture of its own that Instagram may draw on. See-through parts turn black. */
    Bitmap cut(Bitmap photo) {
        Rect square = square();
        int side = Math.min(square.width(), MAX_SIDE);
        Bitmap cut = Bitmap.createBitmap(side, side, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(cut);
        canvas.drawColor(Color.BLACK);
        canvas.drawBitmap(photo, square, new Rect(0, 0, side, side), new Paint(Paint.FILTER_BITMAP_FLAG | Paint.DITHER_FLAG));
        return cut;
    }
}
