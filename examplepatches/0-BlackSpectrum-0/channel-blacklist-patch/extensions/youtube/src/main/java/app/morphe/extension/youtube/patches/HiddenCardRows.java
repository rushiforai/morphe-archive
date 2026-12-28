/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.extension.youtube.patches;

import static app.morphe.extension.shared.StringRef.str;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.Map;
import java.util.WeakHashMap;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.patches.components.BufferPhraseFilter;
import app.morphe.extension.shared.theme.ThemeUtils;
import app.morphe.extension.shared.ui.Dim;
import app.morphe.extension.youtube.patches.components.ChannelBlacklistFilter;
import app.morphe.extension.youtube.patches.components.HiddenVideos;
import app.morphe.extension.youtube.patches.utils.FeedVideoCardsPatch;
import app.morphe.extension.youtube.settings.Settings;
import app.morphe.extension.youtube.shared.NavigationBar;
import app.morphe.extension.youtube.shared.PlayerType;

/**
 * In search, a blocked video is not removed from the list, but covered with a "Hidden" panel.
 * <p>
 * Removing cards leaves the list short, so YouTube loads the next results, which are often blocked too,
 * and the search loads without ever showing anything. A covered card keeps its place and its size,
 * so the list scrolls and loads as usual.
 */
@SuppressWarnings("unused")
public final class HiddenCardRows {

    public static boolean isPatchIncluded() {
        return false; // Modified during patching.
    }

    public static final boolean ENABLED = isPatchIncluded() && (Settings.HIDE_VIDEO.get()
            || (Settings.HIDE_CHANNEL_BLACKLIST_SEARCH.get() && Settings.HIDDEN_CARD_ROWS_IN_SEARCH.get()));

    private static final int MAX_DEFERRED = 500;

    /** Paths of the cards of a single video. */
    private static final String[] VIDEO_CARD_PATHS = {
            "search_video_with_context.e",
            "video_with_context.e",
            "video_lockup_with_attachment.e",
            "compact_video.e",
            "lockup.e"
    };

    /** Video id -> blacklisted channel of the video, or an empty string for a hidden video. */
    private static final Map<String, String> deferred = Utils.createSizeRestrictedMap(MAX_DEFERRED, true);

    /** Covers of the cards. Used only on the main thread. */
    private static final Map<View, Cover> covers = new WeakHashMap<>();

    /**
     * Set once a card was laid out. Until then nothing is deferred, so if the layout hook
     * does not work, the blocked videos are removed as before and not shown.
     */
    private static volatile boolean viewHookSeen;

    private HiddenCardRows() {
    }

    private static boolean isSearch() {
        return !PlayerType.getCurrent().isMaximizedOrFullscreen() && NavigationBar.isSearchBarActive();
    }

    /**
     * Called by the filters for a card they would remove. Called off the main thread.
     *
     * @param channel The blacklisted channel, or an empty string for a hidden video.
     * @return If the card must stay, and is covered once it is laid out.
     */
    public static boolean deferToRow(CharSequence path, byte[] buffer, String channel) {
        if (!ENABLED || !viewHookSeen || !Settings.HIDDEN_CARD_ROWS_IN_SEARCH.get() || !isSearch()) {
            return false;
        }
        String pathText = path.toString();
        boolean videoCard = false;
        for (String cardPath : VIDEO_CARD_PATHS) {
            if (pathText.startsWith(cardPath)) {
                videoCard = true;
                break;
            }
        }
        if (!videoCard) {
            return false;
        }
        String videoId = BufferPhraseFilter.extractVideoIdFromBuffer(buffer);
        // Playlists, Shorts and live videos cannot be recognized on the screen, so they are removed.
        if (videoId == null || !FeedVideoCardsPatch.hasDurationCardTexts(videoId)) {
            return false;
        }
        synchronized (deferred) {
            deferred.put(videoId, channel);
        }
        return true;
    }

    /**
     * @return The text of the cover of the video, or null if the video is not covered.
     */
    @Nullable
    private static String labelOf(String videoId) {
        if (HiddenVideos.isHidden(videoId)) {
            // Never covers the title area of the video that is being watched.
            if (PlayerType.getCurrent().isMaximizedOrFullscreen()
                    && videoId.equals(VideoInformation.getVideoId())) {
                return null;
            }
            return str("morphe_hidden_card_video");
        }
        final String channel;
        synchronized (deferred) {
            channel = deferred.get(videoId);
        }
        // The channel can be removed from the blacklist while the card is shown.
        if (channel == null || channel.isEmpty() || !isSearch()
                || !Settings.HIDE_CHANNEL_BLACKLIST_SEARCH.get()
                || !ChannelBlacklistFilter.isChannelBlacklisted(channel)) {
            return null;
        }
        return str("morphe_hidden_card_channel", channel);
    }

    /**
     * Called on the main thread after a card is laid out.
     *
     * @param videoId     The video of the card, or null if it is not known.
     * @param singleVideo If the host shows one video, and not a row or a shelf of videos.
     */
    public static void onCardLaidOut(ViewGroup host, @Nullable String videoId, boolean singleVideo) {
        viewHookSeen = true;
        if (!ENABLED) {
            return;
        }
        try {
            Cover cover = covers.get(host);
            // The video of a card can be not found for a moment while it is laid out again.
            if (videoId == null && cover != null && FeedVideoCardsPatch.isRetryPending(host)) {
                return;
            }
            String label = singleVideo && videoId != null ? labelOf(videoId) : null;
            if (cover != null) {
                host.getOverlay().remove(cover);
            }
            if (label == null) {
                covers.remove(host);
                return;
            }
            if (cover == null) {
                cover = new Cover();
                covers.put(host, cover);
            }
            cover.label = label;
            cover.setBounds(0, 0, host.getWidth(), host.getHeight());
            // Added again each time, so it stays above the other badges of the card.
            host.getOverlay().add(cover);
        } catch (Exception ex) {
            Logger.printException(() -> "onCardLaidOut failure", ex);
        }
    }

    /**
     * @return If the card is covered, and its touches must not reach the video. Scrolling still works.
     */
    public static boolean isCovered(View host) {
        return ENABLED && covers.containsKey(host);
    }

    private static final class Cover extends Drawable {
        private final Paint background = new Paint();
        private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
        String label = "";

        Cover() {
            background.setColor(ThemeUtils.getAppBackgroundColor());
            text.setColor(ThemeUtils.getAppForegroundColor());
            text.setAlpha(150);
            text.setTextSize(Dim.dp(14));
            text.setTextAlign(Paint.Align.CENTER);
        }

        @Override
        public void draw(@NonNull Canvas canvas) {
            Rect bounds = getBounds();
            canvas.drawRect(bounds, background);
            canvas.drawText(label, bounds.exactCenterX(), bounds.exactCenterY(), text);
        }

        @Override
        public void setAlpha(int alpha) {
        }

        @Override
        public void setColorFilter(@Nullable ColorFilter colorFilter) {
        }

        @Override
        public int getOpacity() {
            return PixelFormat.OPAQUE;
        }
    }
}
