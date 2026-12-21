/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/3582
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 *
 * Modified by lavinhoque33, 2026-11-23.
 * Modified by lavinhoque33, 2026-11-24
 * Modified by lavinhoque33, 2026-12-04
 * Modified by lavinhoque33, 2026-12-05
 * Modified by lavinhoque33, 2026-12-20
 */

package app.morphe.extension.youtube.patches;

import static app.morphe.extension.shared.utils.StringRef.str;

import android.app.Activity;
import android.os.Parcelable;
import android.view.View;

import androidx.annotation.GuardedBy;
import androidx.annotation.Nullable;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.lang.ref.WeakReference;
import java.net.HttpURLConnection;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

import app.morphe.extension.shared.requests.Requester;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.patches.overlaybutton.LoopSegmentButton;
import app.morphe.extension.youtube.settings.Settings;
import app.morphe.extension.youtube.shared.PlayerType;
import app.morphe.extension.youtube.shared.ShortsPlayerState;
import app.morphe.extension.youtube.shared.VideoInformation;

@SuppressWarnings("unused")
public final class LocalQueuePatch {

    public static final class Item {
        public final String videoId;
        @Nullable
        public volatile String title;
        @Nullable
        public volatile String author;

        public Item(String videoId, @Nullable String title, @Nullable String author) {
            this.videoId = videoId;
            this.title = title;
            this.author = author;
        }
    }

    /**
     * Interface added to the sleep timer of YouTube during patching.
     */
    public interface SleepTimerController {
        boolean patch_isSetToEndOfVideo();
    }

    /**
     * Interface added to the playback sequencer of YouTube during patching. The sequencer plays a video without
     * the main activity, which is not started while the app is in the background.
     */
    public interface SequencerInterface {
        // Method is added during patching.
        void patch_playQueuedVideo(Parcelable watchRequest);
    }

    /**
     * What the queue does when a video ends.
     */
    enum EndOfVideoAction {
        /** Start the next queued video. */
        ADVANCE_QUEUE,
        /** Start nothing and cancel YouTube's own autoplay, so the queue is not replaced and playback stops. */
        HOLD_QUEUE,
        /** The queue is not involved, YouTube handles the end of the video. */
        LEAVE_TO_YOUTUBE
    }

    private static final int MAX_ITEMS = 200;

    /**
     * End of a video is signaled by more than one hook, only the first one may start a video.
     */
    private static final long ADVANCE_GUARD_MILLISECONDS = 5000;

    private static final long END_OF_VIDEO_TOLERANCE_MILLISECONDS = 5000;

    public static final int CONNECTION_TIMEOUT_MILLISECONDS = 5000;

    private static final Object LOCK = new Object();
    @GuardedBy("LOCK")
    private static final List<Item> items = new ArrayList<>();
    @GuardedBy("LOCK")
    private static boolean loaded;
    /**
     * Video ids with a metadata request in progress.
     */
    @GuardedBy("LOCK")
    private static final Set<String> metadataLoading = new HashSet<>();
    private static volatile long lastAdvanceTime;

    /**
     * The video that the queue started last, which is the one that plays until another video is opened.
     */
    @Nullable
    private static volatile String queueStartedVideoId;

    @Nullable
    private static volatile Runnable changeListener;
    @Nullable
    private static volatile Consumer<String> metadataListener;

    private static WeakReference<SleepTimerController> sleepTimerControllerRef = new WeakReference<>(null);

    /**
     * The playback sequencer of YouTube, the last one that was created.
     */
    private static WeakReference<SequencerInterface> sequencerRef = new WeakReference<>(null);

    /**
     * Queued videos started in the background, until the player is seen to load them.
     */
    private static final List<QueuedStartCheck> pendingStartChecks = new CopyOnWriteArrayList<>();

    /**
     * Set when the player did not load a video started in the background, see {@link #checkBackgroundStart}.
     */
    private static volatile boolean backgroundStartFailed;

    public static boolean isPatchIncluded() {
        return false; // Modified during patching.
    }

    public static boolean isEnabled() {
        return isPatchIncluded() && Settings.LOCAL_QUEUE.get();
    }

    /**
     * Injection point.
     */
    public static void setSleepTimerController(SleepTimerController controller) {
        sleepTimerControllerRef = new WeakReference<>(controller);
    }

    /**
     * Injection point, the constructor of the playback sequencer of YouTube.
     */
    public static void setSequencer(SequencerInterface sequencer) {
        sequencerRef = new WeakReference<>(sequencer);
    }

