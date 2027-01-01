package app.voidhack.extension.applemusic.glass;

import android.animation.ValueAnimator;
import android.content.res.AssetManager;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Rect;
import android.view.Choreographer;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.TextView;

import app.voidhack.extension.applemusic.appearance.MaterialYouAccent;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;
import app.voidhack.extension.applemusic.diagnostics.PatchLog;

final class GlassController implements View.OnAttachStateChangeListener,
        ViewTreeObserver.OnPreDrawListener, Choreographer.FrameCallback, GlassLensDrawable.Host {
    final ViewGroup navigation;
    final GlassDrawable material;
    final GlassLensDrawable lens;
    final GlassTouch touch;
    final GlassSurfaceMotion surfaceMotion;
    GlassBlurSuppression nativeBlur;
    final GlassSpring position = new GlassSpring(520f, 0.78f, 0.15f);
    final GlassSpring width = new GlassSpring(520f, 0.85f, 0.15f);
    final GlassSpring pressure = new GlassSpring(400f, 0.72f, 0.001f);
    final GlassSpring shape = new GlassSpring(360f, 0.38f, 0.001f);
    private final Set<View> boundItems = Collections.newSetFromMap(new IdentityHashMap<>());
    private final View target;
    private final int[] navigationLocation = new int[2];
    private final int[] targetLocation = new int[2];
    private int backdropX = Integer.MIN_VALUE;
    private int backdropY = Integer.MIN_VALUE;
    private ViewTreeObserver observer;
    ViewGroup menu;
    private float selectedCenter = Float.NaN;
    private float selectedWidth;
    private boolean colorsApplied;
    private int appliedActiveColor;
    private AssetManager accentAssets;
    private boolean accentDark;
    private int accent;
    private boolean tintAvailable = true;
    private boolean framePosted;
    private long previousFrame;

    GlassController(ViewGroup navigation, View target, LiquidGlass.Backdrop backdrop) {
        this.navigation = navigation;
        this.target = target;
        material = new GlassDrawable(navigation, backdrop);
        surfaceMotion = new GlassSurfaceMotion(navigation, material);
        lens = new GlassLensDrawable(this);
        touch = new GlassTouch(this);
        navigation.setOnTouchListener(touch);
    }

    @Override public View surface() { return navigation; }
    @Override public GlassDrawable material() { return material; }
    @Override public ViewGroup inkView() { return menu; }
    @Override public int activeColor() { return selectionAccent(material.dark); }

    void attach() {
        if (observer != null) return;
        backdropX = backdropY = Integer.MIN_VALUE;
        observer = navigation.getViewTreeObserver();
        observer.addOnPreDrawListener(this);
        if (navigation.getParent() instanceof ViewGroup) {
            ((ViewGroup) navigation.getParent()).getOverlay().add(lens);
        }
        onPreDraw();
    }

    @Override public void onViewAttachedToWindow(View view) { attach(); }

    @Override public void onViewDetachedFromWindow(View view) {
        if (nativeBlur != null) nativeBlur.setActive(false);
        if (observer != null && observer.isAlive()) observer.removeOnPreDrawListener(this);
        observer = null;
        if (navigation.getParent() instanceof ViewGroup) {
            ((ViewGroup) navigation.getParent()).getOverlay().remove(lens);
        }
        Choreographer.getInstance().removeFrameCallback(this);
        framePosted = false;
        previousFrame = 0;
        touch.cancel();
        pressure.snap(0f);
        surfaceMotion.stop();
        shape.snap(0f);
        publishMotion();
        if (material.backdrop != null) material.backdrop.release();
    }

    View selectedItem() {
        if (menu == null) return null;
        for (int i = 0; i < menu.getChildCount(); i++) {
            View item = menu.getChildAt(i);
            if (item.isSelected() && item.getVisibility() == View.VISIBLE) return item;
        }
        return null;
    }

    @Override public boolean onPreDraw() {
        if (nativeBlur != null) nativeBlur.setActive(navigation.getBackground() == material);
        if (navigation.getVisibility() != View.VISIBLE && !touch.active()) return true;
        if (material.backdrop != null && navigation.isShown()) {
            if (navigation.getBackground() == material) material.backdrop.refreshIfDirty();
            // The player sheet translates the bar without re-recording its background.
            navigation.getLocationOnScreen(navigationLocation);
            target.getLocationOnScreen(targetLocation);
            int dx = navigationLocation[0] - targetLocation[0];
            int dy = navigationLocation[1] - targetLocation[1];
            if (dx != backdropX || dy != backdropY) {
                backdropX = dx;
                backdropY = dy;
                invalidate();
            }
        }
        if (navigation.getChildCount() == 0 || !(navigation.getChildAt(0) instanceof ViewGroup)) return true;
        ViewGroup currentMenu = (ViewGroup) navigation.getChildAt(0);
        if (menu != currentMenu) {
            boundItems.clear();
            menu = currentMenu;
            menu.setMotionEventSplittingEnabled(false);
            menu.setOnTouchListener(touch);
        }
        TextView inactiveLabel = null;
        boolean hovering = navigation.isHovered() || menu.isHovered();
        for (int i = 0; i < menu.getChildCount(); i++) {
            View item = menu.getChildAt(i);
            if (item.getVisibility() != View.VISIBLE) continue;
            hovering |= item.isHovered();
            if (boundItems.add(item)) item.setOnTouchListener(touch);
            if (!item.isSelected() && inactiveLabel == null) inactiveLabel = visibleLabel(item);
        }
        surfaceMotion.hover(hovering);
        View selected = selectedItem();
        if (selected != null) {
            boolean dark = inactiveLabel == null ? material.dark
                    : Color.luminance(inactiveLabel.getCurrentTextColor()) > 0.5f;
            int targetActiveColor = activeColor(selected, dark);
            TextView active = visibleLabel(selected);
            if (!colorsApplied || material.dark != dark || (tintAvailable
                    && (appliedActiveColor != targetActiveColor
                    || (active != null && active.getCurrentTextColor() != targetActiveColor)))) {
                material.dark = dark;
                applyColors(targetActiveColor);
                invalidate();
            }
            if (!touch.active()) moveTo(selected, material.selectionWidth > 0f);
        }
        if (navigation.getParent() instanceof ViewGroup) {
            ViewGroup parent = (ViewGroup) navigation.getParent();
            lens.setBounds(0, 0, parent.getWidth(), parent.getHeight());
        }
        return true;
    }

    static TextView visibleLabel(View view) {
        if (view.getVisibility() != View.VISIBLE) return null;
        if (view instanceof TextView) return (TextView) view;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                TextView label = visibleLabel(group.getChildAt(i));
                if (label != null) return label;
            }
        }
        return null;
    }

    static ColorStateList tabColors(int active, boolean dark) {
        return new ColorStateList(
                new int[][]{{android.R.attr.state_checked}, {android.R.attr.state_selected}, {}},
                new int[]{active, active, dark ? 0xfff5f5f7 : 0xff161618});
    }

    private void applyColors(int active) {
        if (tintAvailable) {
            ColorStateList colors = tabColors(active, material.dark);
            try {
                navigation.getClass().getMethod("setItemIconTintList", ColorStateList.class).invoke(navigation, colors);
                navigation.getClass().getMethod("setItemTextColor", ColorStateList.class).invoke(navigation, colors);
                appliedActiveColor = active;
            } catch (ReflectiveOperationException exception) {
                tintAvailable = false;
                PatchLog.w(LiquidGlass.TAG, "Keeping native tab tint: navigation API unavailable", exception);
            }
        }
        colorsApplied = true;
    }

    private int activeColor(View selected, boolean dark) {
        if (material.backdrop != null && touch.active() && !lensCoversSelected(selected)) {
            return dark ? 0xfff5f5f7 : 0xff161618;
        }
        return selectionAccent(dark);
    }

    private int selectionAccent(boolean dark) {
        AssetManager assets = navigation.getResources().getAssets();
        if (assets != accentAssets || dark != accentDark) {
            accentAssets = assets;
            accentDark = dark;
            accent = resolveAccent(navigation, dark);
        }
        return accent;
    }

    static int resolveAccent(View navigation, boolean dark) {
        return MaterialYouAccent.forSurface(navigation.getContext(), dark,
                dark ? LiquidGlass.ACTIVE_DARK : LiquidGlass.ACTIVE_LIGHT);
    }

    private boolean lensCoversSelected(View selected) {
        if (menu == null || selected.getWidth() <= 0) return true;
        float itemCenter = menu.getLeft() + selected.getLeft() + selected.getWidth() / 2f;
        return Math.abs(material.center - itemCenter) <= selected.getWidth() * 0.35f;
    }

    void moveTo(View item, boolean animate) {
        float center = menu.getLeft() + item.getLeft() + item.getWidth() / 2f;
        float targetWidth = selectionWidth(item, center);
        if (center == selectedCenter && targetWidth == selectedWidth) return;
        selectedCenter = center;
        selectedWidth = targetWidth;
        position.target = center;
        width.target = targetWidth;
        if (!animate) {
            position.snap(center);
            width.snap(targetWidth);
            publishMotion();
        }
        scheduleFrame();
    }

    private float selectionWidth(View item, float center) {
        Rect bounds = material.getBounds();
        float inset = GlassDrawable.INSET_DP * material.density;
        float availableWidth = bounds.width() - 2f * inset;
        if (availableWidth <= 0f || menu.getWidth() <= 0) return item.getWidth();

        float leftmostCenter = center;
        float rightmostCenter = center;
        for (int i = 0; i < menu.getChildCount(); i++) {
            View tab = menu.getChildAt(i);
            if (tab.getVisibility() != View.VISIBLE || tab.getWidth() == 0) continue;
            float tabCenter = menu.getLeft() + tab.getLeft() + tab.getWidth() / 2f;
            leftmostCenter = Math.min(leftmostCenter, tabCenter);
            rightmostCenter = Math.max(rightmostCenter, tabCenter);
        }
        // Fit the shared pill to the larger end clearance. The bar clamps it at either end.
        float endClearance = Math.max(leftmostCenter - bounds.left, bounds.right - rightmostCenter);
        return Math.min(availableWidth, 2f * (endClearance - inset));
    }

    void press(View item) {
        moveTo(item, true);
        pressure.target = 1f;
        scheduleFrame();
    }

    void drag(float localX, float speed) {
        float half = material.selectionWidth * 0.625f;
        float constrained = Math.max(half, Math.min(navigation.getWidth() - half, localX));
        float overshoot = localX - constrained;
        position.target = constrained + Math.signum(overshoot) * material.density * 4f
                * (1f - (float) Math.exp(-Math.abs(overshoot) / (material.density * 20f)));
        float deformation = Math.min(0.14f, Math.abs(speed) / (material.density * 12000f));
        if (Math.abs(overshoot) > material.density) {
            if (shape.target >= 0f) shape.velocity -= Math.min(3f, Math.abs(speed) / (material.density * 1000f));
            deformation = -0.12f;
        }
        shape.target = deformation;
        selectedCenter = Float.NaN;
        scheduleFrame();
    }

    void release(float speed) {
        pressure.target = 0f;
        surfaceMotion.release();
        shape.target = 0f;
        shape.velocity -= Math.min(2.8f, Math.abs(speed) / (material.density * 1500f));
        selectedCenter = Float.NaN;
        View selected = selectedItem();
        if (selected != null) moveTo(selected, true);
        scheduleFrame();
    }

    private void scheduleFrame() {
        if (!ValueAnimator.areAnimatorsEnabled()) {
            position.snap(position.target);
            width.snap(width.target);
            pressure.snap(pressure.target);
            shape.snap(0f);
            publishMotion();
        } else if (!framePosted && navigation.isAttachedToWindow()) {
            framePosted = true;
            Choreographer.getInstance().postFrameCallback(this);
        }
    }

    @Override public void doFrame(long frameTimeNanos) {
        framePosted = false;
        float dt = previousFrame == 0 ? 1f / 120f : Math.min(0.032f, (frameTimeNanos - previousFrame) / 1_000_000_000f);
        previousFrame = frameTimeNanos;
        boolean moving = position.advance(dt);
        moving |= width.advance(dt);
        moving |= pressure.advance(dt);
        moving |= shape.advance(dt);
        publishMotion();
        if (moving) scheduleFrame();
        else previousFrame = 0;
    }

    private void publishMotion() {
        material.center = position.value;
        material.selectionWidth = width.value;
        material.press = Math.max(0f, Math.min(1f, pressure.value));
        material.deformation = Math.max(-0.16f, Math.min(0.16f, shape.value));
        invalidate();
    }

    private void invalidate() {
        material.invalidateSelf();
        lens.invalidateSelf();
    }
}
