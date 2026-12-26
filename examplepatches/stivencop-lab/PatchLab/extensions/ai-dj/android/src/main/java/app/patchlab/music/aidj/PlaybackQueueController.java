package app.patchlab.music.aidj;

import android.app.ActivityManager;
import android.content.Context;
import android.content.Intent;
import android.media.MediaDescription;
import android.media.session.MediaController;
import android.media.session.MediaSession;
import android.net.Uri;
import android.media.session.PlaybackState;
import android.util.Log;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Manages the continuous AI DJ session track block and performs background-safe playback control
 * via YouTube Music's live in-process MediaSession (MediaController.TransportControls).
 *
 * Verified on YouTube Music 9.47.53 (MusicMediaSessionCallback / Lhej):
 * - pause(), play(), skipToNext(), skipToQueueItem(id), and playFromUri(uri, extras) are all
 *   supported in-process without opening MusicActivity on every song.
 * - Tracks are ONLY marked played/active after the player confirms playback via onMetadataChanged.
 * - If an advance attempt fails, remaining UP_NEXT tracks are preserved intact.
 */
public final class PlaybackQueueController {
    private static final String TAG = "PatchLabAiDjQueue";

    public enum TrackStatus {
        PLAYED,
        PLAYING,
        PENDING_CONFIRMATION,
        UP_NEXT,
        FAILED
    }

    public static final class SessionTrack {
        public final long uid;
        public final String videoId;
        public final long queueId;
        public final String title;
        public final String artist;
        public final String source;
        public final boolean isDiscovery;
        public final TrackStatus status;

        public SessionTrack(
                long uid,
                String videoId,
                long queueId,
                String title,
                String artist,
                String source,
                boolean isDiscovery,
                TrackStatus status
        ) {
            this.uid = uid;
            this.videoId = videoId == null ? "" : videoId;
            this.queueId = queueId;
            this.title = title == null ? "" : title;
            this.artist = artist == null ? "" : artist;
            this.source = source == null ? "dj" : source;
            this.isDiscovery = isDiscovery;
            this.status = status == null ? TrackStatus.UP_NEXT : status;
        }

        public SessionTrack withStatus(TrackStatus nextStatus) {
            return new SessionTrack(uid, videoId, queueId, title, artist, source, isDiscovery, nextStatus);
        }

        public String dedupKey() {
            if (MusicCandidateRetrieval.isValidVideoId(videoId)) {
                return "vid:" + videoId;
            }
            if (queueId >= 0) {
                return "qid:" + queueId + "|" + title.toLowerCase(Locale.ROOT).trim();
            }
            return "ta:" + title.toLowerCase(Locale.ROOT).trim() + "|" + artist.toLowerCase(Locale.ROOT).trim();
        }

        public boolean matchesPlayerTrack(DjContextEngine.TrackInfo info) {
            if (info == null) return false;
            if (MusicCandidateRetrieval.isValidVideoId(videoId)
                    && MusicCandidateRetrieval.isValidVideoId(info.mediaId)) return videoId.equals(info.mediaId);
            if (queueId >= 0 && queueId == info.queueId && title.equalsIgnoreCase(info.title)) return true;
            return info.matchesTrack(videoId, title, artist);
        }

        public MusicCandidateRetrieval.CandidateTrack toCandidateTrack() {
            return new MusicCandidateRetrieval.CandidateTrack("", videoId, title, artist, source, isDiscovery);
        }
    }

    public static final class AdvanceResult {
        public final boolean dispatched;
        public final SessionTrack track;
        public final String methodUsed;
        public final String errorReason;

        public AdvanceResult(boolean dispatched, SessionTrack track, String methodUsed, String errorReason) {
            this.dispatched = dispatched;
            this.track = track;
            this.methodUsed = methodUsed == null ? "" : methodUsed;
            this.errorReason = errorReason == null ? "" : errorReason;
        }
    }

    private final AtomicLong uidGen = new AtomicLong(1L);
    private final List<SessionTrack> sessionTracks = new ArrayList<>();
    private final Set<String> seenKeys = new HashSet<>();

