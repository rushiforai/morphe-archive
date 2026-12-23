// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.extension.rifisfun.imgur;

import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import org.junit.Test;

public final class AlbumTaskTest {
    private static final InputStream ALBUM = new ByteArrayInputStream(new byte[0]);

    @Test
    public void givesTheAlbumToTheTasksParser() {
        AlbumParser task = album -> album;
        assertSame(ALBUM, AlbumTask.parse(task, ALBUM));
    }

    @Test
    public void neverThrowsForAnAlbumTheTaskCantRead() {
        // Each is a failed load, never a crash on the task's thread.
        AlbumParser failing = album -> {
            throw new IllegalStateException("unreadable");
        };
        assertNull(AlbumTask.parse(failing, ALBUM));
        assertNull(AlbumTask.parse(new Object(), ALBUM));
        assertNull(AlbumTask.parse(failing, null));
    }
}
