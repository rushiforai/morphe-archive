package app.template.extension.zalo.vault;

import static org.junit.Assert.assertEquals;

import java.io.ByteArrayOutputStream;
import java.util.Arrays;
import java.util.Collections;
import java.util.zip.GZIPOutputStream;

import org.junit.Test;

public class VaultContentTest {
    private static byte[] bytes(int... values) {
        byte[] out = new byte[Math.max(16, values.length)];
        for (int index = 0; index < values.length; index++) out[index] = (byte) values[index];
        return out;
    }

    private static byte[] gzip(byte[] content) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (GZIPOutputStream gzip = new GZIPOutputStream(out)) {
            gzip.write(content);
        }
        return out.toByteArray();
    }

    /** Deleting one of these loses messages. */
    @Test
    public void messageBackupIsNeverMedia() throws Exception {
        byte[] row = new byte[200_000];
        new java.util.Random(1).nextBytes(row);
        byte[] pack = TextPack.encode(Collections.singletonList(TextPack.Record.message(7, "99", "1", "2", "3", false, row)));
        assertEquals(VaultContent.MESSAGES, VaultContent.typeOf(pack));
        // Only the start of a large pack is fetched.
        assertEquals(VaultContent.MESSAGES, VaultContent.typeOf(Arrays.copyOf(pack, 50_000)));
        assertEquals(VaultContent.MESSAGES, VaultContent.typeOf(Arrays.copyOf(pack, 12)));
        assertEquals(VaultContent.MESSAGES, VaultContent.typeOf(TextPack.encode(Collections.<TextPack.Record>emptyList())));
        assertEquals(VaultContent.MESSAGES, VaultContent.typeOf("{\"v\":1,\"logs\":[\"a\"]}".getBytes()));
        assertEquals(VaultContent.MESSAGES, VaultContent.typeOf("{\"at\":5,\"next\":3,\"v\":1}".getBytes()));
        assertEquals(VaultContent.MESSAGES, VaultContent.typeOf(new byte[0]));
    }

    @Test
    public void recognisesMedia() throws Exception {
        assertEquals(VaultContent.PHOTO, VaultContent.typeOf(bytes(0xFF, 0xD8, 0xFF, 0xE0)));
        assertEquals(VaultContent.PHOTO, VaultContent.typeOf(bytes(0, 0, 0, 24, 'f', 't', 'y', 'p', 'h', 'e', 'i', 'c')));
        assertEquals(VaultContent.PHOTO, VaultContent.typeOf(bytes(0xFF, 0x0A, 0x7A)));
        assertEquals(VaultContent.PHOTO, VaultContent.typeOf(bytes(0, 0, 0, 12, 'J', 'X', 'L', ' ', 0x0D, 0x0A, 0x87, 0x0A)));
        assertEquals("jxl", VaultContent.extension(bytes(0xFF, 0x0A, 0x7A)));
        assertEquals(VaultContent.VIDEO, VaultContent.typeOf(bytes(0, 0, 0, 24, 'f', 't', 'y', 'p', 'i', 's', 'o', 'm')));
        assertEquals(VaultContent.VOICE, VaultContent.typeOf(bytes(0, 0, 0, 24, 'f', 't', 'y', 'p', 'M', '4', 'A', ' ')));
        assertEquals(VaultContent.VOICE, VaultContent.typeOf(bytes(0xFF, 0xF1, 0x50)));
        assertEquals(VaultContent.FILE, VaultContent.typeOf(bytes('%', 'P', 'D', 'F')));
        assertEquals(VaultContent.FILE, VaultContent.typeOf("{\"name\":1}".getBytes()));
        assertEquals(VaultContent.FILE, VaultContent.typeOf(gzip("a user's archive".getBytes())));
    }
}
