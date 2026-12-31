package io.github.jibrilfr.truequeue.extension.commands;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import io.github.jibrilfr.truequeue.extension.commands.QueueCommands.Song;

import org.junit.Test;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Random;

public class QueueCommandsTest {

    private static final int WATCH_ENDPOINT = 48_687_757;
    private static final int OFFLINE_WATCH_ENDPOINT = 57_703_777;
    private static final int BROWSE_ENDPOINT = 48_687_626;
    private static final Song SONG = new Song("abcdefghijk", false);
    private static final Song DOWNLOADED = new Song("abcdefghijk", true);

    private static byte[] text(String text) {
        return text.getBytes(StandardCharsets.UTF_8);
    }

    private static byte[] watch(byte[] content) {
        // A real command starts with tracking data.
        return Proto.join(Proto.message(1, text("tracking")), Proto.message(WATCH_ENDPOINT, content));
    }

    @Test
    public void theSongOfACommandThatPlaysItIsFound() {
        assertEquals(SONG, QueueCommands.songOf(watch(Proto.message(1, text("abcdefghijk")))));

        byte[] inPlaylist = Proto.join(Proto.message(2, text("PLplaylist")),
                Proto.join(Proto.number(3, 300), Proto.message(1, text("abcdefghijk"))));
        assertEquals(SONG, QueueCommands.songOf(watch(inPlaylist)));
    }

    @Test
    public void aDownloadedSongIsRecognized() {
        byte[] song = Proto.join(Proto.message(1, text("abcdefghijk")), Proto.message(2, text("PLplaylist")));
        assertEquals(DOWNLOADED, QueueCommands.songOf(Proto.message(OFFLINE_WATCH_ENDPOINT, song)));

        byte[] playlist = Proto.message(2, text("PLplaylist"));
        assertNull(QueueCommands.songOf(Proto.message(OFFLINE_WATCH_ENDPOINT, playlist)));
    }

    @Test
    public void theSongOfACommandThatAddsItIsFound() {
        assertEquals(SONG, QueueCommands.songOf(QueueCommands.addToQueue(SONG)));
    }

    @Test
    public void otherCommandsHaveNoSong() {
        assertNull("page", QueueCommands.songOf(Proto.message(BROWSE_ENDPOINT, Proto.message(1, text("MPREalbum")))));
        assertNull("playlist", QueueCommands.songOf(watch(Proto.message(2, text("PLplaylist")))));
        assertNull("no id", QueueCommands.songOf(watch(Proto.message(1, new byte[0]))));
        assertNull("empty", QueueCommands.songOf(new byte[0]));
    }

    @Test
    public void addToQueueIsTheCommandOfTheApp() {
        assertArrayEquals(
                new byte[]{(byte) 0x92, (byte) 0x8F, (byte) 0xB5, (byte) 0xEE, 0x04, 0x07,
                        0x0A, 0x03, 0x0A, 0x01, 'a', 0x10, 0x02},
                QueueCommands.addToQueue(new Song("a", false)));
        assertArrayEquals(
                new byte[]{(byte) 0x92, (byte) 0x8F, (byte) 0xB5, (byte) 0xEE, 0x04, 0x09,
                        0x0A, 0x05, 0x0A, 0x01, 'a', 0x18, 0x01, 0x10, 0x02},
                QueueCommands.addToQueue(new Song("a", true)));
    }

    @Test
    public void damagedCommandsAreIgnored() {
        byte[] command = watch(Proto.message(1, text("abcdefghijk")));
        for (int length = 0; length < command.length; length++) {
            assertNull("cut at " + length, QueueCommands.songOf(Arrays.copyOf(command, length)));
        }

        Random random = new Random(1);
        for (int count = 0; count < 20_000; count++) {
            byte[] noise = new byte[random.nextInt(40)];
            random.nextBytes(noise);
            QueueCommands.songOf(noise);

            byte[] damaged = command.clone();
            damaged[random.nextInt(damaged.length)] = (byte) random.nextInt();
            QueueCommands.songOf(damaged);
        }
    }
}
