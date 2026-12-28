/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 * Written by lavinhoque33, 2026-12-27.
 */

package app.morphe.extension.shared.spoof;

import org.junit.Test;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.nio.ByteBuffer;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

public class PlainStreamResponseTest {
    private static final byte[] DENIED = {58, 4, 8, 3, 16, 1};
    private final PlainStreamResponse response = new PlainStreamResponse();

    private void read(byte[] bytes, int offset, int length) {
        ByteBuffer buffer = ByteBuffer.allocate(length + 8);
        buffer.put((byte) 44);
        buffer.limit(length + 6);
        buffer.put(length + 1, (byte) 21);
        buffer.put(length + 2, (byte) 1);
        response.beforeRead(buffer);
        assertEquals(1, buffer.position());

        buffer.put(bytes, offset, length);
        byte[] original = buffer.array().clone();
        response.afterRead(buffer);

        assertEquals(length + 1, buffer.position());
        assertEquals(length + 6, buffer.limit());
        assertArrayEquals(original, buffer.array());
    }

    private void assertEverySplit(byte[] bytes, boolean denied) throws IOException {
        for (int split = 0; split <= bytes.length; split++) {
            response.reset(true, true);
            read(bytes, 0, split);
            assertEquals(0, response.takeError(1));
            assertEquals(0, response.takeError(-1));

            read(bytes, split, bytes.length - split);
            assertEquals(0, response.takeError(1));
            if (denied) {
                assertThrows(StreamAccessDeniedException.class, () -> response.takeError(0));
            } else {
                assertEquals("split " + split, 0, response.takeError(0));
            }
            assertEquals(0, response.takeError(0));
        }
    }

    @Test
    public void onlyExplicitDenialFailsAtEnd() throws IOException {
        assertEverySplit(DENIED, true);
        assertEverySplit(new byte[]{58, 2, 8, 1}, false);
        assertEverySplit(new byte[]{58, 2, 8, 2}, false);
        assertEverySplit(new byte[]{58, 2, 8, 3, 58, 2, 8, 1}, false);
        assertEverySplit(new byte[]{7, 1, 44}, false);
    }

    @Test
    public void mediaBeforeOrAfterStatusPreventsDenial() throws IOException {
        assertEverySplit(new byte[]{58, 2, 8, 3, 21, 3, 1, 2, 3}, false);
        assertEverySplit(new byte[]{21, 3, 1, 2, 3, 58, 2, 8, 3}, false);
    }

    @Test
    public void incompleteOrUnsupportedStatusIsNotDenial() throws IOException {
        for (int length = 0; length < DENIED.length; length++) {
            response.reset(true, true);
            read(DENIED, 0, length);
            assertEquals(0, response.takeError(0));
        }

        assertEverySplit(new byte[]{58, 2, 10, 3}, false);
        assertEverySplit(new byte[]{58, 2, 8, (byte) 0x83}, false);
        assertEverySplit(new byte[]{58, 3, 8, 3, 16}, false);
        assertEverySplit(new byte[]{58, 2, 8, 3, 58, 2, 8, (byte) 0x83}, false);
        assertEverySplit(new byte[]{58, 2, 8, 3, (byte) 0x80}, false);
        assertEverySplit(new byte[]{58, 2, 8, 3, 21}, false);
        assertEverySplit(new byte[]{58, 2, 8, 3, 58, 2, 8}, false);
        assertEverySplit(new byte[]{58, 2, 8, 3, 58, (byte) 0x81, 16}, false);
        assertEverySplit(new byte[]{58, (byte) 0x81, 16, 8, 3}, false);
    }

    @Test
    public void disabledChecksIgnoreMatchingBytes() throws IOException {
        response.reset(false, true);
        read(new byte[]{44}, 0, 1);
        assertEquals(0, response.takeError(0));

        response.reset(false, true);
        read(DENIED, 0, DENIED.length);
        assertEquals(0, response.takeError(0));

        response.reset(true, false);
        read(DENIED, 0, DENIED.length);
        assertEquals(0, response.takeError(0));
    }

    @Test
    public void firstSabrErrorFailsImmediatelyOnlyOnce() throws IOException {
        for (boolean checkDenied : new boolean[]{false, true}) {
            response.reset(true, checkDenied);
            read(DENIED, 0, 0);
            read(new byte[]{44}, 0, 1);
            assertEquals(HttpURLConnection.HTTP_UNAVAILABLE, response.takeError(12));
            read(DENIED, 0, DENIED.length);
            assertEquals(0, response.takeError(0));
        }
    }

    @Test
    public void resetDiscardsPendingErrorsAndPartialParts() throws IOException {
        response.reset(true, true);
        read(new byte[]{44}, 0, 1);
        response.reset(true, true);
        assertEquals(0, response.takeError(0));

        read(DENIED, 0, DENIED.length);
        response.reset(true, true);
        assertEquals(0, response.takeError(0));

        read(DENIED, 0, 3);
        response.reset(true, true);
        for (int index = 0; index < DENIED.length; index++) {
            read(DENIED, index, 1);
        }
        IOException denied = assertThrows(StreamAccessDeniedException.class, () -> response.takeError(0));
        assertTrue(StreamAccessDeniedException.isStreamDenial(new IOException(denied)));
        assertFalse(StreamAccessDeniedException.isStreamDenial(new IOException(denied.getMessage())));
    }
}
