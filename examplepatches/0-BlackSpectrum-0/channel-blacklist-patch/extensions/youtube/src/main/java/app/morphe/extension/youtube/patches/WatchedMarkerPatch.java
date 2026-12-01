/*
 * Fork addition: "Watched / liked marker".
 *
 * Dims the thumbnail of the videos that were watched (at least a set part of them) or are in the
 * "Liked videos" playlist, and labels them "Watched" or "Liked", in the feeds, the search, the
 * subscriptions and below the player. A liked video is labeled "Liked" only.
 *
 * The watched part of a video is the watch progress the feed sends with each video, which is
 * the watch history of the account. The liked videos are the videos of the "Liked videos" playlist.
 */

package app.morphe.extension.youtube.patches;

import static app.morphe.extension.shared.StringRef.str;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.os.SystemClock;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.facebook.litho.ComponentHost;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.lang.ref.WeakReference;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.innertube.utils.AuthUtils;
import app.morphe.extension.youtube.innertube.FeedCardLayoutOuterClass.ContentImage;
import app.morphe.extension.youtube.innertube.FeedCardLayoutOuterClass.Element;
import app.morphe.extension.youtube.innertube.FeedCardLayoutOuterClass.ElementModel;
import app.morphe.extension.youtube.innertube.FeedCardLayoutOuterClass.LockupViewModel;
import app.morphe.extension.youtube.innertube.FeedCardLayoutOuterClass.ThumbnailBottomOverlayViewModel;
import app.morphe.extension.youtube.innertube.FeedCardLayoutOuterClass.ThumbnailOverlay;
import app.morphe.extension.youtube.innertube.FeedCardLayoutOuterClass.ThumbnailViewModel;
import app.morphe.extension.youtube.innertube.FeedCardLayoutOuterClass.VideoThumbnail;
import app.morphe.extension.youtube.patches.utils.FeedVideoCardsPatch;
import app.morphe.extension.youtube.patches.utils.requests.LikedVideosRequest;
import app.morphe.extension.youtube.settings.Settings;
import app.morphe.extension.youtube.shared.NavigationBar;
import app.morphe.extension.youtube.shared.PlayerType;

@SuppressWarnings("unused")
public final class WatchedMarkerPatch {

    @SuppressWarnings("SameReturnValue")
    public static boolean isPatchIncluded() {
        return false; // Modified during patching.
    }

    public static final boolean ENABLED = isPatchIncluded() && Settings.WATCHED_MARKER.get();

    private static final Pattern VIDEO_ID_PATTERN = Pattern.compile("/vi(?:_\\w+)?/([\\w-]{11})/");
    private static final byte[] THUMBNAIL_PATH = "/vi".getBytes(StandardCharsets.US_ASCII);

    private static final int MAX_PROGRESS_VIDEOS = 5000;
    /** The liked videos are all fetched again after this long, to find the videos that are not liked anymore. */
    private static final long FULL_REFRESH_MS = 24 * 60 * 60 * 1000L;
    /** A failed fetch is tried again after this long. */
    private static final long RETRY_MS = 60 * 1000L;
    private static final String CACHE_FILE_NAME = "morphe_watched_marker_liked.txt";
    private static final int CACHE_VERSION = 1;

    private static final float DIM_CORNER_DP = 12;
    private static final float LABEL_TEXT_SP = 14;
    private static final float LABEL_PADDING_HORIZONTAL_DP = 12;
    private static final float LABEL_PADDING_VERTICAL_DP = 6;
    private static final int LABEL_BACKGROUND_COLOR = 0xB3000000;
    private static final int LABEL_TEXT_COLOR = 0xFFFFFFFF;

    private enum Surface {
        HOME, SUBSCRIPTIONS, SEARCH, RELATED, OTHER
    }

    private enum State {
        NONE, WATCHED, LIKED
    }

