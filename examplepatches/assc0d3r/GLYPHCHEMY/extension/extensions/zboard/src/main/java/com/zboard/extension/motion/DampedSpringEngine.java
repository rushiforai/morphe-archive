package com.zboard.extension.motion;

import android.graphics.drawable.Drawable;
import android.os.SystemClock;
import android.view.Choreographer;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import com.zboard.extension.drawable.CouiActionKeyDrawable;
import com.zboard.extension.drawable.CouiGlassKeyDrawable;
import com.zboard.extension.runtime.ZBoardKeyboardRuntime;
import com.zboard.extension.theme.ZBoardPrefs;

/**
 * Single-Choreographer damped harmonic spring, fingertip spotlight, and neighbor proximity glow engine.
 *
 * <p>Checks {@link View#isPressed()} each frame and force-releases active keys on {@code ACTION_UP} /
 * {@code ACTION_CANCEL} so keys never remain visually stuck during fast typing or panel switches.
 */
public final class DampedSpringEngine implements Choreographer.FrameCallback {
    private static final DampedSpringEngine INSTANCE = new DampedSpringEngine();

    private final WeakHashMap<View, KeyAnimState> activeKeys = new WeakHashMap<>();
    private final List<View> neighborScratch = new ArrayList<>(16);
    private final int[] locScratch = new int[2];
    private final int[] keyLocScratch = new int[2];

    private boolean frameScheduled;
    private long lastFrameNanos;
    private int lastSpringStrength = ZBoardPrefs.SPRING_NORMAL;
    private int lastNeighborGlowIntensity = ZBoardPrefs.DEFAULT_NEIGHBOR_GLOW_INTENSITY;

    // Last known live pointer coordinates in screen space (updated by InputView.dispatchTouchEvent)
    private float lastTouchScreenX = Float.NaN;
    private float lastTouchScreenY = Float.NaN;
    private long lastTouchUpdateMs;

    private DampedSpringEngine() {
    }

    public static DampedSpringEngine get() {
        return INSTANCE;
    }

    public boolean isKeyAnimating(View view) {
        return view != null && activeKeys.containsKey(view);
    }

    public void updateLiveTouchScreenPos(float rawX, float rawY) {
        this.lastTouchScreenX = rawX;
        this.lastTouchScreenY = rawY;
        this.lastTouchUpdateMs = SystemClock.uptimeMillis();
    }

    /**
     * Releases any key still visually pressed down (called on InputView ACTION_UP / ACTION_CANCEL).
     * Guarantees zero stuck keys even when Gboard cancels touch internally during fast typing or glide.
     */
    public void releaseAllPressed() {
        if (activeKeys.isEmpty()) return;
        boolean anyChanged = false;
        for (Map.Entry<View, KeyAnimState> entry : activeKeys.entrySet()) {
            KeyAnimState st = entry.getValue();
            if (st.pressed || st.scaleTarget < 0.999f || st.spotTarget > 0.001f || st.neighborTarget > 0.001f) {
                beginRelease(st, lastSpringStrength);
                anyChanged = true;
            }
        }
        if (anyChanged) {
            scheduleFrameIfNeeded();
        }
    }

    /**
     * Immediately resets all keys to 1.0x scale and zero glow (called on keyboard hide / detach).
     */
    public void resetAll() {
        if (activeKeys.isEmpty()) return;
        for (Map.Entry<View, KeyAnimState> entry : activeKeys.entrySet()) {
            View v = entry.getKey();
            if (v != null) {
                v.setScaleX(1.0f);
                v.setScaleY(1.0f);
                clearDrawables(v);
            }
        }
        activeKeys.clear();
        if (frameScheduled) {
            Choreographer.getInstance().removeFrameCallback(this);
            frameScheduled = false;
        }
        lastFrameNanos = 0L;
    }

    public void onKeyPress(
            View keyView,
            boolean pressed,
            boolean enableSpring,
            boolean enableSpotlight,
            boolean enableNeighborGlow,
            int springStrength) {
        onKeyPress(keyView, pressed, enableSpring, enableSpotlight, enableNeighborGlow,
                springStrength, ZBoardPrefs.DEFAULT_NEIGHBOR_GLOW_INTENSITY);
    }

