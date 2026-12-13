/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0 or later.
 * Written by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches.components;

import java.nio.charset.StandardCharsets;

import app.morphe.extension.shared.patches.components.LazyBufferFilter;
import app.morphe.extension.shared.patches.components.StringFilterGroup;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.youtube.settings.Settings;

/**
 * Before YouTube 20.21 video details are in the original protobuf element, not its rendered FlatBuffer.
 * Comments are the reverse: the element only contains a reference, and the text arrives at the comment root.
 */
@SuppressWarnings("unused")
public final class LegacyElementFilter extends LazyBufferFilter {

    private static final byte[] EMPTY_ELEMENT = new byte[0];

    /**
     * The identifier of the root of an element is near its start, other elements only mention it much later.
     */
    private static final int MAX_IDENTIFIER_OFFSET = 128;

    /**
     * Roots of the videos of the feeds (home, Subscriptions and the videos below the player), and of the search
     * results. The rows of the channel pages are {@code compact_video.eml-} with another suffix, and are
     * not filtered.
     */
    private static final byte[][] VIDEO_ROOTS = ascii(
            "video_lockup_with_attachment.e",
            "video_with_context.e",
            "compact_video.eml|"
    );

    private static final StringFilterGroup COMMENTS = new StringFilterGroup(
            Settings.HIDE_KEYWORD_CONTENT_COMMENTS, "comment.e");
    private static final StringFilterGroup REPLIES = new StringFilterGroup(
            Settings.HIDE_KEYWORD_CONTENT_COMMENTS, "view_replies_button.e");
    private static final StringFilterGroup THREAD = new StringFilterGroup(
            Settings.HIDE_KEYWORD_CONTENT_COMMENTS, "comment_thread.e");

    // The converter lays out the comment and its sibling replies button on the same thread.
    private final ThreadLocal<Boolean> hideReplies = new ThreadLocal<>();

    private static final VideoDurationFilter durationFilter = new VideoDurationFilter(true);
    private static final PremiumExclusiveVideoFilter premiumFilter = new PremiumExclusiveVideoFilter();
    private static final KeywordContentFilter keywordFilter = new KeywordContentFilter(true);

    public LegacyElementFilter() {
        addPathCallbacks(COMMENTS, REPLIES, THREAD);
    }

    @Override
    protected boolean isFilteredLazy(String path, String identifier, String allValue, Buffer buffer,
                                     StringFilterGroup group, FilterContentType type, int index) {
        if (!CommentsSearchFilter.isCommentRoot(path, index)) return false;
        if (group == THREAD) {
            hideReplies.remove();
            return false;
        }
        if (group == REPLIES) return Boolean.TRUE.equals(hideReplies.get());

        boolean hidden = keywordFilter.isCommentFiltered(buffer.get());
        hideReplies.set(hidden);
        return hidden;
    }

    /**
     * Injection point. Called with the bytes of every element when the app reads it.
     *
     * @return An empty element if the video is hidden, or the same bytes.
     */
    public static byte[] filterElement(byte[] element) {
        try {
            if (LegacyGridReflow.isPrefetching() || !isVideo(element)) return element;
            return isHidden(element) ? EMPTY_ELEMENT : element;
        } catch (Exception ex) {
            Logger.printException(() -> "filterElement failure", ex);
            return element;
        }
    }

    private static boolean isHidden(byte[] element) {
        return durationFilter.isVideoElementFiltered(element)
                || premiumFilter.isVideoElementFiltered(element)
                || keywordFilter.isVideoElementFiltered(element);
    }

    private static boolean isVideo(byte[] element) {
        final int last = Math.min(element.length, MAX_IDENTIFIER_OFFSET);

        for (byte[] root : VIDEO_ROOTS) {
            if (indexOf(element, root, last) >= 0) {
                return true;
            }
        }
        return false;
    }

    /**
     * @return The first index of the pattern that starts before the limit, or -1.
     */
    private static int indexOf(byte[] bytes, byte[] pattern, int limit) {
        final int last = Math.min(limit, bytes.length - pattern.length);
        outer:
        for (int index = 0; index <= last; index++) {
            for (int offset = 0; offset < pattern.length; offset++) {
                if (bytes[index + offset] != pattern[offset]) {
                    continue outer;
                }
            }
            return index;
        }
        return -1;
    }

    private static byte[][] ascii(String... texts) {
        byte[][] result = new byte[texts.length][];
        for (int index = 0; index < texts.length; index++) {
            result[index] = texts[index].getBytes(StandardCharsets.US_ASCII);
        }
        return result;
    }
}
