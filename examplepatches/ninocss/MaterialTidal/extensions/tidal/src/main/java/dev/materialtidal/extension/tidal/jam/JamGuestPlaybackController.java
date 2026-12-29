package dev.materialtidal.extension.tidal.jam;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.util.LruCache;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import dev.materialtidal.extension.tidal.jam.JamModels.JamSessionState;
import dev.materialtidal.extension.tidal.jam.JamModels.JamTrack;

/**
 * Orchestrates native TIDAL remote playback for Jam guests.
 *
 * <p>Swaps TIDAL's {@code AudioPlayer} active backend to {@link JamGuestPlaybackAdapter} so that
 * Now Playing, Mini-Player, Lockscreen controls, and the standard Play Queue mirror the host live
 * while every song-based action executes on the host and zero audio plays locally on the guest.
 */
public final class JamGuestPlaybackController {

    private static final String TAG = "MaterialTidalJam";
    private static final int PREVIOUS_RESTART_THRESHOLD_MS = 5000;
    private static final int MAX_BATCH_ADD_TRACKS = 50;

    private static final JamGuestPlaybackController INSTANCE = new JamGuestPlaybackController();

    public static JamGuestPlaybackController getInstance() {
        return INSTANCE;
    }

    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final LruCache<String, Object> builtTrackCache = new LruCache<>(120);

    private volatile Object mirroredLocalQueue;
    private volatile JamGuestPlayQueueAdapter playQueueAdapter;
    private volatile JamGuestPlaybackAdapter playbackAdapter;

    private volatile boolean active;
    private volatile boolean deactivatingIntentionally;
    private volatile JamSessionState latestState;
    private volatile List<JamTrack> mirroredTracks = Collections.emptyList();

    private volatile String currentStateName = "IDLE";
    private volatile int basePositionMs;
    private volatile int durationMs;
    private volatile long baseUpdatedAtMs;
    private volatile String lastQueueSig = "";
    private volatile String lastNotifiedState = "";
    private volatile String lastProgressTrackKey = "";
    private volatile int lastProgressPosMs = -1;
    private volatile boolean lastProgressPlaying;

    private JamGuestPlaybackController() {
    }

    public boolean isActive() {
        return active;
    }

    public Object getPlayQueueAdapter() {
        ensureAdapters();
        return playQueueAdapter;
    }

    public String getStateName() {
        return currentStateName;
    }

    public boolean hasCurrentTrack() {
        JamSessionState st = latestState;
        return active && st != null && st.currentTrack != null;
    }