    public void onKeyPress(
            View keyView,
            boolean pressed,
            boolean enableSpring,
            boolean enableSpotlight,
            boolean enableNeighborGlow,
            int springStrength,
            int neighborGlowIntensity) {
        if (keyView == null) return;
        this.lastSpringStrength = springStrength;
        this.lastNeighborGlowIntensity = Math.max(10, Math.min(200, neighborGlowIntensity));

        // Release any stale other keys that are no longer actually pressed (multi-tap / swipe safety)
        if (pressed && !activeKeys.isEmpty()) {
            for (Map.Entry<View, KeyAnimState> entry : activeKeys.entrySet()) {
                View other = entry.getKey();
                KeyAnimState ost = entry.getValue();
                if (other != null && other != keyView && ost.pressed && !other.isPressed()) {
                    beginRelease(ost, springStrength);
                }
            }
        }

        KeyAnimState state = activeKeys.get(keyView);
        if (state == null) {
            if (!pressed) {
                // Ensure view isn't left slightly scaled even if somehow untracked
                if (keyView.getScaleX() != 1f || keyView.getScaleY() != 1f) {
                    keyView.setScaleX(1f);
                    keyView.setScaleY(1f);
                }
                clearDrawables(keyView);
                return;
            }
            state = new KeyAnimState();
            activeKeys.put(keyView, state);
        }

        int w = keyView.getWidth();
        int h = keyView.getHeight();
        float density = keyView.getResources().getDisplayMetrics().density;

        state.pressed = pressed;
        if (pressed) {
            state.pressStartMs = SystemClock.uptimeMillis();
        }

        if (enableSpring && w > 0 && h > 0) {
            keyView.setPivotX(w * 0.5f);
            keyView.setPivotY(h * 0.5f);
            if (pressed) {
                state.scaleTarget = computeCouiPressTargetScale(w, h, density, springStrength);
                state.scaleResponse = 0.15f;
                state.scaleBounce = 0.0f;
                state.springActive = true;
            } else {
                state.scaleTarget = 1.0f;
                state.scaleResponse = springStrength == ZBoardPrefs.SPRING_BOUNCY ? 0.34f : 0.28f;
                state.scaleBounce = springStrength == ZBoardPrefs.SPRING_SUBTLE ? 0.18f
                        : (springStrength == ZBoardPrefs.SPRING_BOUNCY ? 0.44f : 0.30f);
                state.springActive = true;
            }
        } else {
            state.scaleValue = 1.0f;
            state.scaleTarget = 1.0f;
            state.scaleVelocity = 0.0f;
            state.springActive = false;
            keyView.setScaleX(1.0f);
            keyView.setScaleY(1.0f);
        }

        if (enableSpotlight && w > 0 && h > 0) {
            state.maxDim = Math.max(w, h);
            if (pressed) {
                state.spotTarget = 1.0f;
                state.spotResponse = 0.13f;
                state.spotExtinguishing = false;
                state.spotActive = true;
            } else {
                state.spotTarget = 0.0f;
                state.spotResponse = 0.34f;
                state.spotExtinguishing = true;
                state.spotActive = true;
            }
        } else if (!pressed && state.spotValue > 0f) {
            state.spotValue = 0f;
            state.spotTarget = 0f;
            state.spotActive = false;
            applySpotlightToKeyDrawables(keyView, 0f, 0f);
        }

        // Neighbor proximity glow: cast light onto nearby keys when this key is pressed!
        if (enableNeighborGlow && w > 0 && h > 0) {
            if (pressed) {
                triggerNeighborGlow(keyView, w, h, density);
            } else {
                releaseNeighborGlows();
            }
        }

        scheduleFrameIfNeeded();
    }

