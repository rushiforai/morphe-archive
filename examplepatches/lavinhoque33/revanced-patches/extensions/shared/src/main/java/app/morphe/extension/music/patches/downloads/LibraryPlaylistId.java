/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-01.
 */
package app.morphe.extension.music.patches.downloads;

import androidx.annotation.Nullable;

import com.google.protobuf.CodedInputStream;
import com.google.protobuf.WireFormat;

import java.io.IOException;

/**
 * The playlist a Library item opens, read from the item the server sent: a list row (a playlist renderer) or a
 * grid card (a two-row item renderer). Both keep the command that opens them in field 5, and a grid card may keep
 * it in field 10 instead. Unlike the Downloads playlist cards of this fork, these items carry no marker of ours.
 */
final class LibraryPlaylistId {
    private static final int OPEN_COMMAND = 5;
    private static final int SECONDARY_OPEN_COMMAND = 10;

    private LibraryPlaylistId() {}

    /**
     * The id of the playlist an item opens (its playlist page id without the page prefix), or null for any other
     * item: a song, an album, an artist or a podcast.
     */
    @Nullable
    static String of(byte[] item) {
        try {
            String secondary = null;
            CodedInputStream input = CodedInputStream.newInstance(item);
            while (!input.isAtEnd()) {
                int tag = input.readTag();
                int field = WireFormat.getTagFieldNumber(tag);
                if (tag != lengthDelimited(OPEN_COMMAND) && tag != lengthDelimited(SECONDARY_OPEN_COMMAND)) {
                    if (!input.skipField(tag)) return null;
                    continue;
                }

                int limit = input.pushLimit(input.readRawVarint32());
                String id = DownloadsPageLogic.playlistTapSourceId(input);
                input.skipRawBytes(input.getBytesUntilLimit());
                input.popLimit(limit);
                if (id != null && field == OPEN_COMMAND) return id;
                if (id != null && secondary == null) secondary = id;
            }
            return secondary;
        } catch (IOException ex) {
            return null;
        }
    }

    private static int lengthDelimited(int field) {
        return (field << 3) | WireFormat.WIRETYPE_LENGTH_DELIMITED;
    }
}
