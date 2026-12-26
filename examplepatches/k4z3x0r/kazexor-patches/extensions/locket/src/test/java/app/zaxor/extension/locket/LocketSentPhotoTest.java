/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.locket;

import java.io.File;
import java.nio.file.Files;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import static org.junit.Assert.*;

public class LocketSentPhotoTest {
    @Rule public final TemporaryFolder folder = new TemporaryFolder();

    @Test public void onlyReadableImagesAreKept() throws Exception {
        File file = folder.newFile("moment");
        assertNull(LocketSentPhoto.read(file));
        assertNull(LocketSentPhoto.read(new File(folder.getRoot(), "missing")));
        Files.write(file.toPath(), "plain text".getBytes("UTF-8"));
        assertNull(LocketSentPhoto.read(file));
        Files.write(file.toPath(), new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, 1});
        assertEquals("image/jpeg", LocketSentPhoto.mime(LocketSentPhoto.read(file)));
        Files.write(file.toPath(), "RIFFxxxxWEBPdata".getBytes("US-ASCII"));
        assertEquals("image/webp", LocketSentPhoto.mime(LocketSentPhoto.read(file)));
    }
}
