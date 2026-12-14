// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

package io.github.joancomasfdz.extension.baconreader.embedcommentimages;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Matrix;
import android.graphics.drawable.Drawable;
import android.widget.ImageView;

/**
 * An image in a text, drawn from its top left corner. Collapsed, it is scaled to fit the view. Expanded, it fills the
 * view's width: an image taller than the view is cut at its bottom instead of shrunk to the view's height, which leaves
 * a tall screenshot too narrow to read.
 */
@SuppressLint("AppCompatCustomView")
final class TextImageView extends ImageView {
    private final Matrix drawMatrix = new Matrix();
    private boolean fillsWidth;

    TextImageView(Context context) {
        super(context);
        // The view's size follows the image's. Setting it sets the scale type to FIT_CENTER, so it goes first.
        setAdjustViewBounds(true);
        setScaleType(ScaleType.MATRIX);
    }

    /** Whether the image fills the view's width, rather than fitting the view. */
    void setFillsWidth(boolean fillsWidth) {
        if (this.fillsWidth == fillsWidth) return;
        this.fillsWidth = fillsWidth;
        updateMatrix();
    }

    @Override
    protected boolean setFrame(int left, int top, int right, int bottom) {
        boolean changed = super.setFrame(left, top, right, bottom);
        updateMatrix();
        return changed;
    }

    @Override
    public void setImageDrawable(Drawable drawable) {
        super.setImageDrawable(drawable);
        updateMatrix();
    }

    private void updateMatrix() {
        Drawable image = getDrawable();
        if (image == null) return;
        int imageWidth = image.getIntrinsicWidth();
        int imageHeight = image.getIntrinsicHeight();
        int viewWidth = getWidth() - getPaddingLeft() - getPaddingRight();
        int viewHeight = getHeight() - getPaddingTop() - getPaddingBottom();
        if (imageWidth <= 0 || imageHeight <= 0 || viewWidth <= 0 || viewHeight <= 0) return;
        float widthScale = (float) viewWidth / imageWidth;
        float scale = fillsWidth ? widthScale : Math.min(widthScale, (float) viewHeight / imageHeight);
        drawMatrix.setScale(scale, scale);
        setImageMatrix(drawMatrix);
    }
}
