/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.navigation;

import android.app.Activity;
import android.os.Build;
import android.view.View;
import android.view.ViewTreeObserver;
import android.window.OnBackInvokedCallback;
import android.window.OnBackInvokedDispatcher;

import java.util.IdentityHashMap;
import java.util.Map;

/**
 * With predictive back enabled, Android 13+ no longer sends the back key to activities. This
 * routes back gestures of activities that handle back in onKeyUp to their onBackPressed, which
 * the patch points at that handler.
 */
public final class KeyBack {
    /**
     * An activity whose back handler only sometimes consumes back. Back is left to Android, with
     * its back-to-home animation, whenever the handler would just leave the screen.
     */
    public interface Gate {
        boolean handlesBack();
    }

    private KeyBack() {
    }

    public static void install(Activity activity) {
        if (Build.VERSION.SDK_INT >= 33) Api33.install(activity);
    }

    public static void uninstall(Activity activity) {
        if (Build.VERSION.SDK_INT >= 33) Api33.uninstall(activity);
    }

    public static void attachView(View view, Runnable back) {
        if (Build.VERSION.SDK_INT >= 33) Api33.attachView(view, back);
    }

    /** Re-reads the gate after a change that does not redraw the screen. */
    public static void refresh(Activity activity) {
        if (Build.VERSION.SDK_INT >= 33) Api33.refresh(activity);
    }

    private static final class Api33 {
        private static final Map<Activity, Entry> ENTRIES = new IdentityHashMap<>();
        static void attachView(View view, Runnable back) {
            ViewBack callback = new ViewBack(back);
            view.addOnAttachStateChangeListener(callback);
            if (view.isAttachedToWindow()) callback.onViewAttachedToWindow(view);
        }

        private static final class ViewBack implements View.OnAttachStateChangeListener,
                OnBackInvokedCallback {
            private final Runnable back;
            private OnBackInvokedDispatcher dispatcher;

            ViewBack(Runnable back) {
                this.back = back;
            }

            @Override
            public void onViewAttachedToWindow(View view) {
                dispatcher = view.findOnBackInvokedDispatcher();
                if (dispatcher != null) dispatcher.registerOnBackInvokedCallback(
                        OnBackInvokedDispatcher.PRIORITY_DEFAULT, this);
            }

            @Override
            public void onViewDetachedFromWindow(View view) {
                if (dispatcher != null) dispatcher.unregisterOnBackInvokedCallback(this);
                dispatcher = null;
            }

            @Override
            public void onBackInvoked() {
                back.run();
            }
        }

        static void install(Activity activity) {
            if (ENTRIES.containsKey(activity)) return;
            Entry entry = new Entry(activity);
            ENTRIES.put(activity, entry);
            if (activity instanceof Gate) {
                activity.getWindow().getDecorView().getViewTreeObserver().addOnPreDrawListener(entry);
            }
            entry.refresh();
        }

        static void uninstall(Activity activity) {
            Entry entry = ENTRIES.remove(activity);
            if (entry == null) return;
            activity.getWindow().getDecorView().getViewTreeObserver().removeOnPreDrawListener(entry);
            entry.register(false);
        }

        static void refresh(Activity activity) {
            Entry entry = ENTRIES.get(activity);
            if (entry != null) entry.refresh();
        }

        private static final class Entry implements OnBackInvokedCallback, ViewTreeObserver.OnPreDrawListener {
            private final Activity activity;
            private boolean registered;

            Entry(Activity activity) {
                this.activity = activity;
            }

            @Override
            public void onBackInvoked() {
                activity.onBackPressed();
                refresh();
            }

            // State the gate reads, such as the drawer or the shown feed, changes with a redraw.
            @Override
            public boolean onPreDraw() {
                refresh();
                return true;
            }

            void refresh() {
                register(!(activity instanceof Gate) || ((Gate) activity).handlesBack());
            }

            void register(boolean register) {
                if (register == registered) return;
                registered = register;
                OnBackInvokedDispatcher dispatcher = activity.getOnBackInvokedDispatcher();
                if (register) {
                    dispatcher.registerOnBackInvokedCallback(OnBackInvokedDispatcher.PRIORITY_DEFAULT, this);
                } else {
                    dispatcher.unregisterOnBackInvokedCallback(this);
                }
            }
        }
    }
}