    private WeakReference<MediaSession> sessionRef = new WeakReference<>(null);
    private volatile MediaController mediaController;

    private SessionTrack pendingAdvanceTrack = null;
    private long pendingAdvanceRequestedAtMs = 0L;

    public synchronized void bindMediaSession(Context ctx, MediaSession session) {
        if (session == null || ctx == null) return;
        MediaSession current = sessionRef.get();
        if (current == session && mediaController != null) return;
        try {
            MediaSession.Token token = session.getSessionToken();
            if (token != null) {
                sessionRef = new WeakReference<>(session);
                mediaController = new MediaController(ctx.getApplicationContext(), token);
                Log.i(TAG, "Bound live YouTube Music MediaSession controller");
            }
        } catch (Throwable t) {
            Log.w(TAG, "Failed to bind MediaSession: " + t.getClass().getSimpleName());
        }
    }

    public boolean hasMediaController() {
        return mediaController != null;
    }

    public List<DjContextEngine.TrackInfo> readLiveMediaSessionQueue() {
        MediaController mc = mediaController;
        if (mc == null) return Collections.emptyList();
        try {
            List<MediaSession.QueueItem> raw = mc.getQueue();
            if (raw == null || raw.isEmpty()) return Collections.emptyList();
            List<DjContextEngine.TrackInfo> out = new ArrayList<>();
            for (MediaSession.QueueItem qi : raw) {
                if (qi == null) continue;
                MediaDescription d = qi.getDescription();
                if (d == null) continue;
                String t = DjSecurity.sanitizeMetadata(d.getTitle() != null ? d.getTitle().toString() : "", 120);
                String a = DjSecurity.sanitizeMetadata(d.getSubtitle() != null ? d.getSubtitle().toString() : "", 100);
                String id = DjSecurity.sanitizeMetadata(d.getMediaId(), 64);
                if (!t.isEmpty()) {
                    out.add(new DjContextEngine.TrackInfo(id, t, a, "", 0L, qi.getQueueId()));
                }
            }
            return out;
        } catch (Throwable ignored) {
            return Collections.emptyList();
        }
    }

    /**
     * Initializes a new DJ session track list cleanly from an optional active track + verified tracks.
     */
    public synchronized void startSessionBlock(
            DjContextEngine.TrackInfo activeTrack,
            List<SessionTrack> upcomingTracks
    ) {
        sessionTracks.clear();
        seenKeys.clear();
        pendingAdvanceTrack = null;
        pendingAdvanceRequestedAtMs = 0L;

        if (activeTrack != null && activeTrack.isValid()) {
            SessionTrack cur = new SessionTrack(
                    uidGen.getAndIncrement(),
                    activeTrack.mediaId,
                    activeTrack.queueId,
                    activeTrack.title,
                    activeTrack.artist,
                    "current",
                    false,
                    TrackStatus.PLAYING
            );
            sessionTracks.add(cur);
            seenKeys.add(cur.dedupKey());
            seenKeys.add(titleArtistKey(cur.title, cur.artist));
        }

        appendSessionTracksLocked(upcomingTracks);
    }

    /**
     * Appends newly verified tracks to the active session without duplicating existing tracks.
     */
    public synchronized int appendSessionTracks(List<SessionTrack> moreTracks) {
        return appendSessionTracksLocked(moreTracks);
    }

    public synchronized int appendCandidates(List<MusicCandidateRetrieval.CandidateTrack> validated) {
        if (validated == null || validated.isEmpty()) return 0;
        List<SessionTrack> converted = new ArrayList<>();
        for (MusicCandidateRetrieval.CandidateTrack c : validated) {
            if (c == null || !MusicCandidateRetrieval.isValidVideoId(c.videoId) || c.title == null || c.title.isEmpty()) {
                continue;
            }
            converted.add(new SessionTrack(
                    uidGen.getAndIncrement(),
                    c.videoId,
                    -1L,
                    c.title,
                    c.artist,
                    c.source,
                    c.isDiscovery,
                    TrackStatus.UP_NEXT
            ));
        }
        return appendSessionTracksLocked(converted);
    }

