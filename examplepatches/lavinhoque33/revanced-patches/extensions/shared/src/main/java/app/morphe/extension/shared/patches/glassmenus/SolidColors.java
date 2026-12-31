/*
 * Copyright 2026 Morphe.
 * Copyright (C) 2026 lavinhoque33
 * https://github.com/MorpheApp/morphe-patches/pull/5107
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 * Modified by lavinhoque33, 2026-11-25.
 */

package app.morphe.extension.shared.patches.glassmenus;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.ColorStateListDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.DrawableWrapper;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.RippleDrawable;
import android.graphics.drawable.ShapeDrawable;
import android.graphics.drawable.StateListDrawable;

import androidx.annotation.Nullable;

import java.util.function.Consumer;

/** Finds menu fills without trying to draw unknown app drawables on a software canvas. */
final class SolidColors {
    @Nullable
    static Drawable leafOf(@Nullable Drawable drawable) {
        for (int depth = 0; drawable != null && depth <= 4; depth++) {
            if (drawable.isStateful() || drawable instanceof RippleDrawable) return null;

            if (drawable instanceof DrawableWrapper wrapper) {
                drawable = wrapper.getDrawable();
            } else if (drawable instanceof LayerDrawable layers) {
                if (layers.getNumberOfLayers() != 1) return null;
                drawable = layers.getDrawable(0);
            } else {
                return drawable;
            }
        }
        return null;
    }

    private static final int[] RESTING = {android.R.attr.state_enabled};

    /** Only the resting paint of a sheet row, never a selector's pressed branch or a ripple mask. */
    static void visitRowPaint(Drawable drawable, Consumer<Drawable> visitor) {
        if (drawable instanceof GlassMenusPatch.SheetRowFeedback feedback) {
            Drawable background = feedback.rvxRowBackground();
            if (background != null) visitRowPaint(background, visitor);
        } else if (drawable instanceof DrawableWrapper wrapper) {
            Drawable child = wrapper.getDrawable();
            if (child != null) visitRowPaint(child, visitor);
        } else if (drawable instanceof StateListDrawable states) {
            int index = states.findStateDrawableIndex(RESTING);
            if (index >= 0) visitRowPaint(states.getStateDrawable(index), visitor);
        } else if (drawable instanceof LayerDrawable layers) {
            for (int index = 0; index < layers.getNumberOfLayers(); index++) {
                if (layers.getId(index) == android.R.id.mask) continue;

                Drawable child = layers.getDrawable(index);
                if (child != null) visitRowPaint(child, visitor);
            }
        } else {
            // Litho's matrix wrapper is not a framework DrawableWrapper. It forwards getCurrent()
            // to its content, including the layer list that holds the row's paint and ripple.
            Drawable current = drawable instanceof Drawable.Callback && !(drawable instanceof ColorStateListDrawable)
                    ? drawable.getCurrent() : drawable;
            if (current == drawable) {
                visitor.accept(drawable);
            } else if (current != null) {
                if (current.getCallback() instanceof StateListDrawable selector) {
                    visitRowPaint(selector, visitor);
                } else {
                    visitRowPaint(current, visitor);
                }
            }
        }
    }

    static int restingColor(Drawable drawable) {
        if (drawable instanceof ColorStateListDrawable list) {
            ColorStateList colors = list.getColorStateList();
            return colors == null ? Color.TRANSPARENT : colors.getColorForState(RESTING, Color.TRANSPARENT);
        }
        if (drawable instanceof GradientDrawable gradient && gradient.getColors() == null) {
            ColorStateList colors = gradient.getColor();
            return colors == null ? Color.TRANSPARENT : colors.getColorForState(RESTING, Color.TRANSPARENT);
        }
        return drawable.isStateful() ? Color.TRANSPARENT : leafColor(drawable);
    }

    static int colorOf(@Nullable Drawable drawable) {
        return leafColor(leafOf(drawable));
    }

    static boolean isTransparent(@Nullable Drawable drawable) {
        return drawable == null || drawable instanceof ColorDrawable color && Color.alpha(color.getColor()) == 0;
    }

    static int leafColor(@Nullable Drawable drawable) {
        if (drawable == null) return Color.TRANSPARENT;
        if (drawable instanceof ColorDrawable color) return color.getColor();
        if (drawable instanceof ShapeDrawable shape) {
            return shape.getPaint().getShader() == null ? shape.getPaint().getColor() : Color.TRANSPARENT;
        }
        if (drawable instanceof GradientDrawable gradient) {
            return gradient.getColors() == null ? colorForState(gradient.getColor(), gradient) : Color.TRANSPARENT;
        }
        if (drawable instanceof ColorStateListDrawable list) {
            return colorForState(list.getColorStateList(), list);
        }
        return LithoFills.colorOf(drawable);
    }

    private static int colorForState(@Nullable ColorStateList colors, Drawable drawable) {
        return colors == null ? Color.TRANSPARENT : colors.getColorForState(drawable.getState(), colors.getDefaultColor());
    }

    private SolidColors() {
    }
}
