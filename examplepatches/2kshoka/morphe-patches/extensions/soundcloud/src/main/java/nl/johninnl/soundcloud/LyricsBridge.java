package nl.johninnl.soundcloud.lyrics;

import android.media.MediaMetadata;
import android.media.session.MediaSession;
import android.media.session.PlaybackState;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;

import java.lang.ref.WeakReference;
import java.util.WeakHashMap;

@SuppressWarnings("unused")
public final class LyricsBridge {

    private static final String TAG = "MorpheLyrics";

    private static final WeakHashMap<View, LyricsOverlayController> CONTROLLERS = new WeakHashMap<>();
    private static volatile WeakReference<Object> activeLocalPlayback = new WeakReference<>(null);
    private static volatile WeakReference<Object> activeExoPlayer = new WeakReference<>(null);
    private static volatile WeakReference<LyricsOverlayController> activePageController = new WeakReference<>(null);

    private static volatile long lastPositionMs;
    private static volatile long lastDurationMs;
    private static volatile long lastUpdateElapsedMs;
    private static volatile boolean isPlaying;

    private static volatile String metaTitle = "";
    private static volatile String metaArtist = "";
    private static volatile long metaDurationMs;

    private static float detailsDownX;
    private static float detailsDownY;
    private static boolean detailsDownInTriggerZone;

    private LyricsBridge() {}

    public static void onExoPlayerActive(Object baseExoPlayer) {
        if (baseExoPlayer != null) {
            activeExoPlayer = new WeakReference<>(baseExoPlayer);
        }
    }

    public static void onLocalProgress(Object localPlayback, long positionMs, long durationMs) {
        if (localPlayback != null) {
            activeLocalPlayback = new WeakReference<>(localPlayback);
        }
        lastPositionMs = Math.max(0L, positionMs);
        if (durationMs > 0L) lastDurationMs = durationMs;
        lastUpdateElapsedMs = android.os.SystemClock.elapsedRealtime();
    }

    public static void onPlatformSetMetadata(MediaSession session, MediaMetadata metadata) {
        if (session != null) {
            session.setMetadata(metadata);
        }
        if (metadata != null) {
            String title = metadata.getString(MediaMetadata.METADATA_KEY_TITLE);
            if (title == null || title.trim().isEmpty()) {
                title = metadata.getString(MediaMetadata.METADATA_KEY_DISPLAY_TITLE);
            }
            String artist = metadata.getString(MediaMetadata.METADATA_KEY_ARTIST);
            if (artist == null || artist.trim().isEmpty()) {
                artist = metadata.getString(MediaMetadata.METADATA_KEY_DISPLAY_SUBTITLE);
            }
            long dur = metadata.getLong(MediaMetadata.METADATA_KEY_DURATION);
            if (title != null && !title.trim().isEmpty()) {
                metaTitle = title.trim();
                metaArtist = artist != null ? artist.trim() : "";
                if (dur > 0L) {
                    metaDurationMs = dur;
                    lastDurationMs = dur;
                }
            }
        }
    }

    public static void onPlatformSetPlaybackState(MediaSession session, PlaybackState state) {
        if (session != null) {
            session.setPlaybackState(state);
        }
        if (state != null) {
            isPlaying = state.getState() == PlaybackState.STATE_PLAYING;
            long pos = state.getPosition();
            if (pos >= 0L) {
                lastPositionMs = pos;
                lastUpdateElapsedMs = android.os.SystemClock.elapsedRealtime();
            }
        }
    }

    public static long getCurrentPositionMs() {
        long base = lastPositionMs;
        if (isPlaying && lastUpdateElapsedMs > 0L) {
            long delta = android.os.SystemClock.elapsedRealtime() - lastUpdateElapsedMs;
            if (delta > 0L && delta < 1500L) {
                base += delta;
            }
        }
        return base;
    }

    public static long getLastDurationMs() {
        return lastDurationMs > 0L ? lastDurationMs : metaDurationMs;
    }

    public static void seekTo(long positionMs) {
        long clamped = Math.max(0L, positionMs);
        lastPositionMs = clamped;
        lastUpdateElapsedMs = android.os.SystemClock.elapsedRealtime();
        try {
            Object local = activeLocalPlayback.get();
            if (local != null) {
                invokeLocalSeek(local, clamped);
                return;
            }
            Object exo = activeExoPlayer.get();
            if (exo != null) {
                invokeExoSeek(exo, clamped);
            }
        } catch (Throwable t) {
            Log.e(TAG, "seekTo error", t);
        }
    }

    public static void markActiveController(LyricsOverlayController ctrl) {
        if (ctrl != null) {
            activePageController = new WeakReference<>(ctrl);
        }
    }