    public synchronized int appendPlayerQueueTracks(List<DjContextEngine.TrackInfo> playerTracks) {
        if (playerTracks == null || playerTracks.isEmpty()) return 0;
        List<SessionTrack> converted = new ArrayList<>();
        for (DjContextEngine.TrackInfo t : playerTracks) {
            if (t == null || !t.isValid()) continue;
            converted.add(new SessionTrack(
                    uidGen.getAndIncrement(),
                    t.mediaId,
                    t.queueId,
                    t.title,
                    t.artist,
                    "player_queue",
                    false,
                    TrackStatus.UP_NEXT
            ));
        }
        return appendSessionTracksLocked(converted);
    }

    private int appendSessionTracksLocked(List<SessionTrack> incoming) {
        if (incoming == null || incoming.isEmpty()) return 0;
        int added = 0;
        for (SessionTrack t : incoming) {
            if (t == null || t.title.isEmpty()) continue;
            String dk = t.dedupKey();
            String tak = titleArtistKey(t.title, t.artist);
            if (seenKeys.contains(dk) || (!tak.isEmpty() && seenKeys.contains(tak))) {
                continue;
            }
            SessionTrack normalized = new SessionTrack(
                    t.uid > 0 ? t.uid : uidGen.getAndIncrement(),
                    t.videoId,
                    t.queueId,
                    t.title,
                    t.artist,
                    t.source,
                    t.isDiscovery,
                    TrackStatus.UP_NEXT
            );
            sessionTracks.add(normalized);
            seenKeys.add(dk);
            if (!tak.isEmpty()) seenKeys.add(tak);
            added++;
        }
        return added;
    }

    /**
     * Backward-compatible replan entrypoint: preserves PLAYING/PLAYED history and replaces only UP_NEXT items.
     */
    public synchronized int replacePlannedBlock(List<SessionTrack> tracks) {
        if (tracks == null || tracks.isEmpty()) return 0;
        List<SessionTrack> replacement = new ArrayList<>(tracks);
        replacement.removeIf(track -> isAlreadyPlanned(track, true));
        if (replacement.isEmpty()) return 0;
        List<SessionTrack> kept = new ArrayList<>();
        seenKeys.clear();
        for (SessionTrack t : sessionTracks) {
            if (t.status == TrackStatus.PLAYED || t.status == TrackStatus.PLAYING || t.status == TrackStatus.PENDING_CONFIRMATION) {
                kept.add(t);
                seenKeys.add(t.dedupKey());
                String tak = titleArtistKey(t.title, t.artist);
                if (!tak.isEmpty()) seenKeys.add(tak);
            }
        }
        sessionTracks.clear();
        sessionTracks.addAll(kept);
        return appendSessionTracksLocked(replacement);
    }

    synchronized boolean isAlreadyPlanned(SessionTrack candidate, boolean replacing) {
        String key = candidate.dedupKey();
        String recording = titleArtistKey(candidate.title, candidate.artist);
        if (!replacing) return seenKeys.contains(key) || seenKeys.contains(recording);
        for (SessionTrack track : sessionTracks) {
            if (track.status == TrackStatus.UP_NEXT || track.status == TrackStatus.FAILED) continue;
            if (key.equals(track.dedupKey()) || recording.equals(titleArtistKey(track.title, track.artist))) {
                return true;
            }
        }
        return false;
    }

    public synchronized void clear() {
        sessionTracks.clear();
        seenKeys.clear();
        pendingAdvanceTrack = null;
        pendingAdvanceRequestedAtMs = 0L;
    }

    public synchronized int size() {
        return getRemainingUpNextCount();
    }

    public synchronized int totalSize() {
        return sessionTracks.size();
    }

    public synchronized int getRemainingUpNextCount() {
        int c = 0;
        for (SessionTrack t : sessionTracks) {
            if (t.status == TrackStatus.UP_NEXT || t.status == TrackStatus.PENDING_CONFIRMATION) {
                c++;
            }
        }
        return c;
    }