    private static boolean isSleepTimerEndingVideo() {
        SleepTimerController controller = sleepTimerControllerRef.get();
        return controller != null && controller.patch_isSetToEndOfVideo();
    }

    /**
     * The repeat and the loop segment of the video player loop the video, so it does not end.
     */
    private static boolean isVideoLooping() {
        return Settings.ALWAYS_REPEAT.get() || LoopSegmentButton.isSegmentActive();
    }

    public static void setListeners(Runnable onChange, Consumer<String> onMetadata) {
        changeListener = onChange;
        metadataListener = onMetadata;
    }

    /**
     * Clears the listeners if they were not replaced by a newer queue sheet.
     */
    public static void clearListeners(Runnable onChange, Consumer<String> onMetadata) {
        if (changeListener == onChange) {
            changeListener = null;
        }
        if (metadataListener == onMetadata) {
            metadataListener = null;
        }
    }

    public static List<Item> getItems() {
        synchronized (LOCK) {
            load();
            return new ArrayList<>(items);
        }
    }

    public static int size() {
        synchronized (LOCK) {
            load();
            return items.size();
        }
    }

    /**
     * @return If the queue is used and has a video to play next.
     */
    public static boolean hasQueuedVideos() {
        return isEnabled() && size() > 0;
    }

    /**
     * @return If the queue starts its next video by itself when a video ends.
     */
    public static boolean playsQueuedVideoAtEndOfVideo() {
        return hasQueuedVideos() && Settings.LOCAL_QUEUE_AUTOPLAY.get();
    }

    /**
     * Puts a video at the start of the queue so it plays next, or at the end of the queue.
     * A video already in the queue is moved. If nothing is playing and the queue is empty,
     * the video starts playing.
     */
    public static void add(String videoId, boolean playNext) {
        add(videoId, playNext, true);
    }

    /** Appends to an existing watch session without affecting its playback. */
    public static void appendFromThumbnail(String videoId) {
        add(videoId, false, false);
    }

    private static void add(String videoId, boolean playNext, boolean allowStartPlayback) {
        try {
            if (videoId.isEmpty()) {
                return;
            }

            final boolean playNow = allowStartPlayback && PlayerType.getCurrent().isNoneOrHidden() && size() == 0;
            if (playNow) {
                if (startPlayback(videoId)) {
                    queueStartedVideoId = videoId;
                } else {
                    Utils.showToastShort(str("morphe_local_queue_play_failed"));
                }
                return;
            }

            synchronized (LOCK) {
                load();
                final int existing = indexOf(videoId);
                final Item item;
                if (existing >= 0) {
                    item = items.remove(existing);
                } else {
                    if (items.size() >= MAX_ITEMS) {
                        Utils.showToastShort(str("morphe_local_queue_full"));
                        return;
                    }
                    item = new Item(videoId, null, null);
                }
                items.add(playNext ? 0 : items.size(), item);
                save();
                fetchMetadataIfNeeded(item);
            }

            Utils.showToastShort(str("morphe_local_queue_added"));
            notifyChanged();
        } catch (Exception ex) {
            Logger.printException(() -> "add failure", ex);
        }
    }

    public static void remove(String videoId) {
        synchronized (LOCK) {
            load();
            if (!items.removeIf(item -> item.videoId.equals(videoId))) return;
            save();
        }
        notifyChanged();
    }

    /**
     * Moves a video to the position of another video.
     * The change is saved but listeners are not notified, the caller already shows it.
     */
    public static void moveTo(String videoId, String targetVideoId) {
        synchronized (LOCK) {
            load();
            final int from = indexOf(videoId);
            final int to = indexOf(targetVideoId);
            if (from < 0 || to < 0 || from == to) return;
            items.add(to, items.remove(from));
            save();
        }
    }

    public static void clear() {
        synchronized (LOCK) {
            load();
            if (items.isEmpty()) return;
            items.clear();
            save();
        }
        notifyChanged();
    }

    /**
     * Plays a queued video now and removes it from the queue.
     */
    public static void play(String videoId) {
        if (startPlayback(videoId)) {
            lastAdvanceTime = System.currentTimeMillis();
            queueStartedVideoId = videoId;
            remove(videoId);
        } else {
            Utils.showToastShort(str("morphe_local_queue_play_failed"));
        }
    }

