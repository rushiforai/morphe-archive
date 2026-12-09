package app.patchlab.music.aidj;

import android.graphics.Bitmap;
import android.media.MediaDescription;
import android.media.MediaMetadata;
import android.media.session.MediaSession;
import android.media.session.PlaybackState;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Tracks live musical context from YouTube Music's MediaSession metadata, artwork, playback state,
 * and upcoming playback queue without collecting PII or fabricating missing fields.
 */
public final class DjContextEngine {

    public interface ContextListener {
        void onContextUpdated(ContextSnapshot snapshot);
    }

    public static final class TrackInfo {
        public final String mediaId;
        public final String title;
        public final String artist;
        public final String album;
        public final long durationMs;
        public final long queueId;

        public TrackInfo(String mediaId, String title, String artist, String album, long durationMs) {
            this(mediaId, title, artist, album, durationMs, -1L);
        }

        public TrackInfo(String mediaId, String title, String artist, String album, long durationMs, long queueId) {
            this.mediaId = mediaId == null ? "" : mediaId;
            this.title = title == null ? "" : title;
            this.artist = artist == null ? "" : artist;
            this.album = album == null ? "" : album;
            this.durationMs = Math.max(0L, durationMs);
            this.queueId = queueId;
        }

        public boolean isValid() {
            return !title.isEmpty();
        }

        public String identityKey() {
            String t = title.toLowerCase(Locale.ROOT).trim();
            String a = artist.toLowerCase(Locale.ROOT).trim();
            if (!t.isEmpty()) return t + "|" + a;
            return mediaId;
        }

        public boolean matchesTrack(String otherVideoId, String otherTitle, String otherArtist) {
            if (otherVideoId != null && !otherVideoId.isEmpty() && otherVideoId.equals(mediaId)) {
                return true;
            }
            String t1 = title.toLowerCase(Locale.ROOT).trim();
            String t2 = otherTitle == null ? "" : otherTitle.toLowerCase(Locale.ROOT).trim();
            if (t1.isEmpty() || t2.isEmpty()) return false;
            if (!t1.equals(t2)) return false;
            String a1 = artist.toLowerCase(Locale.ROOT).trim();
            String a2 = otherArtist == null ? "" : otherArtist.toLowerCase(Locale.ROOT).trim();
            return a1.isEmpty() || a2.isEmpty() || a1.equals(a2);
        }

        @Override
        public String toString() {
            return artist.isEmpty() ? title : (title + " - " + artist);
        }
    }

    public static final class ContextSnapshot {
        public final TrackInfo current;
        public final TrackInfo previous;
        public final TrackInfo next;
        public final List<TrackInfo> recentHistory;
        public final List<TrackInfo> playerQueue;
        public final int playbackState;
        public final long positionMs;
        public final long activeQueueItemId;
        public final int tracksPlayedInSession;
        public final String timeBucket;
        public final String resolvedLang;
        public final Bitmap artwork;

        public ContextSnapshot(
                TrackInfo current,
                TrackInfo previous,
                TrackInfo next,
                List<TrackInfo> recentHistory,
                List<TrackInfo> playerQueue,
                int playbackState,
                long positionMs,
                long activeQueueItemId,
                int tracksPlayedInSession,
                String timeBucket,
                String resolvedLang,
                Bitmap artwork
        ) {
            this.current = current;
            this.previous = previous;
            this.next = next;
            this.recentHistory = recentHistory;
            this.playerQueue = playerQueue;
            this.playbackState = playbackState;
            this.positionMs = positionMs;
            this.activeQueueItemId = activeQueueItemId;
            this.tracksPlayedInSession = tracksPlayedInSession;
            this.timeBucket = timeBucket;
            this.resolvedLang = resolvedLang;
            this.artwork = artwork;
        }
    }

    private static final int MAX_HISTORY = 15;
    private static final int MAX_QUEUE = 20;
    private static final int MAX_ARTWORK_PX = 192;

    private final Object lock = new Object();
    private final CopyOnWriteArrayList<ContextListener> listeners = new CopyOnWriteArrayList<>();

    private TrackInfo currentTrack = null;
    private TrackInfo previousTrack = null;
    private Bitmap currentArtwork = null;
    private final LinkedList<TrackInfo> recentHistory = new LinkedList<>();
    private final ArrayList<TrackInfo> upcomingQueue = new ArrayList<>();
    private int playbackState = PlaybackState.STATE_NONE;
    private long positionMs = 0L;
    private long lastStateUpdateMs = 0L;
    private float playbackSpeed = 1.0f;
    private long activeQueueItemId = MediaSession.QueueItem.UNKNOWN_ID;
    private int tracksPlayedInSession = 0;
    private long lastTrackChangeMs = 0L;
    private int rapidSkipCount = 0;
    private String lastRewindTrackKey = "";
    private long lastRewindMs = 0L;

