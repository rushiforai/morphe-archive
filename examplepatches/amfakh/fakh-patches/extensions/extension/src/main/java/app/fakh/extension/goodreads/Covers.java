/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.extension.goodreads;

import android.graphics.Outline;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.text.TextPaint;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.ViewTreeObserver;
import android.widget.ImageView;

import app.fakh.extension.shared.Features;

/** Rounded corners for book covers, which often do not fill the view that holds them. */
@SuppressWarnings("unused")
public final class Covers {
    private static final float RADIUS_DP = 8;

    private Covers() {
    }

    /** Marks the outline this class sets. */
    private abstract static class Rounded extends ViewOutlineProvider {
    }

    /**
     * Rounds the picture of every image view in a cover.
     *
     * @param view an image view, or a widget that holds one
     */
    public static void round(View view) {
        if (Features.on(Theme.EXPRESSIVE)) {
            roundAll(view);
        }
    }

    /**
     * Removes the underline of a link, while Material 3 Expressive is on.
     *
     * @param paint the paint of the link's span
     */
    public static void plainLink(TextPaint paint) {
        if (Features.on(Theme.EXPRESSIVE)) {
            paint.setUnderlineText(false);
        }
    }

    private static void roundAll(View view) {
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                roundAll(group.getChildAt(i));
            }
        } else if (view instanceof ImageView) {
            clip((ImageView) view);
        }
    }

    /** Clips the view to the rounded rectangle of its picture, and follows the picture as it loads or changes. */
    private static void clip(ImageView image) {
        // A shelf preview is rounded again on every load, and one outline and listener are enough.
        if (image.getOutlineProvider() instanceof Rounded) {
            return;
        }
        float radius = RADIUS_DP * image.getResources().getDisplayMetrics().density;
        image.setOutlineProvider(new Rounded() {
            @Override
            public void getOutline(View view, Outline outline) {
                RectF picture = new RectF(0, 0, view.getWidth(), view.getHeight());
                Drawable drawable = image.getDrawable();
                if (drawable != null && drawable.getIntrinsicWidth() > 0 && image.getScaleType() != ImageView.ScaleType.FIT_XY) {
                    RectF mapped = new RectF(0, 0, drawable.getIntrinsicWidth(), drawable.getIntrinsicHeight());
                    image.getImageMatrix().mapRect(mapped);
                    mapped.offset(image.getPaddingLeft(), image.getPaddingTop());
                    // A cropped picture is larger than the view, so only the part inside it is rounded.
                    picture.intersect(mapped);
                }
                outline.setRoundRect((int) picture.left, (int) picture.top, (int) picture.right, (int) picture.bottom, radius);
            }
        });
        image.setClipToOutline(true);

        ViewTreeObserver.OnPreDrawListener follow = new ViewTreeObserver.OnPreDrawListener() {
            private Drawable shown;

            @Override
            public boolean onPreDraw() {
                if (image.getDrawable() != shown) {
                    shown = image.getDrawable();
                    image.invalidateOutline();
                }
                return true;
            }
        };
        image.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View view) {
                view.getViewTreeObserver().addOnPreDrawListener(follow);
            }

            @Override
            public void onViewDetachedFromWindow(View view) {
                view.getViewTreeObserver().removeOnPreDrawListener(follow);
            }
        });
        if (image.isAttachedToWindow()) {
            image.getViewTreeObserver().addOnPreDrawListener(follow);
        }
    }
}
