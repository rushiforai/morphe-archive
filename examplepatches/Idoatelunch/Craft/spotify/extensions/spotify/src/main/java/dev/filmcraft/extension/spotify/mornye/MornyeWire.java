package dev.filmcraft.extension.spotify.mornye;

import java.io.ByteArrayOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Minimal protobuf wire encoder/decoder for Spotify Esperanto metadata and playlist messages.
 */
final class MornyeWire {
    private MornyeWire() {}

    static final class Reader {
        private final byte[] data;
        private int pos;
        private final int limit;
        private int field;
        private int wireType;

        Reader(byte[] data) {
            this(data, 0, data.length);
        }

        private Reader(byte[] data, int start, int limit) {
            this.data = data;
            this.pos = start;
            this.limit = limit;
        }

        boolean next() throws IOException {
            if (pos >= limit) return false;
            long tag = varint();
            field = (int) (tag >>> 3);
            wireType = (int) (tag & 0x7);
            if (field == 0) throw new IOException("Invalid protobuf field 0");
            return true;
        }

        int field() {
            return field;
        }

        int wireType() {
            return wireType;
        }

        long varint() throws IOException {
            long result = 0;
            for (int shift = 0; shift < 64; shift += 7) {
                if (pos >= limit) throw new EOFException("Truncated varint");
                int b = data[pos++] & 0xff;
                result |= (long) (b & 0x7f) << shift;
                if ((b & 0x80) == 0) return result;
            }
            throw new IOException("Varint too long");
        }

        long zigzag() throws IOException {
            long n = varint();
            return (n >>> 1) ^ -(n & 1);
        }

        byte[] bytes() throws IOException {
            long len = varint();
            if (len < 0 || len > limit - pos) throw new EOFException("Truncated bytes");
            int count = (int) len;
            byte[] out = new byte[count];
            System.arraycopy(data, pos, out, 0, count);
            pos += count;
            return out;
        }

        String string() throws IOException {
            long len = varint();
            if (len < 0 || len > limit - pos) throw new EOFException("Truncated string");
            int count = (int) len;
            String s = new String(data, pos, count, StandardCharsets.UTF_8);
            pos += count;
            return s;
        }

        Reader message() throws IOException {
            long len = varint();
            if (len < 0 || len > limit - pos) throw new EOFException("Truncated message");
            int start = pos;
            pos += (int) len;
            return new Reader(data, start, pos);
        }

        void skip() throws IOException {
            switch (wireType) {
                case 0:
                    varint();
                    break;
                case 1:
                    advance(8);
                    break;
                case 2:
                    long len = varint();
                    if (len < 0 || len > limit - pos) throw new EOFException("Truncated skip");
                    pos += (int) len;
                    break;
                case 5:
                    advance(4);
                    break;
                default:
                    throw new IOException("Unsupported wire type " + wireType);
            }
        }

        private void advance(int count) throws IOException {
            if (count > limit - pos) throw new EOFException("Truncated fixed field");
            pos += count;
        }
    }

    static final class Writer {
        private final ByteArrayOutputStream out = new ByteArrayOutputStream();

        void tag(int field, int wireType) {
            varint(((long) field << 3) | wireType);
        }

        void varint(long value) {
            long v = value;
            while ((v & ~0x7fL) != 0) {
                out.write((int) ((v & 0x7fL) | 0x80L));
                v >>>= 7;
            }
            out.write((int) v);
        }

        void bool(int field, boolean value) {
            if (!value) return;
            tag(field, 0);
            out.write(1);
        }

        void int32(int field, int value) {
            tag(field, 0);
            varint(value);
        }

        void string(int field, String value) {
            byte[] bytes = value.getBytes(StandardCharsets.UTF_8);
            tag(field, 2);
            varint(bytes.length);
            out.write(bytes, 0, bytes.length);
        }

        void bytes(int field, byte[] bytes) {
            if (bytes == null || bytes.length == 0) return;
            tag(field, 2);
            varint(bytes.length);
            out.write(bytes, 0, bytes.length);
        }

        void message(int field, Writer nested) {
            byte[] bytes = nested.toByteArray();
            tag(field, 2);
            varint(bytes.length);
            out.write(bytes, 0, bytes.length);
        }

        byte[] toByteArray() {
            return out.toByteArray();
        }
    }
}
