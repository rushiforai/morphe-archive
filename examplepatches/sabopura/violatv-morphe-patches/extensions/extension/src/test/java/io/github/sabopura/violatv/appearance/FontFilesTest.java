package io.github.sabopura.violatv.appearance;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.when;

import android.content.ContentResolver;
import android.content.Context;
import android.graphics.Typeface;
import android.net.Uri;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.mockito.MockedConstruction;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

public class FontFilesTest {
    @Rule public final TemporaryFolder storage = new TemporaryFolder();
    private final Context context = mock(Context.class);
    private final ContentResolver resolver = mock(ContentResolver.class);
    private final Uri uri = mock(Uri.class);

    @Before
    public void setUp() {
        when(context.getNoBackupFilesDir()).thenReturn(storage.getRoot());
        when(context.getContentResolver()).thenReturn(resolver);
    }

    @After
    public void removeBoth() throws IOException {
        FontFiles.remove(context, false);
        FontFiles.remove(context, true);
    }

    /** One full name and one format 12 character mapping. Only the platform's face builder is mocked. */
    private static byte[] tables(String name, int codePoint) {
        byte[] label = name.getBytes(StandardCharsets.UTF_16BE);
        ByteBuffer buf = ByteBuffer.allocate(102 + label.length);
        buf.putInt(0x00010000).putChar((char) 2).position(12);
        buf.putInt(0x636d6170).putInt(0).putInt(44).putInt(40);
        buf.putInt(0x6e616d65).putInt(0).putInt(84).putInt(18 + label.length);
        buf.putInt(1).putInt(0x0003000a).putInt(12);
        buf.putInt(0x000c0000).putInt(28).putInt(0).putInt(1).putInt(codePoint).putInt(codePoint).putInt(5);
        buf.putInt(1).putChar((char) 18).putInt(0x00030001).putInt(0x04090004);
        buf.putChar((char) label.length).putChar((char) 0).put(label);
        return buf.array();
    }

    private void choose(boolean emoji, byte[] data) throws IOException {
        when(resolver.openInputStream(uri)).thenReturn(new ByteArrayInputStream(data));
        FontFiles.install(context, emoji, uri);
    }

    @Test
    public void replacementCancellationAndRemovalAreIndependent() throws IOException {
        Typeface text = mock(Typeface.class), emoji = mock(Typeface.class), changed = mock(Typeface.class);
        try (MockedConstruction<Typeface.Builder> built = mockConstruction(Typeface.Builder.class,
                (builder, call) -> when(builder.build()).thenReturn(new Typeface[] {text, emoji, changed}[call.getCount() - 1]))) {
            choose(false, tables("First", 'A'));
            choose(true, tables("Icons", 0x1f600));
            FontFiles.install(context, false, null);
            assertSame(text, FontFiles.get(false));
            choose(false, tables("New\nFace", 'B'));
            FontFiles.load(context);
            assertEquals(3, built.constructed().size());
            assertEquals("NewFace", FontFiles.name(false));
            assertSame(changed, FontFiles.get(false));
            FontFiles.remove(context, false);
            assertNull(FontFiles.name(false));
            assertNull(FontFiles.get(false));
            assertEquals("Icons", FontFiles.name(true));
            assertSame(emoji, FontFiles.get(true));
            assertEquals(1, storage.getRoot().listFiles().length);
        }
    }

