/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.ui;

import android.content.SharedPreferences;
import android.view.View;
import android.view.ViewTreeObserver;

import java.lang.ref.WeakReference;

import app.hushpinterest.extension.pinterest.settings.FamilyNames;
import app.hushpinterest.extension.pinterest.settings.Settings;
import app.hushpinterest.extension.shared.diagnostics.HookStatus;
import app.hushpinterest.extension.shared.settings.BooleanSetting;
import app.hushpinterest.extension.shared.settings.Setting;

/**
 * What {@link AmoledBlack} runs before a window's frames. A view Pinterest recolors with no layout
 * pass to catch it is looked at before each frame while it's in a window ({@link #watch}). The
 * see-through bars and the gesture strip's keepers stop watching once nothing wants them, and a
 * switch they follow changing has them watch again ({@link #watchSwitches}).
 */
final class AmoledFrames {
    private AmoledFrames() {}

    /** What runs on a watched view before each of its window's frames. */
    interface Frame {
        void paint(View view);
    }

    /**
     * Before each frame while a view is in a window, [frame] runs on it. Pinterest recolors some
     * views with no layout pass to catch it, a profile filter button as it's picked for one, and a
     * view that changes redraws on its own, so the draw of the view around it doesn't run either.
     */
    static void watch(View view, String what, Frame frame) {
        EveryFrame.watch(view, what, frame);
    }

    private static final class EveryFrame implements View.OnAttachStateChangeListener, ViewTreeObserver.OnPreDrawListener {
        private final WeakReference<View> watched;
        private final String what;
        private final Frame frame;
        private ViewTreeObserver observer;

        private EveryFrame(View watched, String what, Frame frame) {
            this.watched = new WeakReference<>(watched);
            this.what = what;
            this.frame = frame;
        }

        static void watch(View view, String what, Frame frame) {
            EveryFrame keeper = new EveryFrame(view, what, frame);
            view.addOnAttachStateChangeListener(keeper);
            if (view.isAttachedToWindow()) keeper.onViewAttachedToWindow(view);
        }

        @Override public void onViewAttachedToWindow(View view) {
            stop();
            observer = view.getViewTreeObserver();
            observer.addOnPreDrawListener(this);
        }

        @Override public void onViewDetachedFromWindow(View view) {
            stop();
        }

        private void stop() {
            if (observer != null && observer.isAlive()) observer.removeOnPreDrawListener(this);
            observer = null;
        }

        @Override public boolean onPreDraw() {
            try {
                View view = watched.get();
                if (view != null) frame.paint(view);
            } catch (Throwable failure) {
                HookStatus.threw(FamilyNames.AMOLED_BLACK, what, failure);
            }
            return true;
        }
    }

    /** The settings store watched for a switch that could want a stopped watcher back, null before the first. */
    private static SharedPreferences switchStore;

    /**
     * A switch that see-through bars, a list page or a keeper follows changed, or every setting was cleared. Its
     * new value may not be read yet when this runs, so every stopped watcher goes back to watching
     * and stops again on its next frame if nothing wants it.
     */
    private static final SharedPreferences.OnSharedPreferenceChangeListener SWITCHED = (store, key) -> {
        try {
            if (key == null || wakes(key)) wake();
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.AMOLED_BLACK, "switch change", failure);
        }
    };

    private static boolean wakes(String key) {
        for (BooleanSetting setting : new BooleanSetting[] {Settings.TRANSPARENT_GESTURE_BAR, Settings.TRANSPARENT_STATUS_BAR,
                Settings.BLACK_GESTURE_STRIP, Settings.BLACK_COMMENTS, Settings.BLACK_PIN_MENU, Settings.BLACK_SAVE_SHEET,
                Settings.BLACK_SHEETS}) {
            if (setting.key.equals(key)) return true;
        }
        return false;
    }

    /** Every stopped see-through window, list page and keeper watches its frames again. */
    private static void wake() {
        AmoledSystemBars.wake();
        AmoledListPages.wake();
        AmoledStrip.wake();
    }

    /** Listens for the switches' changes from the first watcher on, in whichever store settings are saved to now. */
    static void watchSwitches() {
        try {
            SharedPreferences current = Setting.preferences.preferences;
            if (switchStore == current) return;
            if (switchStore != null) switchStore.unregisterOnSharedPreferenceChangeListener(SWITCHED);
            switchStore = current;
            current.registerOnSharedPreferenceChangeListener(SWITCHED);
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.AMOLED_BLACK, "switch watch", failure);
        }
    }
}
