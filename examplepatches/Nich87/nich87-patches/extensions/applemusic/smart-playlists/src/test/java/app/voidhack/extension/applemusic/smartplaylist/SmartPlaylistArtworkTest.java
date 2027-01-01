package app.voidhack.extension.applemusic.smartplaylist;

import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.file.Files;
import java.util.Base64;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class SmartPlaylistArtworkTest {
    @Rule public final TemporaryFolder temporary = new TemporaryFolder();

    private File squareJpeg() throws IOException {
        File file = temporary.newFile();
        // A 2x2 grayscale JPEG. Android's unit test classpath lacks ImageIO.
        Files.write(file.toPath(), Base64.getDecoder().decode(
                "/9j/4AAQSkZJRgABAgAAAQABAAD/2wBDAAgGBgcGBQgHBwcJCQgKDBQNDAsLDBkSEw8UHRofHh0aHBwgJC4nICIs"
                + "IxwcKDcpLDAxNDQ0Hyc5PTgyPC4zNDL/wAALCAACAAIBAREA/8QAHwAAAQUBAQEBAQEAAAAAAAAAAAECAwQFBgcI"
                + "CQoL/8QAtRAAAgEDAwIEAwUFBAQAAAF9AQIDAAQRBRIhMUEGE1FhByJxFDKBkaEII0KxwRVS0fAkM2JyggkKFhcY"
                + "GRolJicoKSo0NTY3ODk6Q0RFRkdISUpTVFVWV1hZWmNkZWZnaGlqc3R1dnd4eXqDhIWGh4iJipKTlJWWl5iZmqKj"
                + "pKWmp6ipqrKztLW2t7i5usLDxMXGx8jJytLT1NXW19jZ2uHi4+Tl5ufo6erx8vP09fb3+Pn6/9oACAEBAAA/APn+"
                + "v//Z"));
        return file;
    }

    @Test public void acceptsSquareJpeg() throws IOException {
        assertTrue(SmartPlaylistArtwork.JpegMarkers.valid(squareJpeg()));
    }

    @Test public void rejectsWrongOrTruncatedEndMarker() throws IOException {
        File file = squareJpeg();
        try (RandomAccessFile output = new RandomAccessFile(file, "rw")) {
            output.seek(output.length() - 1);
            output.write(0xd8);
            assertFalse(SmartPlaylistArtwork.JpegMarkers.valid(file));
            output.setLength(output.length() - 1);
            assertFalse(SmartPlaylistArtwork.JpegMarkers.valid(file));
        }
    }

    @Test public void rejectsBadHeaderAndShortFile() throws IOException {
        File file = squareJpeg();
        try (RandomAccessFile output = new RandomAccessFile(file, "rw")) {
            output.writeShort(0xffd9);
            assertFalse(SmartPlaylistArtwork.JpegMarkers.valid(file));
            output.setLength(3);
            output.seek(0);
            output.writeShort(0xffd8);
            assertFalse(SmartPlaylistArtwork.JpegMarkers.valid(file));
        }
    }
}
