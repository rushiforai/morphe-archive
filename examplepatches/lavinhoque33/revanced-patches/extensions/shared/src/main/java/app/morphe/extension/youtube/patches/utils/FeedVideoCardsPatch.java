/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/3758
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Modified by lavin33, 2026-12-04.
 * Modified by lavinhoque33, 2026-12-01.
 * Modified by lavinhoque33, 2026-10-29
 * Modified by lavinhoque33, 2026-12-04 and 2026-12-08
 */

package app.morphe.extension.youtube.patches.utils;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.graphics.Rect;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;

import androidx.annotation.GuardedBy;
import androidx.annotation.Nullable;

import com.facebook.litho.ComponentHost;
import com.facebook.litho.TextContent;

import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Objects;
import java.util.WeakHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.morphe.extension.shared.utils.ElementTemplates;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.ResourceUtils;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.patches.FeedVideoActionsPatch;
import app.morphe.extension.youtube.patches.GlassThumbnailBadgesPatch;
import app.morphe.extension.youtube.patches.PostImageDownloadPatch;
import app.morphe.extension.youtube.patches.components.ShortsElements;
import app.morphe.extension.youtube.patches.feed.FeedElementViewCounts;
import app.morphe.extension.youtube.patches.feed.FeedEngagementCountsPatch;
import app.morphe.extension.youtube.patches.feed.FeedViewCountPatch;
import app.morphe.extension.youtube.patches.feed.ShortsDurationPatch;
import app.morphe.extension.youtube.patches.queue.ThumbnailQueuePatch;
import app.morphe.extension.youtube.shared.PlayerType;
import app.morphe.extension.youtube.shared.VideoInformation;
import app.morphe.extension.youtube.settings.Settings;
import kotlin.Unit;

/**
 * Finds the full width video cards of the feeds, and the video id of each card.
 * <p>
 * Feed videos are drawn by Litho, so a card has no view of its own and does not know its video.
 * The root {@link ComponentHost} of a full width video is recognized by its shape:
 * a 16:9 thumbnail at the top and the texts of the video below it.
 * <p>
 * The element of a video includes its thumbnail url, which has the video id, and the texts the
 * card shows. When an element of a single video is parsed, its texts are mapped to its video id.
 * When a card is laid out, the texts it shows are looked up, and the video id most of the texts
 * belong to is the video of the card. Texts that more than one video shows, such as the name of
 * a channel, do not belong to any video.
 */
@SuppressWarnings("unused")
public final class FeedVideoCardsPatch {

    // The Watch later button of Feed video actions is hidden on cards whose video plays in the feed.
    // Mark as watched finds the video that the menu button of a card belongs to.
    private static final boolean ENABLED = FeedViewCountPatch.ENABLED || FeedEngagementCountsPatch.ENABLED
            || ShortsDurationPatch.ENABLED
            || Settings.FEED_WATCH_LATER_BUTTON.get() || PostImageDownloadPatch.ENABLED
            || Settings.MARK_AS_WATCHED_FLYOUT_BUTTON.get() || GlassThumbnailBadgesPatch.ENABLED;

    /**
     * A card must be as wide as a card of a grid of up to three columns, such as the feed in landscape.
     * Shelves are not used, as they are horizontal lists.
     */
    private static final float MIN_WIDTH_OF_SCREEN = 0.3f;
    public static final float THUMBNAIL_RATIO = 9f / 16f;
    /** Fade in of the badges drawn on the thumbnails. */
    public static final long BADGE_FADE_IN_MS = 100;
    private static final int MIN_WIDTH_DP = 240;

    /** Shorter texts, such as a duration, are shown by too many videos. */
    private static final int MIN_TEXT_LENGTH = 4;
    /** A text this long is almost always a title, and alone finds the video. */
    private static final int TITLE_TEXT_LENGTH = 20;
    /**
     * Texts that are kept. A video has tens of texts, such as its title, channel, view count,
     * accessibility labels and urls, so this is enough for the videos of a long feed.
     */
    private static final int MAX_TEXTS = 4000;

    /**
     * A card whose texts are not drawn yet, or whose video is not known yet, is checked again,
     * because its texts can be drawn without a layout of the card.
     */
    private static final int MAX_RETRIES = 3;
    private static final long RETRY_DELAY_MS = 500;
    /** Minimum time between scroll checks of partly visible cards. */
    private static final long SCROLL_CHECK_DELAY_MS = 50;

    /**
     * Result of {@link #findVideoIdByText(ComponentHost)} for a card whose texts are not drawn yet,
     * such as while the app returns from the background. Retry after the card mounts.
     */
    private static final String NOT_READY = "not_ready";

    /** Value of a text shown by more than one video. */
    private static final String AMBIGUOUS = "";

