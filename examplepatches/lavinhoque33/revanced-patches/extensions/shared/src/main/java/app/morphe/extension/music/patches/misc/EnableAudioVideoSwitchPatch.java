/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/3471
 * https://github.com/MorpheApp/morphe-patches/pull/5606
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Modified by lavin33, 2026-12-04.
 *
 * modified by lavinhoque33, 2026-10-17: ported to the RVX fork (shared extension module, fork
 * Logger/Utils/Requester packages, album redirect coexistence).
 * Modified by lavinhoque33, 2026-10-24: encodes the queue command with the ported Jam
 * QueueCommand again, like Morphe, instead of an inlined copy.
 * Modified by lavinhoque33, 2026-11-12.
 * Modified by lavinhoque33, 2026-11-26.
 * Modified by lavinhoque33, 2026-12-02.
 */

package app.morphe.extension.music.patches.misc;

import static app.morphe.extension.shared.utils.StringRef.str;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.Nullable;

import org.json.JSONObject;

import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executor;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

import app.morphe.extension.music.patches.CrossfadeManager;
import app.morphe.extension.music.patches.downloads.PillAvailability;
import app.morphe.extension.music.patches.downloads.PillVideoSwitch;
import app.morphe.extension.music.patches.jam.QueueCommand;
import app.morphe.extension.music.patches.utils.MusicMediaSession;
import app.morphe.extension.music.settings.Settings;
import app.morphe.extension.music.shared.VideoInformation;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;

@SuppressWarnings("unused")
public final class EnableAudioVideoSwitchPatch {

    public interface QueueAccess {
        void patch_atvEnqueue(byte[] command);
        Executor patch_atvExecutor();
        int patch_atvCurrentIndex();
        Object[] patch_atvItems();
        String patch_atvVideoId(Object item);
        void patch_atvRemove(Object item);
        void patch_atvMove(int from, int to);
        Object patch_atvPrimaryLane();
        void patch_atvAddListener(Object lane, Object listener);
        boolean patch_atvLocal();
    }

    interface Condition {
        boolean ok();
    }

    static final String INNERTUBE_URL = "https://music.youtube.com/youtubei/v1/";
    /** Public Android Music InnerTube key, shared by every user; not a credential. */
    static final String INNERTUBE_KEY_QUERY = "?key=AIzaSyAOghZGza2MQSZkY_zfZ370N-PUdXEo8AI";
    static final String SEARCH_URL = INNERTUBE_URL + "search" + INNERTUBE_KEY_QUERY;
    static final String NEXT_URL = INNERTUBE_URL + "next" + INNERTUBE_KEY_QUERY;

    public static final String AUDIO_TYPE = "MUSIC_VIDEO_TYPE_ATV";
    public static final String VIDEO_TYPE = "MUSIC_VIDEO_TYPE_OMV";

    private static volatile boolean busy;

    private static volatile WeakReference<QueueAccess> queue = new WeakReference<>(null);

    static final int SONG_VERSIONS_TO_REMEMBER = 300;

    /** Both versions of each track switched, so the toggle returns to the very same entry. */
    private static final Map<String, String> switchedVersions = Collections.synchronizedMap(
            Utils.createSizeRestrictedMap(SONG_VERSIONS_TO_REMEMBER));

    private static final long MAX_WAIT_FOR_QUEUE_CHANGE_MILLISECONDS = 100;
    private static final Object queueChanged = new Object();

    private EnableAudioVideoSwitchPatch() {
    }

    public static void capture(QueueAccess access) {
        queue = new WeakReference<>(access);
        Logger.printDebug(() -> "audio/video switch: captured queue " + access.hashCode());
    }