    /**
     * Injection point.
     *
     * @return If the navigation to another video was handled and must be canceled.
     */
    public static boolean shouldCancelNavigation(Enum<?> navigationIntent) {
        try {
            if (!isEnabled()) {
                return false;
            }

            final String name = navigationIntent.name();
            final boolean next = "NEXT".equals(name);
            if (!next && !"AUTOPLAY".equals(name) && !"AUTONAV".equals(name)) {
                return false;
            }

            // The Next button and the Next action of the media notification are the user's choice, so they always
            // play the next queued video. Only the autoplay of the end of a video is up to the setting.
            if (next) {
                return advance();
            }

            switch (getEndOfVideoAction()) {
                case ADVANCE_QUEUE:
                    return isAdvanceGuardActive() || advance();
                case HOLD_QUEUE:
                    return true;
                default:
                    return false;
            }
        } catch (Exception ex) {
            Logger.printException(() -> "shouldCancelNavigation failure", ex);
            return false;
        }
    }

    /**
     * Injection point for the handlers of the native Next controls, the player Next button and the Next action
     * of the media notification. Some builds play the recommended video from the button without any navigation
     * request, so the navigation hook does not see the press.
     * <p>
     * Unlike the end of a video, an explicit press is not blocked by looping or the sleep timer.
     *
     * @return If the next queued video was started and the native Next must be canceled.
     */
    public static boolean shouldCancelNextControl() {
        try {
            return isEnabled() && advance();
        } catch (Exception ex) {
            Logger.printException(() -> "shouldCancelNextControl failure", ex);
            return false;
        }
    }

    /**
     * Injection point.
     *
     * @return If the end of the video was handled by starting the next queued video.
     */
    public static boolean shouldCancelEndOfVideo(Enum<?> playerStatus) {
        if (playerStatus == null || !"ENDED".equals(playerStatus.name())) {
            return false;
        }

        return shouldCancelEndOfVideo();
    }

    /**
     * Injection point for YouTube 21.12 and lower, where the hooked method only runs at the end of a video.
     *
     * @return If the end of the video was handled by starting the next queued video.
     */
    public static boolean shouldCancelEndOfVideo() {
        try {
            // With automatic play off, the end of the video is handled by YouTube and its autoplay is canceled in
            // shouldCancelNavigation. The end screen is then shown and the video does not restart.
            if (!isEnabled() || getEndOfVideoAction() != EndOfVideoAction.ADVANCE_QUEUE) {
                return false;
            }

            if (isVideoLooping() || isSleepTimerEndingVideo()
                    || ShortsPlayerState.getCurrent().isOpen()) {
                return false;
            }

            // Ads and Shorts also report the ended state, only the end of the video itself counts.
            final long videoLength = VideoInformation.getVideoLength();
            if (videoLength > 0 && VideoInformation.getVideoTime() + END_OF_VIDEO_TOLERANCE_MILLISECONDS < videoLength) {
                return false;
            }

            if (isAdvanceGuardActive()) {
                return true;
            }

            return advance();
        } catch (Exception ex) {
            Logger.printException(() -> "shouldCancelEndOfVideo failure", ex);
            return false;
        }
    }

    private static EndOfVideoAction getEndOfVideoAction() {
        return getEndOfVideoAction(Settings.LOCAL_QUEUE_AUTOPLAY.get(), size() > 0,
                VideoInformation.getVideoId().equals(queueStartedVideoId));
    }

    /**
     * With automatic play on, the queue plays its next video after every video, as it always did.
     * <p>
     * With it off, the queue never starts a video by itself. If the video that ended was started by the queue and
     * videos are left in it, YouTube's autoplay is canceled too: it would replace the queue the user stopped at
     * the end of a queued video with a recommendation. After a video that the queue did not start, and with an
     * empty queue, YouTube's autoplay of recommendations and playlists is not changed.
     */
    static EndOfVideoAction getEndOfVideoAction(boolean playQueueAutomatically, boolean queueHasVideos,
                                                boolean endedVideoStartedByQueue) {
        if (playQueueAutomatically) {
            return EndOfVideoAction.ADVANCE_QUEUE;
        }

        return queueHasVideos && endedVideoStartedByQueue
                ? EndOfVideoAction.HOLD_QUEUE
                : EndOfVideoAction.LEAVE_TO_YOUTUBE;
    }

    private static boolean isAdvanceGuardActive() {
        return System.currentTimeMillis() - lastAdvanceTime < ADVANCE_GUARD_MILLISECONDS;
    }

