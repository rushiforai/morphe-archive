package dev.ytmruskippper.skipper;

import android.media.MediaMetadata;
import android.media.session.MediaController;
import android.media.session.MediaSession;
import android.media.session.PlaybackState;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.widget.Toast;

import org.json.JSONException;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * Decides whether the current track is skipped, and feeds artist countries to {@link ArtistFlags}.
 * <p>
 * A track is evaluated once two callbacks agree on it: the notification track (title and artists)
 * and the player response (the video ID that is actually loaded). Title and list rules decide
 * immediately. The country rule looks the artists up on a background thread, and its results only
 * count within the lookup window that starts with the track. A skip waits for the skip delay, then
 * sends Next through the media session once it shows this track playing.
 * <p>
 * A skipped track that the user goes back to on purpose plays, see {@link BackTracker}.
 * <p>
 * All state is confined to the main thread, except for the cache and MusicBrainz, which belong to
 * the lookup thread. The app calls in from other threads.
 */
public final class TrackSkipper {
    private static final String TAG = "YtmRuSkipper";
    private static final long SKIP_RETRY_MS = 200;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ExecutorService LOOKUPS = Executors.newSingleThreadExecutor();
    private static final MusicBrainz MUSIC_BRAINZ = new MusicBrainz();
    private static final ArtistCache CACHE = new ArtistCache();
    private static final long CONFIRM_LIMIT_MS = 15_000;
    private static final long PREFILL_LIMIT_MS = 8_000;
    /** Artists with a pending confirmation. Used on the lookup thread. */
    private static final Set<String> CONFIRMING = new HashSet<>();
    private static final Runnable TRY_SKIP = TrackSkipper::trySkip;

    private static MediaSession session;
    /** Video ID from the latest player response. */
    private static String loadedVideoId;
    /** Latest notification track. Evaluated once its video ID matches {@link #loadedVideoId}. */
    private static NotificationTrack current;

    /**
     * Identifies the evaluation of {@link #current}. Results of a lookup started for an older
     * evaluation are ignored. Null when the track has not been evaluated yet.
     */
    private static Object evaluationToken;
    private static Future<?> lookup;
    /** Country results after this time no longer skip the track. */
    private static long lookupDeadline;

    /** Why the track is skipped, or null when it is kept. */
    private static String skipReason;
    private static long skipAt;
    private static boolean sentNext;

    private static final BackTracker BACK_TRACKER = new BackTracker();
    private static MediaMetadata sessionMetadata;
    /** Duration of {@link #current}, or 0 if unknown. */
    private static long currentDuration;

    private TrackSkipper() {}

    // region Callbacks from the app hooks.

    public static void onPlayerResponse(String videoId) {
        onMain(() -> {
            if (!Objects.equals(loadedVideoId, videoId)) {
                loadedVideoId = videoId;
                cancelEvaluation();
            }
            evaluateIfReady();
        });
    }

    public static void onNotificationTrack(Object model, CharSequence title, CharSequence credit) {
        final NotificationTrack track;
        try {
            track = NotificationTrack.read(model, title, credit);
        } catch (ReflectiveOperationException | RuntimeException error) {
            Log.w(TAG, "Could not read notification track", error);
            return;
        }
        if (track.videoId == null || track.videoId.isEmpty() || track.title.trim().isEmpty()) return;

        onMain(() -> {
            // The notification updates several times per track, so only a change starts over.
            boolean newTrack = current == null || !track.videoId.equals(current.videoId);
            boolean newMetadata = newTrack || !track.title.equals(current.title)
                    || !track.artistNames().equals(current.artistNames());
            if (newMetadata) {
                current = track;
                cancelEvaluation();
            }
            if (newTrack) {
                sentNext = false;
                trackGoingBack();
                lookupDeadline = SystemClock.elapsedRealtime() + SkipperSettings.lookupWindowMs();
            }
            evaluateIfReady();
        });
    }