    public static void installAudioVideoSwitchInterceptor(View pill) {
        try {
            if (pill == null || !Settings.ENABLE_AUDIO_VIDEO_SWITCH.get()) return;
            Context context = pill.getContext();
            pill.post(() -> attachInterceptor(pill, pill, context));
        } catch (Exception ex) {
            Logger.printException(() -> "installAudioVideoSwitchInterceptor failed", ex);
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    private static void attachInterceptor(View pill, View view, Context context) {
        try {
            if (view == null) return;
            final boolean[] claimed = {false};
            view.setOnTouchListener((target, event) -> {
                if (!Settings.ENABLE_AUDIO_VIDEO_SWITCH.get()) {
                    claimed[0] = false;
                    return false;
                }
                switch (event.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        // Leave the tap to the fork's "Disable music video in album" redirect when it owns it, and
                        // to the stream-copy switch (a pair, a track on saved audio, a tracked item) when it does.
                        claimed[0] = isLeftHalf(pill, event) && !PillAvailability.keepsNativeSwitch()
                                && !PillVideoSwitch.ownsPillTap()
                                && Utils.isInternetReachable() && !albumRedirectOwnsTap();
                        break;
                    case MotionEvent.ACTION_CANCEL:
                        claimed[0] = false;
                        break;
                    default:
                        break;
                }
                if (!claimed[0]) return false;
                if (event.getActionMasked() == MotionEvent.ACTION_UP) {
                    Logger.printDebug(() -> "audio/video switch: interceptor claimed pill tap");
                    openCounterpart(context);
                }
                return true;
            });
            if (view instanceof ViewGroup group) {
                for (int i = 0, childCount = group.getChildCount(); i < childCount; i++) {
                    attachInterceptor(pill, group.getChildAt(i), context);
                }
            }
        } catch (Exception ex) {
            Logger.printException(() -> "attachInterceptor failed", ex);
        }
    }

    private static boolean isLeftHalf(View pill, MotionEvent event) {
        int[] location = new int[2];
        pill.getLocationOnScreen(location);
        return event.getRawX() - location[0] < pill.getWidth() / 2f;
    }

    /**
     * The fork's "Disable music video in album" patch can redirect a known album music video
     * to its song on a click or long click of the same toggle.
     * When it already resolved the song for the current video, do not swallow that touch.
     */
    private static boolean albumRedirectOwnsTap() {
        try {
            if (!Settings.DISABLE_MUSIC_VIDEO_IN_ALBUM.get()) return false;
            if (Settings.DISABLE_MUSIC_VIDEO_IN_ALBUM_REDIRECT_TYPE.get()
                    == AlbumMusicVideoPatch.RedirectType.REDIRECT) return false;
            return AlbumMusicVideoPatch.getSong(VideoInformation.getVideoId()) != null;
        } catch (Exception ex) {
            Logger.printException(() -> "albumRedirectOwnsTap failure", ex);
            return false;
        }
    }

    /** Where the other version came from, which the debug log names, and which one it is. */
    private record Counterpart(String videoId, String lookup) {
    }

    private static void openCounterpart(Context context) {
        if (busy || PillAvailability.keepsNativeSwitch() || !Utils.isInternetReachable()) return;
        AlbumMusicVideoPatch.onManualVideoSwitch();
        busy = true;

        Utils.runOnBackgroundThread(() -> {
            try {
                if (PillAvailability.keepsNativeSwitch() || !Utils.isInternetReachable()) return;

                QueueAccess access = queue.get();
                String currentId = currentQueueVideoId(access);
                if (!isVideoId(currentId)) {
                    Logger.printDebug(() -> "audio/video switch: no current video");
                    return;
                }
                Counterpart counterpart = findCounterpart(context, access, currentId);
                if (counterpart == null || PillAvailability.keepsNativeSwitch() || !Utils.isInternetReachable()) {
                    Logger.printDebug(() -> "audio/video switch: no counterpart for " + currentId);
                    return;
                }

                String targetId = counterpart.videoId();
                Logger.printDebug(() -> "audio/video switch: interceptor " + currentId + " -> " + targetId
                        + " lookup=" + counterpart.lookup());
                rememberSwitch(currentId, targetId);
                AutoSongVersionPatch.keepChosenVersion(targetId, currentId);
                boolean switched = switchInQueue(access, currentId, targetId);
                Logger.printDebug(() -> "audio/video switch: interceptor queue result=" + switched
                        + " " + currentId + " -> " + targetId);
                if (!switched
                        && currentId.equals(currentQueueVideoId(access))
                        && !Thread.currentThread().isInterrupted()) {
                    openWatch(context, access, currentId, targetId);
                }
            } catch (Exception ex) {
                Logger.printException(() -> "openCounterpart failure", ex);
            } finally {
                busy = false;
            }
        });
    }

    /**
     * Finds the other version of a track: the music video of a song, or the song of a music video. A pair that was
     * linked or chosen before comes first, then the version the app links to the track, then a search for the same
     * recording. Several matches go to the user.
     *
     * @return The other version, or null when there is none or the user chose none.
     */
    @Nullable
    private static Counterpart findCounterpart(Context context, @Nullable QueueAccess access, String currentId)
            throws Exception {
        String pair = SongVideoPairs.rememberedPartner(currentId);
        if (pair != null) return new Counterpart(pair, "pair");

        String known = switchedVersions.get(currentId);
        if (known != null) return new Counterpart(known, "cache");

        JSONObject panelResponse = AutoSongVersionPatch.requestWebRemix(NEXT_URL, new JSONObject()
                .put("videoId", currentId)
                .put("isAudioOnly", true));
        SongVideoCounterpart.Panel panel = SongVideoCounterpart.readPanel(panelResponse, currentId);
        SongVideoCounterpart.Track current = panel.current();
        String wantedType = current == null ? null : SongVideoCounterpart.wantedType(current);
        if (wantedType == null) {
            Logger.printDebug(() -> "audio/video switch: " + currentId + " is neither a song nor a music video");
            return noCounterpart();
        }

        SongVideoCounterpart.Track linked = SongVideoCounterpart.linkedVersion(panel, wantedType);
        if (linked != null) {
            SongVideoPairs.rememberPair(currentId, linked.videoId());
            return new Counterpart(linked.videoId(), "linked");
        }

        String query = SongVideoCounterpart.searchQuery(current);
        if (!Utils.isInternetReachable()) return null;
        if (query.isEmpty()) return noCounterpart();

        JSONObject searchResponse = AutoSongVersionPatch.requestWebRemix(SEARCH_URL, new JSONObject()
                .put("query", query)
                .put("params", SongVideoCounterpart.searchFilter(wantedType)));
        SongVideoCounterpart.Resolution resolution = SongVideoCounterpart.match(
                current, SongVideoCounterpart.searchTracks(searchResponse));
        Logger.printDebug(() -> "audio/video switch: " + currentId + " (" + current.type() + ") search "
                + resolution.kind() + " " + resolution.tracks().size());

        switch (resolution.kind()) {
            case EXACT:
                return new Counterpart(resolution.first().videoId(), "search");
            case CHOICE:
                return choose(context, access, currentId, current, wantedType, resolution.tracks());
            default:
                return noCounterpart();
        }
    }

    @Nullable
    private static Counterpart choose(Context context, @Nullable QueueAccess access, String currentId,
                                      SongVideoCounterpart.Track current, String wantedType,
                                      List<SongVideoCounterpart.Track> versions) throws Exception {
        SongVideoCounterpart.Track chosen = SongVideoChooser.choose(context, current, versions,
                VIDEO_TYPE.equals(wantedType), () -> currentId.equals(currentQueueVideoId(access)));
        // Dismissing the question, or a track that changed meanwhile, is no switch.
        if (chosen == null || !currentId.equals(currentQueueVideoId(access))) return null;

        SongVideoPairs.rememberPair(currentId, chosen.videoId());
        return new Counterpart(chosen.videoId(), "chosen");
    }

    @Nullable
    private static Counterpart noCounterpart() {
        Utils.showToastShort(str("morphe_music_audio_video_switch_no_match"));
        return null;
    }

    @Nullable
    static QueueAccess capturedQueue() {
        return queue.get();
    }

    static void notifyQueueChanged() {
        synchronized (queueChanged) {
            queueChanged.notifyAll();
        }
    }

    static void rememberSwitch(String firstId, String secondId) {
        switchedVersions.put(firstId, secondId);
        switchedVersions.put(secondId, firstId);
    }

    /**
     * The queue's own current item is authoritative for switching; the watch-page videoId may lag
     * behind after an in-queue track change. Falls back to the watch page when no queue exists.
     */
    private static String currentQueueVideoId(QueueAccess access) {
        if (access != null) {
            try {
                String id = videoAt(access, access.patch_atvCurrentIndex());
                if (id != null) return id;
            } catch (Exception ex) {
                Logger.printException(() -> "currentQueueVideoId failure", ex);
            }
        }
        return VideoInformation.getVideoId();
    }

    /**
     * Returns false before playback advanced, so the caller can fall back to a watch deep link.
     */
    static boolean switchInQueue(
            @Nullable QueueAccess access,
            String currentId,
            String targetId
    ) {
        if (access == null) return false;
        CrossfadeManager.ModeSwitch modeSwitch = null;
        String finishReason = "queue-switch-failed";
        try {
            if (!access.patch_atvLocal()) {
                Logger.printDebug(() -> "audio/video switch: queue is not local");
                return false;
            }
            Executor executor = access.patch_atvExecutor();
            if (executor == null) return false;

            byte[] command = QueueCommand.encode(targetId, true);
            int[] queuedIndex = new int[] {-1};
            runOnQueueExecutor(executor, () -> {
                Object[] items = access.patch_atvItems();
                int index = access.patch_atvCurrentIndex();
                if (items == null || index < 0 || index >= items.length) return;
                if (!currentId.equals(access.patch_atvVideoId(items[index]))) {
                    Logger.printDebug(
                            () -> "audio/video switch: current queue item is not " + currentId);
                    return;
                }
                access.patch_atvEnqueue(command);
                queuedIndex[0] = index;
            });
            final int index = queuedIndex[0];
            if (index < 0) return false;

            if (!await(() -> targetId.equals(videoAt(access, index + 1)), 2_000)) {
                Logger.printDebug(() -> "audio/video switch: counterpart was not queued next");
                return false;
            }

            modeSwitch = dispatchModeSwitch(access, currentId, targetId, request -> {
                // The media session of YouTube Music, as a media key would go to another app that played audio last.
                if (!CrossfadeManager.playNextForModeSwitch(request)) MusicMediaSession.skipToNext();
            });
            finishReason = "queue-switch-unacknowledged";
            CrossfadeManager.ModeSwitch intent = modeSwitch;
            if (!await(
                    () -> access.patch_atvCurrentIndex() == index + 1
                            && targetId.equals(videoAt(access, index + 1))
                            && CrossfadeManager.hasModeSwitchLoaded(intent),
                    3_000
            )) {
                Logger.printDebug(
                        () -> "audio/video switch: playback did not advance to " + targetId);
                return false;
            }

            finishReason = "queue-switch-loaded";
            removePrevious(access, currentId);
            return true;
        } catch (Exception ex) {
            Logger.printException(() -> "switchInQueue failure", ex);
            return false;
        } finally {
            endModeSwitch(modeSwitch, finishReason);
        }
    }

    private static void removePrevious(QueueAccess access, String currentId) {
        try {
            Executor executor = access.patch_atvExecutor();
            if (executor == null) return;
            runOnQueueExecutor(executor, () -> {
                Object[] items = access.patch_atvItems();
                int index = access.patch_atvCurrentIndex();
                Object previous = null;
                if (items != null) {
                    if (index - 1 >= 0 && index - 1 < items.length
                            && currentId.equals(access.patch_atvVideoId(items[index - 1]))) {
                        previous = items[index - 1];
                    } else {
                        for (Object item : items) {
                            if (currentId.equals(access.patch_atvVideoId(item))) {
                                previous = item;
                                break;
                            }
                        }
                    }
                }
                if (previous != null) {
                    access.patch_atvRemove(previous);
                } else {
                    Logger.printDebug(
                            () -> "audio/video switch: previous queue item not found");
                }
            });
        } catch (Exception ex) {
            Logger.printException(() -> "removePrevious failure", ex);
        }
    }

    static String videoAt(QueueAccess access, int index) {
        Object[] items = access.patch_atvItems();
        if (items == null || index < 0 || index >= items.length) return null;
        return access.patch_atvVideoId(items[index]);
    }

    /** Native queue mutations only ever run on YouTube Music's own queue executor. */
    static void runOnQueueExecutor(Executor executor, Runnable task)
            throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        executor.execute(() -> {
            try {
                task.run();
            } catch (Exception ex) {
                Logger.printException(() -> "audio/video switch: queue task failed", ex);
            } finally {
                latch.countDown();
            }
        });
        if (!latch.await(5, TimeUnit.SECONDS)) {
            Logger.printDebug(() -> "audio/video switch: queue task timed out");
        }
    }

    @SuppressWarnings({"BooleanMethodIsAlwaysInverted", "WaitWhileNotSynced"})
    static boolean await(Condition condition, long timeoutMs) {
        long deadline = SystemClock.uptimeMillis() + timeoutMs;
        while (true) {
            try {
                if (condition.ok()) return true;
            } catch (Exception ex) {
                Logger.printException(() -> "audio/video switch: queue poll failed", ex);
                return false;
            }
            long remaining = deadline - SystemClock.uptimeMillis();
            if (remaining <= 0) return false;
            try {
                synchronized (queueChanged) {
                    queueChanged.wait(Math.min(remaining, MAX_WAIT_FOR_QUEUE_CHANGE_MILLISECONDS));
                }
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                return false;
            }
        }
    }

    private static CrossfadeManager.ModeSwitch dispatchModeSwitch(
            QueueAccess access, String currentId, String targetId,
            Consumer<CrossfadeManager.ModeSwitch> dispatch) throws Exception {
        CrossfadeManager.ModeSwitch[] request = {null};
        FutureTask<CrossfadeManager.ModeSwitch> task = new FutureTask<>(() -> {
            if (!currentId.equals(currentQueueVideoId(access))) return null;

            request[0] = CrossfadeManager.beginModeSwitch(currentId, targetId);
            try {
                dispatch.accept(request[0]);
                return request[0];
            } finally {
                CrossfadeManager.modeSwitchDispatched(request[0]);
            }
        });
        Utils.runOnMainThread(task);

        try {
            return task.get(5, TimeUnit.SECONDS);
        } catch (Exception ex) {
            // Cancel a dispatch which has not started; main-thread cleanup also covers a running task.
            task.cancel(false);
            Utils.runOnMainThread(() -> CrossfadeManager.endModeSwitch(request[0], "dispatch-failed"));
            if (ex instanceof InterruptedException) Thread.currentThread().interrupt();
            throw ex;
        }
    }

    private static void endModeSwitch(CrossfadeManager.ModeSwitch intent, String reason) {
        Utils.runOnMainThread(() -> CrossfadeManager.endModeSwitch(intent, reason));
    }

    private static void openWatch(Context context, QueueAccess access, String currentId, String videoId) {
        CrossfadeManager.ModeSwitch modeSwitch = null;
        String finishReason = "watch-switch-failed";
        try {
            modeSwitch = dispatchModeSwitch(access, currentId, videoId, request -> {
                Intent intent = new Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse("https://music.youtube.com/watch?v=" + videoId)
                );
                intent.setPackage(context.getPackageName());
                if (!(context instanceof Activity)) {
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                }
                context.startActivity(intent);
                Logger.printDebug(() -> "audio/video switch: opened " + videoId);
            });

            CrossfadeManager.ModeSwitch intent = modeSwitch;
            finishReason = await(() -> videoId.equals(currentQueueVideoId(queue.get()))
                    && CrossfadeManager.hasModeSwitchLoaded(intent), 3_000)
                    ? "watch-switch-loaded" : "watch-switch-unacknowledged";
        } catch (Exception ex) {
            Logger.printException(() -> "openWatch failure", ex);
        } finally {
            endModeSwitch(modeSwitch, finishReason);
        }
    }

