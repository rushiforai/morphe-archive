package e.e.a;

import android.app.Activity;
import android.os.Build;
import android.view.View;
import android.view.WindowManager;
import android.widget.TextView;
import android.util.Log;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

/** API 34 predictive gesture feedback on an owned, non-video title.
 * The existing Back handler remains the sole navigation/commit authority. */
public final class PredictiveBack264 implements InvocationHandler, View.OnAttachStateChangeListener {
    private final NicoliveActivity owner;
    private final InvocationHandler delegate;
    private final Method getProgress, getEdge;
    private TextView title;
    private float alpha, offset, lastAlpha, lastOffset, direction;
    private boolean disabled, terminal;

    private PredictiveBack264(NicoliveActivity owner, InvocationHandler delegate,
                              Method progress, Method edge) {
        this.owner = owner;
        this.delegate = delegate;
        getProgress = progress;
        getEdge = edge;
    }

    public static Object[] register(Activity activity, InvocationHandler handler, Object[] active) {
        if (active != null) {
            PredictiveBack264 previous = motion(active);
            if (previous == null || !previous.disabled) return active;
            // An earlier unregister threw. Retry cleanup; if still unavailable,
            // re-enable the same adapter instead of installing a duplicate owner.
            active = unregister(active);
            if (active != null) { previous.disabled = false; return active; }
        }
        if (Build.VERSION.SDK_INT < 34 || !(activity instanceof NicoliveActivity))
            return PlatformBackRegistration.register(activity, handler, active);
        Object[] registration = null;
        try {
            Class<?> animation = Class.forName("android.window.OnBackAnimationCallback");
            Class<?> callback = Class.forName("android.window.OnBackInvokedCallback");
            Class<?> dispatcherType = Class.forName("android.window.OnBackInvokedDispatcher");
            Class<?> event = Class.forName("android.window.BackEvent");
            Object dispatcher = Activity.class.getMethod("getOnBackInvokedDispatcher").invoke(activity);
            if (dispatcher == null) return PlatformBackRegistration.register(activity, handler, active);
            Method register = dispatcherType.getMethod("registerOnBackInvokedCallback", int.class, callback);
            Method unregister = dispatcherType.getMethod("unregisterOnBackInvokedCallback", callback);
            PredictiveBack264 motion = new PredictiveBack264((NicoliveActivity) activity, handler,
                    event.getMethod("getProgress"), event.getMethod("getSwipeEdge"));
            Object adapter = Proxy.newProxyInstance(activity.getClassLoader(), new Class<?>[]{animation}, motion);
            registration = new Object[]{dispatcher, adapter, unregister};
            register.invoke(dispatcher, 0, adapter);
            return registration;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            Log.w("nicoid-back", "Predictive callback unavailable", failure);
            if (registration != null) {
                // If registration partially succeeded, prove cleanup before another registration.
                try {
                    ((Method) registration[2]).invoke(registration[0], registration[1]);
                } catch (ReflectiveOperationException | RuntimeException | LinkageError cleanup) {
                    Log.w("nicoid-back", "Predictive callback cleanup pending", cleanup);
                    return registration; // same callback, original commit still delegates
                }
            }
            return PlatformBackRegistration.register(activity, handler, active);
        }
    }

    private static PredictiveBack264 motion(Object[] registration) {
        if (registration == null || registration.length != 3 || registration[1] == null
                || !Proxy.isProxyClass(registration[1].getClass())) return null;
        InvocationHandler h = Proxy.getInvocationHandler(registration[1]);
        return h instanceof PredictiveBack264 ? (PredictiveBack264) h : null;
    }

    public static void clear(Object[] registration) {
        PredictiveBack264 h = motion(registration);
        if (h != null) h.reset();
    }

    public static Object[] unregister(Object[] registration) {
        PredictiveBack264 h = motion(registration);
        if (h == null) {
            PlatformBackRegistration.unregister(registration);
            return null;
        }
        h.disabled = true;
        h.reset();
        try {
            ((Method) registration[2]).invoke(registration[0], registration[1]);
            return null;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            Log.w("nicoid-back", "Predictive callback cleanup pending", failure);
            return registration;
        }
    }

    private boolean eligible(TextView view) {
        return view != null && owner.heading == view && owner.watching && !owner.fullscreen
                && !owner.isFinishing() && !owner.isDestroyed() && owner.hasWindowFocus()
                && view.isAttachedToWindow() && view.isShown() && view.getWindowVisibility() == View.VISIBLE;
    }

    private void start(Object event) throws ReflectiveOperationException {
        reset();
        TextView next = owner.heading;
        if (!eligible(next) || !ExpressiveMotion264.startEnabled(next)
                || (owner.getWindow().getAttributes().flags & WindowManager.LayoutParams.FLAG_SECURE) != 0)
            return;
        int edge = ((Number) getEdge.invoke(event)).intValue();
        if (edge != 0 && edge != 1) return;
        direction = (edge == 0 ? 1f : -1f) * 8f * next.getResources().getDisplayMetrics().density;
        alpha = lastAlpha = next.getAlpha();
        offset = lastOffset = next.getTranslationX();
        title = next;
        next.addOnAttachStateChangeListener(this);
    }

    private void progress(Object event) throws ReflectiveOperationException {
        TextView view = title;
        if (view == null) return;
        if (!eligible(view) || !ExpressiveMotion264.enabled(view) || view.getAlpha() != lastAlpha || view.getTranslationX() != lastOffset) {
            reset();
            return;
        }
        // Drive directly from the system gesture; no competing Animator/clock.
        float p = ((Number) getProgress.invoke(event)).floatValue();
        if (Float.isNaN(p) || Float.isInfinite(p)) { reset(); return; }
        p = Math.max(0f, Math.min(1f, p));
        float nextAlpha = alpha * (1f - 0.15f * p);
        float nextOffset = offset + direction * p;
        if (nextAlpha != lastAlpha) view.setAlpha(lastAlpha = nextAlpha);
        if (nextOffset != lastOffset) view.setTranslationX(lastOffset = nextOffset);
    }

    private void reset() {
        TextView view = title;
        title = null;
        if (view == null) return;
        view.removeOnAttachStateChangeListener(this);
        // Don't overwrite a new owner that has already claimed either property.
        if (view.getAlpha() == lastAlpha && lastAlpha != alpha) view.setAlpha(alpha);
        if (view.getTranslationX() == lastOffset && lastOffset != offset) view.setTranslationX(offset);
    }

    @Override public void onViewAttachedToWindow(View view) {}
    @Override public void onViewDetachedFromWindow(View view) { if (view == title) reset(); }

    @Override public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        String name = method.getName();
        if ("onBackStarted".equals(name)) {
            if (!disabled) {
                terminal = false;
                try { if (args != null && args.length == 1) start(args[0]); }
                catch (ReflectiveOperationException | RuntimeException | LinkageError e) { reset(); }
            }
            return null;
        }
        if ("onBackProgressed".equals(name)) {
            if (!disabled && !terminal) {
                try { if (args != null && args.length == 1) progress(args[0]); }
                catch (ReflectiveOperationException | RuntimeException | LinkageError e) { reset(); }
            }
            return null;
        }
        if ("onBackCancelled".equals(name)) {
            terminal = true;
            reset();
            return null;
        }
        if ("onBackInvoked".equals(name)) {
            // The platform calls this only for a committed Back. Do not infer
            // duplicate navigation from a missing start: consecutive button Back
            // commits may have no progress callbacks at all.
            if (disabled) return null;
            terminal = true;
            reset();
        }
        return delegate.invoke(proxy, method, args);
    }
}