    @Test
    public void unreadableOrInvalidReplacementDoesNotDisturbThePreviousCopy() throws IOException {
        Typeface original = mock(Typeface.class);
        byte[] data = tables("Original", 0x1f680);
        try (MockedConstruction<Typeface.Builder> built = mockConstruction(Typeface.Builder.class,
                (builder, call) -> when(builder.build()).thenReturn(call.getCount() == 1 ? original : null))) {
            choose(true, data);
            assertEquals("no_emoji", assertThrows(IOException.class, () -> choose(true, tables("Arrows", 0x1f850))).getMessage());
            assertEquals("invalid_font", assertThrows(IOException.class, () -> choose(true, new byte[0])).getMessage());
            byte[] truncated = data.clone();
            ByteBuffer.wrap(truncated).putInt(20, Integer.MAX_VALUE);
            assertEquals("invalid_font", assertThrows(IOException.class, () -> choose(true, truncated)).getMessage());
            assertEquals("invalid_font", assertThrows(IOException.class, () -> choose(true, tables("Broken", 0x1f600))).getMessage());
            when(resolver.openInputStream(uri)).thenThrow(new SecurityException());
            assertThrows(IOException.class, () -> FontFiles.install(context, true, uri));
            assertEquals(2, built.constructed().size());
            assertSame(original, FontFiles.get(true));
            assertEquals("Original", FontFiles.name(true));
            File[] saved = storage.getRoot().listFiles();
            assertEquals(1, saved.length);
            assertArrayEquals(data, Files.readAllBytes(saved[0].toPath()));
        }
    }

    @Test
    public void bmpEmojiIsAcceptedButChessSymbolsAreNot() throws IOException {
        Typeface face = mock(Typeface.class);
        try (MockedConstruction<Typeface.Builder> built = mockConstruction(Typeface.Builder.class,
                (builder, call) -> when(builder.build()).thenReturn(face))) {
            byte[] coffee = tables("Coffee", 0x2615);
            ByteBuffer cmap = ByteBuffer.wrap(coffee);
            cmap.position(48);
            cmap.putInt(0x00030001).putInt(12).putInt(0x00040018).putInt(2).putInt(0);
            cmap.putShort((short) 0).putInt(0x26150000).putInt(0x26150000).putShort((short) 0);
            choose(true, coffee);
            assertEquals("no_emoji", assertThrows(IOException.class, () -> choose(true, tables("Chess", 0x1fa00))).getMessage());
            assertSame(face, FontFiles.get(true));
            assertEquals(1, built.constructed().size());
        }
    }

    @Test
    public void oversizedStoredFontDoesNotBlockTheOtherSlotOnRestart() throws IOException {
        try (RandomAccessFile large = new RandomAccessFile(storage.newFile("violatv-text.ttf"), "rw")) {
            large.setLength(FontFiles.MAX_BYTES + 1L);
        }
        Files.write(storage.newFile("violatv-emoji.ttf").toPath(), tables("Emoji", 0x1f9d1));
        Typeface emoji = mock(Typeface.class);
        try (MockedConstruction<Typeface.Builder> built = mockConstruction(Typeface.Builder.class,
                (builder, call) -> when(builder.build()).thenReturn(emoji))) {
            FontFiles.load(context);
            assertNull(FontFiles.get(false));
            assertSame(emoji, FontFiles.get(true));
            assertEquals(1, built.constructed().size());
        }
    }

    @Test public void blankNameUsesTheSlotLabelAndBadOffsetsPreserveThatCopy() throws IOException {
        Typeface face = mock(Typeface.class);
        try (MockedConstruction<Typeface.Builder> built = mockConstruction(Typeface.Builder.class,
                (builder, args) -> when(builder.build()).thenReturn(face))) {
            byte[] blank = tables("  ", 'R');
            choose(false, blank);
            assertEquals("Text.ttf", FontFiles.name(false));
            byte[] invalid = tables("Example", 'R');
            ByteBuffer.wrap(invalid).putChar(84 + 4, Character.MAX_VALUE);
            IOException rejected = assertThrows(IOException.class, () -> choose(false, invalid));
            assertEquals("invalid_font", rejected.getMessage());
            assertTrue(rejected.getCause() instanceof IllegalArgumentException);
            assertSame(face, FontFiles.get(false));
            assertArrayEquals(blank, Files.readAllBytes(new File(storage.getRoot(), "violatv-text.ttf").toPath()));
            assertEquals(1, built.constructed().size());
        }
    }
}