    /**
     * Result for a card without a duration on its thumbnail, such as a mix or a playlist,
     * which shows the thumbnail of its first video. Nothing is drawn on these cards.
     * Elements of videos can include playlist ids too, such as the mix a music video
     * starts, so only the duration decides. Never an 11 character video id.
     */
    private static final String PLAYLIST = "playlist";

    private static final Pattern THUMBNAIL_VIDEO_ID_PATTERN =
            Pattern.compile("/vi(?:_webp)?/([A-Za-z0-9_-]{11})/");

    private static final byte[] THUMBNAIL_PATH = "/vi".getBytes(StandardCharsets.US_ASCII);
    private static final byte[] SHORTS_KEY = ShortsElements.ITEM_PREFIX.getBytes(StandardCharsets.US_ASCII);

    /**
     * Delimiter of the parts of the accessibility description of a video card,
     * such as "Title - 12 minutes - Channel - 4.7M views - 2 days ago - play video".
     */
    private static final String DESCRIPTION_DELIMITER = " - ";

    /**
     * Invisible format characters, such as the ones the elements of the classic layout add
     * after the title (U+2060 to U+2064), which the card does not show.
     */
    private static final Pattern FORMAT_CHARACTERS_PATTERN = Pattern.compile("\\p{Cf}+");

    /** Text -> video id, or {@link #AMBIGUOUS}. Oldest texts are removed first. */
    @GuardedBy("itself")
    private static final Map<String, String> textVideoIds = Utils
            .createSizeRestrictedMap(MAX_TEXTS, true);

    /** Root host -> video of the card, of the cards laid out last. Used only on the main thread. */
    private static final Map<ViewGroup, String> cardVideoIds = Collections.synchronizedMap(
            new WeakHashMap<>());

    static {
        if (ENABLED) {
            // The inline player shows its buttons over the thumbnail, so what is drawn
            // on the thumbnail is hidden while the video of the card plays in the feed.
            PlayerType.getOnChange().addObserver(type -> {
                redrawCards();
                return Unit.INSTANCE;
            });
        }
    }

    /**
     * @return The video of a card that was laid out, or null if it is not known.
     */
    @Nullable
    public static String getCardVideoId(ViewGroup host) {
        String videoId = cardVideoIds.get(host);
        return PLAYLIST.equals(videoId) ? null : videoId;
    }

    /**
     * @return If the video plays in the feed, where the inline player shows its own buttons
     *         over the thumbnail, such as the mute and the captions buttons.
     */
    public static boolean isPlayingInline(@Nullable String videoId) {
        if (videoId == null || PlayerType.getCurrent() != PlayerType.INLINE_MINIMAL) {
            return false;
        }
        return videoId.equals(VideoInformation.getVideoId())
                || videoId.equals(VideoInformation.getPlayerResponseVideoId());
    }

    /**
     * @return If what is drawn on the thumbnail of the card is hidden now.
     */
    public static boolean isCardPlayingInline(ViewGroup host) {
        return isPlayingInline(getCardVideoId(host));
    }

    /**
     * @return If the card is a playlist or a mix, which nothing is drawn on.
     */
    public static boolean isPlaylistCard(ViewGroup host) {
        return PLAYLIST.equals(cardVideoIds.get(host));
    }

    static void bindVideo(ViewGroup root, @Nullable String videoId) {
        String previous = videoId == null ? cardVideoIds.remove(root) : cardVideoIds.put(root, videoId);
        if (previous != null && !previous.equals(videoId)) GlassThumbnailBadgesPatch.releaseInlineEffects(root);
    }

    private static void redrawCards() {
        Utils.runOnMainThread(() -> {
            try {
                GlassThumbnailBadgesPatch.releaseInlineEffects(null);
                if (ShortsDurationPatch.ENABLED) ShortsDurationPatch.playbackChanged();
                for (ViewGroup host : cardVideoIds.keySet()) {
                    if (host != null) {
                        host.invalidate();
                        FeedVideoActionsPatch.invalidateInlineQueueButton(host);
                    }
                }
            } catch (Exception ex) {
                Logger.printException(() -> "redrawCards failure", ex);
            }
        });
    }

    /**
     * Injection point.
     * Called when a video is loaded, such as the next video that plays in the feed.
     */
    public static void onVideoLoaded(String videoId) {
        if (ENABLED) {
            redrawCards();
        }
    }

    private FeedVideoCardsPatch() {
    }

    /**
     * @return If the bytes include the search bytes, such as an ASCII text of an element.
     */
    public static boolean contains(byte[] bytes, byte[] search) {
        final int last = bytes.length - search.length;
        outer:
        for (int i = 0; i <= last; i++) {
            for (int j = 0; j < search.length; j++) {
                if (bytes[i + j] != search[j]) {
                    continue outer;
                }
            }
            return true;
        }
        return false;
    }

