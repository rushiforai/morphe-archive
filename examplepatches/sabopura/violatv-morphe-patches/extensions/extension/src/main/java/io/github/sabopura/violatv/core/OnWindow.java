package io.github.sabopura.violatv.core;

import android.view.View;
import android.view.ViewTreeObserver;

import java.util.function.Consumer;

/**
 * A listener on the observer of the window a view is in, while it is in one: put on at each attach, and taken off at
 * each detach from the very observer it was put on. A view off its window hands out an observer of its own, which
 * takes nothing off the window's: a listener taken off through it stayed on the app's one main screen, with the view
 * and all it holds, for every stream opened (QA 1.1.0, Q13b). An error of its own goes to [failed], never to Twitch's
 * attach and detach (Q13c).
 */
public final class OnWindow implements View.OnAttachStateChangeListener {
    private final ViewTreeObserver.OnPreDrawListener preDraw;
    private final Consumer<Throwable> failed;
    /** The observer the listener is on now, or null while the view is off its window. */
    private ViewTreeObserver on;

    private OnWindow(View view, ViewTreeObserver.OnPreDrawListener preDraw, Consumer<Throwable> failed) {
        this.preDraw = preDraw;
        this.failed = failed;
        view.addOnAttachStateChangeListener(this);
        if (view.isAttachedToWindow()) onViewAttachedToWindow(view);
    }

    /** [listener] runs before each frame [view]'s window draws, while it is in one. */
    public static OnWindow preDraw(View view, ViewTreeObserver.OnPreDrawListener listener, Consumer<Throwable> failed) {
        return new OnWindow(view, listener, failed);
    }

    @Override
    public void onViewAttachedToWindow(View attached) {
        try {
            off();
            ViewTreeObserver observer = attached.getViewTreeObserver();
            if (observer == null || !observer.isAlive()) return;
            observer.addOnPreDrawListener(preDraw);
            on = observer;
        } catch (Throwable error) {
            failed.accept(error);
        }
    }

    @Override
    public void onViewDetachedFromWindow(View detached) {
        try {
            off();
        } catch (Throwable error) {
            failed.accept(error);
        }
    }

    private void off() {
        ViewTreeObserver was = on;
        on = null;
        if (was == null || !was.isAlive()) return;
        was.removeOnPreDrawListener(preDraw);
    }
}
