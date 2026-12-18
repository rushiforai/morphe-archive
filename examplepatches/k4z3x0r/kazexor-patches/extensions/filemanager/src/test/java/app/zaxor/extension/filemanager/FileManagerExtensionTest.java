/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.filemanager;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class FileManagerExtensionTest {

    @Rule
    public TemporaryFolder tmp = new TemporaryFolder();

    @Test
    public void floatingPillIsOffByDefault() {
        FileManagerSettings.resetForTests();
        assertFalse(FileManagerSettings.isFloatingPillEnabled());
    }

    @Test
    public void silentAutoRenameAndBatchUndoRedoWork() throws Exception {
        File src = tmp.newFolder("src");
        File dst = tmp.newFolder("dst");
        File f1 = write(new File(src, "photo.jpg"), "new");
        File f2 = write(new File(src, "note.txt"), "hello");
        File existing = write(new File(dst, "photo.jpg"), "old");

        FileManagerMoveEngine.UndoRedoManager mgr = new FileManagerMoveEngine.UndoRedoManager();
        FileManagerMoveEngine.MoveBatch batch = FileManagerMoveEngine.moveBatch(Arrays.asList(f1, f2), dst, true);
        mgr.record(batch);

        assertEquals(2, batch.records.size());
        assertTrue(existing.exists());
        assertTrue(new File(dst, "photo (1).jpg").exists());
        assertTrue(new File(dst, "note.txt").exists());
        assertFalse(f1.exists());
        assertFalse(f2.exists());

        assertNotNull(mgr.undo());
        assertTrue(f1.exists());
        assertTrue(f2.exists());
        assertFalse(new File(dst, "photo (1).jpg").exists());
        assertTrue(mgr.canRedo());

        assertNotNull(mgr.redo());
        assertFalse(f1.exists());
        assertTrue(new File(dst, "photo (1).jpg").exists());
    }

    private static File write(File f, String content) throws Exception {
        try (FileOutputStream fos = new FileOutputStream(f)) {
            fos.write(content.getBytes(StandardCharsets.UTF_8));
        }
        return f;
    }
}