    /**
     * @return The text as it's matched between an element and a card.
     */
    private static String normalizeText(CharSequence text) {
        return FORMAT_CHARACTERS_PATTERN.matcher(text).replaceAll("").trim();
    }

    private static boolean isVideoText(String text) {
        return text.length() >= MIN_TEXT_LENGTH
                && !text.contains("/vi")
                && !ElementTemplates.hasTemplate(text)
                && !text.startsWith("http")
                && !text.contains("://");
    }

    /**
     * Analyses of the elements of videos, and the texts added for videos, that did not run yet,
     * in the order they were added. The elements are parsed on the main thread while a list loads,
     * so they are analyzed on another thread, see {@link #awaitElementAnalyses()}.
     */
    @GuardedBy("itself")
    private static final ArrayDeque<Runnable> pendingAnalyses = new ArrayDeque<>();
    /** Number of analyses added, changed with the lock of {@link #pendingAnalyses}. */
    private static volatile long addedAnalyses;
    /** Number of analyses that ran, changed with {@link #analysisLock}. */
    private static volatile long finishedAnalyses;
    /** Held while an analysis runs, so the analyses run one at a time in the order they were added. */
    private static final Object analysisLock = new Object();
    private static final ExecutorService analysisExecutor = Executors.newSingleThreadExecutor(runnable -> {
        Thread thread = new Thread(runnable, "morphe-feed-elements");
        thread.setDaemon(true);
        return thread;
    });

    static void addAnalysis(Runnable analysis) {
        synchronized (pendingAnalyses) {
            pendingAnalyses.add(analysis);
            addedAnalyses++;
        }
        analysisExecutor.execute(FeedVideoCardsPatch::runNextAnalysis);
    }

    private static void runNextAnalysis() {
        synchronized (analysisLock) {
            Runnable analysis;
            synchronized (pendingAnalyses) {
                analysis = pendingAnalyses.poll();
            }
            if (analysis == null) {
                // Run already by a thread that reads what the analyses find.
                return;
            }
            try {
                analysis.run();
            } finally {
                finishedAnalyses++;
            }
        }
    }

    /**
     * Runs the analyses that were added before and did not run yet, on the current thread if they are not running.
     * Called before what the analyses find is read, so it's read as if each element was analyzed when it was parsed.
     */
    public static void awaitElementAnalyses() {
        if (Thread.holdsLock(analysisLock)) {
            // Read by an analysis, which finds what the analyses before it found.
            return;
        }
        final long added = addedAnalyses;
        while (finishedAnalyses < added) {
            runNextAnalysis();
        }
    }

    /**
     * Injection point.
     * <p>
     * Called when an element is parsed. The element is not changed.
     */
    public static byte[] onElementLoaded(byte[] bytes) {
        if (ENABLED) analyzeCard(bytes, ShortsDurationPatch.ENABLED);
        return bytes;
    }

    /** RenderNext and Litho share the result of parsing the actual model, not a template or filename guess. */
    static final class ShortsAnalysis {
        @Nullable volatile List<ShortsElements.Item> items;
    }

    @Nullable
    static ShortsAnalysis analyzeCard(@Nullable byte[] bytes, boolean includeShorts) {
        if (bytes == null) return null;
        boolean thumbnail = contains(bytes, THUMBNAIL_PATH);
        if (!thumbnail && (!includeShorts || !contains(bytes, SHORTS_KEY))) return null;
        if (!includeShorts) {
            addAnalysis(() -> analyzeElement(bytes, null));
            return null;
        }
        Object[] last = Objects.requireNonNull(lastElementText.get());
        if (last[2] == bytes) return (ShortsAnalysis) last[3];
        ShortsAnalysis analysis = new ShortsAnalysis();
        last[2] = bytes;
        last[3] = analysis;
        addAnalysis(() -> analyzeElement(bytes, analysis));
        return analysis;
    }