    public void addListener(ContextListener l) {
        if (l != null) listeners.addIfAbsent(l);
    }

    public void removeListener(ContextListener l) {
        if (l != null) listeners.remove(l);
    }

    private void notifyListeners() {
        if (listeners.isEmpty()) return;
        ContextSnapshot snap = snapshot();
        for (ContextListener l : listeners) {
            try {
                l.onContextUpdated(snap);
            } catch (Throwable ignored) {}
        }
    }

    /**
     * Updates current track from MediaMetadata. Returns true if this is a genuinely new track.
     */
    public boolean onMetadataChanged(MediaMetadata metadata) {
        if (metadata == null) return false;
        String title = DjSecurity.sanitizeMetadata(metadata.getString(MediaMetadata.METADATA_KEY_TITLE), 120);
        if (title.isEmpty()) {
            title = DjSecurity.sanitizeMetadata(metadata.getString(MediaMetadata.METADATA_KEY_DISPLAY_TITLE), 120);
        }
        String artist = DjSecurity.sanitizeMetadata(metadata.getString(MediaMetadata.METADATA_KEY_ARTIST), 100);
        if (artist.isEmpty()) {
            artist = DjSecurity.sanitizeMetadata(metadata.getString(MediaMetadata.METADATA_KEY_DISPLAY_SUBTITLE), 100);
        }
        if (artist.isEmpty()) {
            artist = DjSecurity.sanitizeMetadata(metadata.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST), 100);
        }
        String album = DjSecurity.sanitizeMetadata(metadata.getString(MediaMetadata.METADATA_KEY_ALBUM), 100);
        String mediaId = DjSecurity.sanitizeMetadata(metadata.getString(MediaMetadata.METADATA_KEY_MEDIA_ID), 64);
        long duration = metadata.getLong(MediaMetadata.METADATA_KEY_DURATION);

        Bitmap art = extractScaledArtwork(metadata);

