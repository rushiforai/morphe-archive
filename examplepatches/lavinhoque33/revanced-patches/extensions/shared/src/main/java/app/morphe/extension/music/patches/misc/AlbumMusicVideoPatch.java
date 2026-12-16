package app.morphe.extension.music.patches.misc;

import static app.morphe.extension.music.patches.album.PlayAlbumSongsPatch.YOUTUBE_MUSIC_ALBUM_PREFIX;

import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;

import androidx.annotation.GuardedBy;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

import app.morphe.extension.music.patches.downloads.PillAvailability;
import app.morphe.extension.music.patches.downloads.PillVideoSwitch;
import app.morphe.extension.music.patches.lyrics.LyricsManager;
import app.morphe.extension.music.patches.misc.requests.PlaylistRequest;
import app.morphe.extension.music.settings.Settings;
import app.morphe.extension.music.shared.VideoInformation;
import app.morphe.extension.music.utils.VideoUtils;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;

@SuppressWarnings("unused")
public class AlbumMusicVideoPatch {

    public enum RedirectType {
        REDIRECT,
        ON_CLICK,
        ON_LONG_CLICK
    }

    private static final class AlbumTrack {
        final String playlistId;
        final PlaylistRequest request;

        @GuardedBy("albumTracks")
        @Nullable PlaylistRequest.Song song;

        @GuardedBy("albumTracks")
        boolean automaticRedirectLaunched;

        AlbumTrack(String playlistId, PlaylistRequest request) {
            this.playlistId = playlistId;
            this.request = request;
        }
    }

    private static final Map<String, AlbumTrack> albumTracks =
            Collections.synchronizedMap(Utils.createSizeRestrictedMap(10));

    // Each actual track change invalidates a scheduled redirect, even if playback returns to that video.
    private static final class Playback {
        final String videoId;
        @Nullable final AlbumTrack track;
        volatile boolean manualSwitch;

        Playback(String videoId, @Nullable AlbumTrack track) {
            this.videoId = videoId;
            this.track = track;
        }
    }

    // Only the UI thread uses this map. A view can disappear without sending a release.
    private static final Map<View, ToggleHold> toggleHolds = new WeakHashMap<>();

    private static final class ToggleHold implements Runnable {
        private final WeakReference<View> view;
        private final Playback expected;
        private final float startX;
        private final float startY;
        private final int slop;
        private boolean handled;
        private boolean releasing;

        ToggleHold(View view, Playback expected, MotionEvent down) {
            this.view = new WeakReference<>(view);
            this.expected = expected;
            startX = down.getX();
            startY = down.getY();
            slop = ViewConfiguration.get(view.getContext()).getScaledTouchSlop();
        }

        boolean moved(MotionEvent event) {
            float dx = event.getX() - startX;
            float dy = event.getY() - startY;
            return dx * dx + dy * dy > slop * slop;
        }

        @Override
        public void run() {
            View toggle = view.get();
            if (toggle == null || !toggle.isShown() || !toggle.isEnabled()) return;

            handled = openMusic(RedirectType.ON_LONG_CLICK, expected);
            if (handled) toggle.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
        }
    }

    private static volatile Playback playback = new Playback("", null);
    private static volatile boolean isVideoLaunched;

    /** Injection point. */
    public static void newPlayerResponse(@NonNull String videoId, @Nullable String playlistId, int playlistIndex) {
        if (!Settings.DISABLE_MUSIC_VIDEO_IN_ALBUM.get()) return;

        synchronized (albumTracks) {
            if (playlistId == null || !playlistId.startsWith(YOUTUBE_MUSIC_ALBUM_PREFIX)) {
                // The same music video can be played from an album and later from a non-album surface.
                if (albumTracks.remove(videoId) != null) {
                    Logger.printDebug(() -> "Album hint cleared by "
                            + (playlistId == null || playlistId.isEmpty() ? "unscoped" : "non-album")
                            + " player request for " + videoId);
                }
                return;
            }

            AlbumTrack track = albumTracks.get(videoId);
            if (track == null || !track.playlistId.equals(playlistId)
                    || (track.song == null && track.request.isExpired(System.currentTimeMillis()))) {
                // Album queues can report the same index for several videos. Resolve by the video's identity.
                albumTracks.put(videoId, new AlbumTrack(playlistId,
                        PlaylistRequest.fetchRequestIfNeeded(videoId, playlistId)));
                boolean late = playback.videoId.equals(videoId);
                Logger.printDebug(() -> "Album player request for " + videoId + (late ? " after load" : ""));
            }
        }
    }