    private static void analyzeElement(byte[] bytes, @Nullable ShortsAnalysis analysis) {
        try {
            List<ProtoNode> root = ProtoNode.parse(bytes);
            if (root == null) {
                return;
            }
            List<ProtoNode> textNodes = ProtoNode.textNodes(root);
            if (analysis != null) {
                analysis.items = ShortsDurationPatch.elements().register(root, textNodes);
            }

            // Video id -> number of thumbnail urls, in the order they are found.
            Map<String, Integer> thumbnailCounts = new LinkedHashMap<>();
            String identifier = null;
            for (ProtoNode node : textNodes) {
                String text = node.getText();
                if (identifier == null && ElementTemplates.hasTemplate(text)) {
                    identifier = text;
                }
                if (!text.contains("/vi")) {
                    continue;
                }
                Matcher matcher = THUMBNAIL_VIDEO_ID_PATTERN.matcher(text);
                while (matcher.find()) {
                    thumbnailCounts.merge(matcher.group(1), 1, Integer::sum);
                }
            }
            if (thumbnailCounts.isEmpty()) {
                return;
            }
            String videoId = null;
            if (thumbnailCounts.size() == 1) {
                videoId = thumbnailCounts.keySet().iterator().next();
            } else if (thumbnailCounts.size() == 2 && identifier != null
                    && identifier.startsWith("video_lockup") && !identifier.contains("shelf")) {
                // A video with an attachment that shows another thumbnail, such as the song
                // of a music video. The video shows its thumbnail in more sizes.
                int best = 0;
                for (Map.Entry<String, Integer> entry : thumbnailCounts.entrySet()) {
                    if (entry.getValue() > best) {
                        best = entry.getValue();
                        videoId = entry.getKey();
                    }
                }
            }
            if (videoId == null) {
                // A shelf or another element of many videos.
                return;
            }

            if (FeedViewCountPatch.ENABLED) {
                // The view count of the newer cards is a part with the play icon, next to its text.
                FeedElementViewCounts.register(videoId, textNodes);
            }

            synchronized (textVideoIds) {
                for (ProtoNode node : textNodes) {
                    String text = normalizeText(node.getText());
                    if (!isVideoText(text)) {
                        continue;
                    }
                    String previous = textVideoIds.get(text);
                    if (previous == null) {
                        textVideoIds.put(text, videoId);
                    } else if (!previous.equals(videoId)) {
                        textVideoIds.put(text, AMBIGUOUS);
                    }
                }
            }
        } catch (Exception ex) {
            Logger.printException(() -> "onElementLoaded failure", ex);
        } finally {
            if (analysis != null && analysis.items == null) analysis.items = List.of();
        }
    }

    public static boolean isVideoShaped(ViewGroup host) {
        return isVideoShaped(host, MIN_WIDTH_OF_SCREEN);
    }

    /**
     * @param minWidthOfScreen Smallest width of the card, relative to the width of the screen.
     *                         Cards of a grid, such as in landscape, are narrower than the screen.
     */
    public static boolean isVideoShaped(ViewGroup host, float minWidthOfScreen) {
        final int width = host.getWidth();
        final float density = host.getResources().getDisplayMetrics().density;
        final int screenWidth = host.getResources().getDisplayMetrics().widthPixels;
        return width >= MIN_WIDTH_DP * density
                && width >= screenWidth * minWidthOfScreen
                && host.getHeight() >= width * THUMBNAIL_RATIO + 40 * density
                // Not the Shorts shelf, or the Shorts player.
                // Square thumbnails are used too, such as in the Music feed.
                && host.getHeight() <= width + MAX_BELOW_THUMBNAIL_DP * density;
    }

    /** Height of the texts of a video below its thumbnail, at most. */
    private static final int MAX_BELOW_THUMBNAIL_DP = 300;

    /** Depth of the views of a card that are searched for the thumbnail. */
    private static final int MAX_THUMBNAIL_SEARCH_DEPTH = 4;

    /**
     * @return The bottom of the thumbnail of a card, relative to the root host.
     *         Vertical videos show a taller thumbnail, so the height is not always 16:9.
     *         The thumbnail is the smallest view at the top of the card that is as wide as
     *         the card and at least as tall as a 16:9 thumbnail.
     */
    public static int getThumbnailBottom(ViewGroup root) {
        final int width = root.getWidth();
        final int minHeight = Math.round(width * THUMBNAIL_RATIO);
        final int bottom = findThumbnailBottom(root, 0, 0, width, minHeight, MAX_THUMBNAIL_SEARCH_DEPTH);
        return bottom == Integer.MAX_VALUE ? minHeight : bottom;
    }

    /**
     * @return The smallest bottom of a thumbnail shaped child, or {@link Integer#MAX_VALUE}
     *         if there is none.
     */
    private static int findThumbnailBottom(ViewGroup group, int left, int top,
                                           int width, int minHeight, int depth) {
        int best = Integer.MAX_VALUE;
        for (int i = 0, count = group.getChildCount(); i < count; i++) {
            View child = group.getChildAt(i);
            if (child.getVisibility() != View.VISIBLE) {
                continue;
            }
            final int childLeft = left + child.getLeft();
            final int childTop = top + child.getTop();
            if (childLeft != 0 || childTop != 0 || child.getWidth() != width) {
                continue;
            }
            if (child.getHeight() >= minHeight) {
                best = Math.min(best, child.getHeight());
            }
            if (depth > 1 && child instanceof ViewGroup childGroup) {
                best = Math.min(best, findThumbnailBottom(childGroup, childLeft, childTop,
                        width, minHeight, depth - 1));
            }
        }
        return best;
    }

