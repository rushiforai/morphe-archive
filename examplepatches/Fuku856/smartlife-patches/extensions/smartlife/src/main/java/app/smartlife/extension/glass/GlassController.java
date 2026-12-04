/*
 * Adapted from nich87-patches (https://github.com/Nich87/nich87-patches), GPLv3.
 */
package app.smartlife.extension.glass;

import android.graphics.Color;
import android.view.Choreographer;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.TabWidget;
import android.widget.TextView;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;

/**
 * Drives the glass tab bar. The tab views are the direct children of the TabWidget, so the
 * TabWidget is both the glass surface ({@link #navigation}) and the item container
 * ({@link #menu}). The number of tabs is never assumed: the "Hide navigation tabs" patch can
 * leave two to five, and the app rebuilds the tabs when the tab set changes.
 */
final class GlassController implements View.OnAttachStateChangeListener,
        ViewTreeObserver.OnPreDrawListener, Choreographer.FrameCallback {
    final TabWidget navigation;
    final ViewGroup menu;
    final GlassDrawable material;
    final GlassLensDrawable lens;
    final GlassTouch touch;
    final GlassSurfaceMotion surfaceMotion;
    final GlassLayout layout;
    private final GlassBackdropLayout content;
    final GlassSpring position = new GlassSpring(520f, 0.78f, 0.15f);
    final GlassSpring width = new GlassSpring(520f, 0.85f, 0.15f);
    final GlassSpring pressure = new GlassSpring(400f, 0.72f, 0.001f);
    final GlassSpring shape = new GlassSpring(360f, 0.38f, 0.001f);
    private final Set<View> boundItems = Collections.newSetFromMap(new IdentityHashMap<>());
    private ViewTreeObserver observer;
    private float selectedCenter = Float.NaN;
    private float selectedWidth;
    private boolean framePosted;
    private long previousFrame;

    GlassController(TabWidget navigation, GlassBackdropLayout content, View divider,
                    LiquidGlass.Backdrop backdrop) {
        this.navigation = navigation;
        menu = navigation;
        material = new GlassDrawable(navigation, backdrop);
        surfaceMotion = new GlassSurfaceMotion(navigation, material);
        lens = new GlassLensDrawable(this);
        touch = new GlassTouch(this);
        layout = new GlassLayout(navigation, content, divider);
        this.content = content;
        navigation.setOnTouchListener(touch);
        navigation.setMotionEventSplittingEnabled(false);
    }

    void attach() {
        if (observer != null) return;
        observer = navigation.getViewTreeObserver();
        observer.addOnPreDrawListener(this);
        layout.attach();
        if (navigation.getParent() instanceof ViewGroup) {
            ((ViewGroup) navigation.getParent()).getOverlay().add(lens);
        }
        onPreDraw();
    }

    @Override public void onViewAttachedToWindow(View view) { attach(); }

    @Override public void onViewDetachedFromWindow(View view) {
        if (observer != null && observer.isAlive()) observer.removeOnPreDrawListener(this);
        observer = null;
        layout.detach();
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
        for (int i = 0; i < menu.getChildCount(); i++) {
            View item = menu.getChildAt(i);
            if (item.isSelected() && item.getVisibility() == View.VISIBLE) return item;
        }
        return null;
    }

    @Override public boolean onPreDraw() {
        // INavBar.c() sets a plain background color on the TabWidget; put the glass back.
        if (navigation.getBackground() != material) navigation.setBackground(material);
        // Keep the backgrounds seen through the glass current.
        content.refreshBackdrop();
        if (boundItems.size() > menu.getChildCount()) {
            // The app cleared and rebuilt its tabs; forget the views that are gone.
            boundItems.removeIf(item -> item.getParent() != menu);
        }
        TextView inactiveLabel = null;
        boolean hovering = navigation.isHovered();
        for (int i = 0; i < menu.getChildCount(); i++) {
            View item = menu.getChildAt(i);
            if (item.getVisibility() != View.VISIBLE) continue;
            hovering |= item.isHovered();
            if (boundItems.add(item)) {
                item.setOnTouchListener(touch);
                GlassTabItem.enlarge(item, material.density);
                selectedCenter = Float.NaN;
            }
            if (!item.isSelected() && inactiveLabel == null) inactiveLabel = visibleLabel(item);
        }
        surfaceMotion.hover(hovering);
        View selected = selectedItem();
        if (selected != null) {
            boolean dark = inactiveLabel == null ? material.dark
                    : Color.luminance(inactiveLabel.getCurrentTextColor()) > 0.5f;
            int active = activeColor(selected, dark);
            if (material.dark != dark || material.activeColor != active) {
                material.dark = dark;
                material.activeColor = active;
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

    /**
     * The tab's label, used for its colors. A hidden label still counts ("Show tab labels" off
     * hides it), so the colors keep following the app's theme.
     */
    static TextView visibleLabel(View view) {
        if (view instanceof TextView && ((TextView) view).length() > 0) return (TextView) view;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                TextView label = visibleLabel(group.getChildAt(i));
                if (label != null) return label;
            }
        }
        return null;
    }

    /** The ink of the selected tab, read from its label so the app's theme color is kept. */
    private static int activeColor(View selected, boolean dark) {
        TextView label = visibleLabel(selected);
        if (label != null && Color.alpha(label.getCurrentTextColor()) > 0) {
            return label.getCurrentTextColor() | 0xff000000;
        }
        return dark ? LiquidGlass.ACTIVE_DARK : LiquidGlass.ACTIVE_LIGHT;
    }

    float itemCenter(View item) {
        return item.getLeft() + item.getWidth() / 2f;
    }

    void moveTo(View item, boolean animate) {
        float center = itemCenter(item);
        if (center == selectedCenter && item.getWidth() == selectedWidth) return;
        selectedCenter = center;
        selectedWidth = item.getWidth();
        position.target = center;
        width.target = selectedWidth;
        if (!animate) {
            position.snap(center);
            width.snap(selectedWidth);
            publishMotion();
        }
        scheduleFrame();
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
        if (!LiquidGlass.animatorsEnabled(navigation.getContext())) {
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