    private void triggerNeighborGlow(View pressedKey, int w, int h, float density) {
        pressedKey.getLocationOnScreen(keyLocScratch);
        float centerX = keyLocScratch[0] + w * 0.5f;
        float centerY = keyLocScratch[1] + h * 0.5f;

        // Use exact live finger touch point if recent and within this key; otherwise key center
        float lightScreenX = centerX;
        float lightScreenY = centerY;
        if (!Float.isNaN(lastTouchScreenX)
                && SystemClock.uptimeMillis() - lastTouchUpdateMs < 250L
                && Math.abs(lastTouchScreenX - centerX) <= w * 0.85f
                && Math.abs(lastTouchScreenY - centerY) <= h * 0.85f) {
            lightScreenX = lastTouchScreenX;
            lightScreenY = lastTouchScreenY;
        }

        // Neighbor glow radius scales gently with configured intensity (10..200%)
        float intensityScale = lastNeighborGlowIntensity / 100f;
        float radiusPx = 108f * density * (0.72f + 0.28f * Math.min(1.6f, intensityScale));
        neighborScratch.clear();
        ZBoardKeyboardRuntime.collectNeighborKeyViews(
                pressedKey, lightScreenX, lightScreenY, radiusPx, neighborScratch);

        // Fade any previous neighbors that aren't in the new neighborhood
        for (Map.Entry<View, KeyAnimState> entry : activeKeys.entrySet()) {
            KeyAnimState ost = entry.getValue();
            if (ost.neighborTarget > 0f && !neighborScratch.contains(entry.getKey())) {
                ost.neighborTarget = 0f;
                ost.neighborResponse = 0.30f;
                ost.neighborActive = true;
            }
        }

        for (int i = 0, n = neighborScratch.size(); i < n; i++) {
            View neighbor = neighborScratch.get(i);
            if (neighbor == null || neighbor == pressedKey || !neighbor.isAttachedToWindow()) continue;
            neighbor.getLocationOnScreen(locScratch);
            int nw = neighbor.getWidth();
            int nh = neighbor.getHeight();
            if (nw <= 0 || nh <= 0) continue;

            // Measure from light source to the closest point on the neighbor key's bounds so
            // immediately adjacent keys (including wide spacebar/modifiers) glow brightly while
            // keys 2+ columns away stay crisp and dark!
            float closestX = Math.max(locScratch[0], Math.min(lightScreenX, locScratch[0] + nw));
            float closestY = Math.max(locScratch[1], Math.min(lightScreenY, locScratch[1] + nh));
            float dx = closestX - lightScreenX;
            float dy = closestY - lightScreenY;
            float dist = (float) Math.hypot(dx, dy);
            if (dist >= radiusPx) continue;

            float proximity = clamp01(1f - dist / radiusPx);
            float target = clamp01((float) Math.pow(proximity, 1.35) * 1.1f * intensityScale);
            if (target < 0.03f) continue;

            KeyAnimState nst = activeKeys.get(neighbor);
            if (nst == null) {
                nst = new KeyAnimState();
                activeKeys.put(neighbor, nst);
            }
            nst.neighborLightX = lightScreenX - locScratch[0];
            nst.neighborLightY = lightScreenY - locScratch[1];
            nst.neighborRadiusPx = radiusPx * 1.15f;
            nst.neighborTarget = target;
            nst.neighborResponse = 0.14f;
            nst.neighborActive = true;
        }
        neighborScratch.clear();
    }

    private void releaseNeighborGlows() {
        for (Map.Entry<View, KeyAnimState> entry : activeKeys.entrySet()) {
            KeyAnimState st = entry.getValue();
            if (st.neighborTarget > 0f || st.neighborValue > 0.002f) {
                st.neighborTarget = 0f;
                st.neighborResponse = 0.34f;
                st.neighborActive = true;
            }
        }
    }

    private static void beginRelease(KeyAnimState st, int springStrength) {
        st.pressed = false;
        st.scaleTarget = 1.0f;
        st.scaleResponse = springStrength == ZBoardPrefs.SPRING_BOUNCY ? 0.34f : 0.28f;
        st.scaleBounce = springStrength == ZBoardPrefs.SPRING_SUBTLE ? 0.18f
                : (springStrength == ZBoardPrefs.SPRING_BOUNCY ? 0.44f : 0.30f);
        st.springActive = true;

        st.spotTarget = 0.0f;
        st.spotResponse = 0.34f;
        st.spotExtinguishing = true;
        st.spotActive = true;

        if (st.neighborTarget > 0f || st.neighborValue > 0.002f) {
            st.neighborTarget = 0.0f;
            st.neighborResponse = 0.34f;
            st.neighborActive = true;
        }
    }

    public void updateHotspot(View keyView, float x, float y) {
        if (keyView == null) return;
        propagateHotspot(keyView, x, y);
    }

