/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/3786
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Modified by lavin33, 2026-12-04.
 * Modified by lavinhoque33, 2026-10-24
 * Modified by lavinhoque33, 2026-12-04 and 2026-12-08
 */

package app.morphe.extension.youtube.patches.feed;

import android.animation.ValueAnimator;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;


import java.lang.ref.WeakReference;
import java.text.NumberFormat;
import java.util.Map;
import java.util.WeakHashMap;

import app.morphe.extension.shared.returnyoutubedislike.requests.RYDVoteData;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.ResourceUtils;
import app.morphe.extension.youtube.patches.queue.ThumbnailQueuePatch;
import app.morphe.extension.youtube.patches.GlassThumbnailBadgesPatch;
import app.morphe.extension.youtube.patches.utils.FeedVideoCardsPatch;
import app.morphe.extension.youtube.patches.utils.NativeFeedCard;
import app.morphe.extension.youtube.returnyoutubedislike.ReturnYouTubeDislike;
import app.morphe.extension.youtube.settings.Settings;

/**
 * Shows the like count and the like ratio of feed videos at the right side of their thumbnails.
 * Part of the Return YouTube Dislike patch.
 * <p>
 * Feed videos do not include their like count, so it's fetched from the Return YouTube Dislike API,
 * with the same cache as the player. A video is fetched when its thumbnail is visible, and the counts
 * fade in once the fetch completes.
 * The counts are not clickable, so tapping them opens the video.
 * <p>
 * The counts are shown below each other at the right side of the thumbnail, just above the duration, or at
 * the position of the setting, see {@link FeedCountsPosition}. The other positions fall back to this one
 * where they do not fit, such as on small thumbnails, and in right to left languages.
 */
@SuppressWarnings("unused")
public final class FeedEngagementCountsPatch {

    private static boolean isPatchIncluded() {
        return false; // Modified during patching.
    }

    private static final boolean RYD_ENABLED = isPatchIncluded() && Settings.RYD_ENABLED.get();
    private static final boolean LIKE_COUNT = RYD_ENABLED && Settings.RYD_FEED_LIKE_COUNT.get();
    private static final boolean LIKE_RATIO = RYD_ENABLED && Settings.RYD_FEED_LIKE_RATIO.get();
    public static final boolean ENABLED = LIKE_COUNT || LIKE_RATIO;

    /**
     * Where the counts are shown on the thumbnails.
     */
    public enum FeedCountsPosition {
        /** Below each other at the right side of the thumbnail, just above the duration. */
        ABOVE_DURATION,
        /**
         * In one row at the bottom of the thumbnail, right after the view count badge, or where it would be.
         * The row continues the view count badge with a divider between them.
         */
        NEXT_TO_VIEW_COUNT,
        /** Below each other, at the middle of the right edge of the thumbnail, below the Watch later button. */
        MIDDLE_RIGHT,
        /** Below each other, at the top left corner of the thumbnail, below the queue button if it is shown. */
        TOP_LEFT
    }

    /** Read once, as changing the setting needs a restart. Not final, so the tests can set it. */
    private static FeedCountsPosition configuredPosition = ENABLED
            ? Settings.RYD_FEED_COUNTS_POSITION.get()
            : FeedCountsPosition.ABOVE_DURATION;

    /** Time between checks of a card that is not visible yet. */
    private static final long HIDDEN_RETRY_DELAY_MS = 400;
    /** Checks of a card that is not visible, before its fetch waits for the next layout. */
    private static final int MAX_HIDDEN_RETRIES = 10;

    /** Top margin of a thumbnail that is too small to fit the badge above the duration. */
    private static final int MARGIN_DP = 10;
    /** Same as the duration badge and the Watch later button, so their right edges line up. */
    private static final int RIGHT_MARGIN_DP = 8;
    /** Space between the badge and the duration badge below it. */
    private static final int DURATION_GAP_DP = 4;
    /** Height of the duration badge, which is 20 dp and 8 dp above the bottom, plus a gap. */
    private static final int ABOVE_DURATION_DP = 8 + 20 + DURATION_GAP_DP;
    private static final int PADDING_DP = 6;
    private static final int CORNER_RADIUS_DP = 8;
    private static final int ICON_DP = 16;
    private static final int GAP_DP = 3;
    private static final int BAR_HEIGHT_DP = 3;
    private static final int MIN_WIDTH_DP = 34;
    private static final float COUNT_TEXT_SP = 11f;
    private static final float RATIO_TEXT_SP = 10f;
    /**
     * Thumbnails narrower than this part of the smallest side of the screen, such as of the rows of a playlist,
     * show only the like count in the row next to the view count, as the like ratio does not fit next to
     * the duration. The thumbnails of the videos of a channel are wider, and show both.
     */
    private static final float MAX_SMALL_THUMBNAIL_OF_SCREEN = 0.4f;
    /**
     * Space from the top of the thumbnail taken by the Watch later button at its top right and the queue button
     * at its top left: both are 34 dp at 10 dp from the edges, with a gap below them.
     */
    private static final int TOP_BUTTON_CLEARANCE_DP = 10 + 34 + 4;