    /**
     * Duration of a video, such as 4:05 or 1:02:33. Music videos show an icon before it,
     * which can be a character of the same text.
     */
    private static final Pattern DURATION_PATTERN =
            Pattern.compile("(?:^|[^\\p{L}\\p{N}])\\d{1,2}(?:[:.]\\d{2}){1,2}$");
    private static final int MAX_DURATION_TEXT_LENGTH = 12;

    private static final Pattern BADGE_PATTERN = Pattern.compile("^\\p{Lu}{2,12}$");

    private static final class LiveLabels {
        static final String LIVE = label("live_badge_text");
        static final String STREAM = label("lc_live_icon_text");

        private static String label(String key) {
            int id = ResourceUtils.getStringIdentifier(key);
            return id == 0 ? "" : ResourceUtils.getString(key);
        }
    }

    /**
     * @return If the text is a duration, such as 4:05, which is not a badge such as the live badge.
     */
    public static boolean isDurationText(String text) {
        return text.length() <= MAX_DURATION_TEXT_LENGTH && DURATION_PATTERN.matcher(text).find();
    }

    /**
     * @return If the text is a duration, such as 4:05, or a badge such as the live badge.
     */
    public static boolean isVideoBadgeText(String text) {
        if (isDurationText(text) || BADGE_PATTERN.matcher(text).matches()) return true;
        // Server-supplied badges can differ from the app translation and contain bidi controls.
        if (text.isEmpty() || text.length() > 32) return false;
        String label = normalizeText(text);
        if (label.isEmpty()) return false;
        return label.equals("قائم") || label.equals("مباشر") || label.equals("بث مباشر")
                || label.equals(LiveLabels.LIVE) || label.equals(LiveLabels.STREAM);
    }

    /**
     * Videos show their duration, or a badge such as the live badge, on the thumbnail.
     * Mixes, playlists and Shorts do not.
     */
    private static boolean hasVideoBadge(ComponentHost host) {
        TextContent textContent = host.getTextContent();
        if (textContent != null) {
            for (CharSequence text : textContent.getTextItems()) {
                if (text != null) {
                    if (isVideoBadgeText(normalizeText(text))) {
                        return true;
                    }
                }
            }
        }
        for (int i = 0, count = host.getChildCount(); i < count; i++) {
            if (host.getChildAt(i) instanceof ComponentHost child && hasVideoBadge(child)) {
                return true;
            }
        }
        return false;
    }

    private static void collectTexts(ComponentHost host, List<String> texts) {
        TextContent textContent = host.getTextContent();
        if (textContent != null) {
            for (CharSequence text : textContent.getTextItems()) {
                if (text != null) {
                    String item = normalizeText(text);
                    if (isVideoText(item) && !texts.contains(item)) {
                        texts.add(item);
                    }
                }
            }
        }
        for (int i = 0, count = host.getChildCount(); i < count; i++) {
            if (host.getChildAt(i) instanceof ComponentHost child) {
                collectTexts(child, texts);
            }
        }
    }

    @Nullable
    private static Activity findActivity(Context context) {
        while (context instanceof ContextWrapper wrapper) {
            if (context instanceof Activity activity) {
                return activity;
            }
            context = wrapper.getBaseContext();
        }
        return null;
    }

    /**
     * The share sheet and other bottom sheets are dialogs that can show the thumbnail and the texts
     * of the opened video, so they look like a card. Feeds are in the window of the activity.
     */
    public static boolean isInDialog(ViewGroup host) {
        Activity activity = findActivity(host.getContext());
        if (activity != null && activity.getWindow() != null) {
            View decorView = activity.getWindow().peekDecorView();
            if (decorView != null && host.getRootView() != decorView) {
                return true;
            }
        }
        return isInBottomSheet(host);
    }

    /**
     * Bottom sheets that are shown in the window of the activity.
     */
    private static boolean isInBottomSheet(View view) {
        ViewParent parent = view.getParent();
        while (parent instanceof View parentView) {
            final int id = parentView.getId();
            // Generated ids, which have no package, are not resources.
            if (id != View.NO_ID && (id >>> 24) != 0
                    && parentView.getResources().getResourceEntryName(id).contains("bottom_sheet")) {
                return true;
            }
            parent = parentView.getParent();
        }
        return false;
    }

    /**
     * @return If the view is a list that scrolls sideways, such as a shelf of videos.
     */
    public static boolean isHorizontalList(View view) {
        if (view instanceof ComponentHost) {
            return false;
        }
        String name = view.getClass().getName();
        return name.contains("RecyclerView") || name.contains("HorizontalScrollView")
                || name.contains("ViewPager")
                || view.canScrollHorizontally(1) || view.canScrollHorizontally(-1);
    }

