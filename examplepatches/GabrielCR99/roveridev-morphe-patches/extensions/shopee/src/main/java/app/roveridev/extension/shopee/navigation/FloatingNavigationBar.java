/*
 * Copyright © 2026 roveridev
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.roveridev.extension.shopee.navigation;

import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.RenderEffect;
import android.graphics.RenderNode;
import android.graphics.Shader;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.ViewTreeObserver;
import android.view.animation.PathInterpolator;

import java.util.Map;
import java.util.WeakHashMap;

import app.roveridev.extension.shopee.settings.PatchSettings;

/**
 * Turns Shopee's bottom tab bar into a floating Material 3 pill of frosted glass: inset from the
 * screen edges, showing the page blurred behind it, with a sliding indicator behind the selected tab.
 */
@SuppressWarnings("unused")
public final class FloatingNavigationBar {

    private static final String TAG = "FloatingNavigationBar";

    private static final float SIDE_MARGIN_DP = 20;
    private static final float BOTTOM_MARGIN_DP = 12;
    private static final float BLUR_RADIUS_DP = 24;
    private static final float OUTLINE_WIDTH_DP = 1;
    private static final float INDICATOR_INSET_DP = 6;

    private static final Map<View, Glass> glasses = new WeakHashMap<>();

    private FloatingNavigationBar() {
    }

    /** Called by the patch at the start of Application.attachBaseContext. */
    public static void register(Context context) {
        PatchSettings.register(context, PatchSettings.FLOATING_NAVIGATION_BAR);
    }