    /** The row next to the view count, see {@link FeedCountsPosition#NEXT_TO_VIEW_COUNT}. */
    private static final int ROW_PADDING_DP = 5;
    /** Space at each side of the divider between the view count and the like count, as seen. */
    private static final int ROW_DIVIDER_SPACE_DP = 5;
    /** Space around the shape of the like icon, relative to its size, as the icon is 20 of 24 dp wide. */
    private static final float ROW_ICON_INSET_OF_SIZE = 2f / 24;
    /**
     * Smaller text sizes tried, relative to the text size of the view count, if the row does not fit
     * on the thumbnail.
     */
    private static final float[] ROW_TEXT_SCALES = {1f, 0.9f, 0.8f};
    private static final float ROW_DIVIDER_WIDTH_DP = 1f;
    /** Height of the divider, relative to the height of the row. */
    private static final float ROW_DIVIDER_OF_HEIGHT = 0.5f;
    /** Space between the like count and the like bar. */
    private static final int ROW_GROUP_GAP_DP = 6;
    private static final int ROW_BAR_WIDTH_DP = 3;
    /** Size of the like icon, which has some space around it, relative to the text size. */
    private static final float ROW_ICON_OF_TEXT = 1.15f;
    /** Height of the like bar, relative to the text size. */
    private static final float ROW_BAR_OF_TEXT = 0.85f;
    /** Height of the row if neither the view count badge nor the duration badge is found. */
    private static final int ROW_FALLBACK_HEIGHT_DP = 20;
    private static final int ROW_MIN_HEIGHT_DP = 12;
    private static final int DIVIDER_COLOR = 0x80FFFFFF;

    /** A little darker than the duration badge, for the smaller texts. */
    private static final int BACKGROUND_COLOR = 0xA6000000;
    private static final int TEXT_COLOR = 0xFFFFFFFF;
    private static final int LIKE_BAR_COLOR = 0xFF2BA640;
    private static final int DISLIKE_BAR_COLOR = 0xFFE53935;

    /** The rounded icon of the like button, which older versions such as YouTube 20.05 do not have. */
    private static final String ROUNDED_LIKE_ICON = "yt_outline_experimental_thumb_up_black_24";

    private static final Handler handler = new Handler(Looper.getMainLooper());
    private static final Rect visible = new Rect();

    /** Root hosts that show the counts of a video. Used only on the main thread. */
    private static final Map<ViewGroup, CountsBadge> badges = new WeakHashMap<>();

    @Nullable
    private static Drawable likeIcon;
    private static boolean likeIconLoaded;

    @Nullable
    private static NumberFormat percentFormat;

    private FeedEngagementCountsPatch() {
    }

    @Nullable
    private static Drawable getLikeIcon() {
        if (!likeIconLoaded) {
            likeIconLoaded = true;
            Drawable icon = ResourceUtils.getDrawable(ResourceUtils.getDrawableIdentifier(ROUNDED_LIKE_ICON) != 0
                    ? ROUNDED_LIKE_ICON
                    : "yt_outline_thumb_up_black_24");
            if (icon == null) {
                icon = ResourceUtils.getDrawable("yt_delhi_thumbs_up_not_filled_24dp");
            }
            if (icon != null) {
                icon = icon.mutate();
                icon.setColorFilter(new PorterDuffColorFilter(TEXT_COLOR, PorterDuff.Mode.SRC_IN));
            }
            likeIcon = icon;
        }
        return likeIcon;
    }

    private static String formatPercent(float fraction) {
        if (percentFormat == null) {
            percentFormat = NumberFormat.getPercentInstance();
            percentFormat.setMaximumFractionDigits(0);
        }
        return percentFormat.format(fraction);
    }

    /**
     * The positions next to the view count and at the edges of the thumbnail are for left to right languages,
     * as the view count badge and the duration badge are placed from the left and the right.
     */
    private static FeedCountsPosition getPosition(ViewGroup host) {
        return host.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL
                ? FeedCountsPosition.ABOVE_DURATION
                : configuredPosition;
    }

    private static boolean isSmallThumbnail(ViewGroup host, @Nullable Rect thumbnail) {
        DisplayMetrics metrics = host.getResources().getDisplayMetrics();
        final int width = thumbnail != null ? thumbnail.width() : host.getWidth();
        return width < Math.min(metrics.widthPixels, metrics.heightPixels) * MAX_SMALL_THUMBNAIL_OF_SCREEN;
    }