    /**
     * A shelf shows many videos, and is shaped like a single video. The texts of its first video
     * would decide the video of the whole shelf, and stay when the shelf is scrolled.
     */
    public static boolean hasHorizontalList(ViewGroup group) {
        for (int i = 0, count = group.getChildCount(); i < count; i++) {
            View child = group.getChildAt(i);
            if (isHorizontalList(child)
                    || (child instanceof ViewGroup childGroup && hasHorizontalList(childGroup))) {
                return true;
            }
        }
        return false;
    }

    /**
     * @return The video of a full width video card, or null if it is not known.
     */
    @Nullable
    private static String findVideoIdByText(ComponentHost root) {
        List<String> texts = new ArrayList<>();
        collectTexts(root, texts);
        if (texts.isEmpty()) {
            return NOT_READY;
        }
        if (!hasVideoBadge(root)) {
            // A mix or a playlist, which shows a badge without a duration.
            return PLAYLIST;
        }

        Map<String, Integer> scores = new HashMap<>();
        awaitElementAnalyses();
        synchronized (textVideoIds) {
            for (String text : texts) {
                String videoId = textVideoIds.get(text);
                if (videoId == null || videoId.equals(AMBIGUOUS)) {
                    continue;
                }
                final int score = text.length() >= TITLE_TEXT_LENGTH ? 2 : 1;
                scores.merge(videoId, score, Integer::sum);
            }
        }

        // The texts of a mix or a playlist, which are never shared with a video.
        // A single short text can belong to an element of another video that was not seen.
        return findBestMatch(scores);
    }

    /** The label can be inset or not measured yet. The queue button's hit area does not constrain it. */
    @Nullable
    private static String modelBinding(ComponentHost host) {
        String found = ThumbnailQueuePatch.boundVideoId(host.getContentDescription());
        for (int i = 0; i < host.getChildCount(); i++) {
            if (!(host.getChildAt(i) instanceof ComponentHost child) || child.getVisibility() != View.VISIBLE) {
                continue;
            }
            String id = modelBinding(child);
            if (id == null) continue;
            if (AMBIGUOUS.equals(id) || (found != null && !found.equals(id))) return AMBIGUOUS;
            found = id;
        }
        return found;
    }

    /** Don't use stale mounted text while two card bindings coexist or a new binding awaits layout. */
    @Nullable
    public static String findVideoIdForAction(ComponentHost root) {
        if (!isVideoShaped(root) || hasHorizontalList(root)) return null;
        String previous = cardVideoIds.get(root);
        if (FeedEngagementCountsPatch.ENABLED) {
            String bound = modelBinding(root);
            if (bound != null) return !bound.isEmpty() && bound.equals(previous) ? bound : null;
        }
        String id = findVideoIdByText(root);
        if (PLAYLIST.equals(id)) return null;
        if (id == null || NOT_READY.equals(id)) id = findVideoIdByDescription(root);
        return previous == null || previous.equals(id) ? id : null;
    }

    /**
     * Litho draws only the part of a card that is shown, so a card that enters from the bottom
     * of the list shows its thumbnail before its texts, and its video is not known by its texts.
     * The accessibility description of the card is set already, and starts with the title,
     * such as "Title - 12 minutes - Channel - 4.7M views - 2 days ago - play video".
     *
     * @return The video of the card found by the start of its description, or null if not known.
     */
    @Nullable
    private static String findVideoIdByDescription(ComponentHost root) {
        CharSequence description = root.getContentDescription();
        if (description == null) {
            return null;
        }
        String text = description.toString();
        awaitElementAnalyses();
        synchronized (textVideoIds) {
            // A title can contain the delimiter too, so the longest start of the description
            // that is a text of a video is used.
            for (int end = text.lastIndexOf(DESCRIPTION_DELIMITER); end > 0;
                 end = text.lastIndexOf(DESCRIPTION_DELIMITER, end - 1)) {
                String videoId = textVideoIds.get(normalizeText(text.substring(0, end)));
                if (videoId != null) {
                    return videoId.equals(AMBIGUOUS) ? null : videoId;
                }
            }
        }
        return null;
    }

    /**
     * @param scores Match -> score of the texts that belong to it, where a long text scores 2.
     * @return The match with the highest score, or null if there is a tie
     *         or the best match has only a single short text.
     */
    @Nullable
    public static String findBestMatch(Map<String, Integer> scores) {
        String best = null;
        int bestScore = 0;
        boolean tie = false;
        for (Map.Entry<String, Integer> entry : scores.entrySet()) {
            final int score = entry.getValue();
            if (score > bestScore) {
                best = entry.getKey();
                bestScore = score;
                tie = false;
            } else if (score == bestScore) {
                tie = true;
            }
        }
        return tie || bestScore < 2 ? null : best;
    }

