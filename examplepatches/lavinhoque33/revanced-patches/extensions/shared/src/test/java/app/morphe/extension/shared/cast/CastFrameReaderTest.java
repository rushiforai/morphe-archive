/*
 * Copyright 2026 lavin33.
 * Licensed under GPLv3.
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.extension.shared.cast;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.net.SocketTimeoutException;
import java.nio.ByteBuffer;

import org.json.JSONObject;
import org.junit.Test;

import app.morphe.extension.shared.cast.CastChannel.CastMessage;

public class CastFrameReaderTest {
    @Test
    public void timesOutMidHeaderAndBodyWithoutLosingFrameBoundaries() throws IOException {
        CastMessage first = heartbeat("PING");
        CastMessage second = heartbeat("PONG");
        byte[] firstBody = first.toByteArray();
        byte[] secondBody = second.toByteArray();
        byte[] bytes = ByteBuffer.allocate(2 * Integer.BYTES + firstBody.length + secondBody.length)
                .putInt(firstBody.length).put(firstBody).putInt(secondBody.length).put(secondBody).array();
        InputStream input = new TimedChunks(bytes, 2, Integer.BYTES + 3);
        CastConnection.FrameReader reader = new CastConnection.FrameReader();

        assertThrows(SocketTimeoutException.class, () -> reader.read(input));
        assertThrows(SocketTimeoutException.class, () -> reader.read(input));
        assertEquals(first, reader.read(input));
        assertEquals(second, reader.read(input));
    }

    @Test
    public void rejectsOutOfBoundsSizeBeforeReadingTheBody() {
        for (int length : new int[]{0, -1, 64 * 1024 + 1}) {
            // This stream times out at the start of the body if the reader incorrectly accepts the length.
            InputStream input = new TimedChunks(ByteBuffer.allocate(4).putInt(length).array(), 4);
            CastConnection.FrameReader reader = new CastConnection.FrameReader();
            IOException failure = assertThrows(IOException.class, () -> reader.read(input));
            assertEquals("Invalid Cast message length: " + length, failure.getMessage());
        }
    }

    @Test
    public void endOfStreamMidFrameIsNotAnIdleRead() {
        byte[] incompleteFrame = ByteBuffer.allocate(5).putInt(20).put((byte) 8).array();
        CastConnection.FrameReader reader = new CastConnection.FrameReader();
        assertThrows(EOFException.class, () -> reader.read(new ByteArrayInputStream(incompleteFrame)));
    }

    @Test
    public void lateMediaStatusCannotActivateCaptionsOnThePreviousLoad() throws Exception {
        JSONObject currentLoad = new JSONObject().put("requestId", 12);
        JSONObject previousLoad = new JSONObject().put("requestId", 11);
        JSONObject previousSession = new JSONObject().put("mediaSessionId", 30);
        JSONObject nextSession = new JSONObject().put("mediaSessionId", 31);

        assertFalse(CastConnection.isLoadMediaStatus(currentLoad, new JSONObject(), 12, 30));
        assertFalse(CastConnection.isLoadMediaStatus(new JSONObject(), previousSession, 12, 30));
        assertFalse(CastConnection.isLoadMediaStatus(previousLoad, nextSession, 12, 30));
        assertTrue(CastConnection.isLoadMediaStatus(currentLoad, nextSession, 12, 30));
    }

    private static CastMessage heartbeat(String type) {
        return CastMessage.newBuilder()
                .setProtocolVersion(0)
                .setSourceId("receiver-0")
                .setDestinationId("sender-0")
                .setNamespace("urn:x-cast:com.google.cast.tp.heartbeat")
                .setPayloadType(0)
                .setPayloadUtf8("{\"type\":\"" + type + "\"}")
                .build();
    }

    private static final class TimedChunks extends InputStream {
        private final byte[] bytes;
        private final int[] deadlines;
        private int offset;
        private int deadline;

        TimedChunks(byte[] bytes, int... deadlines) {
            this.bytes = bytes;
            this.deadlines = deadlines;
        }

        @Override
        public int read() throws SocketTimeoutException {
            int remaining = availableChunk();
            return remaining == 0 ? -1 : bytes[offset++] & 0xFF;
        }

        @Override
        public int read(byte[] destination, int start, int length) throws SocketTimeoutException {
            int remaining = availableChunk();
            if (remaining == 0) {
                return -1;
            }
            int count = Math.min(remaining, length);
            System.arraycopy(bytes, offset, destination, start, count);
            offset += count;
            return count;
        }

        private int availableChunk() throws SocketTimeoutException {
            int limit = deadline < deadlines.length ? deadlines[deadline] : bytes.length;
            if (offset == limit && deadline < deadlines.length) {
                deadline++;
                throw new SocketTimeoutException();
            }
            return limit - offset;
        }
    }
}
