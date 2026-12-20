/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0 or later.
 * Written by lavin33, 2026-12-04
 */

package app.morphe.extension.shared.patches.font;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.concurrent.atomic.AtomicInteger;

public class CustomFontFileTest {
    private static final CustomFontFile.PlatformCheck ACCEPT_ALL = file -> true;

    @Rule
    public final TemporaryFolder folder = new TemporaryFolder();

    private static byte[] resource(String name) throws IOException {
        try (InputStream in = CustomFontFileTest.class.getResourceAsStream("/custom-font-fixtures/" + name)) {
            assertNotNull("Missing test font " + name, in);
            return in.readAllBytes();
        }
    }

    private File write(byte[] content) throws IOException {
        File file = folder.newFile();
        Files.write(file.toPath(), content);
        return file;
    }

    private static InputStream stream(byte[] content) {
        return new ByteArrayInputStream(content);
    }

    private File filesDirectory() throws IOException {
        return folder.newFolder();
    }

    @Test
    public void staticFontHasNoVariationAxes() throws IOException {
        CustomFontFile.Info info = CustomFontFile.inspect(write(resource("static-subset.ttf")));

        assertNotNull(info);
        assertFalse(info.hasWeightAxis);
        assertFalse(info.hasItalicAxis);
    }

    @Test
    public void variableFontReportsItsWeightRange() throws IOException {
        CustomFontFile.Info info = CustomFontFile.inspect(write(resource("variable-subset.ttf")));

        assertNotNull(info);
        assertTrue(info.hasWeightAxis);
        assertEquals(300, info.minWeight);
        assertEquals(900, info.maxWeight);
        assertFalse(info.hasItalicAxis);
    }

    @Test
    public void truncatedFontIsRejected() throws IOException {
        byte[] font = resource("static-subset.ttf");

        assertNull(CustomFontFile.inspect(write(Arrays.copyOf(font, font.length / 2))));
    }

    @Test
    public void fileThatEndsInsideTheTableDirectoryIsRejected() throws IOException {
        byte[] font = resource("static-subset.ttf");

        assertNull(CustomFontFile.inspect(write(Arrays.copyOf(font, 20))));
    }

    @Test
    public void textFileAndEmptyFileAreRejected() throws IOException {
        assertNull(CustomFontFile.inspect(write("this is not a font, just text in a .ttf".getBytes())));
        assertNull(CustomFontFile.inspect(write(new byte[0])));
    }

    @Test
    public void fontCollectionAndWebFontAreRejected() throws IOException {
        byte[] font = resource("static-subset.ttf");

        for (String signature : new String[]{"ttcf", "wOFF", "wOF2"}) {
            byte[] changed = font.clone();
            System.arraycopy(signature.getBytes(), 0, changed, 0, 4);
            assertNull(signature, CustomFontFile.inspect(write(changed)));
        }
    }

    @Test
    public void openTypeSignatureIsAccepted() throws IOException {
        byte[] font = resource("static-subset.ttf").clone();
        System.arraycopy("OTTO".getBytes(), 0, font, 0, 4);

        assertNotNull(CustomFontFile.inspect(write(font)));
    }

    @Test
    public void tableThatEndsAfterTheFileIsRejected() throws IOException {
        byte[] font = resource("static-subset.ttf").clone();
        // The length of the first table in the directory.
        ByteBuffer.wrap(font).putInt(12 + 12, font.length);

        assertNull(CustomFontFile.inspect(write(font)));
    }

    @Test
    public void importStoresTheFontInTheFilesDirectory() throws IOException {
        File files = filesDirectory();
        byte[] font = resource("variable-subset.ttf");

        assertTrue(CustomFontFile.importFont(stream(font), files, ACCEPT_ALL));

        assertArrayEquals(font, Files.readAllBytes(CustomFontFile.getStoredFile(files).toPath()));
        assertEquals(1, files.list().length);
    }

    @Test
    public void failedImportKeepsThePreviousFont() throws IOException {
        File files = filesDirectory();
        byte[] previous = resource("static-subset.ttf");
        assertTrue(CustomFontFile.importFont(stream(previous), files, ACCEPT_ALL));

        byte[] truncated = Arrays.copyOf(previous, 100);
        assertFalse(CustomFontFile.importFont(stream(truncated), files, ACCEPT_ALL));
        assertFalse(CustomFontFile.importFont(stream("text".getBytes()), files, ACCEPT_ALL));
        assertFalse(CustomFontFile.importFont(stream(resource("variable-subset.ttf")), files, file -> false));

        assertArrayEquals(previous, Files.readAllBytes(CustomFontFile.getStoredFile(files).toPath()));
        assertEquals("No staged file is left", 1, files.list().length);
    }

    @Test
    public void platformCheckSeesTheCompleteStagedFont() throws IOException {
        File files = filesDirectory();
        byte[] font = resource("static-subset.ttf");
        AtomicInteger checkedLength = new AtomicInteger(-1);

        assertTrue(CustomFontFile.importFont(stream(font), files, file -> {
            checkedLength.set((int) file.length());
            return true;
        }));

        assertEquals(font.length, checkedLength.get());
    }

    @Test
    public void fileOverTheSizeLimitIsNotStored() throws IOException {
        File files = filesDirectory();
        InputStream endless = new InputStream() {
            @Override
            public int read() {
                return 0;
            }

            @Override
            public int read(byte[] buffer, int offset, int length) {
                return length;
            }
        };

        assertFalse(CustomFontFile.importFont(endless, files, ACCEPT_ALL));

        assertEquals(0, files.list().length);
    }

    @Test
    public void deleteRemovesTheStoredFont() throws IOException {
        File files = filesDirectory();
        assertTrue(CustomFontFile.importFont(stream(resource("static-subset.ttf")), files, ACCEPT_ALL));

        CustomFontFile.deleteStoredFile(files);

        assertFalse(CustomFontFile.getStoredFile(files).exists());
    }
}