    @Nullable
    private static ComponentHost findRootHost(ComponentHost host) {
        ComponentHost root = null;
        ViewParent parent = host;
        while (parent instanceof ComponentHost componentHost) {
            root = componentHost;
            parent = componentHost.getParent();
        }
        return root;
    }

    /**
     * @return The root host of the card that contains the tapped view.
     */
    @Nullable
    public static ComponentHost findTappedRootHost(View sender) {
        ViewParent parent = sender instanceof ComponentHost host ? host : sender.getParent();
        while (parent instanceof View view && !(parent instanceof ComponentHost)) {
            parent = view.getParent();
        }
        return parent instanceof ComponentHost host ? findRootHost(host) : null;
    }

    /**
     * Root hosts with a layout change, which are checked once the layout pass is done.
     * The root host is a LithoView, which may not call the layout method of its super class,
     * so the layout of any host schedules its root host.
     */
    private static final Map<ViewGroup, Boolean> rootsToUpdate = Collections.synchronizedMap(
            new WeakHashMap<>());
    private static volatile boolean rootsUpdateScheduled;

    /** Only Litho cards whose badges were bound to a model marker, not the text fallback. */
    private static final Map<ComponentHost, String> markedBadgeOwners = new WeakHashMap<>();

    private static void clearMarkedBadges(ComponentHost root) {
        markedBadgeOwners.remove(root);
        FeedEngagementCountsPatch.onCardLaidOut(root, null);
        FeedViewCountPatch.onCardLaidOut(root, null, true);
    }

    /** Root host -> number of checks since its last layout. Used only on the main thread. */
    private static final Map<ViewGroup, Integer> retries = new WeakHashMap<>();

    /**
     * Partly visible roots whose content may mount without another layout.
     * All scroll state is used only on the main thread, and does not keep views or windows alive.
     */
    private static final Set<ViewGroup> scrollChecks = Collections.newSetFromMap(new WeakHashMap<>());
    private static final Map<ViewTreeObserver, Boolean> scrollObservers = new WeakHashMap<>();
    private static final Rect visibleRect = new Rect();
    private static boolean scrollCheckScheduled;

    private static final Runnable scrollCheckRunnable = () -> {
        scrollCheckScheduled = false;
        for (ViewGroup root : scrollChecks.toArray(new ViewGroup[0])) {
            if (root != null) {
                scheduleUpdate(root);
            }
        }
    };

    private static final ViewTreeObserver.OnScrollChangedListener scrollListener = () -> {
        if (!scrollCheckScheduled && !scrollChecks.isEmpty()) {
            scrollCheckScheduled = true;
            Utils.runOnMainThreadDelayed(scrollCheckRunnable, SCROLL_CHECK_DELAY_MS);
        }
    };

    private static void scheduleUpdate(ViewGroup root) {
        rootsToUpdate.put(root, Boolean.TRUE);
        if (!rootsUpdateScheduled) {
            rootsUpdateScheduled = true;
            Utils.runOnMainThread(updateRootsRunnable);
        }
    }

    /**
     * Checks a partly visible card again when the feed scrolls and Litho mounts more of its content.
     * Must be called on the main thread.
     */
    public static void scheduleScrollCheck(ViewGroup root) {
        if (!root.isAttachedToWindow()
                || (root.getLocalVisibleRect(visibleRect) && visibleRect.height() >= root.getHeight()
                && visibleRect.width() >= root.getWidth())) {
            return;
        }

        scrollChecks.add(root);
        ViewTreeObserver observer = root.getViewTreeObserver();
        if (observer.isAlive() && scrollObservers.put(observer, Boolean.TRUE) == null) {
            observer.addOnScrollChangedListener(scrollListener);
        }
    }

    /**
     * Checks a card again after a delay, and on scroll while only part of it is mounted.
     */
    public static void scheduleRetry(ViewGroup root) {
        scheduleScrollCheck(root);
        Integer count = retries.get(root);
        final int attempt = count == null ? 0 : count;
        if (attempt >= MAX_RETRIES) {
            return;
        }
        retries.put(root, attempt + 1);
        root.postDelayed(() -> {
            if (root.isAttachedToWindow()) {
                scheduleUpdate(root);
            }
        }, RETRY_DELAY_MS);
    }