    /** Called by the patch at the end of the bottom bar's constructor. */
    public static void apply(View bar) {
        if (!PatchSettings.isEnabled(PatchSettings.FLOATING_NAVIGATION_BAR)) {
            return;
        }
        Glass glass = new Glass(bar);
        glasses.put(bar, glass);

        bar.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), view.getHeight() / 2f);
            }
        });
        bar.setClipToOutline(true);
        bar.setElevation(0);
        glass.adoptBackground();

        bar.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View view) {
                inset(view);
                view.getViewTreeObserver().addOnPreDrawListener(glass);
            }

            @Override
            public void onViewDetachedFromWindow(View view) {
                view.getViewTreeObserver().removeOnPreDrawListener(glass);
            }
        });
    }

    /** Called by the patch at the start of BottomTabLayout.setActive(int). */
    public static void onTabSelected(View bar, int index) {
        Glass glass = glasses.get(bar);
        if (glass != null) {
            glass.select(index);
        }
    }

    private static void inset(View bar) {
        ViewGroup.LayoutParams params = bar.getLayoutParams();
        if (!(params instanceof ViewGroup.MarginLayoutParams)) {
            Log.w(TAG, "Bottom bar has no margins: " + (params == null ? null : params.getClass().getName()));
            return;
        }
        ViewGroup.MarginLayoutParams margins = (ViewGroup.MarginLayoutParams) params;
        int side = (int) dp(SIDE_MARGIN_DP);
        margins.leftMargin = side;
        margins.rightMargin = side;
        bar.setLayoutParams(margins);

        // The bar's container is exactly as tall as the bar, so a bottom margin has no room.
        // The bar is lifted instead, over the content above it, and its containers stop clipping it.
        bar.setTranslationY(-dp(BOTTOM_MARGIN_DP));
        View view = bar;
        for (int level = 0; level < 2 && view.getParent() instanceof ViewGroup; level++) {
            ViewGroup parent = (ViewGroup) view.getParent();
            parent.setClipChildren(false);
            parent.setClipToPadding(false);
            view = parent;
        }
    }

    private static float dp(float value) {
        return value * Resources.getSystem().getDisplayMetrics().density;
    }

    /**
     * The bar's background: the page behind the bar, blurred, under a translucent tint and a hairline
     * outline, and the selected tab's indicator.
     */
    private static final class Glass extends Drawable implements ViewTreeObserver.OnPreDrawListener {

        private final View bar;
        private final Paint tint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint outline = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint indicator = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF bounds = new RectF();
        private final RectF indicatorBounds = new RectF();
        private final int[] barLocation = new int[2];
        private final int[] sourceLocation = new int[2];

        /** The page, recorded and blurred each frame (Android 12+). */
        private final RenderNode backdrop;

        /** Whether Shopee asked for a dark or see-through bar, as it does over videos. */
        private boolean shopeeDark;

        private int selected = -1;

        /** The indicator's left edge while it slides, or NaN to place it on the selected tab. */
        private float indicatorLeft = Float.NaN;
        private float indicatorWidth;
        private ValueAnimator slide;

        /** Whether drawing the backdrop failed, so it is not tried again on every frame. */
        private boolean backdropFailed;

        Glass(View bar) {
            this.bar = bar;
            outline.setStyle(Paint.Style.STROKE);
            outline.setStrokeWidth(dp(OUTLINE_WIDTH_DP));
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                backdrop = new RenderNode("FloatingNavigationBarBackdrop");
                float radius = dp(BLUR_RADIUS_DP);
                backdrop.setRenderEffect(RenderEffect.createBlurEffect(radius, radius, Shader.TileMode.CLAMP));
            } else {
                backdrop = null;
            }
        }

        /** Takes the bar's background back from Shopee, noting the colour Shopee asked for. */
        void adoptBackground() {
            Drawable current = bar.getBackground();
            if (current == this) {
                return;
            }
            if (current instanceof ColorDrawable) {
                int color = ((ColorDrawable) current).getColor();
                shopeeDark = Color.alpha(color) < 0x80 || luminance(color) < 0.5f;
            }
            bar.setBackground(this);
        }

        /** Shopee's space for the bar under the page, or 0 if the resource is missing. */
        private int barSpace = -1;

        /**
         * Lets the page run under the bar, so the bar has the page to blur, as Shopee already does
         * on its video tab. Shopee keeps the page above the bar with a bottom margin of the bar's
         * height, and sets it again when tabs change, so it is checked before each frame.
         */
        private void extendPageUnderBar() {
            if (barSpace < 0) {
                int id = bar.getResources().getIdentifier("home_navi_tab_view_height", "dimen", bar.getContext().getPackageName());
                barSpace = id == 0 ? 0 : bar.getResources().getDimensionPixelOffset(id);
            }
            View container = bar.getParent() instanceof View ? (View) bar.getParent() : null;
            if (barSpace == 0 || container == null || !(container.getParent() instanceof ViewGroup)) {
                return;
            }
            ViewGroup source = (ViewGroup) container.getParent();
            for (int index = 0; index < source.getChildCount(); index++) {
                View child = source.getChildAt(index);
                if (child != container && child.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
                    ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) child.getLayoutParams();
                    if (params.bottomMargin == barSpace) {
                        params.bottomMargin = 0;
                        child.setLayoutParams(params);
                    }
                }
            }
        }

        @Override
        public boolean onPreDraw() {
            adoptBackground();
            extendPageUnderBar();
            // Redraw with the page as it is in this frame. Invalidating during pre-draw joins the
            // frame being drawn, so this schedules no extra frames.
            invalidateSelf();
            return true;
        }

        void select(int index) {
            if (index == selected) {
                return;
            }
            View from = tab(selected);
            View to = tab(index);
            selected = index;
            if (slide != null) {
                slide.cancel();
            }
            if (from == null || to == null) {
                indicatorLeft = Float.NaN;
                invalidateSelf();
                return;
            }
            final float startLeft = from.getLeft(), startWidth = from.getWidth();
            final float endLeft = to.getLeft(), endWidth = to.getWidth();
            slide = ValueAnimator.ofFloat(0, 1);
            slide.setDuration(350);
            // Material 3 emphasized easing.
            slide.setInterpolator(new PathInterpolator(0.2f, 0f, 0f, 1f));
            slide.addUpdateListener(animation -> {
                float progress = (float) animation.getAnimatedValue();
                indicatorLeft = startLeft + (endLeft - startLeft) * progress;
                indicatorWidth = startWidth + (endWidth - startWidth) * progress;
                if (progress >= 1f) {
                    indicatorLeft = Float.NaN;
                }
                invalidateSelf();
            });
            slide.start();
        }

        private View tab(int index) {
            if (!(bar instanceof ViewGroup) || index < 0 || index >= ((ViewGroup) bar).getChildCount()) {
                return null;
            }
            return ((ViewGroup) bar).getChildAt(index);
        }

        @Override
        public void draw(Canvas canvas) {
            bounds.set(getBounds());
            float radius = bounds.height() / 2f;
            boolean dark = shopeeDark || isNightMode();
            boolean blurred = drawBackdrop(canvas);

            tint.setColor(dark
                    ? Color.argb(blurred ? 140 : 230, 28, 28, 30)
                    : Color.argb(blurred ? 160 : 235, 255, 255, 255));
            canvas.drawRoundRect(bounds, radius, radius, tint);

            View tab = tab(selected);
            if (tab != null) {
                float left = Float.isNaN(indicatorLeft) ? tab.getLeft() : indicatorLeft;
                float width = Float.isNaN(indicatorLeft) ? tab.getWidth() : indicatorWidth;
                float inset = dp(INDICATOR_INSET_DP);
                indicatorBounds.set(left + inset, bounds.top + inset, left + width - inset, bounds.bottom - inset);
                float indicatorRadius = indicatorBounds.height() / 2f;
                indicator.setColor(dark ? Color.argb(36, 255, 255, 255) : Color.argb(20, 0, 0, 0));
                canvas.drawRoundRect(indicatorBounds, indicatorRadius, indicatorRadius, indicator);
            }

            float half = outline.getStrokeWidth() / 2f;
            outline.setColor(dark ? Color.argb(56, 255, 255, 255) : Color.argb(28, 0, 0, 0));
            bounds.inset(half, half);
            canvas.drawRoundRect(bounds, radius - half, radius - half, outline);
        }

        /**
         * Draws the part of the page behind the bar, blurred. The page is the bar's container's
         * siblings: the container holds only the bar, so the bar never draws itself.
         */
        private boolean drawBackdrop(Canvas canvas) {
            if (backdrop == null || backdropFailed || !canvas.isHardwareAccelerated()) {
                return false;
            }
            View container = bar.getParent() instanceof View ? (View) bar.getParent() : null;
            ViewGroup source = container != null && container.getParent() instanceof ViewGroup
                    ? (ViewGroup) container.getParent() : null;
            if (source == null || bar.getWidth() == 0 || bar.getHeight() == 0) {
                return false;
            }
            try {
                bar.getLocationInWindow(barLocation);
                source.getLocationInWindow(sourceLocation);
                backdrop.setPosition(0, 0, bar.getWidth(), bar.getHeight());
                Canvas recording = backdrop.beginRecording();
                try {
                    recording.translate(sourceLocation[0] - barLocation[0], sourceLocation[1] - barLocation[1]);
                    for (int index = 0; index < source.getChildCount(); index++) {
                        View child = source.getChildAt(index);
                        if (child == container || child.getVisibility() != View.VISIBLE) {
                            continue;
                        }
                        int save = recording.save();
                        recording.translate(child.getLeft() + child.getTranslationX(),
                                child.getTop() + child.getTranslationY());
                        child.draw(recording);
                        recording.restoreToCount(save);
                    }
                } finally {
                    backdrop.endRecording();
                }
                canvas.drawRenderNode(backdrop);
                return true;
            } catch (Throwable ex) {
                backdropFailed = true;
                Log.w(TAG, "Could not draw the blurred backdrop", ex);
                return false;
            }
        }

        private boolean isNightMode() {
            int mode = bar.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
            return mode == Configuration.UI_MODE_NIGHT_YES;
        }

        private static float luminance(int color) {
            return (0.2126f * Color.red(color) + 0.7152f * Color.green(color) + 0.0722f * Color.blue(color)) / 255f;
        }

        @Override
        public void setAlpha(int alpha) {
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