    private static boolean advance() {
        final Item next;
        synchronized (LOCK) {
            load();
            if (items.isEmpty()) {
                return false;
            }

            // In the background the activity is not started, and a video opened in it never plays. The video is then
            // started in the playback sequencer, if the patch reached it. Otherwise YouTube's own Next and autoplay
            // play the next video there and the queue keeps its videos.
            if (!canStartPlayback() && !canStartInBackground()) {
                return false;
            }

            next = items.remove(0);
            save();
        }

        lastAdvanceTime = System.currentTimeMillis();
        if (Utils.isCurrentlyOnMainThread()) {
            return startNext(next);
        }

        // The result is not known yet. The video is put back in the queue if it does not start.
        Utils.runOnMainThread(() -> startNext(next));
        return true;
    }

    private static boolean startNext(Item next) {
        final boolean inBackground = !canStartPlayback();
        final QueuedStartCheck check = inBackground ? armBackgroundStartCheck(next) : null;
        final boolean started = inBackground ? startBackgroundPlayback(next.videoId) : startPlayback(next.videoId);
        if (!started) {
            if (check != null) {
                pendingStartChecks.remove(check);
            }
            restoreAtHead(next);
            lastAdvanceTime = 0;
        } else {
            queueStartedVideoId = next.videoId;
            if (check != null) {
                finishBackgroundStartCheckLater(check);
            }
        }

        notifyChanged();
        return started;
    }

    /**
     * Puts a video back at the start of the queue, unless the user queued it again meanwhile.
     */
    private static void restoreAtHead(Item item) {
        synchronized (LOCK) {
            load();
            if (putBackAtHead(items, item)) {
                save();
            }
        }
    }

    /**
     * @return If the video was put at the start of the queue, which does not hold it already.
     */
    static boolean putBackAtHead(List<Item> queue, Item item) {
        for (Item queued : queue) {
            if (queued.videoId.equals(item.videoId)) {
                return false;
            }
        }

        queue.add(0, item);
        return true;
    }

    /**
     * Starts listening for the video to load. The player can answer before the start call returns, so a check that
     * is armed afterwards misses the answer and puts a video that is playing back in the queue.
     */
    private static QueuedStartCheck armBackgroundStartCheck(Item item) {
        final QueuedStartCheck check = new QueuedStartCheck(item.videoId, () -> {
            Logger.printDebug(() -> "The player did not load the queued video, back in the queue: " + item.videoId);
            backgroundStartFailed = true;
            restoreAtHead(item);
            lastAdvanceTime = 0;
            notifyChanged();
        });
        pendingStartChecks.add(check);

        return check;
    }

    /**
     * A video the player does not load goes back to the queue instead of being lost. The player not loading it shows
     * that the playback sequencer is not the one that runs the player, so the queue then leaves Next and the end of
     * a video in the background to YouTube.
     */
    private static void finishBackgroundStartCheckLater(QueuedStartCheck check) {
        Utils.runOnMainThreadDelayed(() -> {
            pendingStartChecks.remove(check);
            check.finish(VideoInformation.getVideoId());
        }, QueuedStartCheck.TIMEOUT_MILLISECONDS);
    }

    /**
     * Injection point, called off the main thread for every player response.
     */
    public static void onPlayerResponseVideoId(String videoId, boolean isShortAndOpeningOrPlaying) {
        onVideoLoaded(videoId);
    }

    /**
     * Injection point, called on the main thread when the player starts a video, from
     * {@code VideoInformation.setVideoInformation}. It confirms the load besides the player response.
     */
    public static void onVideoStarted(String videoId) {
        onVideoLoaded(videoId);
    }

    private static void onVideoLoaded(String videoId) {
        for (QueuedStartCheck check : pendingStartChecks) {
            if (check.onVideoLoaded(videoId)) {
                pendingStartChecks.remove(check);
                Logger.printDebug(() -> "The player loaded the queued video in the background: " + videoId);
            }
        }
    }

    private static boolean canStartPlayback() {
        Activity activity = Utils.getActivity();
        // A video is opened in the activity, which plays it only while it is started and the app is on screen.
        return activity != null && !activity.isFinishing() && !activity.isDestroyed()
                && activity.getWindow().getDecorView().getWindowVisibility() == View.VISIBLE
                && LoadVideoPatch.isPlayerInterfaceAvailable();
    }

    private static boolean canStartInBackground() {
        return !backgroundStartFailed && sequencerRef.get() != null && LoadVideoPatch.isPlayerInterfaceAvailable();
    }

