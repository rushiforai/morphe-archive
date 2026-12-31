package app.template.extension.xswipe;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Smooth scrolling, transition half: makes the home timeline pager (For You /
 * Following) settle noticeably faster, so a scroll-down right after a tab swipe
 * is less likely to land while the page is still transitioning and get eaten.
 *
 * Mechanism, verified in X 12.53.0-prod.01 and 12.54.3-prod.01 (identical in both):
 * a short swipe settles through Compose's SnapFlingBehavior
 * (androidx/compose/foundation/gestures/snapping/j), whose snap animation spec is a
 * SpringSpec (androidx/compose/animation/core/t1: a=dampingRatio, b=stiffness,
 * c=visibilityThreshold) with stiffness 400 (PagerDefaults.flingBehavior default).
 * A tab tap animates through PagerState.animateScrollToPage
 * (androidx/compose/foundation/pager/j0.f) with a default spring of stiffness 1500.
 * A spring's settling time scales with 1/sqrt(stiffness), so multiplying stiffness
 * by 2 shortens the transition by about 30% while keeping the same damping ratio
 * (no bounce). 4x was tried first and felt abrupt on device once the gate actually
 * matched (in diag the gate never matched, so the transition stayed stock-smooth);
 * 2x keeps most of the dead-scroll window reduction without the snap.
 *
 * Both hooks are gated to the home pager only, via SmoothScroll's registry:
 *  - snapSpec: the SnapFlingBehavior constructor receives a SnapLayoutInfoProvider;
 *    for pagers that is snapping/d, whose field a is the PagerState.
 *  - animateSpec: PagerState.f receives the state as `this`.
 * Every other pager/list keeps its original spec untouched. The high-velocity decay
 * (spline) path of a hard fling is not touched; only the snap spring is.
 * Non-spring specs are returned as-is.
 *
 * Gate timing: the home pager is composed before the home tabs composable registers
 * its PagerState, so at SnapFlingBehavior construction the gate usually still says
 * not-home and snapSpec returns the original spec. registerSnap therefore remembers
 * the behavior (keyed weakly) and the faster spec is applied retroactively to its
 * stored field c when the home state registers, with a last-chance retry at fling
 * time. Registration runs just before the constructor's return-void, reading the
 * provider back from field a: it cannot run at the start of the constructor next
 * to snapSpec, because `this` is still uninitialized before the super call and
 * passing it to a static method fails ART verification (VerifyError, device
 * 2026-12-31); and it cannot take the provider as an argument at the end, because
 * the constructor body reuses that register (sget-object, offset 9 in both X
 * versions — the diag version's end-of-constructor registration recorded nothing,
 * pending=0). Field a is stored from the provider at offset 3, so it is intact.
 */
public final class PagerSpeed {
    /** 4x stiffness = about half the settling time for a spring. Tune here. */
    private static final float STIFFNESS_MULTIPLIER = 2f;

    private static final String PAGER_PROVIDER = "androidx.compose.foundation.gestures.snapping.d";
    private static final String SPRING_SPEC = "androidx.compose.animation.core.t1";

    // SnapFlingBehaviors seen before their PagerState was registered as home.
    // Key: behavior, value: its PagerState.
    private static final Map<Object, Object> pending =
            Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<Object, Boolean> applied =
            Collections.synchronizedMap(new WeakHashMap<>());

    private PagerSpeed() {
    }

    private static Object providerState(Object provider) throws Exception {
        if (provider == null || !PAGER_PROVIDER.equals(provider.getClass().getName())) return null;
        Field f = provider.getClass().getDeclaredField("a");
        f.setAccessible(true);
        return f.get(provider);
    }

    /**
     * End of the SnapFlingBehavior constructor, just before return-void, when
     * `this` is fully constructed. The provider is read back from field a (the
     * constructor argument register has been reused by then). If the state is
     * already known home, snapSpec just sped the spec up, so mark the behavior
     * applied and never touch its stored field (that would multiply the
     * stiffness a second time). Otherwise remember it for retroactive application.
     */
    public static void registerSnap(Object behavior) {
        try {
            Field a = behavior.getClass().getDeclaredField("a");
            a.setAccessible(true);
            Object state = providerState(a.get(behavior));
            if (state == null) return;
            if (SmoothScroll.isHomePager(state)) {
                applied.put(behavior, Boolean.TRUE);
            } else {
                pending.put(behavior, state);
            }
        } catch (Throwable ignored) {
        }
    }

    /** Called from SmoothScroll.registerHomePager when the home PagerState registers. */
    public static void onHomePager(Object state) {
        try {
            synchronized (pending) {
                for (Map.Entry<Object, Object> e : pending.entrySet()) {
                    if (e.getValue() == state) applyNow(e.getKey());
                }
            }
        } catch (Throwable ignored) {
        }
    }

    /** SnapFlingBehavior.performFling entry: last-chance retroactive apply. */
    public static void beforeFling(Object behavior) {
        try {
            if (applied.containsKey(behavior)) return;
            Object state = pending.get(behavior);
            if (state != null && SmoothScroll.isHomePager(state)) {
                applyNow(behavior);
            }
        } catch (Throwable ignored) {
        }
    }

    /** Rewrites the behavior's stored snap spec (field c) with the faster spring. */
    private static void applyNow(Object behavior) {
        try {
            if (applied.containsKey(behavior)) return;
            Field c = behavior.getClass().getDeclaredField("c");
            c.setAccessible(true);
            Object before = c.get(behavior);
            Object after = faster(before);
            if (after != before) c.set(behavior, after);
            applied.put(behavior, Boolean.TRUE);
            pending.remove(behavior);
        } catch (Throwable ignored) {
        }
    }

    /** SnapFlingBehavior constructor hook: (provider, decaySpec, snapSpec) -> snapSpec. */
    public static Object snapSpec(Object provider, Object spec) {
        try {
            Object state = providerState(provider);
            if (state == null) return spec;
            return SmoothScroll.isHomePager(state) ? faster(spec) : spec;
        } catch (Throwable t) {
            return spec;
        }
    }

    /** PagerState.animateScrollToPage hook: (state, spec) -> spec. */
    public static Object animateSpec(Object state, Object spec) {
        try {
            return SmoothScroll.isHomePager(state) ? faster(spec) : spec;
        } catch (Throwable t) {
            return spec;
        }
    }

    /** Returns a copy of a SpringSpec with stiffness multiplied, or the spec unchanged. */
    private static Object faster(Object spec) throws Exception {
        if (spec == null || !SPRING_SPEC.equals(spec.getClass().getName())) {
            return spec;
        }
        Class<?> cls = spec.getClass();
        Field damping = cls.getDeclaredField("a");
        Field stiffness = cls.getDeclaredField("b");
        Field threshold = cls.getDeclaredField("c");
        damping.setAccessible(true);
        stiffness.setAccessible(true);
        threshold.setAccessible(true);
        Constructor<?> ctor = cls.getDeclaredConstructor(float.class, float.class, Object.class);
        ctor.setAccessible(true);
        return ctor.newInstance(
                damping.getFloat(spec),
                stiffness.getFloat(spec) * STIFFNESS_MULTIPLIER,
                threshold.get(spec));
    }
}
