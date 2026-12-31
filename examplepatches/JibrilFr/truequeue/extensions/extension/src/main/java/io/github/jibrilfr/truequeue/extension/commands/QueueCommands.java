package io.github.jibrilfr.truequeue.extension.commands;

import androidx.annotation.Nullable;

import java.nio.charset.StandardCharsets;

/** The commands that the app sends itself when the user taps something. */
public final class QueueCommands {

    /** Plays a song. */
    private static final int WATCH_ENDPOINT = 48_687_757;
    private static final int WATCH_VIDEO_ID = 1;
    /** Plays a downloaded song. */
    private static final int OFFLINE_WATCH_ENDPOINT = 57_703_777;
    private static final int OFFLINE_WATCH_VIDEO_ID = 1;
    /** Adds a song to the queue, as the "Add to queue" button of the menu does. */
    private static final int QUEUE_ADD_ENDPOINT = 163_162_354;
    private static final int QUEUE_ADD_TARGET = 1;
    private static final int QUEUE_ADD_POSITION = 2;
    private static final int TARGET_VIDEO_ID = 1;
    /** Uses the downloaded song instead of asking the server for it. */
    private static final int TARGET_IS_DOWNLOADED = 3;
    private static final int INSERT_AT_END = 2;

    /** A song that a command plays or adds to the queue. */
    public record Song(String videoId, boolean isDownloaded) {
    }

    private QueueCommands() {
    }

    /** @return The song that a command plays or adds to the queue, or null if it does something else. */
    @Nullable
    public static Song songOf(byte[] command) {
        byte[] downloaded = Proto.read(command, OFFLINE_WATCH_ENDPOINT, OFFLINE_WATCH_VIDEO_ID);
        if (downloaded != null) return song(downloaded, true);

        byte[] videoId = Proto.read(command, WATCH_ENDPOINT, WATCH_VIDEO_ID);
        // Another patch can make a tap add the song to the queue instead of playing it.
        if (videoId == null) videoId = Proto.read(command, QUEUE_ADD_ENDPOINT, QUEUE_ADD_TARGET, TARGET_VIDEO_ID);
        return song(videoId, false);
    }

    @Nullable
    private static Song song(@Nullable byte[] videoId, boolean isDownloaded) {
        if (videoId == null || videoId.length == 0) return null;
        return new Song(new String(videoId, StandardCharsets.UTF_8), isDownloaded);
    }

    /** @return The command that adds a song at the end of the queue. */
    public static byte[] addToQueue(Song song) {
        byte[] target = Proto.message(TARGET_VIDEO_ID, song.videoId.getBytes(StandardCharsets.UTF_8));
        if (song.isDownloaded) target = Proto.join(target, Proto.number(TARGET_IS_DOWNLOADED, 1));
        return Proto.message(QUEUE_ADD_ENDPOINT,
                Proto.join(Proto.message(QUEUE_ADD_TARGET, target), Proto.number(QUEUE_ADD_POSITION, INSERT_AT_END)));
    }
}
