/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.extension.github;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Matrix;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.ViewGroup;
import android.widget.ImageView;

import app.fakh.extension.shared.Features;

/**
 * The image of the file screen, which can be pinched, dragged and double tapped. The patch creates it in place of the
 * plain image view. With the switch off it behaves like one.
 */
@SuppressLint({"ViewConstructor", "AppCompatCustomView"})
@SuppressWarnings("unused")
public final class ZoomImageView extends ImageView {
    // The largest side the image is loaded with. The app loads an image as large as the screen, which is blurry when
    // zoomed, and Android refuses to draw a bitmap over 100 MB, so the full size is not safe either.
    private static final int LOADED_SIZE = 4096;

    private final boolean on = Features.on("fakh_zoom_images");
    private final Matrix matrix = new Matrix();
    private final RectF bounds = new RectF();
    private final ScaleGestureDetector pinch;
    private final GestureDetector drag;
    // The zoom on top of the scale that fits the image to the screen, and the most it can be.
    private float zoom = 1;
    private float maxZoom = 1;

    /** Called by the file screen in place of the plain image view's constructor. */
    public ZoomImageView(Context context) {
        super(context);
        pinch = new ScaleGestureDetector(context, new ScaleGestureDetector.SimpleOnScaleGestureListener() {
            @Override
            public boolean onScale(ScaleGestureDetector detector) {
                zoomBy(detector.getScaleFactor(), detector.getFocusX(), detector.getFocusY());
                return true;
            }
        });
        // A double tap followed by a drag stays a double tap.
        pinch.setQuickScaleEnabled(false);
        drag = new GestureDetector(context, new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onDown(MotionEvent event) {
                return true;
            }

            @Override
            public boolean onScroll(MotionEvent down, MotionEvent move, float distanceX, float distanceY) {
                if (zoom > 1) {
                    matrix.postTranslate(-distanceX, -distanceY);
                    show();
                }
                return true;
            }

            @Override
            public boolean onDoubleTap(MotionEvent event) {
                zoomBy(zoom > 1 ? 1 / zoom : 3, event.getX(), event.getY());
                return true;
            }
        });
    }

    /**
     * The image loader reads the size to load from the layout params when they have one, right after the app sets them
     * and before the view is in the screen. {@link #onAttachedToWindow} puts the app's own back before the layout.
     */
    @Override
    public void setLayoutParams(ViewGroup.LayoutParams params) {
        if (on && getParent() == null && !isAttachedToWindow() && params.width == ViewGroup.LayoutParams.MATCH_PARENT) {
            params.width = LOADED_SIZE;
            params.height = LOADED_SIZE;
        }
        super.setLayoutParams(params);
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (!on) return;
        ViewGroup.LayoutParams params = getLayoutParams();
        params.width = ViewGroup.LayoutParams.MATCH_PARENT;
        params.height = ViewGroup.LayoutParams.MATCH_PARENT;
        setLayoutParams(params);
        // Not earlier: the loader takes this scale type as a request for the full size.
        setScaleType(ScaleType.MATRIX);
        fit();
    }

    @Override
    public void setImageDrawable(Drawable drawable) {
        super.setImageDrawable(drawable);
        if (on) fit();
    }

    @Override
    protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
        super.onSizeChanged(width, height, oldWidth, oldHeight);
        if (on) fit();
    }

    @SuppressLint("ClickableViewAccessibility")
    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (!on || getDrawable() == null) return super.onTouchEvent(event);
        pinch.onTouchEvent(event);
        drag.onTouchEvent(event);
        if (getParent() != null && (zoom > 1 || event.getPointerCount() > 1)) {
            getParent().requestDisallowInterceptTouchEvent(true);
        }
        return true;
    }

    /** Shows the whole image in the middle of the view, as the app does. */
    private void fit() {
        Drawable drawable = getDrawable();
        if (drawable == null || drawable.getIntrinsicWidth() <= 0 || drawable.getIntrinsicHeight() <= 0
                || getWidth() == 0 || getHeight() == 0) return;
        float scale = Math.min((float) getWidth() / drawable.getIntrinsicWidth(),
                (float) getHeight() / drawable.getIntrinsicHeight());
        zoom = 1;
        // Far enough to see each pixel of a large image, and at least 5 times for a small one.
        maxZoom = Math.max(5, 3 / scale);
        matrix.setScale(scale, scale);
        show();
    }

    /** Zooms around a point of the view, between the fitted size and the largest one. */
    private void zoomBy(float factor, float x, float y) {
        float target = Math.max(1, Math.min(maxZoom, zoom * factor));
        matrix.postScale(target / zoom, target / zoom, x, y);
        zoom = target;
        show();
    }

    /** Draws the image where the matrix puts it, without a gap at a side the image is large enough to fill. */
    private void show() {
        Drawable drawable = getDrawable();
        if (drawable == null) return;
        bounds.set(0, 0, drawable.getIntrinsicWidth(), drawable.getIntrinsicHeight());
        matrix.mapRect(bounds);
        matrix.postTranslate(correction(bounds.left, bounds.right, getWidth()),
                correction(bounds.top, bounds.bottom, getHeight()));
        setImageMatrix(matrix);
    }

    /** How far to move the image along one axis to center it when it is smaller than the view, or to close a gap. */
    private static float correction(float start, float end, float size) {
        if (end - start <= size) return (size - start - end) / 2;
        return start > 0 ? -start : Math.max(0, size - end);
    }
}