    public static void onSessionMetadata(MediaSession newSession, MediaMetadata metadata) {
        onMain(() -> {
            session = newSession;
            sessionMetadata = metadata;
            if (durationOf(current) > 0) currentDuration = durationOf(current);
            if (metadata == null) {
                // Playback stopped.
                current = null;
                loadedVideoId = null;
                cancelEvaluation();
                ArtistFlags.onTrack(null);
                return;
            }
            evaluateIfReady();
        });
    }

    /** Applies changed settings to the current track, with a fresh lookup window. */
    static void onSettingsChanged() {
        onMain(() -> {
            cancelEvaluation();
            if (current != null) lookupDeadline = SystemClock.elapsedRealtime() + SkipperSettings.lookupWindowMs();
            ArtistFlags.render();
            evaluateIfReady();
        });
    }

    // endregion

    private static void evaluateIfReady() {
        boolean confirmed = current != null && current.videoId.equals(loadedVideoId);
        ArtistFlags.onTrack(confirmed ? current : null);
        if (!confirmed || sentNext) return;
        if (skipReason != null) {
            trySkip();
            return;
        }
        if (evaluationToken != null || lookupExpired()) return;

        NotificationTrack track = current;
        List<String> artists = track.artistNames();
        Object token = new Object();
        evaluationToken = token;

        boolean allowed = SkipperSettings.backsToAllow() > 0 && BACK_TRACKER.isAllowed(track.videoId);
        SkipRules.Decision decision = SkipperSettings.skipEnabled() && !allowed
                ? SkipRules.evaluate(track.title, artists) : SkipRules.Decision.KEEP;
        if (decision == SkipRules.Decision.RUSSIAN_TITLE) requestSkip("Russian title");
        if (decision == SkipRules.Decision.BLOCKED_ARTIST) requestSkip("always-skip list");

        // Flags need the countries even when a rule already decided.
        boolean showFlags = SkipperSettings.flagsEnabled();
        boolean skipByCountry = decision == SkipRules.Decision.LOOK_UP_ARTISTS;
        if (!sentNext && !artists.isEmpty() && (showFlags || skipByCountry)) {
            Set<String> blockedCountries = skipByCountry ? SkipperSettings.blockedCountries() : Collections.<String>emptySet();
            long deadline = lookupDeadline;
            lookup = LOOKUPS.submit(() ->
                    lookUpArtists(track, artists, token, deadline, showFlags, blockedCountries));
        }
    }

    /**
     * Runs on the lookup thread. Uses the cached artists first, since a blocked one among them
     * saves the requests for the others. Stops at the first blocked artist.
     */
    private static void lookUpArtists(NotificationTrack track, List<String> artists, Object token,
                                      long deadline, boolean showFlags, Set<String> blockedCountries) {
        List<String> missing = new ArrayList<>();
        for (String artist : artists) {
            ArtistCache.Entry entry = CACHE.read(artist);
            if (entry == null) {
                missing.add(artist);
                continue;
            }
            Statistics.count(Statistics.CACHE_HITS);
            Log.d(TAG, "Artist cache hit" + (entry.needsConfirmation ? ", confirming" : ""));
            if (entry.needsConfirmation) confirm(track, artist, token, showFlags, blockedCountries);
            if (publish(track, artist, token, entry.origin, showFlags, blockedCountries)) return;
        }
        if (showFlags) {
            for (String artist : missing) publishIcon(track, artist, token, StatusIcon.LOOKING_UP);
        }

        for (String artist : missing) {
            try {
                if (Thread.currentThread().isInterrupted()) return;
                ArtistOrigin origin = MUSIC_BRAINZ.lookUp(artist, deadline);
                CACHE.write(artist, origin);
                if (publish(track, artist, token, origin, showFlags, blockedCountries)) {
                    if (showFlags) clearPendingIcons(track, token);
                    return;
                }
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
                return;
            } catch (IOException | JSONException error) {
                if (Thread.currentThread().isInterrupted()) return;
                Log.d(TAG, "MusicBrainz lookup unavailable", error);
                if (showFlags) publishIcon(track, artist, token, StatusIcon.FAILED);
            }
        }
    }

