package app.bin0culars.extension.reddit;

import android.animation.ValueAnimator;
import android.os.Build;
import android.view.animation.PathInterpolator;
import app.bin0culars.extension.reddit.settings.BinocularsMods;
import java.lang.reflect.Method;
import java.util.List;
import kotlin.jvm.functions.Function1;

final class GlassSlidingPill {

    private static final long ANIM_DURATION_MS = 320L;
    private static final Object[] NO_ARGS = new Object[0];
    private static final Object[] TOKEN_A_ARGS = {new Object()};
    private static final Object[] TOKEN_B_ARGS = {new Object()};

    private static volatile int[] lastWidths;
    private static volatile int[] lastPositions;
    private static volatile List<?> lastItems;
    private static volatile String selectedLabel;
    private static volatile int targetIndex = -1;
    private static volatile boolean rowAttached;
    private static volatile float animatedFraction = 1f;
    private static volatile float fromLeft;
    private static volatile float fromRight;
    private static volatile float drawnLeft;
    private static volatile float drawnRight;

    private static volatile Object redrawState;
    private static volatile boolean redrawStateInitialized;
    private static boolean redrawToggle;
    private static ValueAnimator animator;

    private static final Function1<Object, Object> ROW_DRAW =
            new Function1<Object, Object>() {
                @Override
                public Object invoke(Object scope) {
                    try {
                        readRedrawState();
                        if (isReady()) {
                            drawSlidingPill(scope);
                        } else if (!enabled() || GlassPill.onRail()) {
                            drawnLeft = 0f;
                            drawnRight = 0f;
                        }
                    } catch (Throwable ignored) {
                    } finally {
                        try {
                            GlassNavPatch.drawContent(scope);
                        } catch (Throwable ignored) {
                        }
                    }
                    return null;
                }
            };

    private GlassSlidingPill() {}

    static boolean enabled() {
        try {
            return BinocularsMods.isEnabled("glass_navigation")
                    && BinocularsMods.isEnabled("glass_navigation_sliding_pill");
        } catch (Throwable ignored) {
            return false;
        }
    }

    static boolean isReady() {
        try {
            if (!enabled() || GlassPill.onRail() || !rowAttached) {
                return false;
            }
            int[] widths = lastWidths;
            int[] positions = lastPositions;
            int index = targetIndex;
            return widths != null
                    && positions != null
                    && index >= 0
                    && index < widths.length
                    && index < positions.length;
        } catch (Throwable ignored) {
            return false;
        }
    }

    static Object rowModifier(Object modifier) {
        try {
            if (modifier == null || !enabled()) {
                return modifier;
            }
            rowAttached = true;
            return GlassBlur.drawWithContent(modifier, ROW_DRAW);
        } catch (Throwable ignored) {
            return modifier;
        }
    }

    static void onRowLayout(int[] widths, int[] positions, List<?> items) {
        lastWidths = widths;
        lastPositions = positions;
        lastItems = items;
        String label = selectedLabel;
        targetIndex = label != null ? findIndex(items, label) : -1;
    }

    static void onSelected(String label) {
        try {
            if (label == null) {
                return;
            }
            if (!enabled() || GlassPill.onRail()) {
                drawnLeft = 0f;
                drawnRight = 0f;
                return;
            }
            if (label.equals(selectedLabel)) {
                return;
            }
            selectedLabel = label;
            targetIndex = findIndex(lastItems, label);
            if (drawnRight > drawnLeft && animatorsEnabled()) {
                fromLeft = drawnLeft;
                fromRight = drawnRight;
                ValueAnimator anim = ensureAnimator();
                anim.cancel();
                animatedFraction = 0f;
                anim.start();
            } else {
                if (animator != null) {
                    animator.cancel();
                }
                animatedFraction = 1f;
                if (rowAttached) {
                    triggerRedraw();
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static boolean animatorsEnabled() {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.O || ValueAnimator.areAnimatorsEnabled();
    }

    private static ValueAnimator ensureAnimator() {
        ValueAnimator a = animator;
        if (a != null) {
            return a;
        }
        a = ValueAnimator.ofFloat(0f, 1f);
        a.setDuration(ANIM_DURATION_MS);
        a.setInterpolator(new PathInterpolator(0.2f, 0f, 0f, 1f));
        a.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator animation) {
                animatedFraction = animation.getAnimatedFraction();
                triggerRedraw();
            }
        });
        animator = a;
        return a;
    }

    private static int findIndex(List<?> items, String label) {
        if (items == null || label == null) {
            return -1;
        }
        for (int i = 0, n = items.size(); i < n; i++) {
            Object item = items.get(i);
            if (item != null && label.equals(GlassNavPatch.tabLabel(item))) {
                return i;
            }
        }
        return -1;
    }

    private static Object ensureRedrawState() {
        if (redrawStateInitialized) {
            return redrawState;
        }
        synchronized (GlassSlidingPill.class) {
            if (!redrawStateInitialized) {
                try {
                    Object state = GlassNavPatch.createNavState(TOKEN_A_ARGS[0]);
                    GlassNavPatch.cacheNavStateMethods(state);
                    redrawState = state;
                } catch (Throwable ignored) {
                    redrawState = null;
                } finally {
                    redrawStateInitialized = true;
                }
            }
            return redrawState;
        }
    }

    private static void readRedrawState() {
        try {
            Object state = ensureRedrawState();
            Method getter = GlassNavPatch.navStateGetValue;
            if (state != null && getter != null) {
                getter.invoke(state, NO_ARGS);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void triggerRedraw() {
        try {
            Object state = ensureRedrawState();
            Method setter = GlassNavPatch.navStateSetValue;
            if (state != null && setter != null) {
                redrawToggle = !redrawToggle;
                setter.invoke(state, redrawToggle ? TOKEN_B_ARGS : TOKEN_A_ARGS);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void drawSlidingPill(Object scope) {
        int[] widths = lastWidths;
        int[] positions = lastPositions;
        int index = targetIndex;
        if (widths == null
                || positions == null
                || index < 0
                || index >= widths.length
                || index >= positions.length) {
            return;
        }
        float density = GlassNavPatch.getDensity();
        float inset = GlassPill.NAV_PILL_INSET_DP * density;
        float w = widths[index];
        float x = positions[index];
        float targetLeft = x + inset;
        float targetRight = x + w - inset;
        float pillHeight = GlassNavPatch.capsuleHeightPx() - (2f * inset);
        if (targetRight <= targetLeft || pillHeight <= 0f) {
            return;
        }
        float fraction = animatedFraction;
        float left;
        float right;
        if (fraction >= 1f || drawnRight <= drawnLeft) {
            left = targetLeft;
            right = targetRight;
        } else {
            left = fromLeft + (targetLeft - fromLeft) * fraction;
            right = fromRight + (targetRight - fromRight) * fraction;
        }
        drawnLeft = left;
        drawnRight = right;
        float top = (GlassNavPatch.barRowHeightPx() - pillHeight) / 2f;
        float radius = BinocularsMods.isEnabled("glass_navigation_round")
                ? pillHeight / 2f
                : (GlassPill.CAPSULE_CORNER_RADIUS_DP - GlassPill.NAV_PILL_INSET_DP) * density;
        GlassPill.drawPill(scope, left, top, right - left, pillHeight, radius);
    }
}
