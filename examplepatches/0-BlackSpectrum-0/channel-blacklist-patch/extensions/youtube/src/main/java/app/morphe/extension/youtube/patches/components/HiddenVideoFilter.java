/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.extension.youtube.patches.components;

import app.morphe.extension.shared.StringTrieSearch;
import app.morphe.extension.shared.patches.components.BufferAsciiStrings;
import app.morphe.extension.shared.patches.components.BufferPhraseFilter;
import app.morphe.extension.shared.patches.components.ContextInterface;
import app.morphe.extension.shared.patches.components.Filter;
import app.morphe.extension.shared.patches.components.StringFilterGroup;
import app.morphe.extension.youtube.patches.HiddenCardRows;
import app.morphe.extension.youtube.settings.Settings;

/**
 * Removes the cards of hidden videos from every list. Unlike the channel blacklist, it does not depend
 * on the tab, so a hidden video is gone from the feeds, the search, the related videos and the other
 * lists that YouTube draws with Litho.
 */
@SuppressWarnings("unused")
public final class HiddenVideoFilter extends Filter {

    private final StringFilterGroup cardStart = new StringFilterGroup(
            null,
            "home_video_with_context.e",
            "search_video_with_context.e",
            "video_with_context.e",
            "related_video_with_context.e",
            "video_lockup_with_attachment.e",
            "compact_video.e",
            "lockup.e",
            "inline_shorts",
            "shorts_video_cell",
            "shorts_pivot_item.e"
    );

    private final StringFilterGroup cardPart = new StringFilterGroup(
            null,
            "shorts_lockup_cell.e",
            "video_card.e"
    );

    private final StringTrieSearch exceptions = new StringTrieSearch(
            "metadata.e",
            "thumbnail.e",
            "avatar.e",
            "overflow_button.e"
    );

    public HiddenVideoFilter() {
        addPathCallbacks(cardStart, cardPart);
    }

    @Override
    public boolean isFiltered(ContextInterface contextInterface, String identifier, String accessibility,
                              CharSequence path, byte[] buffer, BufferAsciiStrings asciiStrings,
                              StringFilterGroup matchedGroup, FilterContentType contentType, int contentIndex) {
        if (!Settings.HIDE_VIDEO.get()
                || (contentIndex != 0 && matchedGroup == cardStart)
                || exceptions.matches(path)) {
            return false;
        }
        if (!HiddenVideos.isHidden(BufferPhraseFilter.extractVideoIdFromBuffer(buffer))) {
            return false;
        }
        // In search the card can stay in the list, covered by a "Hidden" panel.
        return !HiddenCardRows.deferToRow(path, buffer, "");
    }
}