    /**
     * Starts the video in the playback sequencer of YouTube, which plays it without a started activity, like the
     * video that YouTube resumes while the app is in the background.
     */
    private static boolean startBackgroundPlayback(String videoId) {
        try {
            final SequencerInterface sequencer = sequencerRef.get();
            final Parcelable watchRequest = canStartInBackground() ? LoadVideoPatch.createWatchRequest(videoId) : null;
            if (sequencer == null || watchRequest == null) {
                Logger.printDebug(() -> "Cannot start queued video in the background");
                return false;
            }

            Logger.printDebug(() -> "Starting queued video in the background: " + videoId);
            sequencer.patch_playQueuedVideo(watchRequest);
            return true;
        } catch (Exception ex) {
            Logger.printException(() -> "startBackgroundPlayback failure", ex);
            return false;
        }
    }

    private static boolean startPlayback(String videoId) {
        try {
            if (!canStartPlayback()) {
                Logger.printDebug(() -> "Cannot start queued video, no active player interface");
                return false;
            }

            Logger.printDebug(() -> "Starting queued video: " + videoId);
            LoadVideoPatch.openVideoIntentWithInternalContext(videoId);
            return true;
        } catch (Exception ex) {
            Logger.printException(() -> "startPlayback failure", ex);
            return false;
        }
    }

    private static int indexOf(String videoId) {
        for (int i = 0, size = items.size(); i < size; i++) {
            if (items.get(i).videoId.equals(videoId)) {
                return i;
            }
        }
        return -1;
    }

    private static void notifyChanged() {
        Runnable listener = changeListener;
        if (listener != null) {
            Utils.runOnMainThread(listener);
        }
    }

    private static void load() {
        if (loaded) return;
        loaded = true;

        try {
            String saved = Settings.LOCAL_QUEUE_ITEMS.get();
            if (saved.isEmpty()) return;

            JSONArray array = new JSONArray(saved);
            for (int i = 0, length = array.length(); i < length; i++) {
                JSONObject object = array.getJSONObject(i);
                String videoId = object.optString("id");
                if (videoId.isEmpty()) continue;

                String title = object.optString("title");
                String author = object.optString("author");
                items.add(new Item(videoId, title.isEmpty() ? null : title, author.isEmpty() ? null : author));
            }
        } catch (Exception ex) {
            Logger.printException(() -> "load failure", ex);
            items.clear();
        }
    }

    private static void save() {
        try {
            JSONArray array = new JSONArray();
            for (Item item : items) {
                JSONObject object = new JSONObject();
                object.put("id", item.videoId);
                String title = item.title;
                if (title != null) {
                    object.put("title", title);
                }
                String author = item.author;
                if (author != null) {
                    object.put("author", author);
                }
                array.put(object);
            }
            Settings.LOCAL_QUEUE_ITEMS.save(array.toString());
        } catch (Exception ex) {
            Logger.printException(() -> "save failure", ex);
        }
    }

    /**
     * Fetches the title and channel name of a video, if they are not known and not already being fetched.
     */
    public static void fetchMetadataIfNeeded(Item item) {
        if (item.title != null && item.author != null) return;

        synchronized (LOCK) {
            if (!metadataLoading.add(item.videoId)) return;
        }

        Utils.runOnBackgroundThread(() -> {
            try {
                String watchUrl = URLEncoder.encode("https://www.youtube.com/watch?v=" + item.videoId, "UTF-8");
                HttpURLConnection connection = Requester.openConnection(
                        "https://www.youtube.com/oembed?format=json&url=" + watchUrl);
                connection.setConnectTimeout(CONNECTION_TIMEOUT_MILLISECONDS);
                connection.setReadTimeout(CONNECTION_TIMEOUT_MILLISECONDS);
                JSONObject json = Requester.parseJSONObjectAndDisconnect(connection);
                String title = json.optString("title");
                String author = json.optString("author_name");
                if (title.isEmpty() && author.isEmpty()) return;

                if (!title.isEmpty()) item.title = title;
                if (!author.isEmpty()) item.author = author;
                synchronized (LOCK) {
                    save();
                }

                Consumer<String> listener = metadataListener;
                if (listener != null) {
                    Utils.runOnMainThread(() -> listener.accept(item.videoId));
                }
            } catch (IOException ex) {
                Logger.printInfo(() -> "Could not fetch metadata of: " + item.videoId, ex);
            } catch (Exception ex) {
                Logger.printException(() -> "fetchMetadataIfNeeded failure", ex);
            } finally {
                synchronized (LOCK) {
                    metadataLoading.remove(item.videoId);
                }
            }
        });
    }
}