    public synchronized SessionTrack getActiveTrack() {
        for (SessionTrack t : sessionTracks) {
            if (t.status == TrackStatus.PLAYING) return t;
        }
        return null;
    }

    public synchronized SessionTrack getPendingTrack() {
        return pendingAdvanceTrack;
    }

    public synchronized long getPendingAdvanceRequestedAtMs() {
        return pendingAdvanceRequestedAtMs;
    }

    public synchronized SessionTrack peekNextSessionTrack() {
        for (SessionTrack t : sessionTracks) {
            if (t.status == TrackStatus.PENDING_CONFIRMATION) return t;
        }
        for (SessionTrack t : sessionTracks) {
            if (t.status == TrackStatus.UP_NEXT) return t;
        }
        return null;
    }

    public synchronized MusicCandidateRetrieval.CandidateTrack peekNext() {
        SessionTrack next = peekNextSessionTrack();
        return next != null ? next.toCandidateTrack() : null;
    }

    public synchronized List<SessionTrack> getSessionTracksSnapshot() {
        return Collections.unmodifiableList(new ArrayList<>(sessionTracks));
    }

    /**
     * Backward-compatible candidate snapshot of UP_NEXT items.
     */
    public synchronized List<MusicCandidateRetrieval.CandidateTrack> snapshot() {
        List<MusicCandidateRetrieval.CandidateTrack> out = new ArrayList<>();
        for (SessionTrack t : sessionTracks) {
            if (t.status == TrackStatus.UP_NEXT || t.status == TrackStatus.PENDING_CONFIRMATION) {
                out.add(t.toCandidateTrack());
            }
        }
        return out;
    }

    /**
     * Requests playback of the next UP_NEXT track WITHOUT removing it from the list yet.
     * The track stays in PENDING_CONFIRMATION until the player confirms it via confirmPlayerTrackStarted().
     */
    public synchronized AdvanceResult requestAdvanceToNextTrack(Context ctx, boolean allowForegroundFallback) {
        if (!DjSettings.isAllowQueueAutomation()) {
            return new AdvanceResult(false, null, "blocked", DjI18n.t("Automatización de cola desactivada en Ajustes", "Queue automation disabled in Settings"));
        }
        if (pendingAdvanceTrack != null) {
            return new AdvanceResult(false, pendingAdvanceTrack, "pending", DjI18n.t("Ya se está cargando una canción", "A track is already loading"));
        }
        SessionTrack next = null;
        int nextIdx = -1;
        for (int i = 0; i < sessionTracks.size(); i++) {
            SessionTrack t = sessionTracks.get(i);
            if (t.status == TrackStatus.UP_NEXT) {
                next = t;
                nextIdx = i;
                break;
            }
        }
        if (next == null) {
            return new AdvanceResult(false, null, "empty", DjI18n.t("No hay más pistas pendientes en el bloque", "No more pending tracks in block"));
        }

        // Mark pending first; if dispatch fails immediately, mark FAILED and preserve rest of block
        SessionTrack pending = next.withStatus(TrackStatus.PENDING_CONFIRMATION);
        sessionTracks.set(nextIdx, pending);
        pendingAdvanceTrack = pending;
        pendingAdvanceRequestedAtMs = System.currentTimeMillis();

        AdvanceResult dispatch = dispatchTrackToPlayer(ctx, pending, allowForegroundFallback);
        if (!dispatch.dispatched) {
            sessionTracks.set(nextIdx, "deferred".equals(dispatch.methodUsed) ? next : next.withStatus(TrackStatus.FAILED));
            pendingAdvanceTrack = null;
            pendingAdvanceRequestedAtMs = 0L;
        }
        return dispatch;
    }

