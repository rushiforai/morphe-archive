package app.mightymorphing.extension.joey;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Rect;
import android.view.View;

import java.lang.reflect.Method;
import java.util.WeakHashMap;

/**
 * Joey's post pager keeps the posts either side of the open one built, and each of them loads its
 * comments as soon as it is created. Opening one post therefore sends three comment requests, and
 * two of them are for posts that may never be looked at. That is a third of the Reddit limit gone for
 * nothing.
 *
 * Here a comments page that is not on screen holds its first load. It goes ahead when the page comes
 * on screen: Joey's own "now visible" call (CommentsFragment.T) or, as a safety net, a short check that
 * the page's view has reached the screen. A page that is on screen loads exactly as before, and so does
 * a refresh the user asks for.
 */
public final class CommentDefer {
    private static final long POLL_MS = 1500;

    private static final WeakHashMap<Object, Boolean> PENDING = new WeakHashMap<>();

    private CommentDefer() {
    }

    /** Joey's CommentsFragment.j1(Z), first thing. True means "do not load yet". */
    public static boolean skip(Object fragment) {
        try {
            if (fragment == null || !enabled(viewOf(fragment))) return false;
            View view = viewOf(fragment);
            if (view == null || onScreen(view)) {
                synchronized (PENDING) {
                    PENDING.remove(fragment);
                }
                return false;
            }
            boolean first;
            synchronized (PENDING) {
                first = PENDING.put(fragment, Boolean.TRUE) == null;
            }
            if (first) watch(fragment, view);
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    /** Joey's CommentsFragment.T(): the page is on screen now. Run the load it was holding. */
    public static void visible(Object fragment) {
        release(fragment);
    }

    private static void release(Object fragment) {
        boolean waiting;
        synchronized (PENDING) {
            waiting = PENDING.remove(fragment) != null;
        }
        if (!waiting) return;
        try {
            Method load = fragment.getClass().getMethod("j1", boolean.class);
            load.invoke(fragment, Boolean.TRUE);
        } catch (Throwable ignored) {
        }
    }

    private static void watch(Object fragment, View view) {
        view.postDelayed(new Runnable() {
            @Override
            public void run() {
                boolean waiting;
                synchronized (PENDING) {
                    waiting = PENDING.containsKey(fragment);
                }
                if (!waiting) return;
                View now = viewOf(fragment);
                if (now == null || !now.isAttachedToWindow()) {
                    synchronized (PENDING) {
                        PENDING.remove(fragment);
                    }
                    return;
                }
                if (onScreen(now)) release(fragment);
                else now.postDelayed(this, POLL_MS);
            }
        }, POLL_MS);
    }

    private static boolean onScreen(View view) {
        return view.getWidth() > 0 && view.isShown() && view.getGlobalVisibleRect(new Rect());
    }

    private static View viewOf(Object fragment) {
        try {
            Object view = fragment.getClass().getMethod("getView").invoke(fragment);
            return view instanceof View ? (View) view : null;
        } catch (Throwable t) {
            return null;
        }
    }

    private static boolean enabled(View view) {
        if (view == null) return false;
        Context context = view.getContext().getApplicationContext();
        SharedPreferences prefs = context.getSharedPreferences("mighty_morphing", Context.MODE_PRIVATE);
        return prefs.getBoolean(MorpheSettings.KEY_DEFER_COMMENTS, false);
    }
}