    public static void onBindPlayerPage(View pageView, Object playerTrackState) {
        if (pageView == null) return;
        try {
            LyricsOverlayController ctrl = CONTROLLERS.get(pageView);
            if (ctrl == null) {
                ctrl = new LyricsOverlayController(pageView);
                CONTROLLERS.put(pageView, ctrl);
            }

            Object trackItem = extractTrackItem(playerTrackState);
            boolean isCurrent = extractIsCurrentTrack(playerTrackState);
            if (trackItem != null) {
                String title = extractTrackTitle(trackItem);
                String artist = extractTrackArtist(trackItem);
                long dur = extractTrackDuration(trackItem);
                String urn = extractTrackUrn(trackItem);
                ctrl.bindTrack(new LyricsModels.TrackInfo(urn, title, artist, dur));
            } else if (isCurrent && !metaTitle.isEmpty()) {
                ctrl.bindTrack(new LyricsModels.TrackInfo("", metaTitle, metaArtist, metaDurationMs));
            }

            if (isCurrent || ctrl.isOpenAndVisible()) {
                activePageController = new WeakReference<>(ctrl);
            }
        } catch (Throwable t) {
            Log.e(TAG, "onBindPlayerPage error", t);
        }
    }

    public static void onPageSelected(View pageView) {
        if (pageView == null) return;
        try {
            LyricsOverlayController prev = activePageController.get();
            LyricsOverlayController next = CONTROLLERS.get(pageView);
            if (prev != null && prev != next) {
                prev.onPageDeselected();
            }
            if (next != null) {
                activePageController = new WeakReference<>(next);
                next.onPageSelected();
            }
        } catch (Throwable t) {
            Log.e(TAG, "onPageSelected error", t);
        }
    }

    public static void onPageDeselected(View pageView) {
        if (pageView == null) return;
        try {
            LyricsOverlayController ctrl = CONTROLLERS.get(pageView);
            if (ctrl != null) {
                ctrl.onPageDeselected();
            }
        } catch (Throwable t) {
            Log.e(TAG, "onPageDeselected error", t);
        }
    }

    public static void onPlayerSlide(View pageView, float slideOffset) {
        if (pageView == null) return;
        try {
            LyricsOverlayController ctrl = CONTROLLERS.get(pageView);
            if (ctrl != null) {
                ctrl.onPlayerSlide(slideOffset);
                if (slideOffset >= 0.95f && ctrl.isOpenAndVisible()) {
                    activePageController = new WeakReference<>(ctrl);
                }
            }
        } catch (Throwable t) {
            Log.e(TAG, "onPlayerSlide error", t);
        }
    }

    public static boolean shouldBlockPlayerCollapse() {
        LyricsOverlayController ctrl = activePageController.get();
        if (ctrl != null && ctrl.isOpenAndVisible()) return true;
        for (LyricsOverlayController c : CONTROLLERS.values()) {
            if (c != null && c.isOpenAndVisible()) {
                activePageController = new WeakReference<>(c);
                return true;
            }
        }
        return false;
    }

    public static boolean shouldBlockDetailsScroll(View detailsScrollView, MotionEvent ev) {
        if (shouldBlockPlayerCollapse()) {
            return true;
        }
        if (detailsScrollView == null || ev == null) return false;
        switch (ev.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                detailsDownX = ev.getX();
                detailsDownY = ev.getY();
                detailsDownInTriggerZone = detailsScrollView.getScrollY() == 0
                        && detailsDownY < detailsScrollView.getHeight() * 0.78f;
                return false;
            case MotionEvent.ACTION_MOVE:
                if (!detailsDownInTriggerZone) return false;
                float dx = ev.getX() - detailsDownX;
                float dy = ev.getY() - detailsDownY;
                int slop = ViewConfiguration.get(detailsScrollView.getContext()).getScaledTouchSlop();
                return -dy > slop && Math.abs(dy) > Math.abs(dx) * 1.15f;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                detailsDownInTriggerZone = false;
                return false;
            default:
                return false;
        }
    }

    // ---------------------------------------------------------------- Patch-Filled Stubs

    public static void invokeLocalSeek(Object localPlayback, long positionMs) {
        if (positionMs == Long.MIN_VALUE && localPlayback != null) localPlayback.hashCode();
    }

    public static void invokeExoSeek(Object baseExoPlayer, long positionMs) {
        if (positionMs == Long.MIN_VALUE && baseExoPlayer != null) baseExoPlayer.hashCode();
    }

    public static Object extractTrackItem(Object playerTrackState) {
        return playerTrackState == null ? null : new Object();
    }

    public static boolean extractIsCurrentTrack(Object playerTrackState) {
        return System.nanoTime() == 0L && playerTrackState != null;
    }

    public static String extractTrackTitle(Object trackItem) {
        return trackItem == null ? null : "";
    }

    public static String extractTrackArtist(Object trackItem) {
        return trackItem == null ? null : "";
    }

    public static long extractTrackDuration(Object trackItem) {
        return trackItem == null ? -1L : 0L;
    }

    public static String extractTrackUrn(Object trackItem) {
        return trackItem == null ? null : "";
    }
}
