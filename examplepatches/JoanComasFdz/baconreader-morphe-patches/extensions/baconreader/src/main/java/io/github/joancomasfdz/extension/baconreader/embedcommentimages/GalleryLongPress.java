// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

package io.github.joancomasfdz.extension.baconreader.embedcommentimages;

import android.annotation.SuppressLint;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;

import com.github.chrisbanes.photoview.PhotoView;

import io.github.joancomasfdz.extension.baconreader.errors.ErrorDialog;
import io.github.joancomasfdz.extension.baconreader.settings.Settings;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * The long press of BaconReader's Reddit gallery and Imgur album viewers, which offers to download the image or video
 * shown ("Download this media file?").
 * <p>
 * "Long press to download" off, a long press there does nothing, as on an image in a comment. On, the offer on an image
 * waits until the finger lifts, and a second finger landing first cancels it: Android takes a finger that rests before
 * a pinch for a long press, so a pinch to zoom offered a download.
 */
@SuppressWarnings("unused")
public final class GalleryLongPress {
    /** The long press waiting for its finger to lift, of each gallery image. */
    private static final Map<View, Pending> PENDING = new WeakHashMap<>();

    private GalleryLongPress() {
    }

    /** A long press of one image, and what it does once its finger lifts. */
    private static final class Pending {
        View.OnLongClickListener listener;
        boolean pressed;

        void track(View view, MotionEvent event) {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                case MotionEvent.ACTION_POINTER_DOWN:
                case MotionEvent.ACTION_CANCEL:
                    pressed = false;
                    break;
                case MotionEvent.ACTION_UP:
                    if (!pressed) break;
                    pressed = false;
                    View.OnLongClickListener now = listener;
                    // After the image's own handling of the lift, which takes no tap from a long press.
                    if (now != null) view.post(() -> now.onLongClick(view));
                    break;
                default:
                    break;
            }
        }
    }

    /**
     * Replaces View.setOnLongClickListener in RedditGalleryViewer.handleCurrentItemSaving and
     * ImgurGalleryViewer.handleCurrentItemSaving, which set it on the image (a PhotoView) or an Imgur album's video
     * surface each time the viewer shows another item.
     */
    public static void setOnLongClickListener(View view, View.OnLongClickListener listener) {
        try {
            if (!Settings.IMAGES_LONG_PRESS_DOWNLOAD.get()) {
                view.setOnLongClickListener(null);
                return;
            }
            // A video doesn't zoom: its long press stays as it was.
            if (!(view instanceof PhotoView)) {
                view.setOnLongClickListener(listener);
                return;
            }
            PhotoView image = (PhotoView) view;
            Pending pending = PENDING.get(image);
            if (pending == null) {
                pending = new Pending();
                PENDING.put(image, pending);
                watch(image, pending);
            }
            pending.listener = listener;
            Pending press = pending;
            image.setOnLongClickListener(pressed -> {
                press.pressed = true;
                pressed.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
                return true;
            });
        } catch (Exception ex) {
            ErrorDialog.printException(() -> "Could not set the gallery's long press", ex);
            view.setOnLongClickListener(listener);
        }
    }

    // The image's touches still all go to its attacher, which zooms, pans and taps; the long press sees them first.
    @SuppressLint("ClickableViewAccessibility")
    private static void watch(PhotoView image, Pending pending) {
        View.OnTouchListener attacher = image.getAttacher();
        image.setOnTouchListener((view, event) -> {
            pending.track(view, event);
            return attacher.onTouch(view, event);
        });
    }
}
