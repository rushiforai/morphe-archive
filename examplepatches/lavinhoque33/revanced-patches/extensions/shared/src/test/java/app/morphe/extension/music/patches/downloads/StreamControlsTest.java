/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 */
package app.morphe.extension.music.patches.downloads;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class StreamControlsTest {
    @Rule public TemporaryFolder temp = new TemporaryFolder();

    @Test public void aStaleOrCorruptRangeNeverResumesFromThePreallocatedLength() throws Exception {
        var file = temp.newFile();
        try (var data = new RandomAccessFile(file, "rw")) {
            data.setLength(12);
            RangeCheckpoint checkpoint = new RangeCheckpoint(file, 12, 6);
            data.writeBytes("song");
            checkpoint.save(0, 4, data.getChannel());
            data.seek(6);
            data.writeBytes("second");
            checkpoint.save(6, 12, data.getChannel());
            assertEquals(10, new RangeCheckpoint(file, 12, 6).ready());
            data.seek(8);
            data.write(22);
            var restored = new RangeCheckpoint(file, 12, 6);
            assertEquals(4, restored.start(0));
            assertEquals(6, restored.start(6));
            data.setLength(11);
            assertEquals(0, new RangeCheckpoint(file, 12, 6).ready());
        }
    }

    @Test public void budgetSpansTasksAndReactsToChanges() {
        var budget = new StreamBudget();
        assertEquals(750, budget.grant(750, 10, 0));
        assertEquals(250, budget.grant(750, 10, 5));
        assertEquals(0, budget.grant(750, 10, 99));
        assertEquals(1000, budget.grant(4000, 10, 100));
        assertEquals(400, budget.grant(4000, 4, 101));
        assertEquals(4000, budget.grant(4000, 0, 102));
    }

    @Test public void failureAfterPublishingAudioRestoresBothOldFiles() throws Exception {
        var song = temp.newFile();
        var data = temp.newFile();
        Files.write(song.toPath(), "old song".getBytes());
        Files.write(data.toPath(), "old metadata".getBytes());
        assertThrows(IOException.class, () -> MediaReplacement.publish(() -> {
            Files.deleteIfExists(song.toPath());
            Files.write(song.toPath(), "new song".getBytes());
            Files.deleteIfExists(data.toPath());
            throw new IOException("full");
        }, song, data));
        assertEquals("old song", new String(Files.readAllBytes(song.toPath())));
        assertEquals("old metadata", new String(Files.readAllBytes(data.toPath())));
    }

    @Test public void tenSongShuffleRetainsTheSelectedSongAndFilteredQueueOrder() {
        var songs = new ArrayList<OfflineWatchNext.Item>();
        for (int i = 0; i < 10; i++) {
            songs.add(new OfflineWatchNext.Item("v" + i, "Track " + i, "Artist " + i % 2, "", 1000L * i, null));
        }
        var shuffled = LooseSelection.select(songs, Set.of(), true, "v6");
        assertEquals("v6", shuffled.get(0));
        assertEquals(10, new HashSet<>(shuffled).size());
        var filtered = LooseSelection.filter(songs, "aRtIsT 1", 2);
        var order = LooseSelection.select(filtered, Set.of("v1", "v7", "v8"), false, "");
        assertEquals(List.of("v7", "v1"), order);
        assertEquals(List.of(songs.get(7), songs.get(1)), LooseSelection.order(songs, order));
    }
}