    private static String stripDecorations(String value) {
        if (value == null) return "";
        return value.replaceAll("\\s*[(\\[].*?[)\\]]", " ");
    }

    public static String normalize(String value) {
        String text = stripDecorations(value).toLowerCase(Locale.ROOT);
        // Keep letters of every script.
        text = text.replaceAll("[^\\p{L}\\p{N} ]+", " ");
        return text.replaceAll("\\s+", " ").trim();
    }

    static String musicVideoType(JSONObject endpoint) {
        JSONObject configs = endpoint.optJSONObject("watchEndpointMusicSupportedConfigs");
        if (configs == null) return "";
        JSONObject musicConfig = configs.optJSONObject("watchEndpointMusicConfig");
        return musicConfig == null ? "" : musicConfig.optString("musicVideoType", "");
    }

    @SuppressWarnings("BooleanMethodIsAlwaysInverted")
    static boolean isVideoId(String value) {
        final int length = value.length();
        if (length != 11) {
            return false;
        }
        for (int i = 0; i < length; i++) {
            char c = value.charAt(i);
            boolean valid = (c >= 'a' && c <= 'z')
                    || (c >= 'A' && c <= 'Z')
                    || (c >= '0' && c <= '9')
                    || c == '_' || c == '-';
            if (!valid) return false;
        }
        return true;
    }
}