    private static float computeCouiPressTargetScale(int width, int height, float density, int strength) {
        float w = (float) width;
        float h = (float) height;
        float minArea = 24f * density * 24f * density;
        float maxArea = 150f * density * 150f * density;
        float areaProgress = clamp01((w * h - minArea) / Math.max(1f, maxArea - minArea));
        float easedArea = 1f - (1f - areaProgress) * (1f - areaProgress) * (1f - areaProgress);
        float areaScale = 0.89f + 0.08f * easedArea;

        float aspect = Math.max(w, h) / Math.max(1f, Math.min(w, h));
        float target;
        if (aspect > 2.0f) {
            float ap = clamp01((aspect - 2f) / 10f);
            float easedAspect = 1f - (1f - ap) * (1f - ap) * (1f - ap);
            float aspectScale = 0.91f + 0.07f * easedAspect;
            target = (areaScale + aspectScale) * 0.5f;
        } else {
            target = areaScale;
        }

        float delta = 1f - target;
        if (strength == ZBoardPrefs.SPRING_SUBTLE) {
            delta *= 0.62f;
        } else if (strength == ZBoardPrefs.SPRING_BOUNCY) {
            delta *= 1.30f;
        }
        return Math.max(0.85f, Math.min(0.985f, 1f - delta));
    }

    private void scheduleFrameIfNeeded() {
        if (!frameScheduled && !activeKeys.isEmpty()) {
            frameScheduled = true;
            lastFrameNanos = 0L;
            Choreographer.getInstance().postFrameCallback(this);
        }
    }

    @Override
    public void doFrame(long frameTimeNanos) {
        frameScheduled = false;
        float dt = lastFrameNanos == 0L
                ? (1f / 120f)
                : Math.min(0.033f, Math.max(0.002f, (frameTimeNanos - lastFrameNanos) / 1_000_000_000f));
        lastFrameNanos = frameTimeNanos;
        long nowMs = SystemClock.uptimeMillis();

        Iterator<Map.Entry<View, KeyAnimState>> it = activeKeys.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<View, KeyAnimState> entry = it.next();
            View view = entry.getKey();
            KeyAnimState st = entry.getValue();
            if (view == null || !view.isAttachedToWindow() || view.getVisibility() != View.VISIBLE) {
                if (view != null) {
                    view.setScaleX(1f);
                    view.setScaleY(1f);
                    clearDrawables(view);
                }
                it.remove();
                continue;
            }

            // Watchdog: if Gboard cleared pressed state internally without calling setPressed(false),
            // detect it immediately on the very next frame and spring smoothly back to 1.0x!
            if (st.pressed && !view.isPressed() && (nowMs - st.pressStartMs) > 24L) {
                beginRelease(st, lastSpringStrength);
            }

            if (st.springActive) {
                stepSpring(st, dt);
                view.setScaleX(st.scaleValue);
                view.setScaleY(st.scaleValue);
            }

            if (st.spotActive) {
                stepSpotlight(st, dt);
                float baseR = st.maxDim * 0.36f;
                float endR = st.maxDim * 1.15f;
                float radius = baseR + (endR - baseR) * st.spotValue
                        + (st.spotExtinguishing && st.spotValue > 0f ? endR * 0.55f * (1f - st.spotValue) : 0f);
                applySpotlightToKeyDrawables(view, st.spotValue, radius);
            }

            if (st.neighborActive) {
                stepNeighborGlow(st, dt);
                applyNeighborGlowToKeyDrawables(
                        view, st.neighborValue, st.neighborLightX, st.neighborLightY, st.neighborRadiusPx);
            }

            // ONLY remove a key once it is NOT pressed AND fully settled back at resting state (1.0x, 0 glow)!
            boolean atRest = !st.pressed
                    && !st.springActive
                    && !st.spotActive
                    && !st.neighborActive
                    && Math.abs(st.scaleValue - 1f) < 0.005f
                    && st.spotValue < 0.008f
                    && st.neighborValue < 0.008f;
            if (atRest) {
                view.setScaleX(1f);
                view.setScaleY(1f);
                applySpotlightToKeyDrawables(view, 0f, 0f);
                applyNeighborGlowToKeyDrawables(view, 0f, 0f, 0f, 0f);
                it.remove();
            }
        }