    private AdvanceResult dispatchTrackToPlayer(Context ctx, SessionTrack track, boolean allowForegroundFallback) {
        MediaController mc = mediaController;
        if (mc != null) {
            try {
                MediaController.TransportControls tc = mc.getTransportControls();
                // Resolve queue IDs against the live player queue, since IDs can change after opening another mix.
                List<DjContextEngine.TrackInfo> liveQueue = readLiveMediaSessionQueue();
                for (DjContextEngine.TrackInfo item : liveQueue) {
                    if (track.matchesPlayerTrack(item) && item.queueId >= 0) {
                        tc.skipToQueueItem(item.queueId);
                        return new AdvanceResult(true, track, "skipToQueueItem", "");
                    }
                }
                PlaybackState state = mc.getPlaybackState();
                if (MusicCandidateRetrieval.isValidVideoId(track.videoId) && state != null
                        && (state.getActions() & PlaybackState.ACTION_PLAY_FROM_URI) != 0) {
                    tc.playFromUri(Uri.parse("https://music.youtube.com/watch?v=" + track.videoId), null);
                    return new AdvanceResult(true, track, "playFromUri", "");
                }
            } catch (Throwable t) {
                Log.w(TAG, "MediaController dispatch error: " + t.getClass().getSimpleName());
            }
        }

        // Open the URI in YouTube Music only while its activity can accept foreground launches.
        ActivityManager.RunningAppProcessInfo process = new ActivityManager.RunningAppProcessInfo();
        ActivityManager.getMyMemoryState(process);
        if (process.importance == ActivityManager.RunningAppProcessInfo.IMPORTANCE_FOREGROUND
                && ctx != null && MusicCandidateRetrieval.isValidVideoId(track.videoId)) {
            if (launchVideoIdInYtm(ctx, track.videoId)) {
                Log.i(TAG, "Cold-start foreground handoff via ACTION_VIEW: " + track.title);
                return new AdvanceResult(true, track, "action_view_bootstrap", "");
            }
        }
        if (!allowForegroundFallback) {
            return new AdvanceResult(false, track, "deferred",
                    DjI18n.t("Abre YouTube Music para continuar con la mezcla del DJ", "Open YouTube Music to continue the DJ mix"));
        }
        return new AdvanceResult(false, track, "none", DjI18n.t("No se pudo abrir la canción en YouTube Music", "Could not open track in YouTube Music"));
    }

    /**
     * Called ONLY when MediaSession.onMetadataChanged confirms a real track started playing.
     * Moves prior PLAYING track to PLAYED, promotes the confirmed track to PLAYING,
     * and preserves all remaining UP_NEXT tracks even if the user skipped externally.
     */
    public synchronized boolean confirmPlayerTrackStarted(DjContextEngine.TrackInfo started) {
        if (started == null || !started.isValid()) return false;

        SessionTrack active = getActiveTrack();
        if (active != null && active.matchesPlayerTrack(started)) return true;

        pendingAdvanceTrack = null;
        pendingAdvanceRequestedAtMs = 0L;

        // Mark any previously PLAYING track as PLAYED (and revert stale PENDING_CONFIRMATION if unmatched)
        int matchIdx = -1;
        for (int i = 0; i < sessionTracks.size(); i++) {
            SessionTrack t = sessionTracks.get(i);
            if (t.status == TrackStatus.PLAYING) {
                sessionTracks.set(i, t.withStatus(TrackStatus.PLAYED));
            } else if (t.status == TrackStatus.PENDING_CONFIRMATION) {
                if (t.matchesPlayerTrack(started)) {
                    matchIdx = i;
                } else {
                    // Restore to UP_NEXT if user skipped to another track instead
                    sessionTracks.set(i, t.withStatus(TrackStatus.UP_NEXT));
                }
            } else if (matchIdx < 0 && t.status == TrackStatus.UP_NEXT && t.matchesPlayerTrack(started)) {
                matchIdx = i;
            }
        }

        if (matchIdx >= 0) {
            SessionTrack matched = sessionTracks.get(matchIdx);
            SessionTrack updated = new SessionTrack(
                    matched.uid,
                    !started.mediaId.isEmpty() ? started.mediaId : matched.videoId,
                    started.queueId >= 0 ? started.queueId : matched.queueId,
                    started.title,
                    !started.artist.isEmpty() ? started.artist : matched.artist,
                    matched.source,
                    matched.isDiscovery,
                    TrackStatus.PLAYING
            );
            sessionTracks.set(matchIdx, updated);
            seenKeys.add(updated.dedupKey());
            String tak = titleArtistKey(updated.title, updated.artist);
            if (!tak.isEmpty()) seenKeys.add(tak);
            return true;
        }

        // External / user-selected track (e.g. notification skip to another song):
        // Insert right before the first UP_NEXT item so the remaining planned block is preserved!
        int insertAt = sessionTracks.size();
        for (int i = 0; i < sessionTracks.size(); i++) {
            if (sessionTracks.get(i).status == TrackStatus.UP_NEXT) {
                insertAt = i;
                break;
            }
        }
        SessionTrack external = new SessionTrack(
                uidGen.getAndIncrement(),
                started.mediaId,
                started.queueId,
                started.title,
                started.artist,
                "player",
                false,
                TrackStatus.PLAYING
        );
        sessionTracks.add(insertAt, external);
        seenKeys.add(external.dedupKey());
        String tak = titleArtistKey(external.title, external.artist);
        if (!tak.isEmpty()) seenKeys.add(tak);
        return false;
    }

