package oto.navigation;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import java.util.Random;

public final class FloatingNavigation extends Drawable {
    private static final int BOTTOM_NAV = 0x7f0a00f6;
    private static final int ICON_CONTAINER = 0x7f0a0461;
    private final ViewGroup bar;
    private final ViewGroup menu;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint grainPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF pill = new RectF();
    private final RectF shadow = new RectF();
    private final RectF indicator = new RectF();
    private final Path glassOutline = new Path();
    private final float density;
    private final int fill;
    private final int activeFill;
    private final int backdropColor;
    private final int feedbackColor;
    private final ViewTreeObserver.OnScrollChangedListener scrollListener = this::refreshGlass;
    private ViewTreeObserver scrollObserver;
    private FrostedBackdrop backdrop;
    private int alpha = 255;

    public static void install(ViewGroup bar, ViewGroup menu) {
        if (menu.getLayoutParams() instanceof FrameLayout.LayoutParams) {
            FrameLayout.LayoutParams layout = (FrameLayout.LayoutParams) menu.getLayoutParams();
            int margin = Math.round(26 * bar.getResources().getDisplayMetrics().density);
            layout.setMarginStart(layout.getMarginStart() + margin);
            layout.setMarginEnd(layout.getMarginEnd() + margin);
            menu.setLayoutParams(layout);
        }
        FloatingNavigation background = new FloatingNavigation(bar, menu);
        bar.setBackgroundTintList(null);
        bar.setBackground(background);
        View.OnLayoutChangeListener onLayout = (view, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) ->
                background.updateMenu();
        bar.addOnLayoutChangeListener(onLayout);
        menu.addOnLayoutChangeListener(onLayout);
        bar.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override public void onViewAttachedToWindow(View view) {
                background.scrollObserver = view.getViewTreeObserver();
                background.scrollObserver.addOnScrollChangedListener(background.scrollListener);
            }

            @Override public void onViewDetachedFromWindow(View view) {
                ViewTreeObserver observer = background.scrollObserver;
                if (observer != null && observer.isAlive()) observer.removeOnScrollChangedListener(background.scrollListener);
                background.scrollObserver = null;
                background.backdrop = null;
            }
        });
    }

    static void frostedChanged(Activity activity) {
        View bar = activity.findViewById(BOTTOM_NAV);
        if (bar == null || !(bar.getBackground() instanceof FloatingNavigation)) return;
        FloatingNavigation navigation = (FloatingNavigation) bar.getBackground();
        if (!LayoutChoice.useFrostedNavigation(bar.getContext())) navigation.backdrop = null;
        navigation.invalidateSelf();
    }

    private void refreshGlass() {
        if (LayoutChoice.useFrostedNavigation(bar.getContext())) invalidateSelf();
    }

    public static void selectionChanged(View item) {
        FloatingNavigation background = forItem(item);
        if (background != null) background.invalidateSelf();
    }

    public static void feedbackChanged(View item) {
        FloatingNavigation background = forItem(item);
        if (background != null) background.applyFeedback(item);
    }

    private static FloatingNavigation forItem(View item) {
        ViewParent menu = item.getParent();
        if (menu == null || !(menu.getParent() instanceof View)) return null;
        Drawable background = ((View) menu.getParent()).getBackground();
        return background instanceof FloatingNavigation ? (FloatingNavigation) background : null;
    }

    private FloatingNavigation(ViewGroup bar, ViewGroup menu) {
        this.bar = bar;
        this.menu = menu;
        density = bar.getResources().getDisplayMetrics().density;
        Drawable original = bar.getBackground();
        ColorStateList nativeColor = original instanceof GradientDrawable ? ((GradientDrawable) original).getColor() : null;
        boolean dark = nativeColor != null ? Color.luminance(nativeColor.getDefaultColor()) < 0.35f
                : (bar.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                    == Configuration.UI_MODE_NIGHT_YES;
        fill = dark ? 0xff313133 : 0xffebebed;
        activeFill = dark ? 0xff49494c : 0xffd0d0d3;
        backdropColor = nativeColor == null ? dark ? 0xff191a1e : 0xfff9f9fb : nativeColor.getDefaultColor();
        feedbackColor = dark ? 0x30ffffff : 0x24000000;
    }

    private void updateMenu() {
        int visibleTabs = 0;
        for (int i = 0; i < menu.getChildCount(); i++) {
            View item = menu.getChildAt(i);
            if (item.getVisibility() == View.GONE) continue;
            visibleTabs++;
            applyFeedback(item);
        }
        if (visibleTabs > 0 && menu.getLayoutParams() instanceof FrameLayout.LayoutParams) {
            FrameLayout.LayoutParams layout = (FrameLayout.LayoutParams) menu.getLayoutParams();
            int available = bar.getWidth() - bar.getPaddingLeft() - bar.getPaddingRight()
                    - layout.getMarginStart() - layout.getMarginEnd();
            int width = Math.min(available, Math.round(66 * density) * visibleTabs);
            if (width > 0 && layout.width != width) {
                layout.width = width;
                menu.setLayoutParams(layout);
            }
        }
        invalidateSelf();
    }

    private void applyFeedback(View item) {
        View iconContainer = item.findViewById(ICON_CONTAINER);
        if (iconContainer != null && iconContainer.getForeground() instanceof RippleDrawable) {
            iconContainer.setForeground(null);
        }
        if (!(item.getBackground() instanceof FeedbackState)) {
            // Draw the hint on the bar so the item cannot clip the wider indicator.
            item.setBackground(new FeedbackState(this));
        }
        item.setDefaultFocusHighlightEnabled(false);
    }

    private void updatePillBounds() {
        // The native icon-only items are centered on this row. Keep both pill edges equidistant from it.
        float iconCenter = (menu.getTop() + menu.getBottom()) / 2f;
        float topLimit = Math.max(bar.getPaddingTop() + 2 * density, menu.getTop() + 8 * density);
        float bottomLimit = Math.min(bar.getHeight() - bar.getPaddingBottom() - 8 * density,
                menu.getBottom() - 8 * density);
        float halfHeight = Math.min(iconCenter - topLimit, bottomLimit - iconCenter);
        pill.set(Math.max(bar.getPaddingLeft() + 8 * density, menu.getLeft() - 7 * density),
                iconCenter - halfHeight,
                Math.min(bar.getWidth() - bar.getPaddingRight() - 8 * density, menu.getRight() + 7 * density),
                iconCenter + halfHeight);
    }

    @Override public void draw(Canvas canvas) {
        if (menu.getWidth() == 0 || menu.getHeight() == 0) return;
        updatePillBounds();
        if (pill.isEmpty()) return;

        if (LayoutChoice.useFloatingPlayer(bar)) {
            shadow.set(pill);
            shadow.inset(-2 * density, -2 * density);
            shadow.offset(0, 2 * density);
            paint.setColor(Color.BLACK);
            paint.setAlpha(22 * alpha / 255);
            canvas.drawRoundRect(shadow, shadow.height() / 2, shadow.height() / 2, paint);
        }

        float radius = pill.height() / 2;
        boolean frosted = LayoutChoice.useFrostedNavigation(bar.getContext());
        int bodyAlpha = frosted ? drawGlass(canvas, radius) : 255;
        paint.setColor(fill);
        paint.setAlpha(bodyAlpha * alpha / 255);
        canvas.drawRoundRect(pill, radius, radius, paint);
        drawIndicator(canvas, frosted);
        if (frosted) drawGrain(canvas, radius);
        drawFeedback(canvas);
    }

    private int drawGlass(Canvas canvas, float radius) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || !canvas.isHardwareAccelerated()) return 218;
        if (backdrop == null) backdrop = new FrostedBackdrop(density, backdropColor);
        glassOutline.reset();
        glassOutline.addRoundRect(pill, radius, radius, Path.Direction.CW);
        int saved = canvas.save();
        try {
            canvas.clipPath(glassOutline);
            return backdrop.draw(canvas, bar, pill) ? 128 : 218;
        } finally {
            canvas.restoreToCount(saved);
        }
    }

    private void drawGrain(Canvas canvas, float radius) {
        if (grainPaint.getShader() == null) {
            final int size = 64;
            int[] pixels = new int[size * size];
            Random random = new Random(1843L);
            for (int i = 0; i < pixels.length; i++) {
                int opacity = random.nextInt(11);
                pixels[i] = (opacity << 24) | (random.nextBoolean() ? 0xffffff : 0);
            }
            Bitmap noise = Bitmap.createBitmap(pixels, size, size, Bitmap.Config.ARGB_8888);
            grainPaint.setShader(new BitmapShader(noise, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT));
        }
        grainPaint.setAlpha(alpha);
        canvas.drawRoundRect(pill, radius, radius, grainPaint);
    }

    private void drawIndicator(Canvas canvas, boolean frosted) {
        for (int i = 0; i < menu.getChildCount(); i++) {
            View item = menu.getChildAt(i);
            if (!item.isSelected() || item.getVisibility() != View.VISIBLE || item.getWidth() == 0) continue;
            drawItemCapsule(canvas, item, activeFill, (frosted ? 195 : 255) * alpha / 255);
            return;
        }
    }

    private void drawFeedback(Canvas canvas) {
        long now = SystemClock.uptimeMillis();
        for (int i = 0; i < menu.getChildCount(); i++) {
            View item = menu.getChildAt(i);
            if (item.getVisibility() != View.VISIBLE || !(item.getBackground() instanceof FeedbackState)) continue;
            FeedbackState state = (FeedbackState) item.getBackground();
            float opacity = state.opacity(now);
            if (opacity <= 0f) continue;
            drawItemCapsule(canvas, item, feedbackColor, Math.round(Color.alpha(feedbackColor) * alpha / 255f * opacity));
            if (!state.highlighted) bar.postInvalidateOnAnimation();
        }
    }

    private void drawItemCapsule(Canvas canvas, View item, int color, int opacity) {
        if (item.getVisibility() != View.VISIBLE || item.getWidth() == 0) return;
        float gap = 3 * density;
        float extension = 7 * density;
        float left = Math.max(pill.left + gap, menu.getLeft() + item.getLeft() - extension);
        float right = Math.min(pill.right - gap, menu.getLeft() + item.getRight() + extension);
        indicator.set(left, pill.top + gap, right, pill.bottom - gap);
        if (indicator.isEmpty()) return;
        paint.setColor(color);
        paint.setAlpha(opacity);
        float radius = indicator.height() / 2;
        canvas.drawRoundRect(indicator, radius, radius, paint);
    }

    @Override public void setAlpha(int alpha) {
        this.alpha = alpha;
        invalidateSelf();
    }

    @Override public void setColorFilter(ColorFilter filter) {
        paint.setColorFilter(filter);
        invalidateSelf();
    }

    @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }

    private static final class FeedbackState extends ColorDrawable {
        private static final long FADE_MS = 160;
        private final FloatingNavigation navigation;
        private boolean highlighted;
        private long fadeUntil;

        FeedbackState(FloatingNavigation navigation) {
            super(Color.TRANSPARENT);
            this.navigation = navigation;
        }

        @Override public boolean isStateful() { return true; }

        @Override protected boolean onStateChange(int[] states) {
            boolean next = false;
            for (int state : states) {
                if (state == android.R.attr.state_pressed || state == android.R.attr.state_focused) {
                    next = true;
                    break;
                }
            }
            if (highlighted == next) return false;
            highlighted = next;
            fadeUntil = !next && ValueAnimator.areAnimatorsEnabled() ? SystemClock.uptimeMillis() + FADE_MS : 0L;
            navigation.invalidateSelf();
            return true;
        }

        float opacity(long now) {
            return highlighted ? 1f : Math.max(0f, (fadeUntil - now) / (float) FADE_MS);
        }
    }
}
