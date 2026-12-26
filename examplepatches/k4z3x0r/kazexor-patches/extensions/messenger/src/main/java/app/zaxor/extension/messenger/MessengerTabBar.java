// Copyright (C) 2026 KazeXor contributors (https://github.com/k4z3x0r/kazexor-patches)
// SPDX-License-Identifier: GPL-3.0-or-later
package app.zaxor.extension.messenger;

import android.app.Activity;
import android.app.Application;
import android.os.Bundle;
import android.view.View;
import android.view.ViewTreeObserver;

/** Hides the bottom tab bar container (view id 0x7f0b08f6 in 591.1.0.72.94) on every activity. */
public final class MessengerTabBar {

    private static final int FALLBACK_ID = 0x7f0b08f6;

    private MessengerTabBar() {}

    public static void install(Application app) {
        MessengerSettings.init(app);
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override public void onActivityResumed(Activity activity) { hideOn(activity); }
            @Override public void onActivityCreated(Activity a, Bundle b) {}
            @Override public void onActivityStarted(Activity a) {}
            @Override public void onActivityPaused(Activity a) {}
            @Override public void onActivityStopped(Activity a) {}
            @Override public void onActivitySaveInstanceState(Activity a, Bundle b) {}
            @Override public void onActivityDestroyed(Activity a) {}
        });
    }

    private static void hideOn(Activity activity) {
        // shortcut: resource names are stripped, so the id is pinned to 591.1.0.72.94; other builds hide nothing (an unknown id finds no view).
        final int id = FALLBACK_ID;
        final View root = activity.getWindow().getDecorView();
        final Runnable hide = () -> {
            View bar = root.findViewById(id);
            if (bar == null) return;
            if (MessengerSettings.on(MessengerSettings.TAB_BAR)) {
                if (bar.getVisibility() != View.GONE) bar.setVisibility(View.GONE);
            } else if (bar.getVisibility() == View.GONE) {
                bar.setVisibility(View.VISIBLE); // only this patch ever hides the bar
            }
        };
        hide.run();
        // The bar is (re)attached after layout and on tab changes, so keep hiding while the window lives.
        root.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override public void onGlobalLayout() {
                if (activity.isDestroyed() || activity.isFinishing()) {
                    root.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                    return;
                }
                hide.run();
            }
        });
    }
}