    /**
     * Called by {@link FeedVideoCardsPatch} on the main thread after a root host is laid out.
     *
     * @param videoId The video of the card, or null if the host is not a video card
     *                or its video is not known.
     */
    public static void onCardLaidOut(ViewGroup host, @Nullable String videoId) {
        if (!ENABLED) {
            return;
        }
        if (!Settings.RYD_ENABLED.get() || (videoId != null && FeedVideoCardsPatch.isInDialog(host))) {
            videoId = null;
        }
        CountsBadge badge = badges.get(host);
        if (videoId == null) {
            if (badge != null) {
                badge.detach(host);
                badges.remove(host);
            }
            return;
        }
        if (badge == null) {
            badge = new CountsBadge(host);
            badges.put(host, badge);
        }
        badge.bind(host, videoId);
    }

    /**
     * Dark rounded badge with the like count and the like ratio, drawn on the overlay of the card.
     */
    private static final class CountsBadge extends Drawable implements View.OnAttachStateChangeListener {
        private final Paint backgroundPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint countPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint ratioPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        /** Texts of the row next to the view count, with the font of the view count. */
        private final Paint rowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint dividerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path backgroundPath = new Path();
        private final float[] radii = new float[8];
        private final RectF rect = new RectF();
        @Nullable
        private final GlassThumbnailBadgesPatch.Glass glass = GlassThumbnailBadgesPatch.ENABLED
                ? new GlassThumbnailBadgesPatch.Glass() : null;
        private final float density;
        private final WeakReference<ViewGroup> hostRef;

        @Nullable
        private String videoId;
        @Nullable
        private String countText;
        /** The like ratio of the video. */
        @Nullable
        private String videoRatioText;
        /** The like ratio, if shown on this thumbnail, see {@link #MAX_SMALL_THUMBNAIL_OF_SCREEN}. */
        @Nullable
        private String ratioText;
        private float likeFraction = -1;
        private boolean added;
        @Nullable
        private Runnable pendingFetch;
        @Nullable
        private ReturnYouTubeDislike request;
        private final Runnable onCountsChanged = this::publishCounts;
        private int renderedRevision;
        private int alpha = 255;
        @Nullable
        private ValueAnimator fadeIn;
        /**
         * False after the card was detached, such as when the feed reuses it for another video.
         * Nothing is drawn until the card is checked again, so the counts of the previous video
         * are not shown on the next one.
         */
        private boolean confirmed = true;
        /** If the badge is the row next to the view count, see {@link FeedCountsPosition#NEXT_TO_VIEW_COUNT}. */
        private boolean row;
        /** If the row continues the view count badge, with a divider between them. */
        private boolean joined;
        /** Where the content of the row starts, and the divider is, relative to the left of the row. */
        private float rowContentLeft;
        private float rowDividerX;


        CountsBadge(ViewGroup host) {
            hostRef = new WeakReference<>(host);
            host.addOnAttachStateChangeListener(this);
            density = host.getResources().getDisplayMetrics().density;
            final float scaledDensity = density * host.getResources().getConfiguration().fontScale;

            backgroundPaint.setColor(BACKGROUND_COLOR);

            countPaint.setColor(TEXT_COLOR);
            countPaint.setTextAlign(Paint.Align.CENTER);
            countPaint.setTypeface(Typeface.DEFAULT_BOLD);
            countPaint.setTextSize(COUNT_TEXT_SP * scaledDensity);

            ratioPaint.setColor(TEXT_COLOR);
            ratioPaint.setTextAlign(Paint.Align.CENTER);
            ratioPaint.setTextSize(RATIO_TEXT_SP * scaledDensity);

            rowPaint.setColor(TEXT_COLOR);
            rowPaint.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));

