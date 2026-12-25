package app.voidhack.extension.applemusic.glass;

import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.os.Build;
import android.view.Choreographer;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.accessibility.AccessibilityManager;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

/**
 * Interactive QuartzCore Liquid Glass controller for the tablet top navigation pill
 * ({@code top_nav_blur} + {@code top_nav_tabs}), matching the phone bottom bar's
 * resting selection capsule, press/hover/parallax surface motion, and 4-stage
 * refractive drag lens.
 */
public final class GlassTopNav implements View.OnAttachStateChangeListener,
        ViewTreeObserver.OnPreDrawListener, Choreographer.FrameCallback,
        GlassLensDrawable.Host, View.OnTouchListener {

    private static WeakReference<GlassTopNav> activeRef = new WeakReference<>(null);
    private static Object savedPillModifier;
    private static Boolean pendingDark;
    private static int pendingActiveColor;
    private static List<Object> pendingTabs;
    private static GlassTabClicker pendingClicker;
    private static Object pendingSelectedTab;
    private static Object pendingRowCoords;

    private final View blur;
    private final ViewGroup tabsView;
    private final View target;
    private final GlassDrawable material;
    private final GlassSurfaceMotion surfaceMotion;
    private final GlassLensDrawable lens;
    private final View touchTarget;
    private final int slop;

    private final GlassSpring position = new GlassSpring(520f, 0.78f, 0.15f);
    private final GlassSpring width = new GlassSpring(520f, 0.85f, 0.15f);
    private final GlassSpring pressure = new GlassSpring(400f, 0.72f, 0.001f);
    private final GlassSpring shape = new GlassSpring(360f, 0.38f, 0.001f);

    private final int[] blurLocation = new int[2];
    private final int[] targetLocation = new int[2];
    private ViewTreeObserver observer;
    private int lastDx = Integer.MIN_VALUE;
    private int lastDy = Integer.MIN_VALUE;
    private int lastBlurW;
    private int lastBlurH;

    private GlassRowLayout rowCoords;
    private final List<Object> tabs = new ArrayList<>();
    private GlassTabClicker clicker;
    private Object selectedTab;
    private int selectedIndex = -1;
    private float[] tabCenter = new float[0];
    private float[] tabWidth = new float[0];
    private float minTabLeft;
    private float maxTabRight;
    private int tabCount;
    private float selectedCenter = Float.NaN;
    private float selectedWidth;
    private boolean layoutDirty = true;

    private int heldIndex = -1;
    private VelocityTracker tracker;
    private float downX;
    private float downY;
    private boolean dragging;
    private boolean cancelled;

    private boolean framePosted;
    private long previousFrame;
    private int lastTouchW = -1;
    private int lastTouchH = -1;
    private int activeColor;
    private int keyColorResId = -1;

    GlassTopNav(View blur, ViewGroup tabsView, View target, LiquidGlass.Backdrop backdrop) {
        this.blur = blur;
        this.tabsView = tabsView;
        this.target = target;
        material = new GlassDrawable(blur, backdrop);
        if (pendingDark != null) {
            material.dark = pendingDark;
        }
        activeColor = pendingActiveColor;
        surfaceMotion = new GlassSurfaceMotion(blur, tabsView, material);
        lens = new GlassLensDrawable(this);
        slop = ViewConfiguration.get(blur.getContext()).getScaledTouchSlop();

        touchTarget = new View(blur.getContext());
        touchTarget.setClickable(true);
        touchTarget.setFocusable(false);
        touchTarget.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        touchTarget.setVisibility(View.GONE);
        touchTarget.setOnTouchListener(this);
    }

    void bindRow(GlassRowLayout layout, List<?> items, GlassTabClicker onClick) {
        rowCoords = layout;
        tabs.clear();
        if (items != null) tabs.addAll(items);
        clicker = onClick;
        layoutDirty = true;
        blur.invalidate();
    }

    void selectTab(Object tab) {
        selectedTab = tab;
        syncSelectedIndex();
    }

    void useAsBackground() {
        blur.setBackground(material);
        blur.addOnAttachStateChangeListener(this);
    }

    static void install(View blur, ViewGroup tabsView, View target) {
        if (Build.VERSION.SDK_INT < 33 || blur.getId() == View.NO_ID) return;
        if (blur.getTag(blur.getId()) instanceof GlassTopNav) return;
        LiquidGlass.Backdrop backdrop = LiquidGlass.backdrop(target, blur);
        if (backdrop == null) return;

        blur.setClipToOutline(false);
        blur.setElevation(0f);
        blur.setOutlineProvider(null);
        int depth = 0;
        for (ViewParent parent = blur.getParent();
                parent instanceof ViewGroup group && depth < 3;
                parent = parent.getParent(), depth++) {
            group.setClipChildren(false);
            group.setClipToPadding(false);
        }

        GlassTopNav controller = new GlassTopNav(blur, tabsView, target, backdrop);
        controller.bindRow(pendingRowCoords instanceof GlassRowLayout layout ? layout : null,
                pendingTabs, pendingClicker);
        controller.selectedTab = pendingSelectedTab;
        blur.setTag(blur.getId(), controller);
        activeRef = new WeakReference<>(controller);
        blur.addOnAttachStateChangeListener(controller);
        if (blur.isAttachedToWindow()) controller.attach();
    }

    // ---- Static Compose / layout hooks (called from patched bytecode) ----

    @SuppressWarnings("unused")
    public static void beginPillModifier(Object cleanModifier) {
        if (Build.VERSION.SDK_INT >= 33) {
            savedPillModifier = cleanModifier;
        }
    }

    @SuppressWarnings("unused")
    public static void onPillSurfaceColor(long materialColor) {
        if (Build.VERSION.SDK_INT < 33) return;
        // Compose sRGB Color packs ARGB in upper 32 bits when (color & 63) == 0.
        if ((materialColor & 63L) == 0L) {
            boolean dark = ((materialColor >>> 48) & 0xffL) < 128L;
            boolean modeChanged = pendingDark != null && pendingDark != dark;
            pendingDark = dark;
            if (modeChanged) pendingActiveColor = 0;
            GlassTopNav nav = activeRef.get();
            if (nav != null && nav.material.dark != dark) {
                nav.material.dark = dark;
                nav.activeColor = 0;
                nav.invalidate();
            }
        }
    }

    @SuppressWarnings("unused")
    public static void onActiveTabColor(long composeColor) {
        if (Build.VERSION.SDK_INT < 33) return;
        int argb = GlassTabletPolicy.unpackComposeColor(composeColor);
        if (argb == 0) return;
        pendingActiveColor = argb;
        GlassTopNav nav = activeRef.get();
        if (nav != null && nav.activeColor != argb) {
            nav.activeColor = argb;
            nav.invalidate();
        }
    }

    @SuppressWarnings("unused")
    public static Object endPillModifier(Object materialModifier) {
        Object clean = savedPillModifier;
        savedPillModifier = null;
        return Build.VERSION.SDK_INT >= 33 && clean != null ? clean : materialModifier;
    }

    @SuppressWarnings("unused")
    public static long activeIndicatorColor(long color) {
        // Compose Color.Transparent is 0L (Color.Unspecified is 16L).
        return Build.VERSION.SDK_INT >= 33 ? 0L : color;
    }

    @SuppressWarnings("unused")
    public static void onTabsComposed(Object tabsList, Object clickerObj) {
        if (Build.VERSION.SDK_INT < 33) return;
        List<Object> copy = null;
        if (tabsList instanceof List<?> list) {
            copy = new ArrayList<>(list);
        }
        GlassTabClicker clicker = clickerObj instanceof GlassTabClicker c ? c : null;
        pendingTabs = copy;
        pendingClicker = clicker;
        GlassTopNav nav = activeRef.get();
        if (nav != null) {
            nav.bindRow(nav.rowCoords, copy, clicker);
            nav.syncSelectedIndex();
        }
    }

    @SuppressWarnings("unused")
    public static void onTabSelected(Object tab, boolean selected) {
        if (Build.VERSION.SDK_INT < 33 || !selected || tab == null) return;
        pendingSelectedTab = tab;
        GlassTopNav nav = activeRef.get();
        if (nav != null) nav.selectTab(tab);
    }

    @SuppressWarnings("unused")
    public static void onRowCoordinates(Object coords) {
        if (Build.VERSION.SDK_INT < 33) return;
        pendingRowCoords = coords;
    }

    @SuppressWarnings("unused")
    public static void onRowPositioned(View blurView) {
        if (Build.VERSION.SDK_INT < 33 || blurView == null) return;
        GlassTopNav nav = blurView.getId() != View.NO_ID
                && blurView.getTag(blurView.getId()) instanceof GlassTopNav bound
                ? bound : activeRef.get();
        if (nav != null && pendingRowCoords instanceof GlassRowLayout layout) {
            nav.rowCoords = layout;
            nav.layoutDirty = true;
            nav.refreshGeometry();
            nav.blur.invalidate();
        }
    }

    // ---- GlassLensDrawable.Host ----

    @Override public View surface() { return blur; }
    @Override public GlassDrawable material() { return material; }
    @Override public ViewGroup inkView() { return tabsView; }
    @Override public int activeColor() {
        return activeColor != 0 ? activeColor : resolveKeyColor();
    }

    private int resolveKeyColor() {
        if (keyColorResId < 0) {
            keyColorResId = blur.getResources().getIdentifier(
                    "key_color", "color", blur.getContext().getPackageName());
        }
        return keyColorResId != 0 ? blur.getContext().getColor(keyColorResId) : 0;
    }

    // ---- Surface rendering (called from TabletGlass.draw) ----

    boolean drawSurface(Canvas canvas) {
        int w = blur.getWidth();
        int h = blur.getHeight();
        if (w <= 0 || h <= 0) return false;
        if (blur.getClipToOutline()) blur.setClipToOutline(false);
        if (lastBlurW != w || lastBlurH != h) {
            lastBlurW = w;
            lastBlurH = h;
            material.setBounds(0, 0, w, h);
            layoutDirty = true;
        }
        if (layoutDirty) {
            refreshGeometry();
        }
        material.draw(canvas);
        return true;
    }

    // ---- View lifecycle ----

    private void attach() {
        if (observer != null) return;
        observer = blur.getViewTreeObserver();
        observer.addOnPreDrawListener(this);
        if (blur.getParent() instanceof ViewGroup parent) {
            parent.getOverlay().add(lens);
        }
        // Never mutate parent.mChildren synchronously inside dispatchAttachedToWindow().
        blur.post(this::ensureTouchTargetAttached);
        lastDx = Integer.MIN_VALUE;
        lastDy = Integer.MIN_VALUE;
        layoutDirty = true;
        onPreDraw();
    }

    private void ensureTouchTargetAttached() {
        if (!blur.isAttachedToWindow()) return;
        if (!(blur.getParent() instanceof ViewGroup parent)) return;
        ViewParent currentParent = touchTarget.getParent();
        if (currentParent != parent) {
            if (currentParent instanceof ViewGroup oldParent) {
                oldParent.removeView(touchTarget);
            }
            int tabsIdx = parent.indexOfChild(tabsView);
            int insertIdx = tabsIdx >= 0 ? tabsIdx + 1 : parent.getChildCount();
            parent.addView(touchTarget, insertIdx, new ViewGroup.LayoutParams(0, 0));
        }
        updateTouchTarget();
    }

    @Override public void onViewAttachedToWindow(View v) { attach(); }

    @Override public void onViewDetachedFromWindow(View v) {
        if (observer != null && observer.isAlive()) observer.removeOnPreDrawListener(this);
        observer = null;
        touchTarget.setVisibility(View.GONE);
        if (blur.getParent() instanceof ViewGroup parent) {
            parent.getOverlay().remove(lens);
            // Never call parent.removeView() synchronously here: ViewGroup.dispatchDetachedFromWindow()
            // iterates mChildren[0..count-1] with a cached count, so removing a sibling nulls out
            // the trailing slot and throws NPE on Activity destroy / rotation.
            if (touchTarget.getParent() == parent) {
                parent.post(() -> {
                    if (!blur.isAttachedToWindow() && touchTarget.getParent() == parent) {
                        parent.removeView(touchTarget);
                    }
                });
            }
        }
        Choreographer.getInstance().removeFrameCallback(this);
        framePosted = false;
        previousFrame = 0;
        cancelTouch();
        pressure.snap(0f);
        surfaceMotion.stop();
        shape.snap(0f);
        publishMotion();
        if (material.backdrop != null) material.backdrop.release();
        if (pendingRowCoords == rowCoords) pendingRowCoords = null;
        if (pendingClicker == clicker) pendingClicker = null;
        rowCoords = null;
        if (activeRef.get() == this) activeRef = new WeakReference<>(null);
    }

    @Override public boolean onPreDraw() {
        if (blur.getClipToOutline()) blur.setClipToOutline(false);
        int w = blur.getWidth();
        int h = blur.getHeight();
        if (w > 0 && h > 0 && (w != lastBlurW || h != lastBlurH)) {
            lastBlurW = w;
            lastBlurH = h;
            material.setBounds(0, 0, w, h);
            layoutDirty = true;
        }
        if (pendingDark == null) {
            boolean dark = (blur.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                    == Configuration.UI_MODE_NIGHT_YES;
            if (material.dark != dark) {
                material.dark = dark;
                invalidate();
            }
        }
        if (layoutDirty) {
            refreshGeometry();
        }
        updateTouchTarget();

        boolean visible = blur.isShown() && blur.getAlpha() > 0.01f;
        if (!visible && touchActive()) {
            cancelTouch();
            release(0f);
        }
        surfaceMotion.hover(visible && touchTarget.isHovered());

        if (visible) {
            blur.getLocationOnScreen(blurLocation);
            target.getLocationOnScreen(targetLocation);
            int dx = blurLocation[0] - targetLocation[0];
            int dy = blurLocation[1] - targetLocation[1];
            if (dx != lastDx || dy != lastDy) {
                lastDx = dx;
                lastDy = dy;
                blur.invalidate();
            }
        }
        if (blur.getParent() instanceof ViewGroup parent) {
            lens.setBounds(0, 0, parent.getWidth(), parent.getHeight());
        }
        return true;
    }

    // ---- Tab geometry & selection state ----

    private void refreshGeometry() {
        if (rowCoords == null || blur.getWidth() <= 0 || blur.getHeight() <= 0) return;
        float[] centers;
        float[] widths;
        int count;
        float minL = Float.MAX_VALUE;
        float maxR = -Float.MAX_VALUE;
        try {
            List<?> children = rowCoords.glassRowChildren();
            if (children == null || children.size() < 2) return;
            // Child 0 is the hamburger drawer button; children 1..N are the selectable tabs.
            count = children.size() - 1;
            if (!tabs.isEmpty()) {
                count = Math.min(count, tabs.size());
            }
            if (count <= 0) return;
            centers = new float[count];
            widths = new float[count];
            float inset = GlassDrawable.INSET_DP * material.density;
            for (int i = 0; i < count; i++) {
                Object child = children.get(i + 1);
                long offset = rowCoords.glassChildOffset(child);
                long size = rowCoords.glassChildSize(child);
                float left = Float.intBitsToFloat((int) (offset >> 32));
                float w = (int) (size >> 32);
                float h = (int) (size & 0xffffffffL);
                if (w <= 0f) return;
                centers[i] = left + w * 0.5f;
                boolean isIconCircle = Math.abs(w - h) <= 4f * material.density;
                widths[i] = isIconCircle ? Math.max(h - 2f * inset, w - 2f * inset) : w;
                if (left < minL) minL = left;
                if (left + w > maxR) maxR = left + w;
            }
        } catch (RuntimeException ignored) {
            // Compose LayoutCoordinates can be detached across Activity rotation / recomposition.
            rowCoords = null;
            return;
        }
        tabCenter = centers;
        tabWidth = widths;
        tabCount = count;
        minTabLeft = minL;
        maxTabRight = maxR;
        layoutDirty = false;
        syncSelectedIndex();
    }

    private void syncSelectedIndex() {
        int found = -1;
        if (selectedTab != null && !tabs.isEmpty()) {
            for (int i = 0; i < tabs.size(); i++) {
                if (selectedTab.equals(tabs.get(i))) {
                    found = i;
                    break;
                }
            }
        }
        if (found >= 0 && found < tabCount) {
            selectedIndex = found;
            if (!touchActive()) {
                moveTo(selectedIndex, material.selectionWidth > 0f);
            }
        }
    }

    private void updateTouchTarget() {
        if (touchTarget.getParent() == null) return;
        AccessibilityManager accessibility = (AccessibilityManager)
                blur.getContext().getSystemService(Context.ACCESSIBILITY_SERVICE);
        boolean touchExploration = accessibility != null && accessibility.isTouchExplorationEnabled();
        int spanW = Math.round(maxTabRight - minTabLeft);
        int spanH = blur.getHeight();
        boolean show = !touchExploration && tabCount > 0 && spanW > 0 && spanH > 0
                && blur.isShown() && blur.getAlpha() > 0.5f;
        if (!show) {
            if (touchTarget.getVisibility() != View.GONE) touchTarget.setVisibility(View.GONE);
            return;
        }
        if (touchTarget.getVisibility() != View.VISIBLE) touchTarget.setVisibility(View.VISIBLE);
        if (lastTouchW != spanW || lastTouchH != spanH) {
            ViewGroup.LayoutParams lp = touchTarget.getLayoutParams();
            if (lp != null) {
                lp.width = spanW;
                lp.height = spanH;
                touchTarget.setLayoutParams(lp);
                lastTouchW = spanW;
                lastTouchH = spanH;
            }
        }
        float tx = blur.getLeft() + minTabLeft;
        float ty = blur.getTop();
        if (touchTarget.getTranslationX() != tx) touchTarget.setTranslationX(tx);
        if (touchTarget.getTranslationY() != ty) touchTarget.setTranslationY(ty);
    }

    // ---- Spring animation (identical parameters to phone GlassController) ----

    private void moveTo(int index, boolean animate) {
        if (index < 0 || index >= tabCount) return;
        float c = tabCenter[index];
        float w = tabWidth[index];
        if (c == selectedCenter && w == selectedWidth) return;
        selectedCenter = c;
        selectedWidth = w;
        position.target = c;
        width.target = w;
        if (!animate) {
            position.snap(c);
            width.snap(w);
            publishMotion();
        }
        scheduleFrame();
    }

    private void press(int index) {
        moveTo(index, true);
        pressure.target = 1f;
        scheduleFrame();
    }

    private void drag(float localX, float speed) {
        int hovered = indexAtLocal(localX);
        if (hovered >= 0 && hovered < tabCount) {
            width.target = tabWidth[hovered];
        }
        float half = Math.max(material.selectionWidth, width.target) * 0.5f;
        float minX = minTabLeft + half;
        float maxX = maxTabRight - half;
        float constrained = minX <= maxX
                ? Math.max(minX, Math.min(maxX, localX))
                : (minTabLeft + maxTabRight) * 0.5f;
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

    private void release(float speed) {
        pressure.target = 0f;
        surfaceMotion.release();
        shape.target = 0f;
        shape.velocity -= Math.min(2.8f, Math.abs(speed) / (material.density * 1500f));
        selectedCenter = Float.NaN;
        if (selectedIndex >= 0 && selectedIndex < tabCount) {
            moveTo(selectedIndex, true);
        }
        scheduleFrame();
    }

    private void scheduleFrame() {
        if (!ValueAnimator.areAnimatorsEnabled()) {
            position.snap(position.target);
            width.snap(width.target);
            pressure.snap(pressure.target);
            shape.snap(0f);
            publishMotion();
        } else if (!framePosted && blur.isAttachedToWindow()) {
            framePosted = true;
            Choreographer.getInstance().postFrameCallback(this);
        }
    }

    @Override public void doFrame(long frameTimeNanos) {
        framePosted = false;
        float dt = previousFrame == 0 ? 1f / 120f
                : Math.min(0.032f, (frameTimeNanos - previousFrame) / 1_000_000_000f);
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
        blur.invalidate();
        lens.invalidateSelf();
        if (blur.getParent() instanceof View parent) parent.invalidate();
    }

    // ---- Touch & horizontal drag-lens interaction ----

    private boolean touchActive() { return heldIndex >= 0 && !cancelled; }

    private void cancelTouch() {
        if (heldIndex >= 0 && touchTarget.getParent() != null) {
            touchTarget.getParent().requestDisallowInterceptTouchEvent(false);
        }
        heldIndex = -1;
        if (tracker != null) {
            tracker.recycle();
            tracker = null;
        }
        dragging = false;
        cancelled = false;
    }

    private float speed() {
        if (tracker == null) return 0f;
        tracker.computeCurrentVelocity(1000, 8000f * material.density);
        return tracker.getXVelocity();
    }

    // The navigation group fits the whole row independently of the pill's press animation.
    static float rowScale(View view) {
        return view.getId() != View.NO_ID && view.getTag(view.getId()) instanceof GlassTopNav
                && view.getParent() instanceof View row ? Math.max(0.01f, row.getScaleX()) : 1f;
    }

    private float toLocalX(float rawX) {
        blur.getLocationOnScreen(blurLocation);
        return (rawX - blurLocation[0]) / Math.max(0.01f, blur.getScaleX() * rowScale(blur));
    }

    private int indexAt(float rawX) {
        return indexAtLocal(toLocalX(rawX));
    }

    private int indexAtLocal(float localX) {
        int nearest = -1;
        float best = Float.MAX_VALUE;
        for (int i = 0; i < tabCount; i++) {
            float delta = Math.abs(localX - tabCenter[i]);
            if (delta < best) {
                best = delta;
                nearest = i;
            }
        }
        return nearest;
    }

    @Override public boolean onTouch(View view, MotionEvent event) {
        AccessibilityManager accessibility = (AccessibilityManager)
                view.getContext().getSystemService(Context.ACCESSIBILITY_SERVICE);
        if (accessibility != null && accessibility.isTouchExplorationEnabled()) return false;
        if (tabCount <= 0) return false;
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                cancelTouch();
                heldIndex = indexAt(event.getRawX());
                if (heldIndex < 0) return false;
                tracker = VelocityTracker.obtain();
                tracker.addMovement(event);
                downX = event.getRawX();
                downY = event.getRawY();
                if (view.getParent() != null) view.getParent().requestDisallowInterceptTouchEvent(true);
                press(heldIndex);
                surfaceMotion.press(downX);
                return true;
            case MotionEvent.ACTION_MOVE:
                if (heldIndex < 0) return true;
                tracker.addMovement(event);
                float dx = event.getRawX() - downX;
                float dy = event.getRawY() - downY;
                if (!dragging && Math.abs(dy) > slop && Math.abs(dy) > Math.abs(dx)) {
                    if (!cancelled) release(0f);
                    cancelled = true;
                    if (view.getParent() != null) view.getParent().requestDisallowInterceptTouchEvent(false);
                }
                if (cancelled) return true;
                surfaceMotion.move(event.getRawX());
                if (!dragging && Math.abs(dx) > slop && Math.abs(dx) > Math.abs(dy)) {
                    dragging = true;
                }
                if (dragging) {
                    drag(toLocalX(event.getRawX()), speed());
                }
                return true;
            case MotionEvent.ACTION_UP:
                if (heldIndex < 0) return true;
                tracker.addMovement(event);
                blur.getLocationOnScreen(blurLocation);
                float scale = rowScale(blur);
                boolean inside = event.getRawX() >= blurLocation[0] - slop
                        && event.getRawX() <= blurLocation[0] + blur.getWidth() * blur.getScaleX() * scale + slop
                        && event.getRawY() >= blurLocation[1] - slop
                        && event.getRawY() <= blurLocation[1] + blur.getHeight() * blur.getScaleY() * scale + slop;
                float releaseDx = event.getRawX() - downX;
                float releaseDy = event.getRawY() - downY;
                dragging |= Math.abs(releaseDx) > slop && Math.abs(releaseDx) > Math.abs(releaseDy);
                int destination = !cancelled && (dragging || inside)
                        ? (dragging ? indexAt(event.getRawX()) : heldIndex) : -1;
                float velocity = speed();
                cancelTouch();
                if (destination >= 0 && destination < tabs.size()) {
                    selectedIndex = destination;
                    selectedTab = tabs.get(destination);
                    moveTo(destination, true);
                    if (clicker != null) {
                        clicker.glassClickTab(selectedTab);
                    }
                }
                release(velocity);
                return true;
            case MotionEvent.ACTION_CANCEL:
            case MotionEvent.ACTION_POINTER_DOWN:
                cancelTouch();
                release(0f);
                return true;
            default:
                return heldIndex >= 0;
        }
    }
}