    /** Video id -> watched fraction, from 0 to 1, of the videos the feeds showed with a watch progress. */
    private static final Map<String, Float> progressVideos = Collections.synchronizedMap(
            new LinkedHashMap<>(256, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, Float> eldest) {
                    return size() > MAX_PROGRESS_VIDEOS;
                }
            });

    private static volatile Set<String> likedVideos = Collections.emptySet();
    private static boolean likedFetching;
    private static boolean likedCacheLoaded;
    private static long likedFetchTime; // SystemClock.elapsedRealtime(), 0 if not fetched.
    private static long likedFullFetchEpoch; // System time of the last fetch of all the pages.
    @Nullable
    private static String likedAccount;

    private static final Map<View, Marker> markers = new WeakHashMap<>();

    // ------------------------------------------------------------------ elements

    /**
     * Injection point, called by {@link FeedVideoCardsPatch} when an element is parsed.
     * Remembers the watch progress of the video the element shows.
     */
    public static void onElementLoaded(@Nullable byte[] bytes) {
        if (!ENABLED || bytes == null || !Settings.WATCHED_MARKER_WATCHED.get()
                || !FeedVideoCardsPatch.contains(bytes, THUMBNAIL_PATH)) {
            return;
        }
        try {
            ElementModel model = Element.parseFrom(bytes).getType().getComponentType().getModel();
            if (model.hasVideoWithContextModel()) {
                // Classic layout, which the cards are made from.
                VideoThumbnail thumbnail = model.getVideoWithContextModel().getData().getVideoData().getThumbnail();
                Matcher matcher = VIDEO_ID_PATTERN.matcher(thumbnail.getImage().toString(StandardCharsets.ISO_8859_1));
                if (matcher.find()) {
                    setProgress(matcher.group(1), thumbnail.getProgress());
                }
            } else if (model.hasLockupModel()) {
                // Cards, the ones of the card layouts and the ones YouTube sends.
                LockupViewModel lockup = model.getLockupModel().getViewModel().getLockupViewModel();
                ContentImage image = lockup.getContentImage();
                final String videoId = lockup.getContentId();
                if (videoId.length() == 11 && !image.hasCollectionThumbnailViewModel()) {
                    setProgress(videoId, findProgress(image.getThumbnailViewModel()));
                }
            }
        } catch (Exception ex) {
            Logger.printDebug(() -> "onElementLoaded failure: " + ex);
        }
    }

    private static float findProgress(ThumbnailViewModel thumbnail) {
        float progress = 0;
        for (ThumbnailOverlay overlay : thumbnail.getOverlaysList()) {
            if (overlay.hasThumbnailBottomOverlayViewModel()) {
                progress = Math.max(progress, progressOf(overlay.getThumbnailBottomOverlayViewModel()));
            }
            if (overlay.hasThumbnailElementOverlay()) {
                // The card layouts draw the progress bar with an element over the thumbnail.
                progress = Math.max(progress, progressOf(overlay.getThumbnailElementOverlay().getElement()
                        .getType().getComponentType().getModel().getLockupModel().getViewModel()
                        .getThumbnailBottomOverlayViewModel()));
            }
        }
        return progress;
    }

    private static float progressOf(ThumbnailBottomOverlayViewModel overlay) {
        return overlay.getProgressBar().getThumbnailOverlayProgressBarViewModel().getProgress();
    }

    private static void setProgress(String videoId, float progress) {
        // An element without progress is a video that was not watched, or a list that does not show the progress,
        // so the progress seen before is kept.
        if (progress > 0) {
            progressVideos.put(videoId, progress);
        }
    }

    // ------------------------------------------------------------------ liked videos

    private static void ensureLikedVideos() {
        if (likedFetching || !Settings.WATCHED_MARKER_LIKED.get() || AuthUtils.isNotLoggedIn()) {
            return;
        }
        final Map<String, String> requestHeader = AuthUtils.getRequestHeader();
        // The authorization changes over time, the visitor and the page (channel) of the account do not.
        final String account = Integer.toHexString((AuthUtils.getVisitorId() + '|'
                + requestHeader.get("X-Goog-PageId")).hashCode());
        final long now = SystemClock.elapsedRealtime();
        final long refreshMs = Math.max(1, Settings.WATCHED_MARKER_REFRESH_MINUTES.get()) * 60 * 1000L;
        final boolean accountChanged = likedAccount != null && !account.equals(likedAccount);
        if (!accountChanged && likedFetchTime != 0 && now - likedFetchTime < refreshMs) {
            return;
        }
        if (accountChanged) {
            likedVideos = Collections.emptySet();
            likedFullFetchEpoch = 0;
            likedCacheLoaded = false;
        }
        likedAccount = account;
        likedFetching = true;
        likedFetchTime = now;
        Utils.runOnBackgroundThread(() -> {
            try {
                if (!likedCacheLoaded) {
                    likedCacheLoaded = true;
                    loadLikedCache(account);
                    Utils.runOnMainThread(WatchedMarkerPatch::refreshMarkers);
                }
                final boolean full = likedVideos.isEmpty()
                        || System.currentTimeMillis() - likedFullFetchEpoch > FULL_REFRESH_MS;
                final Set<String> fetched = LikedVideosRequest.fetch(requestHeader, full ? null : likedVideos);
                if (fetched == null) {
                    // Tried again later.
                    likedFetchTime = now - refreshMs + RETRY_MS;
                } else {
                    Set<String> merged = full ? new HashSet<>() : new HashSet<>(likedVideos);
                    merged.addAll(fetched);
                    likedVideos = merged;
                    if (full) {
                        likedFullFetchEpoch = System.currentTimeMillis();
                    }
                    saveLikedCache(account, merged);
                }
            } catch (Exception ex) {
                Logger.printException(() -> "ensureLikedVideos failure", ex);
            } finally {
                Utils.runOnMainThread(() -> {
                    likedFetching = false;
                    refreshMarkers();
                });
            }
        });
    }

    private static File cacheFile() {
        return new File(Utils.getContext().getCacheDir(), CACHE_FILE_NAME);
    }

    private static void loadLikedCache(String account) {
        File file = cacheFile();
        if (!file.isFile()) {
            return;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            if (!String.valueOf(CACHE_VERSION).equals(reader.readLine())
                    || !account.equals(reader.readLine())) {
                return;
            }
            final long fullEpoch = Long.parseLong(reader.readLine());
            Set<String> videos = new HashSet<>();
            for (String line = reader.readLine(); line != null; line = reader.readLine()) {
                if (line.length() == 11) {
                    videos.add(line);
                }
            }
            likedVideos = videos;
            likedFullFetchEpoch = fullEpoch;
        } catch (Exception ex) {
            Logger.printInfo(() -> "Could not read the liked videos cache", ex);
        }
    }

    private static void saveLikedCache(String account, Set<String> videos) {
        try (FileWriter writer = new FileWriter(cacheFile())) {
            writer.write(CACHE_VERSION + "\n" + account + "\n" + likedFullFetchEpoch + "\n");
            for (String videoId : videos) {
                writer.write(videoId + "\n");
            }
        } catch (Exception ex) {
            Logger.printInfo(() -> "Could not write the liked videos cache", ex);
        }
    }

    // ------------------------------------------------------------------ state of a video

    private static Surface currentSurface() {
        if (PlayerType.getCurrent().isMaximizedOrFullscreen()) {
            return Surface.RELATED;
        }
        if (NavigationBar.isSearchBarActive()) {
            return Surface.SEARCH;
        }
        NavigationBar.NavigationButton button = NavigationBar.NavigationButton.getSelectedNavigationButton();
        if (button == NavigationBar.NavigationButton.HOME) {
            return Surface.HOME;
        }
        if (button == NavigationBar.NavigationButton.SUBSCRIPTIONS) {
            return Surface.SUBSCRIPTIONS;
        }
        return Surface.OTHER;
    }

    private static boolean isSurfaceEnabled(Surface surface) {
        return switch (surface) {
            case HOME -> Settings.WATCHED_MARKER_HOME.get();
            case SUBSCRIPTIONS -> Settings.WATCHED_MARKER_SUBSCRIPTIONS.get();
            case SEARCH -> Settings.WATCHED_MARKER_SEARCH.get();
            case RELATED -> Settings.WATCHED_MARKER_RELATED.get();
            case OTHER -> Settings.WATCHED_MARKER_OTHER.get();
        };
    }

    private static int thresholdPercent() {
        return Math.max(1, Math.min(100, Settings.WATCHED_MARKER_THRESHOLD.get()));
    }

    private static boolean isWatched(String videoId) {
        Float progress = progressVideos.get(videoId);
        return progress != null && progress * 100 >= thresholdPercent();
    }

    private static State getState(String videoId) {
        final boolean watched = Settings.WATCHED_MARKER_WATCHED.get() && isWatched(videoId);
        if (Settings.WATCHED_MARKER_LIKED.get() && likedVideos.contains(videoId)
                && (watched || !Settings.WATCHED_MARKER_LIKED_NEEDS_WATCHED.get())) {
            return State.LIKED;
        }
        return watched ? State.WATCHED : State.NONE;
    }

    // ------------------------------------------------------------------ cards

    /**
     * Injection point, called by {@link FeedVideoCardsPatch} in place of the calls of the like count badge,
     * so both badges are given every card and thumbnail.
     */
    public static void onCardLaidOutBadges(View host, @Nullable String videoId,
                                           @Nullable FeedViewCountPatch.ThumbnailFrame frame) {
        FeedEngagementCountsPatch.onCardLaidOut(host, videoId, frame);
        onCardLaidOut(host, videoId, frame);
    }

    /**
     * Injection point, called by {@link FeedVideoCardsPatch} on the main thread after a card or a thumbnail
     * is laid out. Same arguments as the other badges of the feed cards.
     *
     * @param videoId The video of the card, or null if the host is not a video card or its video is not known.
     * @param frame   Where the thumbnail is, or null to find it on the card.
     */
    public static void onCardLaidOut(View host, @Nullable String videoId,
                                     @Nullable FeedViewCountPatch.ThumbnailFrame frame) {
        if (!ENABLED) {
            return;
        }
        try {
            Marker marker = markers.get(host);
            State state = State.NONE;
            if (videoId != null && isSurfaceEnabled(currentSurface())
                    && !(host instanceof ComponentHost componentHost
                    && (FeedVideoCardsPatch.isInDialog(componentHost) || FeedVideoCardsPatch.isLiveVideo(videoId)))) {
                ensureLikedVideos();
                state = getState(videoId);
            }
            if (state == State.NONE) {
                if (marker != null) {
                    // While the card is laid out again, its video can be not found for a moment.
                    if (videoId == null && marker.confirmed && host instanceof ComponentHost componentHost
                            && FeedVideoCardsPatch.isRetryPending(componentHost)) {
                        return;
                    }
                    marker.detach(host);
                    markers.remove(host);
                }
                return;
            }
            if (marker == null) {
                marker = new Marker(host);
                markers.put(host, marker);
            }
            marker.frame = frame;
            marker.videoId = videoId;
            marker.confirmed = true;
            marker.state = state;
            marker.place(host);
        } catch (Exception ex) {
            Logger.printException(() -> "onCardLaidOut failure", ex);
        }
    }

    /**
     * Called on the main thread after the liked videos are fetched, or the cache is read.
     */
    private static void refreshMarkers() {
        try {
            for (Map.Entry<View, Marker> entry : new ArrayList<>(markers.entrySet())) {
                View host = entry.getKey();
                Marker marker = entry.getValue();
                if (host == null || marker == null || marker.videoId == null) {
                    continue;
                }
                marker.state = getState(marker.videoId);
                if (marker.state == State.NONE) {
                    marker.detach(host);
                    markers.remove(host);
                } else {
                    marker.place(host);
                }
            }
        } catch (Exception ex) {
            Logger.printException(() -> "refreshMarkers failure", ex);
        }
    }

    /**
     * Dark layer over the thumbnail, with the label. Drawn on the overlay of the card.
     */
    private static final class Marker extends Drawable implements View.OnAttachStateChangeListener {
        private final Paint dimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint labelBackgroundPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private final WeakReference<View> hostRef;
        private final float density;
        private final float scaledDensity;
        @Nullable
        FeedViewCountPatch.ThumbnailFrame frame;
        @Nullable
        String videoId;
        State state = State.NONE;
        /**
         * False after the card was detached, such as when the feed reuses it for another video.
         * Nothing is drawn until the card is checked again.
         */
        boolean confirmed = true;
        private boolean added;
        private float cornerRadius;

        Marker(View host) {
            hostRef = new WeakReference<>(host);
            host.addOnAttachStateChangeListener(this);
            density = host.getResources().getDisplayMetrics().density;
            scaledDensity = density * host.getResources().getConfiguration().fontScale;
            labelBackgroundPaint.setColor(LABEL_BACKGROUND_COLOR);
            textPaint.setColor(LABEL_TEXT_COLOR);
            textPaint.setTextAlign(Paint.Align.CENTER);
            // The font of the app, which is the custom font if the Custom font patch is used.
            textPaint.setTypeface(Typeface.DEFAULT_BOLD);
        }

        void place(View host) {
            Rect thumbnail = null;
            if (frame != null) {
                thumbnail = frame.thumbnail();
            } else if (host instanceof ComponentHost componentHost) {
                thumbnail = FeedViewCountPatch.findThumbnailFrame(componentHost).thumbnail();
            }
            if (thumbnail == null || thumbnail.isEmpty()) {
                removeFromOverlay(host);
                return;
            }
            // The thumbnails of the cards are inset and rounded. The ones of the classic layout are not.
            cornerRadius = host.getWidth() - thumbnail.width() > 0 ? DIM_CORNER_DP * density : 0;
            setBounds(thumbnail);
            if (!added) {
                host.getOverlay().add(this);
                added = true;
            }
            invalidateSelf();
        }

        void detach(View host) {
            host.removeOnAttachStateChangeListener(this);
            removeFromOverlay(host);
        }

        private void removeFromOverlay(View host) {
            if (added) {
                host.getOverlay().remove(this);
                added = false;
            }
        }

        @Override
        public void onViewAttachedToWindow(@NonNull View view) {
            try {
                // A card that shows the same video may not be laid out again.
                if (view instanceof ComponentHost host) {
                    FeedVideoCardsPatch.requestUpdate(host);
                }
            } catch (Exception ex) {
                Logger.printException(() -> "onViewAttachedToWindow failure", ex);
            }
        }

        @Override
        public void onViewDetachedFromWindow(@NonNull View view) {
            confirmed = false;
        }

        @Override
        public void draw(@NonNull Canvas canvas) {
            if (!confirmed || state == State.NONE) {
                return;
            }
            // The inline player shows its own buttons over the thumbnail.
            if (frame == null && hostRef.get() instanceof ComponentHost host
                    && FeedVideoCardsPatch.isCardPlayingInline(host)) {
                return;
            }
            Rect bounds = getBounds();
            if (bounds.isEmpty()) {
                return;
            }
            final int dim = Math.max(0, Math.min(90, Settings.WATCHED_MARKER_DIM.get()));
            dimPaint.setColor(0xFF000000);
            dimPaint.setAlpha(Math.round(255 * dim / 100f));
            rect.set(bounds);
            canvas.drawRoundRect(rect, cornerRadius, cornerRadius, dimPaint);

            final String label = str(state == State.LIKED
                    ? "morphe_watched_marker_liked" : "morphe_watched_marker_watched").toString();
            float textSize = LABEL_TEXT_SP * scaledDensity;
            textPaint.setTextSize(textSize);
            final float padX = LABEL_PADDING_HORIZONTAL_DP * density;
            final float padY = LABEL_PADDING_VERTICAL_DP * density;
            final float maxWidth = bounds.width() * 0.9f;
            float width = textPaint.measureText(label) + 2 * padX;
            if (width > maxWidth) {
                textSize *= maxWidth / width;
                textPaint.setTextSize(textSize);
                width = maxWidth;
            }
            Paint.FontMetrics metrics = textPaint.getFontMetrics();
            final float height = metrics.descent - metrics.ascent + 2 * padY;
            final float centerX = bounds.exactCenterX();
            final float centerY = bounds.exactCenterY();
            rect.set(centerX - width / 2, centerY - height / 2, centerX + width / 2, centerY + height / 2);
            canvas.drawRoundRect(rect, height / 2, height / 2, labelBackgroundPaint);
            canvas.drawText(label, centerX, centerY - (metrics.ascent + metrics.descent) / 2, textPaint);
        }

        @Override
        public void setAlpha(int alpha) {
        }

        @Override
        public void setColorFilter(@Nullable ColorFilter colorFilter) {
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
