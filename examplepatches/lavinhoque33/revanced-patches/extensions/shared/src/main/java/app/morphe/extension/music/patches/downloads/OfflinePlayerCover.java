/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 */
package app.morphe.extension.music.patches.downloads;

import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewTreeObserver;
import android.widget.ImageView;

import java.lang.ref.WeakReference;

import app.morphe.extension.music.shared.VideoInformation;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;

/** A restored online row can still load a remote image when Song becomes visible again offline. */
final class OfflinePlayerCover implements View.OnAttachStateChangeListener, ViewTreeObserver.OnPreDrawListener {
    private static WeakReference<OfflinePlayerCover> active = new WeakReference<>(null);

    static {
        VideoInformation.addVideoIdListener(OfflinePlayerCover::published);
    }

    private final ImageView thumbnail;
    private String requested;
    private BitmapDrawable cover;

    private OfflinePlayerCover(ImageView thumbnail) {
        this.thumbnail = thumbnail;
    }

    static void bind(ImageView thumbnail) {
        var binding = new OfflinePlayerCover(thumbnail);
        thumbnail.addOnAttachStateChangeListener(binding);
        if (thumbnail.isAttachedToWindow()) binding.onViewAttachedToWindow(thumbnail);
    }

    @Override public void onViewAttachedToWindow(View view) {
        clear();
        active = new WeakReference<>(this);
        update(VideoInformation.getVideoId());
    }

    @Override public void onViewDetachedFromWindow(View view) {
        reset();
        if (active.get() == this) active.clear();
    }

    static void published(String id) {
        if (!id.equals(VideoInformation.getVideoId())) return;
        Utils.runOnMainThreadNowOrLater(() -> {
            OfflinePlayerCover binding = active.get();
            if (binding != null && id.equals(VideoInformation.getVideoId())) binding.update(id);
        });
    }

    static void clear() {
        OfflinePlayerCover binding = active.get();
        if (binding != null) binding.reset();
    }

    private void reset() {
        requested = null;
        if (cover == null) return;
        thumbnail.getViewTreeObserver().removeOnPreDrawListener(this);
        if (thumbnail.getDrawable() == cover) thumbnail.setImageDrawable(null);
        cover = null;
    }

    private void update(String id) {
        if (id.equals(requested)) return;
        reset();
        if (id.isEmpty() || !StreamSwapSources.playsLocal(id) || PlaybackConnectivity.reachable()) return;

        requested = id;
        Utils.runOnBackgroundThread(() -> {
            Bitmap bitmap = OfflinePlaybackArtwork.cover(id);
            if (bitmap == null) return;
            Utils.runOnMainThread(() -> {
                if (active.get() != this || cover != null || !id.equals(requested)
                        || !id.equals(VideoInformation.getVideoId())
                        || PlaybackConnectivity.reachable() || !StreamSwapSources.playsLocal(id)) return;
                cover = new BitmapDrawable(thumbnail.getResources(), bitmap);
                thumbnail.getViewTreeObserver().addOnPreDrawListener(this);
                thumbnail.invalidate();
            });
        });
    }

    @Override public boolean onPreDraw() {
        // The native view owns visibility, clipping and gestures. Never replace loaded art or expose it over Video.
        if (cover == null || !thumbnail.isShown()) return true;
        Drawable shown = thumbnail.getDrawable();
        if (shown == null || shown instanceof ColorDrawable) {
            thumbnail.setImageDrawable(cover);
            Logger.printDebug(() -> "OfflinePlayerCover: restored v=" + requested);
        }
        return true;
    }
}
