package dev.cliplink.extension.core;

import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.SocketTimeoutException;

/**
 * Frame codec: 4-byte unsigned big-endian length, then the payload.
 * The reader checks the length before it allocates the payload buffer.
 */
public final class Frames {
    private Frames() {
    }

    /**
     * The stream had no byte before the read timeout. No data was consumed,
     * so the caller can read again.
     */
    public static final class IdleTimeoutException extends IOException {
        private static final long serialVersionUID = 1L;

        public IdleTimeoutException() {
            super("idle");
        }
    }

    /** Longest time to wait for the rest of a frame after its first byte arrived. */
    private static final long COMPLETE_FRAME_MS = 30_000L;

    /**
     * Reads one frame.
     *
     * @param maxPayload the largest payload that the caller accepts
     * @return the payload, or null when the stream ended before the first byte
     * @throws IdleTimeoutException when the stream had no byte before the socket timeout
     * @throws ProtocolException when the length is 0 or above {@code maxPayload}
     * @throws EOFException when the stream ends inside a frame
     */
    public static byte[] read(InputStream in, int maxPayload) throws IOException, ProtocolException {
        return read(in, maxPayload, COMPLETE_FRAME_MS);
    }

    /**
     * Same as {@link #read(InputStream, int)}. The rest of the frame must arrive within
     * {@code completeMs} milliseconds after its first byte.
     */
    public static byte[] read(InputStream in, int maxPayload, long completeMs)
            throws IOException, ProtocolException {
        int first;
        try {
            first = in.read();
        } catch (SocketTimeoutException e) {
            throw new IdleTimeoutException();
        }
        if (first < 0) {
            return null;
        }
        long deadline = System.nanoTime() + completeMs * 1_000_000L;
        byte[] header = new byte[4];
        header[0] = (byte) first;
        readFully(in, header, 1, 3, deadline);
        long length = ((header[0] & 0xffL) << 24) | ((header[1] & 0xffL) << 16)
                | ((header[2] & 0xffL) << 8) | (header[3] & 0xffL);
        if (length == 0) {
            throw new ProtocolException("empty frame");
        }
        if (length > maxPayload) {
            throw new ProtocolException("frame too large");
        }
        byte[] payload = new byte[(int) length];
        readFully(in, payload, 0, payload.length, deadline);
        return payload;
    }

    private static void readFully(InputStream in, byte[] buffer, int offset, int length, long deadline)
            throws IOException {
        int done = 0;
        while (done < length) {
            try {
                int count = in.read(buffer, offset + done, length - done);
                if (count < 0) {
                    throw new EOFException("stream ended inside a frame");
                }
                done += count;
            } catch (SocketTimeoutException e) {
                if (System.nanoTime() - deadline > 0) {
                    throw new SocketTimeoutException("frame did not complete in time");
                }
            }
        }
    }

    /**
     * Writes one frame and flushes.
     *
     * @throws ProtocolException when the payload is empty or above {@code maxPayload}
     */
    public static void write(OutputStream out, byte[] payload, int maxPayload)
            throws IOException, ProtocolException {
        if (payload.length == 0) {
            throw new ProtocolException("empty frame");
        }
        if (payload.length > maxPayload) {
            throw new ProtocolException("frame too large");
        }
        byte[] frame = new byte[payload.length + 4];
        frame[0] = (byte) (payload.length >>> 24);
        frame[1] = (byte) (payload.length >>> 16);
        frame[2] = (byte) (payload.length >>> 8);
        frame[3] = (byte) payload.length;
        System.arraycopy(payload, 0, frame, 4, payload.length);
        out.write(frame);
        out.flush();
    }
}
