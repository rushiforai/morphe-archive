package app.yydarlinker.aicaptions.overlay;

import android.view.MotionEvent;
import android.view.Window;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.util.function.Predicate;

/** Gives a caption-owned Shorts gesture exclusive delivery before the player sees DOWN. */
final class CaptionShortsTouch {
    private Window window;
    private Window.Callback delegate, callback;
    private boolean captured;

    void install(Window owner, Predicate<MotionEvent> captionTouch) {
        if (window == owner && owner.getCallback() == callback) return;
        detach();
        Window.Callback previous = owner.getCallback();
        if (previous == null) return;
        callback = (Window.Callback) Proxy.newProxyInstance(Window.Callback.class.getClassLoader(),
                new Class<?>[] {Window.Callback.class}, (proxy, method, args) -> {
                    if ("dispatchTouchEvent".equals(method.getName()) && owner.getCallback() == proxy
                            && dispatch((MotionEvent) args[0], captionTouch)) return true;
                    try {
                        return method.invoke(previous, args);
                    } catch (InvocationTargetException failure) {
                        throw failure.getCause();
                    }
                });
        window = owner;
        delegate = previous;
        window.setCallback(callback);
    }

    private boolean dispatch(MotionEvent event, Predicate<MotionEvent> captionTouch) {
        int action = event.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            captured = captionTouch.test(event);
            return captured;
        }
        if (!captured) return false;
        captionTouch.test(event);
        // Shutdown may cancel the overlay drag before UP. The player never received its DOWN.
        if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) captured = false;
        return true;
    }

    void detachIfIdle() {
        if (!captured) detach();
    }

    void detach() {
        if (window != null && window.getCallback() == callback) window.setCallback(delegate);
        window = null;
        callback = delegate = null;
        captured = false;
    }
}