    /**
     * Asks MusicBrainz again about a cached artist. This is a task of its own because the cached
     * country may skip the track right away, which cancels the track's lookup.
     */
    private static void confirm(NotificationTrack track, String artist, Object token,
                                boolean showFlags, Set<String> blockedCountries) {
        if (!CONFIRMING.add(artist)) return;
        LOOKUPS.execute(() -> {
            try {
                ArtistOrigin origin = MUSIC_BRAINZ.lookUp(artist, SystemClock.elapsedRealtime() + CONFIRM_LIMIT_MS);
                CACHE.write(artist, origin);
                publish(track, artist, token, origin, showFlags, blockedCountries);
            } catch (InterruptedException | IOException | JSONException error) {
                // The cached result stays in use, and the next read tries again.
                Log.d(TAG, "Could not confirm a cached artist", error);
            } finally {
                CONFIRMING.remove(artist);
            }
        });
    }

    static CacheStatistics cacheStatistics() {
        return CACHE.statistics();
    }

    static void clearCache() {
        CACHE.clear();
    }

    /** Returns the artists that are not cached, or whose country has to be confirmed. Keeps the others from expiring. */
    static Set<String> artistsToLookUp(Set<String> artists) throws InterruptedException, ExecutionException {
        return LOOKUPS.submit(() -> {
            Set<String> missing = new HashSet<>();
            for (String artist : artists) {
                ArtistCache.Entry entry = CACHE.read(artist);
                if (entry == null || (entry.needsConfirmation && entry.origin.hasCountry())) missing.add(artist);
            }
            return missing;
        }).get();
    }

    /** Looks an artist up that is not playing. Tries once, so a playing track does not have to wait long. */
    static void cacheArtist(String artist) throws InterruptedException, ExecutionException {
        LOOKUPS.submit(() -> {
            CACHE.write(artist, MUSIC_BRAINZ.lookUp(artist, SystemClock.elapsedRealtime() + PREFILL_LIMIT_MS, 1));
            return null;
        }).get();
    }

    /** Applies an artist's origin to the track if it still plays. Returns whether the artist is blocked. */
    private static boolean publish(NotificationTrack track, String artist, Object token, ArtistOrigin origin,
                                   boolean showFlags, Set<String> blockedCountries) {
        boolean blocked = SkipRules.isBlockedCountry(origin.country, blockedCountries);
        if (showFlags || blocked) {
            MAIN.post(() -> {
                if (!isCurrent(track, token)) return;
                if (showFlags) ArtistFlags.onOrigin(track, artist, origin);
                if (blocked && !lookupExpired()) requestSkip(artist + " is from " + origin.country);
            });
        }
        return blocked;
    }

    private static void publishIcon(NotificationTrack track, String artist, Object token, StatusIcon icon) {
        MAIN.post(() -> {
            if (isCurrent(track, token)) ArtistFlags.showIcon(track, artist, icon);
        });
    }

    /** The remaining artists are not looked up once the track is going to be skipped. */
    private static void clearPendingIcons(NotificationTrack track, Object token) {
        MAIN.post(() -> {
            if (isCurrent(track, token)) ArtistFlags.clearPending();
        });
    }

    private static boolean isCurrent(NotificationTrack track, Object token) {
        return evaluationToken == token && current == track && track.videoId.equals(loadedVideoId);
    }

    private static void requestSkip(String reason) {
        skipReason = reason;
        skipAt = SystemClock.elapsedRealtime() + SkipperSettings.skipDelayMs();
        trySkip();
    }