    /** Injection point. */
    public static void newVideoLoaded(@NonNull String videoId) {
        if (!Settings.DISABLE_MUSIC_VIDEO_IN_ALBUM.get()) return;

        Playback current;
        AlbumTrack track;
        PlaylistRequest.Song song;
        synchronized (albumTracks) {
            track = albumTracks.get(videoId);
            if (playback.videoId.equals(videoId) && playback.track == track) return;

            current = new Playback(videoId, track);
            playback = current;
            if (track == null) {
                Logger.printDebug(() -> "Playback loaded without an album hint for " + videoId);
                return;
            }
            if (track.automaticRedirectLaunched) return;
            song = track.song;
        }

        if (song != null) {
            maybeRedirect(current, track, song);
        } else {
            track.request.whenResolved(resolved ->
                    Utils.runOnMainThreadNowOrLater(() -> onSongResolved(current, track, resolved)));
        }
    }

    private static void onSongResolved(Playback current, AlbumTrack track, @Nullable PlaylistRequest.Song song) {
        if (!Settings.DISABLE_MUSIC_VIDEO_IN_ALBUM.get()) return;

        String videoId = current.videoId;
        synchronized (albumTracks) {
            if (playback != current || albumTracks.get(videoId) != track
                    || !videoId.equals(VideoInformation.getVideoId())) {
                Logger.printDebug(() -> "Album lookup completed after playback changed for " + videoId);
                return;
            }
            if (song == null || song.getVideoId().isEmpty() || videoId.equals(song.getVideoId())) {
                Logger.printDebug(() -> "No distinct album song matched for " + videoId);
                return;
            }
            track.song = song;
        }

        LyricsManager.onAlbumSongResolved(videoId);
        Logger.printDebug(() -> "Official song found, videoId: " + videoId + ", songId: " + song.getVideoId());
        maybeRedirect(current, track, song);
    }

    private static void maybeRedirect(Playback current, AlbumTrack track, PlaylistRequest.Song song) {
        if (isActionEnabled(RedirectType.REDIRECT) && !current.manualSwitch
                && !AutoSongVersionPatch.shouldPlaySongVersions() && !downloadsOwnPlayback()) {
            openMusic(current, track, song, RedirectType.REDIRECT);
        }
    }

    /** Returns already-resolved album metadata without blocking on a request. */
    @Nullable
    public static PlaylistRequest.Song getSong(@NonNull String videoId) {
        if (!Settings.DISABLE_MUSIC_VIDEO_IN_ALBUM.get()) return null;

        synchronized (albumTracks) {
            AlbumTrack track = albumTracks.get(videoId);
            return track == null ? null : track.song;
        }
    }

    /** Injection point for the existing tap action. */
    public static boolean openMusic() {
        if (openMusic(RedirectType.ON_CLICK)) return true;

        onManualVideoSwitch();
        return false;
    }

    static void onManualVideoSwitch() {
        if (!Settings.DISABLE_MUSIC_VIDEO_IN_ALBUM.get()
                || Settings.DISABLE_MUSIC_VIDEO_IN_ALBUM_REDIRECT_TYPE.get() != RedirectType.REDIRECT) {
            return;
        }

        Playback current = playback;
        if (current.track != null && current.videoId.equals(VideoInformation.getVideoId())) {
            current.manualSwitch = true;
        }
    }

    private static boolean openMusic(RedirectType action) {
        return openMusic(action, playback);
    }

    private static boolean isActionEnabled(RedirectType action) {
        return Settings.DISABLE_MUSIC_VIDEO_IN_ALBUM.get()
                && Settings.DISABLE_MUSIC_VIDEO_IN_ALBUM_REDIRECT_TYPE.get() == action;
    }

