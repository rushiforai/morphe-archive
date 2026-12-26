/*
 * Copyright (C) 2026 toidicakhia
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

import android.graphics.Rect;
import android.view.View;
import android.view.ViewTreeObserver;
import java.lang.ref.WeakReference;
import me.toidicakhia.extension.locket.LocketSettings;

/**
 * Tells an overlay where the camera preview is. Locket slides the preview away without a layout
 * pass, so its position is also compared on every frame, and it only counts while it stands still.
 */
final class LocketPreviewTracker implements ViewTreeObserver.OnGlobalLayoutListener, ViewTreeObserver.OnPreDrawListener {

    private static final long SCAN_MS = 64L;

    private final View overlay;
    private final Runnable onChange;
    private final Runnable scan = this::scan;
    private final Rect found = new Rect();
    private final Rect previous = new Rect();
    private final int[] location = new int[2];
    private final int[] scannedAt = new int[2];
    private WeakReference<View> watched = new WeakReference<>(null);
    private ViewTreeObserver observer;
    private View view;
    private boolean settled;
    private boolean pending;

    /** {@code onChange} runs on the main thread after every scan. */
    LocketPreviewTracker(View overlay, Runnable onChange) {
        this.overlay = overlay;
        this.onChange = onChange;
    }

    void attach() {
        observer = overlay.getViewTreeObserver();
        observer.addOnGlobalLayoutListener(this);
        observer.addOnPreDrawListener(this);
        request();
    }

    void detach() {
        if (observer != null && observer.isAlive()) {
            observer.removeOnGlobalLayoutListener(this);
            observer.removeOnPreDrawListener(this);
        }
        observer = null;
        overlay.removeCallbacks(scan);
        pending = false;
        view = null;
        settled = false;
    }

    /** The preview, also while it moves; null away from the camera. */
    View view() {
        return view;
    }

    /** Fills {@code out} in the overlay's coordinates; false unless the preview is on screen and still. */
    boolean area(Rect out) {
        if (!settled) {
            return false;
        }
        out.set(found);
        overlay.getLocationInWindow(location);
        out.offset(-location[0], -location[1]);
        return true;
    }

    void request() {
        if (!pending) {
            pending = true;
            overlay.postDelayed(scan, SCAN_MS);
        }
    }

    @Override
    public void onGlobalLayout() {
        request();
    }

    @Override
    public boolean onPreDraw() {
        View preview = watched.get();
        if (preview != null && preview.isAttachedToWindow()) {
            preview.getLocationInWindow(location);
            if (location[0] != scannedAt[0] || location[1] != scannedAt[1]) {
                if (settled) {
                    settled = false;
                    overlay.post(onChange);
                }
                request();
            }
        }
        return true;
    }

    private void scan() {
        pending = false;
        View before = view;
        previous.set(found);
        found.setEmpty();
        view = overlay.getParent() instanceof View && !LocketSettings.isPaused()
                && !LocketCameraControls.isReviewScreen()
                ? LocketCameraControls.findPreviewView((View) overlay.getParent(), overlay, found) : null;
        if (view != null) {
            watched = new WeakReference<>(view);
        }
        View preview = watched.get();
        if (preview != null) {
            preview.getLocationInWindow(scannedAt);
        }
        settled = isSettled(before == view, view != null, previous.equals(found));
        if (view != null && !settled) {
            request();
        }
        onChange.run();
    }

    static boolean isSettled(boolean sameView, boolean onScreen, boolean samePlace) {
        return onScreen && sameView && samePlace;
    }
}