        if (!activeKeys.isEmpty()) {
            frameScheduled = true;
            Choreographer.getInstance().postFrameCallback(this);
        }
    }

    private static void stepSpring(KeyAnimState st, float dt) {
        float subDt = dt * 0.5f;
        float omega = (float) (2.0 * Math.PI / Math.max(0.05f, st.scaleResponse));
        float stiffness = omega * omega;
        float damping = 2f * (1f - st.scaleBounce) * omega;

        for (int i = 0; i < 2; i++) {
            float disp = st.scaleValue - st.scaleTarget;
            float accel = -stiffness * disp - damping * st.scaleVelocity;
            st.scaleVelocity += accel * subDt;
            st.scaleValue += st.scaleVelocity * subDt;
        }

        if (Math.abs(st.scaleValue - st.scaleTarget) < 0.0008f
                && Math.abs(st.scaleVelocity) < 0.008f) {
            st.scaleValue = st.scaleTarget;
            st.scaleVelocity = 0f;
            st.springActive = false;
        }
    }

    private static void stepSpotlight(KeyAnimState st, float dt) {
        float subDt = dt * 0.5f;
        float omega = (float) (2.0 * Math.PI / Math.max(0.05f, st.spotResponse));
        float stiffness = omega * omega;
        float damping = 2f * omega;

        for (int i = 0; i < 2; i++) {
            float disp = st.spotValue - st.spotTarget;
            float accel = -stiffness * disp - damping * st.spotVelocity;
            st.spotVelocity += accel * subDt;
            st.spotValue = clamp01(st.spotValue + st.spotVelocity * subDt);
        }

        if (Math.abs(st.spotValue - st.spotTarget) < 0.004f
                && Math.abs(st.spotVelocity) < 0.02f) {
            st.spotValue = st.spotTarget;
            st.spotVelocity = 0f;
            st.spotActive = false;
        }
    }

    private static void stepNeighborGlow(KeyAnimState st, float dt) {
        float subDt = dt * 0.5f;
        float omega = (float) (2.0 * Math.PI / Math.max(0.05f, st.neighborResponse));
        float stiffness = omega * omega;
        float damping = 2f * omega;

        for (int i = 0; i < 2; i++) {
            float disp = st.neighborValue - st.neighborTarget;
            float accel = -stiffness * disp - damping * st.neighborVelocity;
            st.neighborVelocity += accel * subDt;
            st.neighborValue = clamp01(st.neighborValue + st.neighborVelocity * subDt);
        }

        if (Math.abs(st.neighborValue - st.neighborTarget) < 0.004f
                && Math.abs(st.neighborVelocity) < 0.02f) {
            st.neighborValue = st.neighborTarget;
            st.neighborVelocity = 0f;
            st.neighborActive = false;
        }
    }

    private static void clearDrawables(View root) {
        clearDrawable(root.getBackground());
        if (root instanceof ImageView img) clearDrawable(img.getDrawable());
        if (root instanceof ViewGroup group) {
            for (int i = 0, c = group.getChildCount(); i < c; i++) {
                View child = group.getChildAt(i);
                clearDrawable(child.getBackground());
                if (child instanceof ImageView img) clearDrawable(img.getDrawable());
            }
        }
    }

    private static void clearDrawable(Drawable d) {
        if (d instanceof CouiGlassKeyDrawable glass) {
            glass.clearDynamicEffects();
        } else if (d instanceof CouiActionKeyDrawable action) {
            action.clearDynamicEffects();
        }
    }

    private static void applySpotlightToKeyDrawables(View root, float progress, float radiusPx) {
        updateDrawableSpotlight(root.getBackground(), progress, radiusPx);
        if (root instanceof ImageView img) {
            updateDrawableSpotlight(img.getDrawable(), progress, radiusPx);
        }
        if (root instanceof ViewGroup group) {
            for (int i = 0, count = group.getChildCount(); i < count; i++) {
                View child = group.getChildAt(i);
                updateDrawableSpotlight(child.getBackground(), progress, radiusPx);
                if (child instanceof ImageView img) {
                    updateDrawableSpotlight(img.getDrawable(), progress, radiusPx);
                }
                if (child instanceof ViewGroup subGroup) {
                    for (int j = 0, sc = subGroup.getChildCount(); j < sc; j++) {
                        View grand = subGroup.getChildAt(j);
                        updateDrawableSpotlight(grand.getBackground(), progress, radiusPx);
                        if (grand instanceof ImageView img2) {
                            updateDrawableSpotlight(img2.getDrawable(), progress, radiusPx);
                        }
                    }
                }
            }
        }
    }

    private static void updateDrawableSpotlight(Drawable d, float progress, float radiusPx) {
        if (d instanceof CouiGlassKeyDrawable glass) {
            glass.setSpotlightState(progress, radiusPx);
        } else if (d instanceof CouiActionKeyDrawable action) {
            action.setSpotlightState(progress, radiusPx);
        }
    }

    private static void applyNeighborGlowToKeyDrawables(
            View root,
            float progress,
            float localLightX,
            float localLightY,
            float radiusPx) {
        updateDrawableNeighbor(root.getBackground(), progress, localLightX, localLightY, radiusPx);
        if (root instanceof ImageView img) {
            updateDrawableNeighbor(img.getDrawable(), progress, localLightX, localLightY, radiusPx);
        }
        if (root instanceof ViewGroup group) {
            for (int i = 0, count = group.getChildCount(); i < count; i++) {
                View child = group.getChildAt(i);
                float cx = localLightX - child.getLeft();
                float cy = localLightY - child.getTop();
                updateDrawableNeighbor(child.getBackground(), progress, cx, cy, radiusPx);
                if (child instanceof ImageView img) {
                    updateDrawableNeighbor(img.getDrawable(), progress, cx, cy, radiusPx);
                }
                if (child instanceof ViewGroup subGroup) {
                    for (int j = 0, sc = subGroup.getChildCount(); j < sc; j++) {
                        View grand = subGroup.getChildAt(j);
                        float gx = cx - grand.getLeft();
                        float gy = cy - grand.getTop();
                        updateDrawableNeighbor(grand.getBackground(), progress, gx, gy, radiusPx);
                        if (grand instanceof ImageView img2) {
                            updateDrawableNeighbor(img2.getDrawable(), progress, gx, gy, radiusPx);
                        }
                    }
                }
            }
        }
    }

    private static void updateDrawableNeighbor(
            Drawable d,
            float progress,
            float lx,
            float ly,
            float radiusPx) {
        if (d instanceof CouiGlassKeyDrawable glass) {
            glass.setNeighborGlowState(progress, lx, ly, radiusPx);
        } else if (d instanceof CouiActionKeyDrawable action) {
            action.setNeighborGlowState(progress, lx, ly, radiusPx);
        }
    }

    private static void propagateHotspot(View root, float x, float y) {
        setDrawableHotspot(root.getBackground(), x, y);
        if (root instanceof ViewGroup group) {
            for (int i = 0, count = group.getChildCount(); i < count; i++) {
                View child = group.getChildAt(i);
                float cx = x - child.getLeft();
                float cy = y - child.getTop();
                setDrawableHotspot(child.getBackground(), cx, cy);
                if (child instanceof ImageView img) {
                    setDrawableHotspot(img.getDrawable(), cx, cy);
                }
                if (child instanceof ViewGroup subGroup) {
                    for (int j = 0, sc = subGroup.getChildCount(); j < sc; j++) {
                        View grand = subGroup.getChildAt(j);
                        float gx = cx - grand.getLeft();
                        float gy = cy - grand.getTop();
                        setDrawableHotspot(grand.getBackground(), gx, gy);
                        if (grand instanceof ImageView img2) {
                            setDrawableHotspot(img2.getDrawable(), gx, gy);
                        }
                    }
                }
            }
        }
    }

    private static void setDrawableHotspot(Drawable d, float x, float y) {
        if (d instanceof CouiGlassKeyDrawable glass) {
            glass.setHotspotCoords(x, y);
        } else if (d instanceof CouiActionKeyDrawable action) {
            action.setHotspotCoords(x, y);
        }
    }

    private static float clamp01(float v) {
        return Math.max(0f, Math.min(1f, v));
    }

    private static final class KeyAnimState {
        boolean pressed;
        long pressStartMs;

        float scaleValue = 1.0f;
        float scaleVelocity = 0.0f;
        float scaleTarget = 1.0f;
        float scaleResponse = 0.15f;
        float scaleBounce = 0.0f;
        boolean springActive;

        float spotValue = 0.0f;
        float spotVelocity = 0.0f;
        float spotTarget = 0.0f;
        float spotResponse = 0.13f;
        boolean spotExtinguishing;
        boolean spotActive;
        float maxDim = 96f;

        float neighborValue = 0.0f;
        float neighborVelocity = 0.0f;
        float neighborTarget = 0.0f;
        float neighborResponse = 0.14f;
        float neighborLightX;
        float neighborLightY;
        float neighborRadiusPx;
        boolean neighborActive;
    }
}
