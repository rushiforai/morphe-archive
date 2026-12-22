/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/6056
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 *
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches.components;

import androidx.annotation.Nullable;

import java.nio.charset.StandardCharsets;

import app.morphe.extension.shared.patches.components.Filter;
import app.morphe.extension.shared.patches.components.StringFilterGroup;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.youtube.patches.SaveToPlaylistSearchPatch;
import app.morphe.extension.youtube.settings.Settings;

/**
 * Finds the playlist rows of the Save to playlist menu, and gives their names to
 * {@link SaveToPlaylistSearchPatch}. Never hides anything.
 */
@SuppressWarnings("unused")
public final class SaveToPlaylistFilter extends Filter {

    /**
     * Element of each playlist row of the menu. The name of the playlist follows it.
     */
    private static final byte[] PLAYLIST_ROW_ELEMENT =
            "toggleable_list_item.list_item".getBytes(StandardCharsets.US_ASCII);

    /**
     * Page of the playlist rows, which tells them apart from other toggleable rows.
     */
    private static final byte[] ADD_TO_PLAYLIST_PAGE = "add_to_playlist".getBytes(StandardCharsets.US_ASCII);

    /**
     * How many bytes after the element the name is looked for.
     */
    private static final int NAME_SEARCH_LENGTH = 16;

    /**
     * Separator after the name in the accessibility label of a row, such as "Watch later, Private, Not selected".
     */
    private static final String LABEL_SEPARATOR = ", ";

    /**
     * The lengths of the strings are varints: each byte has 7 bits of the value,
     * and the high bit is set if more bytes follow.
     */
    private static final int VARINT_VALUE_BITS = 7;
    private static final int VARINT_VALUE_MASK = 0x7F;
    private static final int VARINT_CONTINUATION_BIT = 0x80;

    private static final int BYTE_MASK = 0xFF;

    public SaveToPlaylistFilter() {
        addIdentifierCallbacks(new StringFilterGroup(
                Settings.SAVE_TO_PLAYLIST_SEARCH,
                "toggleable_list_item.e"
        ));
    }

    /**
     * The name is read from the buffer of the row itself on older targets as well.
     */
    @Override
    public boolean useModernFilterDataInLegacyBridge() {
        return true;
    }

    @Override
    public boolean isFiltered(Object contextSource, String identifier, String accessibility, String path,
                              byte[] buffer, StringFilterGroup matchedGroup, FilterContentType contentType,
                              int contentIndex) {
        String name = getPlaylistRowName(buffer);
        if (name != null) {
            SaveToPlaylistSearchPatch.onPlaylistRow(name);
        }
        return false;
    }

    /**
     * @param buffer The buffer of a toggleable Litho element.
     * @return The name of the playlist, or null if the element is not a playlist row of the Save to playlist menu.
     */
    @Nullable
    static String getPlaylistRowName(byte[] buffer) {
        final int elementIndex = ChannelGridReflow.indexOf(buffer, PLAYLIST_ROW_ELEMENT);
        if (elementIndex < 0 || ChannelGridReflow.indexOf(buffer, ADD_TO_PLAYLIST_PAGE, elementIndex) < 0) {
            return null;
        }

        String name = getPlaylistName(buffer, elementIndex + PLAYLIST_ROW_ELEMENT.length);
        if (name == null) {
            Logger.printDebug(() -> "Save to playlist row without a name");
        }
        return name;
    }

    /**
     * The name is the first string after the element, as a length then the text. The accessibility label
     * of the row, which is also in the buffer, starts with the name and a comma, so the name is the first
     * string that starts the label.
     */
    @Nullable
    private static String getPlaylistName(byte[] buffer, int index) {
        final int end = Math.min(buffer.length, index + NAME_SEARCH_LENGTH);
        for (int lengthIndex = index; lengthIndex < end; lengthIndex++) {
            // The length of a name takes one byte, or two bytes if the name is longer.
            int length = buffer[lengthIndex] & BYTE_MASK;
            int textIndex = lengthIndex + 1;
            if ((length & VARINT_CONTINUATION_BIT) != 0 && textIndex < buffer.length) {
                length = (length & VARINT_VALUE_MASK) | ((buffer[textIndex] & BYTE_MASK) << VARINT_VALUE_BITS);
                textIndex++;
            }
            if (length == 0 || textIndex + length > buffer.length) {
                continue;
            }

            String name = new String(buffer, textIndex, length, StandardCharsets.UTF_8);
            byte[] label = (name + LABEL_SEPARATOR).getBytes(StandardCharsets.UTF_8);
            if (ChannelGridReflow.indexOf(buffer, label, textIndex + length) >= 0) {
                return name;
            }
        }
        return null;
    }
}