    /**
     * Marks a timed-out or failed pending advance as FAILED while preserving all remaining UP_NEXT tracks.
     */
    public synchronized SessionTrack failPendingAdvance(String reason) {
        SessionTrack failed = pendingAdvanceTrack;
        pendingAdvanceTrack = null;
        pendingAdvanceRequestedAtMs = 0L;
        if (failed == null) return null;
        for (int i = 0; i < sessionTracks.size(); i++) {
            SessionTrack t = sessionTracks.get(i);
            if (t.uid == failed.uid && t.status == TrackStatus.PENDING_CONFIRMATION) {
                SessionTrack updated = t.withStatus(TrackStatus.FAILED);
                sessionTracks.set(i, updated);
                Log.w(TAG, "Track advance failed (" + reason + "), preserving remaining block: " + t.title);
                return updated;
            }
        }
        return failed;
    }

    public boolean pausePlayback() {
        MediaController mc = mediaController;
        if (mc == null) return false;
        try {
            mc.getTransportControls().pause();
            return true;
        } catch (Throwable t) {
            Log.w(TAG, "pausePlayback error: " + t.getClass().getSimpleName());
            return false;
        }
    }

    public boolean resumePlayback() {
        MediaController mc = mediaController;
        if (mc == null) return false;
        try {
            mc.getTransportControls().play();
            return true;
        } catch (Throwable t) {
            Log.w(TAG, "resumePlayback error: " + t.getClass().getSimpleName());
            return false;
        }
    }

    public boolean skipToNextInPlayer() {
        MediaController mc = mediaController;
        if (mc == null) return false;
        try {
            mc.getTransportControls().skipToNext();
            return true;
        } catch (Throwable t) {
            Log.w(TAG, "skipToNextInPlayer error: " + t.getClass().getSimpleName());
            return false;
        }
    }

    /**
     * Backward-compatible manual next entrypoint.
     */
    public synchronized MusicCandidateRetrieval.CandidateTrack playNextPlannedTrack(Context ctx) {
        AdvanceResult res = requestAdvanceToNextTrack(ctx, true);
        return (res.dispatched && res.track != null) ? res.track.toCandidateTrack() : null;
    }

    public static boolean launchVideoIdInYtm(Context ctx, String videoId) {
        if (ctx == null || !MusicCandidateRetrieval.isValidVideoId(videoId)) return false;
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://music.youtube.com/watch?v=" + videoId));
            intent.setPackage(ctx.getPackageName());
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            ctx.startActivity(intent);
            return true;
        } catch (Throwable t) {
            Log.w(TAG, "Failed to hand off track " + videoId + ": " + t.getClass().getSimpleName());
            return false;
        }
    }

    private static String titleArtistKey(String title, String artist) {
        String t = title == null ? "" : title.toLowerCase(Locale.ROOT).trim();
        if (t.isEmpty()) return "";
        String a = artist == null ? "" : artist.toLowerCase(Locale.ROOT).trim();
        return "ta:" + t + "|" + a;
    }
}
