/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.shared;

import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
import java.util.WeakHashMap;

import app.morphe.extension.shared.innertube.utils.AuthUtils;

/** Reads the playback start descriptor of the very session supplying the visible video's model. */
public final class ForegroundPlaylist {
    public record Watch(String videoId, String id, Object epoch) {}

    /** Stock VideoStageEvent session bridge, which holds only weak references to the player and session. */
    public interface Stage {
        @Nullable Object patch_watchDescriptor();
    }

    public interface Descriptor {
        String patch_watchVideoId();
        @Nullable String patch_watchPlaylistId();
    }

    private static final ForegroundPlaylist INSTANCE = new ForegroundPlaylist(isPatchIncluded());
    private final boolean supported;
    private final WeakHashMap<Stage, Object> owners = new WeakHashMap<>();
    @Nullable private Stage visible;
    @Nullable private Watch watch;
    @Nullable private WeakReference<Descriptor> descriptor;

    ForegroundPlaylist(boolean supported) {
        this.supported = supported;
    }

    public static boolean isPatchIncluded() {
        return false; // Set only when the selected-account and visible session hooks are both installed.
    }

    @Nullable
    private static Object selectedAccount() {
        var account = AuthUtils.getAccountSnapshot();
        if (account.isIncognito() || AuthUtils.getStableAccountId().isEmpty()) return null;
        return account.getEpoch() == AuthUtils.getAccountEpoch() ? account.getEpoch() : null;
    }

    /** Injection point. Capture ownership before the native session can be queued or reused. */
    public static void onCreated(Stage stage) {
        INSTANCE.created(stage, selectedAccount());
    }

    /** Injection point. Only the receiver actually read in the visible video-ID callback gets here. */
    public static void onVisible(Object source) {
        INSTANCE.accept(source);
    }

    public static void onPlayerDismissed(int type) {
        if (type == 0) INSTANCE.accept(null);
    }

    @Nullable
    public static Watch current() {
        return INSTANCE.supported ? INSTANCE.forVideo(VideoInformation.getVideoId(), selectedAccount()) : null;
    }

    synchronized void created(Stage stage, @Nullable Object epoch) {
        if (supported && epoch != null) owners.put(stage, epoch);
    }

    synchronized void accept(@Nullable Object source) {
        Stage next = source instanceof Stage stage ? stage : null;
        if (visible != next) {
            visible = next;
            watch = null;
            descriptor = null;
        }
    }

    @Nullable
    synchronized Watch forVideo(String videoId, @Nullable Object epoch) {
        // Resolve at the time the menu is shown, not when an arbitrary player request is made. A cached
        // standalone replay can reuse a session with a new descriptor and make no new request at all.
        if (visible == null || epoch == null || owners.get(visible) != epoch || videoId.isEmpty()
                || !(visible.patch_watchDescriptor() instanceof Descriptor current)
                || !videoId.equals(current.patch_watchVideoId())) {
            watch = null;
            return null;
        }
        String playlist = current.patch_watchPlaylistId();
        if (playlist == null || playlist.isEmpty() || playlist.startsWith("RD") || playlist.startsWith("QP")) {
            watch = null;
            return null;
        }
        if (watch == null || descriptor == null || descriptor.get() != current
                || !watch.id().equals(playlist) || !watch.videoId().equals(videoId)) {
            descriptor = new WeakReference<>(current);
            watch = new Watch(videoId, playlist, epoch);
        }
        return watch;
    }
}
