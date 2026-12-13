/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-05.
 * Modified by lavin33, 2026-12-04.
 *
 * The seekbar tracking was moved out of ShortsSponsorBlockController (Copyright (C) 2026 anddea)
 * so Shorts seeking no longer depends on SponsorBlock.
 */

package app.morphe.extension.youtube.shared;

import android.graphics.Rect;
import android.view.View;

import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;

import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.ResourceUtils;
import app.morphe.extension.shared.utils.Utils;

/**
 * Tracks the visible Shorts timebar and seeks the active Short through its scrub-completion callback.
 * The regular playback controller may belong to a preloaded Short instead.
 * <p>
 * The bytecode patch makes YouTube's shared seekbar implement {@link Seekbar},
 * calls {@link #setSeekbar(View)} when it draws and makes {@link #isHookInstalled()} return true.
 */
@SuppressWarnings("unused")
public final class ShortsSeekbar {
    /** Implemented on YouTube's shared seekbar by the bytecode patch. */
    public interface Seekbar {
        void patch_seekTo(long time);

        boolean patch_isScrubbing();
    }

    /** Resolved on first use, because resources are not available when this class is only asked for the hook. */
    private static int reelTimeBarId;
    private static WeakReference<View> seekbarRef = new WeakReference<>(null);
    private static String seekbarVideoId = "";

    private ShortsSeekbar() {
    }

    /**
     * Injection point. Replaced by the bytecode patch once the seekbar hook is installed.
     */
    public static boolean isHookInstalled() {
        return false;
    }

    /**
     * Injection point, called when the shared seekbar of the regular player and of Shorts draws.
     */
    public static void setSeekbar(View view) {
        if (!RootView.isShortsActive() || !VideoInformation.lastVideoIdIsShort() || !view.isShown()) {
            return;
        }

        String videoId = VideoInformation.getVideoId();
        if (seekbarRef.get() == view && seekbarVideoId.equals(videoId)) return;
        if (!isInsideReelTimeBar(view)) return;

        seekbarRef = new WeakReference<>(view);
        seekbarVideoId = videoId;
    }

    /**
     * Overrides the resolved id of the Shorts timebar, which the host tests cannot resolve from resources.
     */
    public static void setReelTimeBarIdForTesting(int id) {
        reelTimeBarId = id;
    }

    /**
     * @return If the view is the seekbar of the Shorts timebar, which is inside the view with the id
     *         {@code reel_time_bar}. The regular player draws the same seekbar class in other layouts.
     */
    public static boolean isInsideReelTimeBar(View view) {
        if (reelTimeBarId == 0) reelTimeBarId = ResourceUtils.getIdIdentifier("reel_time_bar");
        if (reelTimeBarId == 0) return false;

        View ancestor = view;
        while (ancestor.getId() != reelTimeBarId) {
            if (!(ancestor.getParent() instanceof View)) return false;

            ancestor = (View) ancestor.getParent();
        }
        return true;
    }

    /**
     * Never trust a view drawn for another Short while the user pages through Shorts.
     */
    public static boolean isCurrentSeekbar(@Nullable View view) {
        return RootView.isShortsActive() && view != null && view == seekbarRef.get() && view.isShown()
                && !seekbarVideoId.isEmpty() && seekbarVideoId.equals(VideoInformation.getVideoId());
    }

    /**
     * @return Whether {@link #seekTo(long)} can move the active Short right now.
     */
    public static boolean canSeek() {
        View view = seekbarRef.get();
        return isCurrentSeekbar(view) && VideoInformation.getVideoLength() > 0
                && !((Seekbar) view).patch_isScrubbing();
    }

    /**
     * Seeks the active Short.
     *
     * @param time Position in milliseconds. Clamped to the length of the Short.
     * @return Whether the seek was issued.
     */
    public static boolean seekTo(long time) {
        Utils.verifyOnMainThread();
        if (!canSeek()) return false;

        View view = seekbarRef.get();
        try {
            long lastPosition = Math.max(0, VideoInformation.getVideoLength() - 1);
            ((Seekbar) view).patch_seekTo(Math.max(0, Math.min(time, lastPosition)));
            return true;
        } catch (Exception ex) {
            Logger.printException(() -> "Could not seek Short", ex);
            return false;
        }
    }

    /**
     * Writes the bounds of the current Shorts seekbar in window coordinates.
     *
     * @return False if the current Short has no known visible seekbar.
     */
    public static boolean getBoundsInWindow(Rect bounds) {
        View view = seekbarRef.get();
        if (!isCurrentSeekbar(view)) return false;

        int[] location = new int[2];
        view.getLocationInWindow(location);
        bounds.set(location[0], location[1], location[0] + view.getWidth(), location[1] + view.getHeight());
        return true;
    }
}