    /**
     * Sends Next once the skip delay has passed and the media session shows this track playing.
     * Until then it retries, for example while playback is paused or the session lags behind.
     */
    private static void trySkip() {
        MAIN.removeCallbacks(TRY_SKIP);
        if (!SkipperSettings.skipEnabled() || sentNext || skipReason == null
                || current == null || !current.videoId.equals(loadedVideoId)) return;

        long wait = skipAt - SystemClock.elapsedRealtime();
        if (wait > 0) {
            MAIN.postDelayed(TRY_SKIP, wait);
            return;
        }
        try {
            MediaController controller = session != null && session.isActive() ? session.getController() : null;
            if (controller != null && isPlayingCurrentTrack(controller)) {
                sentNext = true;
                controller.getTransportControls().skipToNext();
                Log.i(TAG, "Sent Next for " + current.videoId + " (" + skipReason + ")");
                BACK_TRACKER.onSkipped();
                showToast("Skipped " + current.title + whySkipped());
                return;
            }
            MAIN.postDelayed(TRY_SKIP, SKIP_RETRY_MS);
        } catch (RuntimeException error) {
            Log.w(TAG, "Could not invoke the media session's Next action", error);
        }
    }

    private static boolean isPlayingCurrentTrack(MediaController controller) {
        PlaybackState playback = controller.getPlaybackState();
        MediaMetadata metadata = controller.getMetadata();
        return playback != null
                && playback.getState() == PlaybackState.STATE_PLAYING
                && (playback.getActions() & PlaybackState.ACTION_SKIP_TO_NEXT) != 0
                && metadata != null
                && current.title.equals(metadata.getString(MediaMetadata.METADATA_KEY_TITLE));
    }

    /** Tells {@link BackTracker} about the new current track. */
    private static void trackGoingBack() {
        long previousDuration = currentDuration;
        currentDuration = durationOf(current);
        boolean wasAllowed = BACK_TRACKER.isAllowed(current.videoId);
        BACK_TRACKER.onTrack(current.videoId, SystemClock.elapsedRealtime(), previousDuration,
                SkipperSettings.skipEnabled() ? SkipperSettings.backsToAllow() : 0);
        if (!wasAllowed && BACK_TRACKER.isAllowed(current.videoId)) {
            Log.i(TAG, "Keeping " + current.videoId + ", the user went back to it");
            showToast("Playing " + current.title + ", since you went back to it");
        }
    }

    /** The reason, or how to make the track play once the user went back to it. Toasts only fit two lines. */
    private static String whySkipped() {
        int timesBack = BACK_TRACKER.timesBack(current.videoId, SystemClock.elapsedRealtime());
        int left = SkipperSettings.backsToAllow() - timesBack;
        if (timesBack == 0 || left <= 0) return " (" + skipReason + ")";
        return left == 1 ? ". Go back once more to play it" : ". Go back " + left + " more times to play it";
    }

    /** The session describes the track by its title only. Returns 0 if it describes another one. */
    private static long durationOf(NotificationTrack track) {
        if (track == null || sessionMetadata == null
                || !track.title.equals(sessionMetadata.getString(MediaMetadata.METADATA_KEY_TITLE))) return 0;
        return sessionMetadata.getLong(MediaMetadata.METADATA_KEY_DURATION);
    }

    private static void showToast(String text) {
        if (!SkipperSettings.toastEnabled() || SkipperSettings.context() == null) return;
        try {
            Toast.makeText(SkipperSettings.context(), text, Toast.LENGTH_SHORT).show();
        } catch (RuntimeException error) {
            Log.w(TAG, "Could not show the skip toast", error);
        }
    }

    private static boolean lookupExpired() {
        return SystemClock.elapsedRealtime() >= lookupDeadline;
    }

    private static void cancelEvaluation() {
        if (lookup != null) lookup.cancel(true);
        lookup = null;
        MAIN.removeCallbacks(TRY_SKIP);
        evaluationToken = null;
        skipReason = null;
    }

    private static void onMain(Runnable callback) {
        if (Looper.myLooper() == Looper.getMainLooper()) callback.run();
        else MAIN.post(callback);
    }
}
