package dev.cliplink.extension.core;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.fail;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.net.SocketTimeoutException;
import org.junit.Test;

public class FramesTest {
    private static byte[] header(long length) {
        return new byte[] {(byte) (length >>> 24), (byte) (length >>> 16), (byte) (length >>> 8), (byte) length};
    }

    private static byte[] frame(byte[] payload) {
        byte[] out = new byte[payload.length + 4];
        System.arraycopy(header(payload.length), 0, out, 0, 4);
        System.arraycopy(payload, 0, out, 4, payload.length);
        return out;
    }

    @Test
    public void writeThenReadRoundTrips() throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] payload = "{\"type\":\"PING\",\"n\":1}".getBytes("UTF-8");
        Frames.write(out, payload, 4096);
        byte[] wire = out.toByteArray();
        assertEquals(payload.length + 4, wire.length);
        assertEquals(0, wire[0]);
        assertEquals(payload.length, wire[3]);
        byte[] back = Frames.read(new ByteArrayInputStream(wire), 4096);
        assertArrayEquals(payload, back);
    }

    @Test
    public void readsTwoFramesInARow() throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Frames.write(out, new byte[] {1}, 10);
        Frames.write(out, new byte[] {2, 3}, 10);
        ByteArrayInputStream in = new ByteArrayInputStream(out.toByteArray());
        assertArrayEquals(new byte[] {1}, Frames.read(in, 10));
        assertArrayEquals(new byte[] {2, 3}, Frames.read(in, 10));
        assertNull(Frames.read(in, 10));
    }

    @Test
    public void cleanEndBeforeTheFirstByteReturnsNull() throws Exception {
        assertNull(Frames.read(new ByteArrayInputStream(new byte[0]), 10));
    }

    @Test
    public void acceptsAFrameAtTheLimit() throws Exception {
        byte[] payload = new byte[Limits.MAX_FRAME_PRE_AUTH];
        byte[] back = Frames.read(new ByteArrayInputStream(frame(payload)), Limits.MAX_FRAME_PRE_AUTH);
        assertEquals(Limits.MAX_FRAME_PRE_AUTH, back.length);
    }

    @Test
    public void rejectsAFrameAboveTheLimit() throws Exception {
        byte[] payload = new byte[Limits.MAX_FRAME_PRE_AUTH + 1];
        try {
            Frames.read(new ByteArrayInputStream(frame(payload)), Limits.MAX_FRAME_PRE_AUTH);
            fail();
        } catch (ProtocolException expected) {
            assertEquals("frame too large", expected.getMessage());
        }
    }

    @Test
    public void checksTheLengthBeforeItAllocatesOrReads() throws Exception {
        // The header says 4 GiB - 1. The stream has no payload. The reader must refuse at once.
        byte[] wire = header(0xFFFFFFFFL);
        try {
            Frames.read(new ByteArrayInputStream(wire), Limits.MAX_FRAME);
            fail();
        } catch (ProtocolException expected) {
            assertEquals("frame too large", expected.getMessage());
        }
        // A length above Integer.MAX_VALUE must not turn into a negative number.
        try {
            Frames.read(new ByteArrayInputStream(header(0x80000000L)), Limits.MAX_FRAME);
            fail();
        } catch (ProtocolException expected) {
            assertEquals("frame too large", expected.getMessage());
        }
    }

    @Test
    public void rejectsLengthZero() throws Exception {
        try {
            Frames.read(new ByteArrayInputStream(header(0)), 10);
            fail();
        } catch (ProtocolException expected) {
            assertEquals("empty frame", expected.getMessage());
        }
    }

    @Test
    public void writeRejectsEmptyAndLargePayloads() throws Exception {
        try {
            Frames.write(new ByteArrayOutputStream(), new byte[0], 10);
            fail();
        } catch (ProtocolException expected) {
            // ok
        }
        try {
            Frames.write(new ByteArrayOutputStream(), new byte[11], 10);
            fail();
        } catch (ProtocolException expected) {
            // ok
        }
    }

    @Test
    public void truncatedHeaderOrPayloadIsAnEofError() throws Exception {
        try {
            Frames.read(new ByteArrayInputStream(new byte[] {0, 0}), 10);
            fail();
        } catch (EOFException expected) {
            // ok
        }
        byte[] wire = frame(new byte[] {1, 2, 3, 4});
        byte[] cut = new byte[wire.length - 1];
        System.arraycopy(wire, 0, cut, 0, cut.length);
        try {
            Frames.read(new ByteArrayInputStream(cut), 10);
            fail();
        } catch (EOFException expected) {
            // ok
        }
    }

    @Test
    public void timeoutBeforeTheFirstByteIsAnIdleTimeout() throws Exception {
        InputStream silent = new InputStream() {
            @Override
            public int read() throws IOException {
                throw new SocketTimeoutException();
            }
        };
        try {
            Frames.read(silent, 10);
            fail();
        } catch (Frames.IdleTimeoutException expected) {
            // ok
        }
    }

    @Test
    public void slowSenderIsAcceptedUntilTheDeadline() throws Exception {
        final byte[] wire = frame(new byte[] {9, 8, 7});
        InputStream slow = new InputStream() {
            private int pos;
            private boolean timeoutNext;

            @Override
            public int read() throws IOException {
                return pos < wire.length ? (wire[pos++] & 0xff) : -1;
            }

            @Override
            public int read(byte[] b, int off, int len) throws IOException {
                timeoutNext = !timeoutNext;
                if (timeoutNext) {
                    throw new SocketTimeoutException();
                }
                if (pos >= wire.length) {
                    return -1;
                }
                b[off] = wire[pos++];
                return 1;
            }
        };
        assertArrayEquals(new byte[] {9, 8, 7}, Frames.read(slow, 10, 5000));
    }

    @Test
    public void stalledSenderFailsAfterTheDeadline() throws Exception {
        InputStream stalled = new InputStream() {
            private boolean first = true;

            @Override
            public int read() throws IOException {
                if (first) {
                    first = false;
                    return 0;
                }
                throw new SocketTimeoutException();
            }

            @Override
            public int read(byte[] b, int off, int len) throws IOException {
                throw new SocketTimeoutException();
            }
        };
        try {
            Frames.read(stalled, 10, 50);
            fail();
        } catch (SocketTimeoutException expected) {
            // ok
        }
    }
}
