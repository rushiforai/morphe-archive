// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.extension.rifisfun;

import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import org.junit.Test;

public final class ImgurTest {
    private static final InputStream ALBUM = new ByteArrayInputStream(new byte[0]);

    @Test
    public void givesTheAlbumToTheTasksParser() {
        AlbumParser task = album -> album;
        assertSame(ALBUM, Imgur.parse(task, ALBUM));
    }

    @Test
    public void neverThrowsForAnAlbumTheTaskCantRead() {
        // Each is a failed load, never a crash on the task's thread.
        AlbumParser failing = album -> {
            throw new IllegalStateException("unreadable");
        };
        assertNull(Imgur.parse(failing, ALBUM));
        assertNull(Imgur.parse(new Object(), ALBUM));
        assertNull(Imgur.parse(failing, null));
    }
}
