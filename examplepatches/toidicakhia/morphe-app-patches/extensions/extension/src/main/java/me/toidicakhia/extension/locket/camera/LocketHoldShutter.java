/*
 * Copyright (C) 2026 toidicakhia, RyuuseiAkira
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */

package me.toidicakhia.extension.locket.camera;

import android.app.Activity;
import android.os.Handler;
import android.os.Looper;
import android.view.MotionEvent;
import java.lang.ref.WeakReference;
import java.util.function.Consumer;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import me.toidicakhia.extension.locket.LocketSettings;

/** Bridges a Photo-mode hold across the camera rebind, which can cancel the Compose pointer coroutine. */
@SuppressWarnings("unused")
public final class LocketHoldShutter {
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final PrimaryTouch TOUCH = new PrimaryTouch(LocketHoldShutter::finish);
    private static WeakReference<Activity> owner = new WeakReference<>(null);
    private static WeakReference<Object> photoGesture = new WeakReference<>(null);
    private static WeakReference<Function1<Boolean, ?>> selectMode = new WeakReference<>(null);
    private static WeakReference<Function1<Object, ?>> start = new WeakReference<>(null);
    private static WeakReference<Function2<Boolean, Object, ?>> stop = new WeakReference<>(null);
    private static Function2<Boolean, Object, ?> activeRelease;
    private static Object trigger;
    private static boolean ready;
    private static boolean video;
    private static boolean selectorEnabled;
    private static boolean selectorVideo;
    private static boolean switching;
    private static boolean started;
    private static boolean restorePhoto;
    private static final Runnable UPDATE = LocketHoldShutter::update;

    private LocketHoldShutter() {}

    public static void bindSelector(boolean selectedVideo, boolean enabled, Function1<Boolean, ?> callback) {
        selectorVideo = selectedVideo;
        selectorEnabled = enabled;
        selectMode = new WeakReference<>(callback);
        if (restorePhoto) scheduleUpdate();
    }

    public static void bindShutter(boolean available, boolean inVideo, Function1<Object, ?> record,
            Function2<Boolean, Object, ?> release, Object longPressTrigger) {
        ready = available;
        video = inVideo;
        start = new WeakReference<>(record);
        stop = new WeakReference<>(release);
        trigger = longPressTrigger;
        if (switching || restorePhoto) scheduleUpdate();
    }

    private static void scheduleUpdate() {
        MAIN.removeCallbacks(UPDATE);
        MAIN.post(UPDATE);
    }

    public static boolean watchPhoto(Object gesture) {
        if (restorePhoto && ready && !video && !selectorVideo) restorePhoto = false;
        if (!TOUCH.canWatch() || !ready || video || !selectorEnabled || selectMode.get() == null
                || switching || restorePhoto || !LocketSettings.HOLD_SHUTTER_VIDEO.isActive()) {
            return false;
        }
        photoGesture = new WeakReference<>(gesture);
        return true;
    }

    public static boolean isPhotoGesture(Object gesture) {
        return photoGesture.get() == gesture;
    }

    static boolean isHoldingForVideo() {
        return switching || started || restorePhoto;
    }

    public static boolean onHold(Object gesture) {
        if (!isPhotoGesture(gesture)) return false;
        Function1<Boolean, ?> select = selectMode.get();
        if (TOUCH.isHeld() && ready && selectorEnabled && select != null && LocketSettings.HOLD_SHUTTER_VIDEO.isActive()) {
            switching = true;
            select.invoke(true);
        }
        return true;
    }

    private static void update() {
        if (switching && !started && TOUCH.isHeld() && video && ready) {
            Function1<Object, ?> record = start.get();
            activeRelease = stop.get();
            if (record != null && activeRelease != null) {
                started = true;
                record.invoke(trigger);
            }
        } else if (restorePhoto && ready && selectorEnabled) {
            Function1<Boolean, ?> select = selectMode.get();
            if (select != null && (selectorVideo || video)) select.invoke(false);
            restorePhoto = selectorVideo || video;
        }
    }

    private static void finish(boolean canceled) {
        if (!switching) return;
        switching = false;
        if (started && activeRelease != null) activeRelease.invoke(canceled, trigger);
        activeRelease = null;
        started = false;
        restorePhoto = true;
        Function1<Boolean, ?> select = selectMode.get();
        if (!video && select != null) select.invoke(false);
        scheduleUpdate();
    }

    public static void onTouch(Activity activity, MotionEvent event) {
        int action = event.getActionMasked();
        boolean down = action == MotionEvent.ACTION_DOWN;
        if (!down && activity != owner.get()) return;
        int pointerId = down || action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_POINTER_UP
                ? event.getPointerId(event.getActionIndex()) : -1;
        TOUCH.onAction(action, pointerId);
        if (down) {
            photoGesture.clear();
            owner = new WeakReference<>(activity);
        }
    }

    public static void onFocus(Activity activity, boolean focused) {
        if (!focused && activity == owner.get()) TOUCH.end(true);
    }

    public static void onDestroy(Activity activity) {
        if (activity != owner.get()) return;
        TOUCH.end(true);
        MAIN.removeCallbacks(UPDATE);
        owner.clear();
        selectMode.clear();
        start.clear();
        stop.clear();
        photoGesture.clear();
        restorePhoto = false;
    }

    static final class PrimaryTouch {
        private final Consumer<Boolean> release;
        private int pointer = -1;
        private boolean sawSecondaryDown;

        PrimaryTouch(Consumer<Boolean> release) {
            this.release = release;
        }

        void onAction(int action, int pointerId) {
            switch (action) {
                case MotionEvent.ACTION_DOWN:
                    end(true);
                    pointer = pointerId;
                    sawSecondaryDown = false;
                    break;
                case MotionEvent.ACTION_POINTER_DOWN:
                    sawSecondaryDown = true;
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_POINTER_UP:
                    if (pointerId == pointer) end(false);
                    break;
                case MotionEvent.ACTION_CANCEL:
                    end(true);
                    break;
            }
        }

        boolean canWatch() {
            // The shutter hook has no Android pointer ID; only accept an unambiguous start.
            return isHeld() && !sawSecondaryDown;
        }

        boolean isHeld() {
            return pointer >= 0;
        }

        void end(boolean canceled) {
            if (!isHeld()) return;
            pointer = -1;
            release.accept(canceled);
        }
    }
}