        if (title.isEmpty()) return false;
        TrackInfo incoming = new TrackInfo(mediaId, title, artist, album, duration);
        boolean changed = updateTrack(incoming, art);
        notifyListeners();
        return changed;
    }

    private static Bitmap extractScaledArtwork(MediaMetadata metadata) {
        try {
            Bitmap raw = metadata.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART);
            if (raw == null) raw = metadata.getBitmap(MediaMetadata.METADATA_KEY_ART);
            if (raw == null) raw = metadata.getBitmap(MediaMetadata.METADATA_KEY_DISPLAY_ICON);
            if (raw == null || raw.isRecycled()) return null;
            int w = raw.getWidth();
            int h = raw.getHeight();
            if (w <= 0 || h <= 0) return null;
            if (w <= MAX_ARTWORK_PX && h <= MAX_ARTWORK_PX) {
                return raw.copy(Bitmap.Config.ARGB_8888, false);
            }
            float scale = Math.min((float) MAX_ARTWORK_PX / w, (float) MAX_ARTWORK_PX / h);
            int nw = Math.max(1, Math.round(w * scale));
            int nh = Math.max(1, Math.round(h * scale));
            return Bitmap.createScaledBitmap(raw, nw, nh, true);
        } catch (Throwable ignored) {
            return null;
        }
    }

    public boolean updateTrack(TrackInfo incoming) {
        return updateTrack(incoming, null);
    }

    public boolean updateTrack(TrackInfo incoming, Bitmap artwork) {
        if (incoming == null || !incoming.isValid()) return false;
        synchronized (lock) {
            if (currentTrack != null) {
                boolean sameTitle = currentTrack.title.equalsIgnoreCase(incoming.title);
                boolean sameKey = currentTrack.identityKey().equals(incoming.identityKey());
                boolean metadataEnrichment = sameTitle && (currentTrack.artist.isEmpty() || incoming.artist.isEmpty()
                        || currentTrack.artist.equalsIgnoreCase(incoming.artist));
                if (sameKey || metadataEnrichment) {
                    String mergedArtist = !incoming.artist.isEmpty() ? incoming.artist : currentTrack.artist;
                    String mergedAlbum = !incoming.album.isEmpty() ? incoming.album : currentTrack.album;
                    String mergedId = !incoming.mediaId.isEmpty() ? incoming.mediaId : currentTrack.mediaId;
                    long mergedDur = incoming.durationMs > 0 ? incoming.durationMs : currentTrack.durationMs;
                    long mergedQid = incoming.queueId >= 0 ? incoming.queueId : currentTrack.queueId;
                    currentTrack = new TrackInfo(mergedId, incoming.title, mergedArtist, mergedAlbum, mergedDur, mergedQid);
                    if (artwork != null) currentArtwork = artwork;
                    return false;
                }
            }
            long now = System.currentTimeMillis();
            if (lastTrackChangeMs > 0 && (now - lastTrackChangeMs) < 3_500L) {
                rapidSkipCount++;
            } else {
                rapidSkipCount = 0;
            }
            lastTrackChangeMs = now;

            if (currentTrack != null) {
                previousTrack = currentTrack;
                recentHistory.addFirst(currentTrack);
                while (recentHistory.size() > MAX_HISTORY) {
                    recentHistory.removeLast();
                }
            }
            currentTrack = incoming;
            currentArtwork = artwork;
            tracksPlayedInSession++;
            positionMs = 0L;
            lastStateUpdateMs = now;
            return true;
        }
    }

    public void onPlaybackStateChanged(PlaybackState state) {
        if (state == null) return;
        synchronized (lock) {
            long prevPos = getEstimatedPositionMsLocked();
            long newPos = Math.max(0L, state.getPosition());
            // Smart Respect rewind detection: user jumped backwards >= 8s on the same track!
            if (currentTrack != null && currentTrack.isValid()
                    && prevPos >= 12_000L && (prevPos - newPos) >= 8_000L
                    && (state.getState() == PlaybackState.STATE_PLAYING
                        || state.getState() == PlaybackState.STATE_BUFFERING)) {
                lastRewindTrackKey = currentTrack.identityKey();
                lastRewindMs = System.currentTimeMillis();
            }
            playbackState = state.getState();
            positionMs = newPos;
            playbackSpeed = state.getPlaybackSpeed() > 0f ? state.getPlaybackSpeed() : 1.0f;
            activeQueueItemId = state.getActiveQueueItemId();
            lastStateUpdateMs = System.currentTimeMillis();
        }
        notifyListeners();
    }

    public void onQueueChanged(List<?> rawQueue) {
        synchronized (lock) {
            upcomingQueue.clear();
            if (rawQueue != null && !rawQueue.isEmpty()) {
                for (Object item : rawQueue) {
                    if (upcomingQueue.size() >= MAX_QUEUE) break;
                    if (item instanceof MediaSession.QueueItem) {
                        MediaSession.QueueItem qi = (MediaSession.QueueItem) item;
                        MediaDescription desc = qi.getDescription();
                        if (desc != null) {
                            String t = DjSecurity.sanitizeMetadata(desc.getTitle() != null ? desc.getTitle().toString() : "", 120);
                            String a = DjSecurity.sanitizeMetadata(desc.getSubtitle() != null ? desc.getSubtitle().toString() : "", 100);
                            String id = DjSecurity.sanitizeMetadata(desc.getMediaId(), 64);
                            if (!t.isEmpty()) {
                                upcomingQueue.add(new TrackInfo(id, t, a, "", 0L, qi.getQueueId()));
                            }
                        }
                    }
                }
            }
        }
        notifyListeners();
    }

    public void setUpcomingQueueForTest(List<TrackInfo> queue) {
        synchronized (lock) {
            upcomingQueue.clear();
            if (queue != null) upcomingQueue.addAll(queue);
        }
        notifyListeners();
    }

    public List<TrackInfo> getPlayerQueueSnapshot() {
        synchronized (lock) {
            return Collections.unmodifiableList(new ArrayList<>(upcomingQueue));
        }
    }

    public Bitmap getCurrentArtwork() {
        synchronized (lock) {
            return currentArtwork;
        }
    }

    public TrackInfo findNextTrack() {
        synchronized (lock) {
            if (upcomingQueue.isEmpty()) return null;
            if (activeQueueItemId != MediaSession.QueueItem.UNKNOWN_ID) {
                for (int i = 0; i < upcomingQueue.size(); i++) {
                    if (upcomingQueue.get(i).queueId == activeQueueItemId) {
                        return (i + 1 < upcomingQueue.size()) ? upcomingQueue.get(i + 1) : null;
                    }
                }
            }
            if (currentTrack == null) return upcomingQueue.get(0);
            String curKey = currentTrack.identityKey();
            for (int i = 0; i < upcomingQueue.size(); i++) {
                if (upcomingQueue.get(i).identityKey().equals(curKey)) {
                    return (i + 1 < upcomingQueue.size()) ? upcomingQueue.get(i + 1) : null;
                }
            }
            TrackInfo first = upcomingQueue.get(0);
            return first.identityKey().equals(curKey) ? null : first;
        }
    }

    public int getPlaybackState() {
        synchronized (lock) {
            return playbackState;
        }
    }

    public boolean isPlaying() {
        synchronized (lock) {
            return playbackState == PlaybackState.STATE_PLAYING;
        }
    }

    public boolean isPaused() {
        synchronized (lock) {
            return playbackState == PlaybackState.STATE_PAUSED;
        }
    }

    public boolean isStopped() {
        synchronized (lock) {
            return playbackState == PlaybackState.STATE_STOPPED;
        }
    }

    public boolean isBufferingOrConnecting() {
        synchronized (lock) {
            return playbackState == PlaybackState.STATE_BUFFERING
                    || playbackState == PlaybackState.STATE_CONNECTING
                    || playbackState == PlaybackState.STATE_SKIPPING_TO_NEXT
                    || playbackState == PlaybackState.STATE_SKIPPING_TO_PREVIOUS;
        }
    }

    public boolean isExplicitlyPausedOrStopped() {
        synchronized (lock) {
            return playbackState == PlaybackState.STATE_PAUSED
                    || playbackState == PlaybackState.STATE_STOPPED
                    || playbackState == PlaybackState.STATE_ERROR;
        }
    }

    public long getRawPositionMs() {
        synchronized (lock) {
            return positionMs;
        }
    }

    public long getEstimatedPositionMs() {
        synchronized (lock) {
            return getEstimatedPositionMsLocked();
        }
    }

    private long getEstimatedPositionMsLocked() {
        long est = positionMs;
        if (playbackState == PlaybackState.STATE_PLAYING && lastStateUpdateMs > 0) {
            long elapsed = Math.max(0L, System.currentTimeMillis() - lastStateUpdateMs);
            est = positionMs + (long) (elapsed * playbackSpeed);
        }
        if (currentTrack != null && currentTrack.durationMs > 0L) {
            return Math.min(est, currentTrack.durationMs);
        }
        return est;
    }

    /**
     * Returns true if the listener manually rewound the currently playing track
     * (e.g. to replay a favorite chorus) so Smart Respect avoids interrupting mid-song.
     */
    public boolean wasCurrentTrackRewound() {
        synchronized (lock) {
            if (currentTrack == null || !currentTrack.isValid() || lastRewindTrackKey.isEmpty()) return false;
            return currentTrack.identityKey().equals(lastRewindTrackKey)
                    && (System.currentTimeMillis() - lastRewindMs) < 10 * 60_000L;
        }
    }

    public int getRapidSkipCount() {
        synchronized (lock) {
            return rapidSkipCount;
        }
    }

    public ContextSnapshot snapshot() {
        synchronized (lock) {
            TrackInfo next = findNextTrack();
            List<TrackInfo> histCopy = Collections.unmodifiableList(new ArrayList<>(recentHistory));
            List<TrackInfo> queueCopy = Collections.unmodifiableList(new ArrayList<>(upcomingQueue));
            String bucket = DjSettings.isAllowLocalTime() ? computeTimeBucket() : "";
            String lang = resolveLanguage(currentTrack);
            return new ContextSnapshot(
                    currentTrack,
                    previousTrack,
                    next,
                    histCopy,
                    queueCopy,
                    playbackState,
                    getEstimatedPositionMs(),
                    activeQueueItemId,
                    tracksPlayedInSession,
                    bucket,
                    lang,
                    currentArtwork
            );
        }
    }

    private static String computeTimeBucket() {
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        if (hour >= 5 && hour < 12) return "morning";
        if (hour >= 12 && hour < 18) return "afternoon";
        if (hour >= 18 && hour < 22) return "evening";
        return "late_night";
    }

    private static String resolveLanguage(TrackInfo track) {
        DjSettings.Language pref = DjSettings.getLanguage();
        if (pref == DjSettings.Language.ES) return "es";
        if (pref == DjSettings.Language.EN) return "en";
        String sys = Locale.getDefault().getLanguage();
        return "en".equalsIgnoreCase(sys) ? "en" : "es";
    }
}
