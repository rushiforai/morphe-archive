/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.actions;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.Nullable;

import java.util.ArrayDeque;

import app.hushpinterest.extension.pinterest.settings.FamilyNames;
import app.hushpinterest.extension.pinterest.settings.Settings;
import app.hushpinterest.extension.shared.Utils;
import app.hushpinterest.extension.shared.diagnostics.HookStatus;

/**
 * Pinch to zoom only (#48). A pinch on a pin's picture zooms a copy of it while the fingers move.
 * When they let go, Pinterest's pin page loads pins that look like the picture and opens them. With
 * the switch on, the pin page asks here first, the picture opens full screen in the viewer
 * Long-press download's View uses, and Pinterest loads nothing. The viewer starts on the zoomed
 * copy, at the size and place the fingers left it, and the full-size picture takes its place there
 * when it lands, so the pinch carries on instead of starting over.
 */
public final class PinchZoom {
    private PinchZoom() {}

    /** How many views of the pin page are looked through for the zoomed copy. */
    private static final int MOST_VIEWS = 1024;

    /**
     * The pin page is about to load pins that look like [pin]'s picture because of a pinch. Non-zero
     * means the pinch was handled here and Pinterest stops. A pin with no picture to show, such as a
     * video, still loads nothing while the switch is on: the pinch just springs back.
     */
    public static int pinch(@Nullable Object pin) {
        HookStatus.invoked(FamilyNames.PINCH_TO_ZOOM_ONLY);
        try {
            if (!Utils.settingsReady() || !Settings.PINCH_TO_ZOOM_ONLY.get()) return 0;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.PINCH_TO_ZOOM_ONLY, "switch read", failure);
            return 0;
        }
        try {
            PinViewer.Start start = null;
            if (PinViewer.offered(PinMedia.resolve(pin))) {
                try {
                    start = zoomed(Utils.getActivity());
                } catch (RuntimeException failure) {
                    HookStatus.threw(FamilyNames.PINCH_TO_ZOOM_ONLY, "read the pinched picture", failure);
                }
            }
            if (PinViewer.pinched(pin, start)) {
                HookStatus.counted(FamilyNames.PINCH_TO_ZOOM_ONLY, start != null && start.preview != null
                        ? "pinch opened the picture full screen where it was" : "pinch opened the picture full screen");
            } else {
                HookStatus.counted(FamilyNames.PINCH_TO_ZOOM_ONLY, "pinch kept on the pin");
            }
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.PINCH_TO_ZOOM_ONLY, "open pinched picture", failure);
        }
        return 1;
    }

    /**
     * The picture the pinch zoomed, read where it sits now: a copy of the largest picture on
     * [activity]'s screen, and its place in screen pixels. Pinterest's zoomed copy is scaled up to at
     * least the screen's width or height before a pinch gets here, so it's the largest. Null with
     * no picture showing.
     */
    @Nullable
    static PinViewer.Start zoomed(@Nullable Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed() || activity.getWindow() == null) return null;
        ImageView largest = null;
        RectF largestAt = null;
        float largestArea = 0;
        ArrayDeque<View> pending = new ArrayDeque<>();
        pending.add(activity.getWindow().getDecorView());
        int examined = 0;
        while (!pending.isEmpty() && ++examined <= MOST_VIEWS) {
            View view = pending.removeFirst();
            if (!view.isShown()) continue;
            if (view instanceof ImageView) {
                RectF at = onScreen((ImageView) view);
                float area = at == null ? 0 : at.width() * at.height();
                if (area > largestArea) {
                    largest = (ImageView) view;
                    largestAt = at;
                    largestArea = area;
                }
            } else if (view instanceof ViewGroup) {
                ViewGroup group = (ViewGroup) view;
                for (int i = 0; i < group.getChildCount(); i++) pending.addLast(group.getChildAt(i));
            }
        }
        if (largest == null) return null;
        Bitmap preview = GridDownloads.copyOf(largest.getDrawable(), largest.getResources(), PinViewer.PREVIEW_SIDE);
        return new PinViewer.Start(preview, largestAt);
    }

    /**
     * Where [view]'s whole picture is drawn on the screen, scale included, the parts its bounds
     * crop off too. Null when it shows none.
     */
    @Nullable
    static RectF onScreen(ImageView view) {
        Drawable drawable = view.getDrawable();
        if (drawable == null || drawable.getIntrinsicWidth() <= 0 || drawable.getIntrinsicHeight() <= 0
                || view.getWidth() <= 0 || view.getHeight() <= 0) return null;
        RectF drawn = new RectF(drawable.getBounds());
        if (drawn.isEmpty()) return null;
        view.getImageMatrix().mapRect(drawn);
        drawn.offset(view.getPaddingLeft(), view.getPaddingTop());
        int[] origin = new int[2];
        view.getLocationOnScreen(origin);
        float scaleX = view.getScaleX(), scaleY = view.getScaleY();
        return new RectF(origin[0] + drawn.left * scaleX, origin[1] + drawn.top * scaleY,
                origin[0] + drawn.right * scaleX, origin[1] + drawn.bottom * scaleY);
    }
}