    private static boolean openMusic(RedirectType action, Playback expected) {
        if (!isActionEnabled(action) || expected != playback
                || !expected.videoId.equals(VideoInformation.getVideoId()) || downloadsOwnPlayback()) {
            return false;
        }

        synchronized (albumTracks) {
            AlbumTrack track = expected.track;
            if (track == null || albumTracks.get(expected.videoId) != track || track.song == null) return false;

            openMusic(expected, track, track.song, action);
            return true;
        }
    }

    private static void openMusic(Playback current, AlbumTrack track, PlaylistRequest.Song song, RedirectType action) {
        VideoUtils.runOnMainThreadDelayed(() -> {
            if (!Settings.DISABLE_MUSIC_VIDEO_IN_ALBUM.get()
                    || Settings.DISABLE_MUSIC_VIDEO_IN_ALBUM_REDIRECT_TYPE.get() != action
                    || playback != current || !current.videoId.equals(VideoInformation.getVideoId())
                    || downloadsOwnPlayback()) {
                return;
            }

            boolean automatic = action == RedirectType.REDIRECT;
            if (automatic && AutoSongVersionPatch.shouldPlaySongVersions()) return;

            synchronized (albumTracks) {
                if (playback != current || albumTracks.get(current.videoId) != track) return;

                if (automatic) {
                    if (track.automaticRedirectLaunched || current.manualSwitch) return;
                    track.automaticRedirectLaunched = true;
                }
            }

            isVideoLaunched = true;
            VideoUtils.openInYouTubeMusic(song.getVideoId());
            VideoUtils.runOnMainThreadDelayed(() -> isVideoLaunched = false, 3000);
        }, 1500);
    }

    private static boolean downloadsOwnPlayback() {
        return PillAvailability.keepsNativeSwitch() || PillVideoSwitch.ownsPillTap();
    }

    /**
     * Injection point in the pill's custom touch path, which doesn't dispatch Android's long press.
     * The stock handler still receives ordinary touches and handles click, drag and cancellation.
     */
    public static boolean onNativeToggleTouch(View view, MotionEvent event) {
        int action = event.getActionMasked();
        ToggleHold hold = toggleHolds.get(view);
        if (action == MotionEvent.ACTION_DOWN) {
            if (hold != null) clearToggleHold(view, hold);

            Playback current = playback;
            if (isActionEnabled(RedirectType.ON_LONG_CLICK) && current.track != null
                    && current.videoId.equals(VideoInformation.getVideoId()) && view.isEnabled()) {
                ToggleHold pending = new ToggleHold(view, current, event);
                toggleHolds.put(view, pending);
                view.postDelayed(pending, ViewConfiguration.getLongPressTimeout());
            }
            return false;
        }
        if (hold == null) return false;

        if (action == MotionEvent.ACTION_UP && hold.handled) {
            // Let stock process release. Its click wrapper removes the hold; if no click is made,
            // discard it once the current dispatch returns.
            hold.releasing = true;
            view.post(() -> toggleHolds.remove(view, hold));
            return false;
        }
        if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
            clearToggleHold(view, hold);
            return false;
        }
        if (!hold.handled && (action == MotionEvent.ACTION_POINTER_DOWN || hold.moved(event))) {
            clearToggleHold(view, hold);
        }
        return hold.handled;
    }

    /** Injection point for the native gesture controller's click, not accessibility clicks. */
    public static boolean performNativeToggleClick(View view) {
        ToggleHold hold = toggleHolds.get(view);
        if (hold == null || !hold.releasing) return view.performClick();

        clearToggleHold(view, hold);
        return true;
    }

    private static void clearToggleHold(View view, ToggleHold hold) {
        toggleHolds.remove(view);
        view.removeCallbacks(hold);
    }

    /** Injection point for accessibility and builds that delegate touch to View. */
    public static void setAudioVideoSwitchToggleOnLongClickListener(View view) {
        if (isActionEnabled(RedirectType.ON_LONG_CLICK)) {
            view.setOnLongClickListener(v -> openMusic(RedirectType.ON_LONG_CLICK));
        }
    }

    /** Injection point. */
    public static boolean hideSnackBar() {
        return Settings.DISABLE_MUSIC_VIDEO_IN_ALBUM.get() && isVideoLaunched;
    }
}
