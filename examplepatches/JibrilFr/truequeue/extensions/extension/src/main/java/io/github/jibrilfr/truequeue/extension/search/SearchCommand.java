package io.github.jibrilfr.truequeue.extension.search;

import androidx.annotation.Nullable;

import java.nio.charset.StandardCharsets;

import io.github.jibrilfr.truequeue.extension.commands.Proto;

/** The command that opens the search inside a playlist. */
final class SearchCommand {

    private static final int FIND_IN_PLAYLIST_ENDPOINT = 1986;
    private static final int PLAYLIST_ID = 1;

    private SearchCommand() {
    }

    static byte[] of(String playlistId) {
        return Proto.message(FIND_IN_PLAYLIST_ENDPOINT,
                Proto.message(PLAYLIST_ID, playlistId.getBytes(StandardCharsets.UTF_8)));
    }

    /** @return The playlist that the command searches in, or null if it does something else. */
    @Nullable
    static String playlistOf(byte[] command) {
        byte[] playlistId = Proto.read(command, FIND_IN_PLAYLIST_ENDPOINT, PLAYLIST_ID);
        return playlistId == null ? null : new String(playlistId, StandardCharsets.UTF_8);
    }
}
