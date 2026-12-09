/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-08
 *
 * The field numbers and the play icon of the view count part are the ones of Morphe:
 * https://github.com/MorpheApp/morphe-patches/pull/5626
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.extension.youtube.patches.feed;

import androidx.annotation.GuardedBy;
import androidx.annotation.Nullable;

import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.patches.utils.ProtoNode;

/**
 * The view count of the cards of the newer layout (lockup.eml) is a part of its own in the metadata of the card,
 * such as "[play icon] 171K" and "12y ago" after the channel. The card draws the play icon as a component next to
 * the text of the part, so the text has no icon, no words and no other part to tell it from other numbers.
 * Only the element of the video has the part with its play icon.
 * <p>
 * The element of a single video is analyzed when it is parsed, see {@code FeedVideoCardsPatch}. The text of its
 * view count part is kept for the video of the element only, so a count never belongs to another video.
 */
public final class FeedElementViewCounts {
    /**
     * Metadata of the cards, whose rows have the parts shown below the title, such as the channel in the first
     * row, and the view count and the age in the second row.
     */
    private static final int CONTENT_METADATA_FIELD = 514549827;
    private static final int METADATA_ROW_FIELD = 1;
    private static final int METADATA_PART_FIELD = 1;
    private static final int PART_TEXT_FIELD = 2;
    private static final int PART_TEXT_CONTENT_FIELD = 1;
    /** Icon shown before the text of a part, such as the play icon of the view count. */
    private static final int PART_ICON_FIELD = 6;
    private static final int PART_ICON_NAME_FIELD = 1;
    /** Icon of the view count of the cards, such as 'yt_outline_experimental_play_black_24'. */
    private static final String VIEW_COUNT_ICON = "_play_";

    /** The videos of a long feed. */
    private static final int MAX_VIDEOS = 1000;

    /** Invisible format characters, such as direction marks, which the card does not show. */
    private static final Pattern FORMAT_CHARACTERS = Pattern.compile("\\p{Cf}+");

    /** Video id -> text of its view count part. Oldest videos are removed first. */
    @GuardedBy("itself")
    private static final Map<String, String> viewCounts = Utils.createSizeRestrictedMap(MAX_VIDEOS, true);

    private FeedElementViewCounts() {
    }

    /**
     * Keeps the text of the view count part of an element of a single video, if it has one.
     * An element that has none, such as the one of a live video, does not change what is kept for its video.
     *
     * @param videoId   The video of the element, which is the only video of its thumbnails.
     * @param textNodes The text fields of the element, see {@link ProtoNode#textNodes(List)}.
     */
    public static void register(String videoId, List<ProtoNode> textNodes) {
        final String viewCount = findViewCount(textNodes);
        if (viewCount == null) {
            return;
        }
        synchronized (viewCounts) {
            if (!viewCount.equals(viewCounts.put(videoId, viewCount))) {
                Logger.printDebug(() -> "View count part: " + videoId + " " + viewCount);
            }
        }
    }

    /**
     * @return The text of the view count part of the video, such as "171K", or null if its element has none.
     */
    @Nullable
    static String get(String videoId) {
        synchronized (viewCounts) {
            return viewCounts.get(videoId);
        }
    }

    /**
     * @return The text of the only part with the play icon, or null if there is no part with it,
     *         or more than one with different texts, so the count of the video is not known.
     */
    @Nullable
    private static String findViewCount(List<ProtoNode> textNodes) {
        String found = null;
        for (ProtoNode node : textNodes) {
            if (!node.pathEndsWith(CONTENT_METADATA_FIELD, METADATA_ROW_FIELD, METADATA_PART_FIELD,
                    PART_TEXT_FIELD, PART_TEXT_CONTENT_FIELD)) {
                continue;
            }
            // The text is inside the text of the part, which is inside the part.
            if (!hasViewCountIcon(node.getParent().getParent())) {
                continue;
            }
            final String text = FORMAT_CHARACTERS.matcher(node.getText()).replaceAll("").trim();
            if (text.isEmpty()) {
                continue;
            }
            if (found != null && !found.equals(text)) {
                return null;
            }
            found = text;
        }
        return found;
    }

    private static boolean hasViewCountIcon(ProtoNode part) {
        List<ProtoNode> fields = part.children;
        ProtoNode icon = fields == null ? null : ProtoNode.field(fields, PART_ICON_FIELD);
        ProtoNode name = icon == null || icon.children == null
                ? null
                : ProtoNode.field(icon.children, PART_ICON_NAME_FIELD);
        return name != null && name.isText() && name.getText().contains(VIEW_COUNT_ICON);
    }
}