    public boolean hasNext() {
        JamSessionState st = latestState;
        if (!active || st == null) return false;
        if (st.hasNext) return true;
        List<JamTrack> list = mirroredTracks;
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).isCurrent && i + 1 < list.size()) {
                return true;
            }
        }
        return false;
    }

    public boolean hasPrevious() {
        JamSessionState st = latestState;
        if (!active || st == null) return false;
        if (st.hasPrevious) return true;
        List<JamTrack> list = mirroredTracks;
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).isCurrent && i > 0) {
                return true;
            }
        }
        return false;
    }

    public int getCurrentMediaDurationMs() {
        return Math.max(0, durationMs);
    }

    public int getCurrentMediaPositionMs() {
        int base = basePositionMs;
        if ("PLAYING".equals(currentStateName) && baseUpdatedAtMs > 0L) {
            long delta = Math.max(0L, System.currentTimeMillis() - baseUpdatedAtMs);
            base += (int) delta;
        }
        int dur = durationMs;
        if (dur > 0 && base > dur) {
            return dur;
        }
        return Math.max(0, base);
    }

    public void activateWithState(JamSessionState initial) {
        runOnMain(() -> {
            latestState = initial;
            active = true;
            deactivatingIntentionally = false;
            lastQueueSig = "";
            lastNotifiedState = "";
            lastProgressTrackKey = "";
            lastProgressPosMs = -1;
            lastProgressPlaying = false;
            ensureAdapters();
            if (playbackAdapter == null || mirroredLocalQueue == null) {
                Log.w(TAG, "Cannot activate JamGuestPlayback: adapters unavailable");
                active = false;
                return;
            }
            try {
                JamTidalBridge.switchToJamPlayback(playbackAdapter);
            } catch (Throwable t) {
                Log.e(TAG, "Failed switching AudioPlayer to JamGuestPlayback", t);
                active = false;
            }
        });
    }

    public void deactivate() {
        runOnMain(() -> {
            boolean wasActive = active;
            deactivatingIntentionally = true;
            active = false;
            currentStateName = "IDLE";
            basePositionMs = 0;
            durationMs = 0;
            baseUpdatedAtMs = 0L;
            mirroredTracks = Collections.emptyList();
            lastQueueSig = "";
            lastNotifiedState = "";
            lastProgressTrackKey = "";
            lastProgressPosMs = -1;
            lastProgressPlaying = false;
            builtTrackCache.evictAll();
            try {
                JamTidalBridge.nativeResetProgress();
            } catch (Throwable ignored) {
            }
            if (wasActive) {
                try {
                    // IMPORTANT: Do NOT call initFrom here so the guest's local queue stays untouched.
                    JamTidalBridge.switchToLocalPlayback();
                } catch (Throwable t) {
                    Log.w(TAG, "Failed restoring LocalPlayback on Jam exit", t);
                }
            }
            deactivatingIntentionally = false;
        });
    }

    public void onActivated(int positionMs, Object previousPlayback) {
        // Defer UI/queue notifications until AudioPlayer.switchToExternalPlayback finishes assigning AudioPlayer.l.
        mainHandler.post(() -> {
            if (!active) return;
            syncMirroredStateOnMain(latestState, true);
        });
    }

    public void onDeactivated() {
        if (deactivatingIntentionally) {
            return;
        }
        if (active) {
            Log.i(TAG, "JamGuestPlayback deactivated externally (e.g. Cast/Linn/Local switch); leaving Jam");
            active = false;
            currentStateName = "IDLE";
            mirroredTracks = Collections.emptyList();
            lastQueueSig = "";
            lastNotifiedState = "";
            if (JamSessionManager.isGuestMode()) {
                JamSessionManager.stopSession();
            }
        }
    }

    public void onTaskRemoved() {
        if (active && JamSessionManager.isGuestMode()) {
            JamSessionManager.stopSession();
        }
    }

    public void onRemoteStateUpdated(JamSessionState state) {
        if (state == null) {
            return;
        }
        latestState = state;
        runOnMain(() -> {
            if (!active) return;
            syncMirroredStateOnMain(state, false);
        });
    }

    // ---- Transport Actions (Forwarded to Host) ----

    public void onActionPlay() {
        if (!active) return;
        applyOptimisticPlaybackState("PLAYING", getCurrentMediaPositionMs());
        JamSessionManager.guestPlaybackControl("play", 0, errorToastCallback());
    }

    public void onActionPause() {
        if (!active) return;
        applyOptimisticPlaybackState("PAUSED", getCurrentMediaPositionMs());
        JamSessionManager.guestPlaybackControl("pause", 0, errorToastCallback());
    }

    public void onActionStop() {
        // Do not tear down the host's session on transient stop events; pause instead.
        if (!active) return;
        applyOptimisticPlaybackState("PAUSED", getCurrentMediaPositionMs());
        JamSessionManager.guestPlaybackControl("pause", 0, errorToastCallback());
    }

    public void onActionTogglePlayback() {
        if (!active) return;
        boolean playing = "PLAYING".equals(currentStateName);
        applyOptimisticPlaybackState(playing ? "PAUSED" : "PLAYING", getCurrentMediaPositionMs());
        JamSessionManager.guestPlaybackControl("toggle", 0, errorToastCallback());
    }

    public void onActionNext() {
        if (!active) return;
        JamSessionManager.guestPlaybackControl("next", 0, errorToastCallback());
    }

    public void onActionPrevious(boolean forcePrevious) {
        if (!active) return;
        if (!forcePrevious && getCurrentMediaPositionMs() > PREVIOUS_RESTART_THRESHOLD_MS) {
            onActionSeekTo(0);
            return;
        }
        JamSessionManager.guestPlaybackControl("previous", 0, errorToastCallback());
    }

    public void onActionSeekTo(int positionMs) {
        if (!active) return;
        int targetMs = Math.max(0, positionMs);
        int dur = getCurrentMediaDurationMs();
        if (dur > 0 && targetMs > dur) {
            targetMs = dur;
        }
        basePositionMs = targetMs;
        baseUpdatedAtMs = System.currentTimeMillis();
        lastProgressPosMs = targetMs;
        try {
            if ("PLAYING".equals(currentStateName)) {
                JamTidalBridge.nativeStartProgress(targetMs, dur);
            } else {
                JamTidalBridge.nativeUpdateProgress(targetMs, dur);
            }
        } catch (Throwable ignored) {
        }
        JamSessionManager.guestPlaybackControl("seek", targetMs, errorToastCallback());
    }

    public void onActionPlayPosition(int mirroredPos) {
        if (!active) return;
        List<JamTrack> list = mirroredTracks;
        if (mirroredPos < 0 || mirroredPos >= list.size()) {
            return;
        }
        JamTrack t = list.get(mirroredPos);
        JamSessionManager.guestPlayQueueIndex(t.queueIndex, t.queueUid, errorToastCallback());
    }

    // ---- PlayQueue Write Actions (Forwarded to Host) ----

    public void onGuestAddFromSource(Object source, boolean playNext) {
        if (!active || source == null) return;
        List<Object> rawTracks = extractTracksFromSourceSafe(source);
        List<JamTrack> tracks = convertRawTracks(rawTracks);
        if (tracks.isEmpty()) {
            return;
        }
        if (tracks.size() == 1) {
            // TIDAL displays its own "Added to play queue" confirmation toast for menu adds.
            JamSessionManager.guestAddTrack(tracks.get(0), playNext, errorToastCallback());
        } else {
            JamSessionManager.guestAddTracksBatch(tracks, playNext, errorToastCallback());
        }
    }

    public void onGuestAppendItems(List<?> items) {
        if (!active || items == null || items.isEmpty()) return;
        List<JamTrack> tracks = new ArrayList<>();
        for (Object item : items) {
            if (tracks.size() >= MAX_BATCH_ADD_TRACKS) break;
            if (item == null) continue;
            JamTrack t = extractJamTrack(item);
            if (t != null) {
                tracks.add(t);
            }
        }
        if (tracks.isEmpty()) return;
        JamSessionManager.guestAddTracksBatch(tracks, false, errorToastCallback());
    }

    public void onGuestPrepareSource(Object source, Object prepareParams) {
        if (!active || source == null) return;
        int startIndex = 0;
        try {
            startIndex = JamTidalBridge.nativeReadPrepareStartIndex(prepareParams);
        } catch (Throwable ignored) {
        }
        List<Object> rawTracks = extractTracksFromSourceSafe(source);
        if (rawTracks.isEmpty()) {
            return;
        }
        int idx = Math.max(0, Math.min(startIndex, rawTracks.size() - 1));
        JamTrack track = extractJamTrack(rawTracks.get(idx));
        if (track == null) {
            return;
        }
        boolean de = "de".equals(Locale.getDefault().getLanguage());
        JamSessionState st = latestState;
        String host = (st != null && st.hostName != null && !st.hostName.isEmpty()) ? st.hostName : "Host";
        JamSessionManager.guestPlayTrackNow(track, new JamSessionManager.Callback() {
            @Override
            public void onSuccess() {
                String msg = de
                        ? ("Spielt jetzt in " + host + "s Jam")
                        : ("Now playing in " + host + "'s Jam");
                showToast(msg);
            }

            @Override
            public void onError(String message) {
                if (message != null && !message.isEmpty()) {
                    showToast(message);
                }
            }
        });
    }

    public void onGuestRemoveAtPosition(int mirroredPos) {
        if (!active) return;
        List<JamTrack> list = mirroredTracks;
        if (mirroredPos < 0 || mirroredPos >= list.size()) {
            return;
        }
        JamTrack t = list.get(mirroredPos);
        JamSessionManager.guestRemoveTrack(t.queueIndex, t.queueUid, errorToastCallback());
    }

    public void onGuestRemoveByUid(String uid) {
        if (!active || uid == null || uid.isEmpty()) return;
        List<JamTrack> list = mirroredTracks;
        for (JamTrack t : list) {
            if (uid.equals(t.queueUid)) {
                JamSessionManager.guestRemoveTrack(t.queueIndex, uid, errorToastCallback());
                return;
            }
        }
        JamSessionManager.guestRemoveTrack(-1, uid, errorToastCallback());
    }

    public void onGuestReorder(List<?> reorderedItems) {
        if (!active || reorderedItems == null || reorderedItems.isEmpty()) return;
        List<String> uids = new ArrayList<>(reorderedItems.size());
        for (Object item : reorderedItems) {
            if (item == null) continue;
            try {
                String[] s = JamTidalBridge.nativeExtractQueueItem(item);
                if (s != null && s.length > 0 && s[0] != null && !s[0].isEmpty()) {
                    uids.add(s[0]);
                }
            } catch (Throwable ignored) {
            }
        }
        if (uids.isEmpty()) return;
        JamSessionManager.guestReorderQueue(uids, errorToastCallback());
    }

    public void onGuestToggleShuffle() {
        if (!active) return;
        JamSessionManager.guestPlaybackControl("shuffle", 0, errorToastCallback());
    }

    public Object onGuestCycleRepeat() {
        JamSessionState st = latestState;
        String cur = (st != null && st.repeatMode != null && !st.repeatMode.isEmpty()) ? st.repeatMode : "OFF";
        String next;
        if ("OFF".equalsIgnoreCase(cur)) {
            next = "ALL";
        } else if ("ALL".equalsIgnoreCase(cur)) {
            next = "ONE";
        } else {
            next = "OFF";
        }
        if (active) {
            JamSessionManager.guestPlaybackControl("repeat", 0, errorToastCallback());
        }
        try {
            return JamTidalBridge.nativeMapRepeatModeNameToEnum(next);
        } catch (Throwable t) {
            return null;
        }
    }

    public void onGuestSetRepeatMode(Object repeatModeObj) {
        if (!active || repeatModeObj == null) return;
        String name = (repeatModeObj instanceof Enum)
                ? ((Enum<?>) repeatModeObj).name()
                : String.valueOf(repeatModeObj);
        String action;
        String upper = name.toUpperCase(Locale.ROOT);
        if (upper.contains("ONE")) {
            action = "repeat_one";
        } else if (upper.contains("ALL")) {
            action = "repeat_all";
        } else {
            action = "repeat_off";
        }
        JamSessionManager.guestPlaybackControl(action, 0, errorToastCallback());
    }

    // ---- Internal Mirroring ----

    private void ensureAdapters() {
        if (mirroredLocalQueue == null) {
            try {
                mirroredLocalQueue = JamTidalBridge.nativeCreateLocalPlayQueue();
            } catch (Throwable t) {
                Log.e(TAG, "Failed creating mirrored LocalPlayQueue", t);
            }
        }
        if (playQueueAdapter == null && mirroredLocalQueue != null) {
            playQueueAdapter = new JamGuestPlayQueueAdapter(this, mirroredLocalQueue);
        } else if (playQueueAdapter != null && playQueueAdapter.delegateQueue != mirroredLocalQueue) {
            playQueueAdapter.delegateQueue = mirroredLocalQueue;
        }
        if (playbackAdapter == null) {
            playbackAdapter = new JamGuestPlaybackAdapter(this);
        }
    }

    private void syncMirroredStateOnMain(JamSessionState st, boolean force) {
        if (!active || st == null) {
            return;
        }
        ensureAdapters();
        Object localQueue = mirroredLocalQueue;
        if (localQueue == null) {
            return;
        }

        List<JamTrack> tracksToMirror;
        if (st.queue != null && !st.queue.isEmpty()) {
            tracksToMirror = new ArrayList<>(st.queue);
        } else if (st.currentTrack != null) {
            tracksToMirror = Collections.singletonList(st.currentTrack);
        } else {
            tracksToMirror = Collections.emptyList();
        }

        int curIdx = -1;
        for (int i = 0; i < tracksToMirror.size(); i++) {
            JamTrack t = tracksToMirror.get(i);
            if (t.isCurrent) {
                curIdx = i;
                break;
            }
        }
        if (curIdx < 0 && st.currentTrack != null && !tracksToMirror.isEmpty()) {
            String curId = st.currentTrack.trackId;
            for (int i = 0; i < tracksToMirror.size(); i++) {
                if (curId != null && curId.equals(tracksToMirror.get(i).trackId)) {
                    curIdx = i;
                    break;
                }
            }
            if (curIdx < 0) curIdx = 0;
        }

        String repeatName = (st.repeatMode != null && !st.repeatMode.isEmpty()) ? st.repeatMode : "OFF";
        String hostLabel = (st.hostName != null && !st.hostName.isEmpty()) ? st.hostName : "Jam";

        StringBuilder sig = new StringBuilder();
        sig.append(hostLabel).append('|')
                .append(curIdx).append('|')
                .append(st.isShuffled ? '1' : '0').append('|')
                .append(repeatName).append('|');
        for (JamTrack t : tracksToMirror) {
            sig.append(t.queueUid).append(':').append(t.trackId).append(':').append(t.isActive ? '1' : '0').append(',');
        }
        String queueSig = sig.toString();

        mirroredTracks = tracksToMirror;

        if (force || !queueSig.equals(lastQueueSig)) {
            lastQueueSig = queueSig;
            String sourceTitle = "Jam \u00B7 " + hostLabel;
            Object jamSource = JamTidalBridge.nativeCreateJamSource(sourceTitle);
            List<Object> pqItems = new ArrayList<>(tracksToMirror.size());
            for (int i = 0; i < tracksToMirror.size(); i++) {
                JamTrack jt = tracksToMirror.get(i);
                Object trackObj = getOrBuildTrack(jt);
                if (trackObj == null) {
                    continue;
                }
                String uid = (jt.queueUid != null && !jt.queueUid.isEmpty())
                        ? jt.queueUid
                        : ("jam-" + jt.trackId + "-" + i);
                Object pqItem = JamTidalBridge.nativeCreatePlayQueueItem(uid, trackObj, jt.isActive, jamSource);
                if (pqItem != null) {
                    pqItems.add(pqItem);
                } else if (i < curIdx) {
                    curIdx--;
                }
            }
            int safeCurIdx = (!pqItems.isEmpty() && curIdx >= 0 && curIdx < pqItems.size()) ? curIdx : -1;
            try {
                JamTidalBridge.nativeBulkSetLocalPlayQueue(
                        localQueue,
                        jamSource,
                        pqItems,
                        safeCurIdx,
                        repeatName,
                        st.isShuffled
                );
                JamTidalBridge.nativeNotifyQueueChanged(localQueue, repeatName, st.isShuffled);
                JamTidalBridge.nativeNotifyItemUpdated();
            } catch (Throwable t) {
                Log.w(TAG, "Failed mirroring Jam queue to LocalPlayQueue", t);
            }
        }

        // Sync playback state & progress bar.
        String stateName = st.currentTrack == null ? "IDLE" : (st.isPlaying ? "PLAYING" : "PAUSED");
        int durMs = st.durationMs > 0
                ? st.durationMs
                : (st.currentTrack != null ? st.currentTrack.durationSec * 1000 : 0);
        int posMs = Math.max(0, st.positionMs);
        if (durMs > 0 && posMs > durMs) {
            posMs = durMs;
        }
        int prevEstimate = getCurrentMediaPositionMs();

        currentStateName = stateName;
        basePositionMs = posMs;
        durationMs = Math.max(0, durMs);
        baseUpdatedAtMs = System.currentTimeMillis();

        String trackKey = st.currentTrack != null
                ? (nonNull(st.currentTrack.queueUid) + ":" + nonNull(st.currentTrack.trackId))
                : "";
        boolean playing = "PLAYING".equals(stateName);
        boolean stateChanged = force || !stateName.equals(lastNotifiedState);
        boolean trackChanged = !trackKey.equals(lastProgressTrackKey);
        boolean driftLarge = Math.abs(posMs - prevEstimate) > 1500;

        if (stateChanged) {
            lastNotifiedState = stateName;
            try {
                JamTidalBridge.nativeNotifyPlaybackState(stateName);
            } catch (Throwable ignored) {
            }
        }

        if (stateChanged || trackChanged || driftLarge || lastProgressPlaying != playing) {
            lastProgressTrackKey = trackKey;
            lastProgressPosMs = posMs;
            lastProgressPlaying = playing;
            try {
                if (playing) {
                    JamTidalBridge.nativeStartProgress(posMs, durationMs);
                } else {
                    JamTidalBridge.nativeResetProgress();
                    JamTidalBridge.nativeUpdateProgress(posMs, durationMs);
                }
            } catch (Throwable ignored) {
            }
        }
    }

    private void applyOptimisticPlaybackState(String newState, int posMs) {
        currentStateName = newState;
        basePositionMs = Math.max(0, posMs);
        baseUpdatedAtMs = System.currentTimeMillis();
        lastNotifiedState = newState;
        lastProgressPosMs = basePositionMs;
        lastProgressPlaying = "PLAYING".equals(newState);
        try {
            JamTidalBridge.nativeNotifyPlaybackState(newState);
            if ("PLAYING".equals(newState)) {
                JamTidalBridge.nativeStartProgress(basePositionMs, durationMs);
            } else {
                JamTidalBridge.nativeResetProgress();
                JamTidalBridge.nativeUpdateProgress(basePositionMs, durationMs);
            }
        } catch (Throwable ignored) {
        }
    }

    private Object getOrBuildTrack(JamTrack jt) {
        if (jt == null || jt.trackId == null || jt.trackId.trim().isEmpty()) {
            return null;
        }
        String key = jt.trackId.trim();
        Object cached = builtTrackCache.get(key);
        if (cached != null) {
            return cached;
        }
        int idInt = parseIntSafe(key, 0);
        if (idInt <= 0) {
            return null;
        }
        String[] fields = new String[]{
                nonNull(jt.title),
                nonNull(jt.version),
                nonNull(jt.album),
                nonNull(jt.coverUuid),
                nonNull(jt.artist),
        };
        int[] nums = new int[]{
                idInt,
                Math.max(0, jt.durationSec),
                Math.max(0, jt.trackNumber),
                Math.max(1, jt.volumeNumber),
                Math.max(0, jt.albumId),
                Math.max(0, jt.artistId),
        };
        Object built = JamTidalBridge.buildTrack(fields, nums, jt.explicit, jt.audioModes, jt.mediaTags);
        if (built != null) {
            builtTrackCache.put(key, built);
        }
        return built;
    }

    private static List<Object> extractTracksFromSourceSafe(Object source) {
        try {
            List<Object> raw = JamTidalBridge.nativeExtractTracksFromSource(source);
            return raw != null ? raw : Collections.emptyList();
        } catch (Throwable t) {
            Log.w(TAG, "Failed extracting tracks from Source", t);
            return Collections.emptyList();
        }
    }

    private static List<JamTrack> convertRawTracks(List<Object> rawTracks) {
        if (rawTracks == null || rawTracks.isEmpty()) {
            return Collections.emptyList();
        }
        List<JamTrack> out = new ArrayList<>(Math.min(rawTracks.size(), MAX_BATCH_ADD_TRACKS));
        for (Object raw : rawTracks) {
            if (out.size() >= MAX_BATCH_ADD_TRACKS) break;
            JamTrack t = extractJamTrack(raw);
            if (t != null) {
                out.add(t);
            }
        }
        return out;
    }

    private static JamTrack extractJamTrack(Object rawTrackObj) {
        if (rawTrackObj == null) {
            return null;
        }
        String[] meta;
        try {
            meta = JamTidalBridge.nativeExtractTrackMetadata(rawTrackObj);
        } catch (Throwable t) {
            return null;
        }
        if (meta == null || meta.length < 12 || meta[0] == null || meta[0].isEmpty()) {
            return null;
        }
        JamTrack track = new JamTrack();
        track.trackId = nonNull(meta[0]);
        track.title = nonNull(meta[1]);
        track.version = nonNull(meta[2]);
        track.artist = nonNull(meta[3]);
        track.album = nonNull(meta[4]);
        track.coverUuid = nonNull(meta[5]);
        track.durationSec = parseIntSafe(meta[6], 0);
        track.explicit = "1".equals(meta[7]);
        track.albumId = parseIntSafe(meta[8], 0);
        track.artistId = parseIntSafe(meta[9], 0);
        track.trackNumber = parseIntSafe(meta[10], 0);
        track.volumeNumber = parseIntSafe(meta[11], 1);
        return track;
    }

    private JamSessionManager.Callback errorToastCallback() {
        return new JamSessionManager.Callback() {
            @Override
            public void onSuccess() {
            }

            @Override
            public void onError(String message) {
                if (message != null && !message.isEmpty()) {
                    showToast(message);
                }
            }
        };
    }

    private void showToast(String text) {
        Context ctx = JamTidalBridge.getSafeContext();
        if (ctx == null || text == null || text.isEmpty()) return;
        mainHandler.post(() -> {
            try {
                Toast.makeText(ctx, text, Toast.LENGTH_SHORT).show();
            } catch (Throwable ignored) {
            }
        });
    }

    private void runOnMain(Runnable task) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            task.run();
        } else {
            mainHandler.post(task);
        }
    }

    private static String nonNull(String s) {
        return s != null ? s : "";
    }

    private static int parseIntSafe(String s, int fallback) {
        if (s == null || s.isEmpty()) return fallback;
        try {
            return Integer.parseInt(s.trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
