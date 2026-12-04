package dev.jason.gboardpatches.extension.keyeffects;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

@RunWith(RobolectricTestRunner.class)
public final class GboardKeySoundsArchiveTest {
    @Test
    public void importsRolesFromPackFoldersAndFlatArchives() throws Exception {
        Map<String, Map<String, byte[]>> packs = GboardKeySoundsArchive.read(
                zip(new Entry("Retro/key.ogg", new byte[] {1, 2}),
                        new Entry("Retro/backspace.wav", new byte[] {3}),
                        new Entry("function.mp3", new byte[] {4})),
                "fallback.zip");

        assertEquals(2, packs.size());
        assertArrayEquals(new byte[] {1, 2}, packs.get("Retro").get("key.ogg"));
        assertArrayEquals(new byte[] {3}, packs.get("Retro").get("back.wav"));
        assertArrayEquals(new byte[] {4}, packs.get("fallback").get("function.mp3"));
    }

    @Test
    public void rejectsUnsafePathsAndDuplicateRoleFiles() throws Exception {
        assertThrows(IOException.class, () -> GboardKeySoundsArchive.read(
                zip(new Entry("../escape/key.ogg", new byte[] {1})), "sound.zip"));
        assertThrows(IOException.class, () -> GboardKeySoundsArchive.read(
                zip(new Entry("C:/escape/key.ogg", new byte[] {1})), "sound.zip"));
        assertThrows(IOException.class, () -> GboardKeySoundsArchive.read(
                zip(new Entry("Pack/key.ogg", new byte[] {1}),
                        new Entry("Pack/letters.wav", new byte[] {2})),
                "sound.zip"));
    }

    @Test
    public void enforcesArchiveEntryPerFileAndExpandedSizeLimits() throws Exception {
        byte[] oversizedAudio = new byte[GboardKeySoundsArchive.MAX_AUDIO_FILE_BYTES + 1];
        assertThrows(IOException.class, () -> GboardKeySoundsArchive.read(
                zip(new Entry("Pack/key.ogg", oversizedAudio)), "sound.zip"));

        Entry[] tooManyEntries = new Entry[GboardKeySoundsArchive.MAX_ENTRY_COUNT + 1];
        for (int index = 0; index < tooManyEntries.length; index++) {
            tooManyEntries[index] = new Entry("metadata-" + index + ".txt", new byte[0]);
        }
        assertThrows(IOException.class, () -> GboardKeySoundsArchive.read(
                zip(tooManyEntries), "sound.zip"));

        byte[] oneSound = new byte[GboardKeySoundsArchive.MAX_AUDIO_FILE_BYTES];
        Entry[] overTotalSize = new Entry[18];
        for (int index = 0; index < overTotalSize.length; index++) {
            overTotalSize[index] = new Entry(
                    "Pack" + index + "/key.ogg", oneSound);
        }
        assertThrows(IOException.class, () -> GboardKeySoundsArchive.read(
                zip(overTotalSize), "sound.zip"));

        assertThrows(IOException.class, () -> GboardKeySoundsArchive.read(
                new byte[GboardKeySoundsArchive.MAX_ARCHIVE_BYTES + 1], "sound.zip"));
    }

    private static byte[] zip(Entry... entries) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ZipOutputStream output = new ZipOutputStream(bytes)) {
            for (Entry entry : entries) {
                output.putNextEntry(new ZipEntry(entry.name));
                output.write(entry.bytes);
                output.closeEntry();
            }
        }
        return bytes.toByteArray();
    }

    private static final class Entry {
        final String name;
        final byte[] bytes;

        Entry(String name, byte[] bytes) {
            this.name = name;
            this.bytes = bytes;
        }
    }
}
