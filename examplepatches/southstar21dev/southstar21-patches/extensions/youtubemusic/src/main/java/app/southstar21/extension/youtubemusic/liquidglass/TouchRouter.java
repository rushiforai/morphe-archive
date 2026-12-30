package app.southstar21.extension.youtubemusic.liquidglass;

import android.view.MotionEvent;
import android.view.Window;
import app.southstar21.extension.shared.liquidglass.GlassTouchRouter;

import java.lang.reflect.Method;

/**
 * Lets a drag on the tab bar glide the lens instead of going to whatever under it handles
 * horizontal drags (the bar is a scrolling TabLayout, and pages can swipe sideways; see
 * {@link GlassTouchRouter}). Also tells {@link Interaction} when a finger is down and when
 * anything scrolls, and shows every touch to the full player's jelly glass.
 */
final class TouchRouter extends GlassTouchRouter<LiquidGlassLens> {
    /** Sees every touch on the window first, without taking any (the full player's jelly glass). */
    interface Watcher {
        void onTouch(MotionEvent event);
    }

    private static java.lang.ref.WeakReference<Watcher> watcher;

    static void watch(Watcher w) {
        watcher = new java.lang.ref.WeakReference<>(w);
    }

    private TouchRouter(Window.Callback window, LiquidGlassLens lens) {
        super(window, lens);
    }

    /** A router for a preview, which calls it from its own dispatch ({@code original} its super). */
    TouchRouter(Dispatch original, LiquidGlassLens lens) {
        super(original, lens);
    }

    /**
     * Routes {@code window}'s touches through {@code lens}, once per window. A bar YouTube Music
     * has since replaced (it handles uiMode and density changes in place) hands the router to
     * the new bar's lens.
     */
    static void install(Window window, LiquidGlassLens lens) {
        if (install(window, lens, original -> new TouchRouter(original, lens)) != null) watchScrolls(window);
    }

    /**
     * Notes every scroll in the window (see Interaction), so the glass refreshes while content
     * moves and not for a fixed time after a touch. Kept across the view tree being attached again.
     */
    private static void watchScrolls(Window window) {
        try {
            final android.view.View decor = window.getDecorView();
            final android.view.ViewTreeObserver.OnScrollChangedListener listener = Interaction::scrolled;
            decor.getViewTreeObserver().addOnScrollChangedListener(listener);
            decor.addOnAttachStateChangeListener(new android.view.View.OnAttachStateChangeListener() {
                @Override
                public void onViewAttachedToWindow(android.view.View v) {
                    // Removed first so it is never added twice.
                    v.getViewTreeObserver().removeOnScrollChangedListener(listener);
                    v.getViewTreeObserver().addOnScrollChangedListener(listener);
                }

                @Override
                public void onViewDetachedFromWindow(android.view.View v) {
                    v.getViewTreeObserver().removeOnScrollChangedListener(listener);
                }
            });
        } catch (Throwable t) {
            android.util.Log.e(LiquidGlassNavBarPatch.TAG, "Not watching scrolls", t);
        }
    }

    @Override
    protected void onWindowCall(Method method, Object[] args) {
        // A press that opened a dialog (cast) never sees its finger lift here: the dialog takes
        // the focus and the rest of the gesture. Without this the glass took the finger as still
        // down and redrew every frame until the next touch.
        if ("onWindowFocusChanged".equals(method.getName()) && args != null && args.length == 1
                && Boolean.FALSE.equals(args[0])) {
            Interaction.fingerDown(false);
        }
    }

    @Override
    protected void onTouch(MotionEvent event) {
        int touchAction = event.getActionMasked();
        if (touchAction == MotionEvent.ACTION_DOWN || touchAction == MotionEvent.ACTION_POINTER_DOWN) {
            Interaction.fingerDown(true);
        } else if (touchAction == MotionEvent.ACTION_UP || touchAction == MotionEvent.ACTION_CANCEL) {
            Interaction.fingerDown(false);
        }
        java.lang.ref.WeakReference<Watcher> ref = watcher;
        Watcher w = ref == null ? null : ref.get();
        if (w != null && window != null) {
            try {
                w.onTouch(event);
            } catch (Throwable t) {
                watcher = null;
                android.util.Log.e(LiquidGlassNavBarPatch.TAG, "Disabling the jelly glass touches", t);
            }
        }
    }
}