    private static final Runnable updateRootsRunnable = () -> {
        rootsUpdateScheduled = false;
        try {
            ViewGroup[] roots = rootsToUpdate.keySet().toArray(new ViewGroup[0]);
            rootsToUpdate.clear();
            for (ViewGroup view : roots) {
                if (view == null) continue;
                if (!(view instanceof ComponentHost root)) {
                    scrollChecks.remove(view);
                    if (view.isAttachedToWindow()) NativeFeedCard.bind(view);
                    continue;
                }
                // Re-added below only while mounted content still needs another check.
                scrollChecks.remove(root);
                if (!root.isAttachedToWindow() || root.getParent() instanceof ComponentHost) {
                    continue;
                }
                if (ShortsDurationPatch.ENABLED) ShortsDurationPatch.layout(root, true);
                boolean candidate = isVideoShaped(root) && !hasHorizontalList(root);
                String binding = candidate && FeedEngagementCountsPatch.ENABLED ? modelBinding(root) : null;
                String videoId = binding;
                if (candidate && binding == null) videoId = findVideoIdByText(root);
                if (AMBIGUOUS.equals(videoId)) videoId = null;
                if (NOT_READY.equals(videoId)
                        || (videoId == null && candidate)
                        // When a card enters from above, its texts can mount before its duration.
                        // Do not leave it classified as a playlist once the thumbnail becomes visible.
                        || (PLAYLIST.equals(videoId)
                        && (!root.getLocalVisibleRect(visibleRect) || visibleRect.top > 0))) {
                    scheduleRetry(root);
                } else if (videoId != null && !videoId.equals(cardVideoIds.get(root))) {
                    // A known ID may still lack views. Do not restart its retry budget every pass.
                    retries.remove(root);
                }
                if (NOT_READY.equals(videoId)) {
                    // Nothing confirms the old card while the next one is mounting.
                    if (FeedEngagementCountsPatch.ENABLED && cardVideoIds.containsKey(root)) {
                        bindVideo(root, null);
                        clearMarkedBadges(root);
                    }
                    continue;
                }
                bindVideo(root, videoId);
                final String cardVideoId = PLAYLIST.equals(videoId) ? null : videoId;
                if (binding != null && cardVideoId != null) markedBadgeOwners.put(root, cardVideoId);
                else if (FeedEngagementCountsPatch.ENABLED) markedBadgeOwners.remove(root);
                GlassThumbnailBadgesPatch.onRootLaidOut(root);
                FeedViewCountPatch.onCardLaidOut(root, cardVideoId, binding != null);
                FeedEngagementCountsPatch.onCardLaidOut(root, cardVideoId);
                FeedVideoActionsPatch.onCardLaidOut(root, cardVideoId);
                PostImageDownloadPatch.onRootLaidOut(root);
            }
        } catch (Exception ex) {
            Logger.printException(() -> "updateRoots failure", ex);
        }
    };

    /**
     * Injection point.
     * Called after a host has laid out its children.
     */
    public static void onComponentHostLayout(ComponentHost host) {
        if (!ENABLED) {
            return;
        }
        try {
            ComponentHost root = findRootHost(host);
            if (root == null) {
                return;
            }
            requestUpdate(root);
        } catch (Exception ex) {
            Logger.printException(() -> "onComponentHostLayout failure", ex);
        }
    }

    /**
     * Checks the root host once the layout pass is done, such as after it was attached again.
     * Must be called on the main thread.
     */
    public static void requestUpdate(ViewGroup root) {
        // Litho can replace an attached card and draw in the same traversal, before the posted bind.
        // Detach both old overlays and the vote listener now, without touching the action binding.
        if (FeedEngagementCountsPatch.ENABLED && root instanceof ComponentHost host) {
            String previous = markedBadgeOwners.get(host);
            if (previous != null && !previous.equals(modelBinding(host))) clearMarkedBadges(host);
        }
        // A new layout can show another video, which is checked again as many times.
        if (ShortsDurationPatch.ENABLED) {
            ShortsDurationPatch.onRebind(root);
            if (root instanceof ComponentHost) ShortsDurationPatch.onLithoLayout(root);
        }
        retries.remove(root);
        scheduleUpdate(root);
    }
    private static final ThreadLocal<Object[]> lastElementText = ThreadLocal.withInitial(() -> new Object[4]);

    /**
     * The element hooks search every element on the main thread, while the page loads. Every byte is
     * one character in ISO-8859-1, so the bytes include some bytes when the string of the bytes includes
     * their string, which is searched in native code. That is much faster than a loop that is not compiled
     * yet, as when the app starts. The bytes of an element are a buffer of the app that is not changed,
     * and the hooks are called one after another for it, so the string is made once for all of them.
     *
     * @return The bytes as a string with one character for each byte.
     */
    public static String getElementText(byte[] bytes) {
        // Never null, as the thread local has an initial value.
        Object[] last = Objects.requireNonNull(lastElementText.get());
        if (last[0] != bytes) {
            last[1] = new String(bytes, StandardCharsets.ISO_8859_1);
            last[0] = bytes;
        }
        return (String) last[1];
    }

}