            dividerPaint.setColor(DIVIDER_COLOR);
            dividerPaint.setStrokeWidth(ROW_DIVIDER_WIDTH_DP * density);
        }

        private int px(float dp) {
            return Math.round(dp * density);
        }

        void bind(ViewGroup host, String newVideoId) {
            confirmed = true;
            if (!newVideoId.equals(videoId)) {
                stopObserving();
                clearCounts();
                videoId = newVideoId;
            }
            if (request != null && request.isFailedAndExpired()) {
                stopObserving();
            }

            if (host.isAttachedToWindow() && request == null) {
                ReturnYouTubeDislike cached = ReturnYouTubeDislike.getFetchForVideoIdOrNull(newVideoId);
                if (cached != null || thumbnailVisible(host)) {
                    cancelPendingFetch();
                    observe(cached != null ? cached : ReturnYouTubeDislike.getFetchForVideoId(newVideoId));
                } else if (host.isShown()) {
                    FeedVideoCardsPatch.scheduleScrollCheck(host);
                } else {
                    requestFetch(0);
                }
            } else if (request != null && host.isAttachedToWindow() && currentModel(host)) {
                // A same-video metadata update can invalidate the old model just as votes arrive.
                // The callback cannot publish then, and retaining its listener won't replay it.
                consumeRevision(request);
            }
            place(host);
        }

        private void clearCounts() {
            countText = null;
            videoRatioText = null;
            ratioText = null;
            likeFraction = -1;
            endFadeIn();
        }

        private void observe(ReturnYouTubeDislike fetch) {
            request = fetch;
            fetch.addDataListener(onCountsChanged);
            // A cache hit is rendered immediately, with no fade or extra queued task.
            renderedRevision = fetch.getRevision();
            RYDVoteData votes = fetch.getFetchedVotes();
            if (votes != null) {
                setData(votes);
            }
        }

        private static boolean thumbnailVisible(ViewGroup host) {
            if (!host.isShown() || !host.getLocalVisibleRect(visible)) return false;
            if (visible.height() == host.getHeight() && visible.width() == host.getWidth()) return true;

            Rect thumbnail = FeedViewCountPatch.findThumbnailFrame(host).mountedThumbnail;
            return thumbnail == null ? visible.top < FeedVideoCardsPatch.getThumbnailBottom(host)
                    : Rect.intersects(visible, thumbnail);
        }

        /**
         * Fetches the video now, or once the card is visible.
         */
        private void requestFetch(int attempt) {
            ViewGroup host = hostRef.get();
            if (host == null || !host.isAttachedToWindow() || pendingFetch != null || request != null) {
                return;
            }
            if (!Settings.RYD_ENABLED.get()) return;
            if (host.isShown()) {
                // Re-read the card's current binding before starting a deferred request.
                FeedVideoCardsPatch.requestUpdate(host);
                return;
            }
            if (attempt >= MAX_HIDDEN_RETRIES) {
                return;
            }
            Runnable retry = () -> {
                pendingFetch = null;
                requestFetch(attempt + 1);
            };
            pendingFetch = retry;
            handler.postDelayed(retry, HIDDEN_RETRY_DELAY_MS);
        }

        private void cancelPendingFetch() {
            if (pendingFetch != null) {
                handler.removeCallbacks(pendingFetch);
                pendingFetch = null;
            }
        }

        private void stopObserving() {
            cancelPendingFetch();
            if (request != null) {
                request.removeDataListener(onCountsChanged);
                request = null;
            }
        }

        // A native worker can commit the next card before its posted UI update reaches this badge.
        private boolean currentModel(ViewGroup host) {
            return !(host instanceof NativeFeedCard.Owner)
                    || (videoId != null && videoId.equals(NativeFeedCard.id(host)));
        }

        private void publishCounts() {
            ViewGroup host = hostRef.get();
            ReturnYouTubeDislike fetch = request;
            if (host == null || fetch == null || !confirmed || !host.isAttachedToWindow()
                    || !Settings.RYD_ENABLED.get()
                    || badges.get(host) != this || !fetch.getVideoId().equals(videoId) || !currentModel(host)) {
                return;
            }

            if (consumeRevision(fetch)) place(host);
        }

        private boolean consumeRevision(ReturnYouTubeDislike fetch) {
            int revision = fetch.getRevision();
            if (renderedRevision == revision) return false;
            renderedRevision = revision;

            RYDVoteData votes = fetch.getFetchedVotes();
            if (votes == null) return false;
            boolean wasEmpty = !hasContent();
            setData(votes);
            if (wasEmpty && hasContent()) startFadeIn();
            return true;
        }

        private void startFadeIn() {
            endFadeIn();
            ValueAnimator animator = ValueAnimator.ofInt(0, 255);
            // Counts already in the cache are shown at once.
            animator.setDuration(FeedVideoCardsPatch.BADGE_FADE_IN_MS);
            animator.addUpdateListener(animation -> setAlpha((int) animation.getAnimatedValue()));
            fadeIn = animator;
            setAlpha(0);
            animator.start();
        }

        /**
         * Ends the fade in, so the counts are fully shown.
         */
        private void endFadeIn() {
            if (fadeIn != null) {
                ValueAnimator animator = fadeIn;
                fadeIn = null;
                animator.end();
            }
        }

        private void setData(RYDVoteData data) {
            countText = LIKE_COUNT ? ReturnYouTubeDislike.formatLikeCount(data.getLikeCount()) : null;

            final long votes = data.getLikeCount() + data.getDislikeCount();
            final float fraction = data.getLikePercentage();
            if (LIKE_RATIO && votes > 0 && fraction >= 0 && fraction <= 1) {
                likeFraction = fraction;
                videoRatioText = formatPercent(fraction);
            } else {
                likeFraction = -1;
                videoRatioText = null;
            }
        }

        @SuppressWarnings("BooleanMethodIsAlwaysInverted")
        private boolean hasContent() {
            return countText != null || videoRatioText != null;
        }

        /**
         * Places the badge at the position of the setting, or else at the right side of the thumbnail,
         * just above the duration.
         */
        void place(ViewGroup host) {
            if (!hasContent()) {
                // Nothing to show yet, or the fetch failed. A pending fetch is kept.
                removeFromOverlay(host);
                return;
            }

            // Cards of some layouts show the thumbnail inset from their edges, such as the shelves
            // of a channel, or below other content, such as the video of a channel post.
            // So the badge is placed from the duration badge, or else from the thumbnail.
            FeedViewCountPatch.ThumbnailFrame frame = FeedViewCountPatch.findThumbnailFrame(host);
            final Rect duration = frame.duration;
            final Rect thumbnail = frame.thumbnail;

            final FeedCountsPosition position = getPosition(host);
            ratioText = videoRatioText;
            if (position == FeedCountsPosition.NEXT_TO_VIEW_COUNT) {
                // The smallest thumbnails, such as of the rows of a playlist, show only the like count.
                ratioText = LIKE_COUNT && isSmallThumbnail(host, thumbnail) ? null : videoRatioText;
                if (placeRow(host, frame)) {
                    return;
                }
                ratioText = videoRatioText;
            }
            row = false;
            setJoined(host, false);

            final int padding = px(PADDING_DP);
            final int gap = px(GAP_DP);
            Paint.FontMetrics countMetrics = countPaint.getFontMetrics();
            Paint.FontMetrics ratioMetrics = ratioPaint.getFontMetrics();

            float contentWidth = px(ICON_DP);
            float contentHeight = 0;
            if (countText != null) {
                contentWidth = Math.max(contentWidth, countPaint.measureText(countText));
                contentHeight += px(ICON_DP) + gap + (countMetrics.descent - countMetrics.ascent);
            }
            if (ratioText != null) {
                contentWidth = Math.max(contentWidth, ratioPaint.measureText(ratioText));
                if (contentHeight > 0) {
                    contentHeight += gap * 2;
                }
                contentHeight += px(BAR_HEIGHT_DP) + gap + (ratioMetrics.descent - ratioMetrics.ascent);
            }

            final int width = Math.max(px(MIN_WIDTH_DP), Math.round(contentWidth) + padding * 2);
            final int height = Math.round(contentHeight) + padding * 2;

            final int right;
            final int bottom;
            final int thumbnailLeft;
            final int thumbnailTop;
            if (duration != null) {
                right = duration.right;
                bottom = duration.top - px(DURATION_GAP_DP);
                if (thumbnail != null && thumbnail.top < duration.top) {
                    thumbnailLeft = thumbnail.left;
                    thumbnailTop = thumbnail.top;
                } else {
                    // Thumbnails are centered on the card, and at least 16:9.
                    final int thumbnailRight = duration.right + px(RIGHT_MARGIN_DP);
                    final int thumbnailWidth = thumbnailRight - Math.max(0, host.getWidth() - thumbnailRight);
                    thumbnailLeft = thumbnailRight - thumbnailWidth;
                    thumbnailTop = duration.bottom + px(RIGHT_MARGIN_DP)
                            - Math.round(thumbnailWidth * FeedVideoCardsPatch.THUMBNAIL_RATIO);
                }
            } else if (thumbnail != null) {
                right = thumbnail.right - px(RIGHT_MARGIN_DP);
                bottom = thumbnail.bottom - px(ABOVE_DURATION_DP);
                thumbnailLeft = thumbnail.left;
                thumbnailTop = thumbnail.top;
            } else {
                right = host.getWidth() - px(RIGHT_MARGIN_DP);
                bottom = FeedVideoCardsPatch.getThumbnailBottom(host) - px(ABOVE_DURATION_DP);
                thumbnailLeft = 0;
                thumbnailTop = 0;
            }

            if (!setEdgeBounds(position, thumbnailLeft, thumbnailTop, right, bottom, width, height)) {
                final int top = Math.max(thumbnailTop + px(MARGIN_DP), bottom - height);
                setBounds(right - width, top, right, top + height);
            }
            if (!added) {
                host.getOverlay().add(this);
                added = true;
            }
            invalidateSelf();
        }

        /**
         * Places the badge at the middle of the right edge of the thumbnail, or at its top left corner,
         * if the position is one of them and the badge fits there, between the top of the thumbnail
         * and the row of the duration, without overlapping the buttons at the top corners.
         *
         * @param right Where the badge ends at the default position, which has the same space from the edge.
         * @param bottom Where the badge must end at most, which is above the row of the duration.
         * @return If the badge is placed.
         */
        private boolean setEdgeBounds(FeedCountsPosition position, int thumbnailLeft, int thumbnailTop,
                                      int right, int bottom, int width, int height) {
            final int top;
            final int left;
            if (position == FeedCountsPosition.MIDDLE_RIGHT) {
                final int minTop = thumbnailTop + px(TOP_BUTTON_CLEARANCE_DP);
                // The bottom of the thumbnail is about as far below the row of the duration as the duration badge.
                final int middle = (thumbnailTop + bottom + px(ABOVE_DURATION_DP)) / 2;
                top = Math.max(minTop, Math.min(bottom - height, middle - height / 2));
                left = right - width;
            } else if (position == FeedCountsPosition.TOP_LEFT) {
                top = thumbnailTop + px(ThumbnailQueuePatch.isEnabled() ? TOP_BUTTON_CLEARANCE_DP : MARGIN_DP);
                left = thumbnailLeft + px(RIGHT_MARGIN_DP);
            } else {
                return false;
            }
            if (top + height > bottom) {
                return false;
            }

            setBounds(left, top, left + width, top + height);
            return true;
        }

        /**
         * Places the badge as one row at the bottom of the thumbnail, right after the view count badge,
         * or where the view count badge would be if it is not shown.
         *
         * @return If the badge is placed or waits, or false if the row does not fit on the thumbnail.
         */
        private boolean placeRow(ViewGroup host, FeedViewCountPatch.ThumbnailFrame frame) {
            final Rect thumbnail = frame.thumbnail;
            // The host of the whole thumbnail can draw the duration, so where it is is estimated,
            // and the row does not overlap it.
            Rect duration = frame.duration;
            if (duration == null && thumbnail != null && frame.durationText != null) {
                duration = FeedViewCountPatch.estimateDurationBadge(host, thumbnail, frame.durationText);
            }
            final int thumbnailLeft = thumbnail != null ? thumbnail.left : 0;
            final int thumbnailRight = thumbnail != null ? thumbnail.right : host.getWidth();
            final Rect viewCount = FeedViewCountPatch.getBadgeBounds(host);
            if (viewCount == null && FeedViewCountPatch.isViewCountPending(host)) {
                // The view count is shown once the texts below the title are shown, so the row waits for it,
                // instead of being shown alone and then moving next to it.
                removeFromOverlay(host);
                return true;
            }

            // Same height and bottom as the view count badge and the duration badge.
            final int top;
            final int bottom;
            if (viewCount != null) {
                top = viewCount.top;
                bottom = viewCount.bottom;
            } else if (duration != null) {
                top = duration.top;
                bottom = duration.bottom;
            } else {
                final int thumbnailBottom = thumbnail != null
                        ? thumbnail.bottom
                        : FeedVideoCardsPatch.getThumbnailBottom(host);
                bottom = thumbnailBottom - px(RIGHT_MARGIN_DP);
                top = bottom - px(ROW_FALLBACK_HEIGHT_DP);
            }
            final int height = bottom - top;
            if (height < px(ROW_MIN_HEIGHT_DP)) {
                return false;
            }

            final float textSize = FeedViewCountPatch.getBadgeTextSize(host, height);
            // The row does not overlap the duration badge, or the edge of the thumbnail.
            final int limit = duration != null
                    ? duration.left - px(DURATION_GAP_DP)
                    : thumbnailRight - px(RIGHT_MARGIN_DP);

            // Right after the view count badge.
            if (viewCount != null && setRow(host, textSize, true, viewCount.right, top, bottom, limit)) {
                return true;
            }

            // Where the view count badge would be, if it is not shown, with the same space from the edge.
            if (viewCount == null) {
                final int margin = duration != null
                        ? Math.max(0, thumbnailRight - duration.right) + px(FeedViewCountPatch.EXTRA_LEFT_MARGIN_DP)
                        : px(RIGHT_MARGIN_DP + FeedViewCountPatch.EXTRA_LEFT_MARGIN_DP);
                for (float scale : ROW_TEXT_SCALES) {
                    if (setRow(host, textSize * scale, false, thumbnailLeft + margin, top, bottom, limit)) {
                        return true;
                    }
                }
            }
            return false;
        }

        /**
         * Places the row if it fits.
         *
         * @param left Where the row starts.
         * @param limit Where the row must end at most.
         * @return If the row fits.
         */
        private boolean setRow(ViewGroup host, float textSize, boolean join,
                               int left, int top, int bottom, int limit) {
            rowPaint.setTextSize(textSize);
            final int right = left + Math.round(measureRow(join));
            if (right > limit) {
                return false;
            }

            row = true;

            setBounds(left, top, right, bottom);
            setJoined(host, join);
            if (!added) {
                host.getOverlay().add(this);
                added = true;
            }
            invalidateSelf();
            return true;
        }

        /**
         * Measures the row next to the view count, with the text size set to {@link #rowPaint},
         * and sets where its content and its divider are.
         *
         * @return The width of the row.
         */
        private float measureRow(boolean withDivider) {
            final float textSize = rowPaint.getTextSize();
            final int gap = px(GAP_DP);
            final float iconSize = Math.round(textSize * ROW_ICON_OF_TEXT);

            float content = 0;
            if (countText != null) {
                content += iconSize + gap + rowPaint.measureText(countText);
            }
            if (ratioText != null) {
                if (countText != null) {
                    content += px(ROW_GROUP_GAP_DP);
                }
                content += px(ROW_BAR_WIDTH_DP) + gap + rowPaint.measureText(ratioText);
            }

            final int padding = px(ROW_PADDING_DP);
            if (!withDivider) {
                rowContentLeft = padding;
                return padding * 2 + content;
            }

            // The same space is seen at each side of the divider. The view count badge has its padding
            // before the divider, and the like icon has some space around its shape after it.
            final float space = px(ROW_DIVIDER_SPACE_DP);
            final float dividerWidth = ROW_DIVIDER_WIDTH_DP * density;
            final float viewCountSide = Math.max(0, space - px(FeedViewCountPatch.PADDING_DP));
            final float contentSide = Math.max(0, space - (countText != null ? iconSize * ROW_ICON_INSET_OF_SIZE : 0));
            rowDividerX = viewCountSide + dividerWidth / 2;
            rowContentLeft = viewCountSide + dividerWidth + contentSide;
            return rowContentLeft + content + padding;
        }

        /**
         * Sets if the view count badge is continued by this badge. Always passed on, as the view count badge
         * can be created again, such as when its card shows another video.
         */
        private void setJoined(ViewGroup host, boolean joined) {
            this.joined = joined;
            FeedViewCountPatch.setBadgeJoined(host, joined);
        }

        void detach(ViewGroup host) {
            host.removeOnAttachStateChangeListener(this);
            stopObserving();
            clearCounts();
            removeFromOverlay(host);
        }

        @Override
        public void onViewAttachedToWindow(@NonNull View view) {
            try {
                // A card that shows the same video may not be laid out again.
                FeedVideoCardsPatch.requestUpdate((ViewGroup) view);
            } catch (Exception ex) {
                Logger.printException(() -> "onViewAttachedToWindow failure", ex);
            }
        }

        @Override
        public void onViewDetachedFromWindow(@NonNull View view) {
            confirmed = false;
            stopObserving();
            clearCounts();
            removeFromOverlay((ViewGroup) view);
        }

        private void removeFromOverlay(ViewGroup host) {
            if (glass != null) glass.releaseWindowBlur();
            row = false;
            setJoined(host, false);
            if (added) {
                host.getOverlay().remove(this);
                added = false;
            }
        }

        @Override
        public void draw(@NonNull Canvas canvas) {
            if (GlassThumbnailBadgesPatch.isDrawingCopy()) return;
            ViewGroup host = hostRef.get();
            if (!confirmed || !hasContent() || !Settings.RYD_ENABLED.get() || host == null || !currentModel(host)) {
                if (glass != null) glass.releaseWindowBlur();
                return;
            }

            final boolean inline = FeedVideoCardsPatch.isCardPlayingInline(host);
            if (inline && glass == null) return;

            Rect bounds = getBounds();
            rect.set(bounds);
            backgroundPaint.setAlpha(Color.alpha(BACKGROUND_COLOR) * alpha / 255);
            if (!drawBackground(canvas, host, inline)) return;

            if (row) {
                drawRow(canvas);
                return;
            }
            countPaint.setAlpha(alpha);
            ratioPaint.setAlpha(alpha);

            final int padding = px(PADDING_DP);
            final int gap = px(GAP_DP);
            final float centerX = bounds.exactCenterX();
            float y = bounds.top + padding;

            if (countText != null) {
                final int iconSize = px(ICON_DP);
                Drawable icon = getLikeIcon();
                if (icon != null) {
                    final int left = Math.round(centerX - iconSize / 2f);
                    icon.setBounds(left, Math.round(y), left + iconSize, Math.round(y) + iconSize);
                    // Shared by all badges, so the alpha is set for each draw.
                    icon.setAlpha(alpha);
                    icon.draw(canvas);
                }
                y += iconSize + gap;
                Paint.FontMetrics metrics = countPaint.getFontMetrics();
                canvas.drawText(countText, centerX, y - metrics.ascent, countPaint);
                y += metrics.descent - metrics.ascent;
            }

            if (ratioText != null) {
                if (countText != null) {
                    y += gap * 2;
                }
                final float barLeft = bounds.left + padding;
                final float barRight = bounds.right - padding;
                final float barHeight = px(BAR_HEIGHT_DP);
                final float split = barLeft + (barRight - barLeft) * likeFraction;
                final float barRadius = barHeight / 2;

                barPaint.setColor(DISLIKE_BAR_COLOR);
                barPaint.setAlpha(alpha);
                rect.set(barLeft, y, barRight, y + barHeight);
                canvas.drawRoundRect(rect, barRadius, barRadius, barPaint);
                if (split > barLeft) {
                    barPaint.setColor(LIKE_BAR_COLOR);
                    barPaint.setAlpha(alpha);
                    rect.set(barLeft, y, split, y + barHeight);
                    canvas.drawRoundRect(rect, barRadius, barRadius, barPaint);
                }
                y += barHeight + gap;

                Paint.FontMetrics metrics = ratioPaint.getFontMetrics();
                canvas.drawText(ratioText, centerX, y - metrics.ascent, ratioPaint);
            }
        }

        private void setBackgroundRadii(float radius) {
            // In a joined row, the view count continues the badge on its left.
            final float left = row && joined ? 0 : radius;
            radii[0] = radii[1] = radii[6] = radii[7] = left;
            radii[2] = radii[3] = radii[4] = radii[5] = radius;
        }

        private boolean drawBackground(Canvas canvas, @Nullable View host, boolean inline) {
            if (glass != null) {
                if (host == null) {
                    glass.releaseWindowBlur();
                } else {
                    setBackgroundRadii(GlassThumbnailBadgesPatch.getCornerRadius(rect.height()));
                    if (glass.draw(canvas, host, rect, radii, 0, 0, alpha, inline)) return true;
                }
            }
            if (inline) return false;

            final float radius = px(CORNER_RADIUS_DP);
            if (row) {
                setBackgroundRadii(radius);
                backgroundPath.reset();
                backgroundPath.addRoundRect(rect, radii, Path.Direction.CW);
                canvas.drawPath(backgroundPath, backgroundPaint);
            } else {
                canvas.drawRoundRect(rect, radius, radius, backgroundPaint);
            }
            return true;
        }

        /**
         * Draws the row next to the view count: a divider, the like icon and the like count,
         * and a vertical like bar with the like ratio.
         */
        private void drawRow(Canvas canvas) {
            Rect bounds = getBounds();

            final float textSize = rowPaint.getTextSize();
            final float centerY = bounds.exactCenterY();
            final int gap = px(GAP_DP);
            if (joined) {
                final float dividerX = bounds.left + rowDividerX;
                final float dividerHalf = bounds.height() * ROW_DIVIDER_OF_HEIGHT / 2;
                dividerPaint.setAlpha(Math.round(Color.alpha(DIVIDER_COLOR) * alpha / 255f));
                canvas.drawLine(dividerX, centerY - dividerHalf, dividerX, centerY + dividerHalf, dividerPaint);
            }

            rowPaint.setAlpha(alpha);
            Paint.FontMetrics metrics = rowPaint.getFontMetrics();
            final float baseline = centerY - (metrics.ascent + metrics.descent) / 2;
            float x = bounds.left + rowContentLeft;

            if (countText != null) {
                final int iconSize = Math.round(textSize * ROW_ICON_OF_TEXT);
                Drawable icon = getLikeIcon();
                if (icon != null) {
                    final int iconTop = Math.round(centerY - iconSize / 2f);
                    icon.setBounds(Math.round(x), iconTop, Math.round(x) + iconSize, iconTop + iconSize);
                    // Shared by all badges, so the alpha is set for each draw.
                    icon.setAlpha(alpha);
                    icon.draw(canvas);
                }
                x += iconSize + gap;
                canvas.drawText(countText, x, baseline, rowPaint);
                x += rowPaint.measureText(countText);
            }

            if (ratioText != null) {
                if (countText != null) {
                    x += px(ROW_GROUP_GAP_DP);
                }
                // A vertical bar, with the likes in green from the bottom and the dislikes in red at the top.
                final float barWidth = px(ROW_BAR_WIDTH_DP);
                final float barHeight = textSize * ROW_BAR_OF_TEXT;
                final float barTop = centerY - barHeight / 2;
                final float barBottom = centerY + barHeight / 2;
                final float barRadius = barWidth / 2;
                final float split = barBottom - barHeight * likeFraction;
                rect.set(x, barTop, x + barWidth, barBottom);
                barPaint.setColor(DISLIKE_BAR_COLOR);
                barPaint.setAlpha(alpha);
                canvas.drawRoundRect(rect, barRadius, barRadius, barPaint);
                if (split < barBottom) {
                    canvas.save();
                    canvas.clipRect(x, split, x + barWidth, barBottom);
                    barPaint.setColor(LIKE_BAR_COLOR);
                    barPaint.setAlpha(alpha);
                    canvas.drawRoundRect(rect, barRadius, barRadius, barPaint);
                    canvas.restore();
                }
                x += barWidth + gap;

                canvas.drawText(ratioText, x, baseline, rowPaint);
            }
        }

        @Override
        public void setAlpha(int alpha) {
            this.alpha = alpha;
            invalidateSelf();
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
