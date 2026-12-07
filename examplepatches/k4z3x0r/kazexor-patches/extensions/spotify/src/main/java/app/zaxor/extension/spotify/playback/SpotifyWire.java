// extensions/spotify/src/main/java/app/zaxor/extension/spotify/playback/SpotifyWire.java
// Java / Android API 26+ / Minimal zero-dependency protobuf wire codec for Spotify Esperanto messages
// Derived from spicetify/morphe-patches (GPL-3.0).

package app.zaxor.extension.spotify.playback;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

public final class SpotifyWire {

    private static final int WIRETYPE_VARINT = 0;
    private static final int WIRETYPE_FIXED64 = 1;
    private static final int WIRETYPE_LENGTH_DELIMITED = 2;
    private static final int WIRETYPE_FIXED32 = 5;

    private SpotifyWire() {
    }

    public static final class Writer {
        private final ByteArrayOutputStream out = new ByteArrayOutputStream();

        public void varint(int field, long v) {
            tag(field, WIRETYPE_VARINT);
            writeVarint(v);
        }

        public void bool(int field, boolean v) {
            varint(field, v ? 1L : 0L);
        }

        public void string(int field, String v) {
            bytes(field, v.getBytes(StandardCharsets.UTF_8));
        }

        public void bytes(int field, byte[] v) {
            tag(field, WIRETYPE_LENGTH_DELIMITED);
            writeVarint(v.length);
            out.write(v, 0, v.length);
        }

        public void message(int field, Writer nested) {
            bytes(field, nested.toByteArray());
        }

        public void rawVarint(long v) {
            writeVarint(v);
        }

        public byte[] toByteArray() {
            return out.toByteArray();
        }

        private void tag(int field, int wireType) {
            writeVarint(((long) field << 3) | wireType);
        }

        private void writeVarint(long value) {
            while (true) {
                if ((value & ~0x7FL) == 0L) {
                    out.write((int) value);
                    return;
                }
                out.write((int) ((value & 0x7FL) | 0x80L));
                value >>>= 7;
            }
        }
    }

    public static final class Reader {
        private final byte[] data;
        private int pos;
        private int field;
        private int type;

        public Reader(byte[] data) {
            this.data = data == null ? new byte[0] : data;
        }

        public boolean next() throws IOException {
            if (pos >= data.length) {
                return false;
            }
            long tag = readVarint();
            field = (int) (tag >>> 3);
            type = (int) (tag & 0x7L);
            return true;
        }

        public int field() {
            return field;
        }

        public int type() {
            return type;
        }

        public long varint() throws IOException {
            return readVarint();
        }

        public String string() throws IOException {
            return new String(bytes(), StandardCharsets.UTF_8);
        }

        public byte[] bytes() throws IOException {
            int length = readCheckedLength();
            byte[] value = new byte[length];
            System.arraycopy(data, pos, value, 0, length);
            pos += length;
            return value;
        }

        private int readCheckedLength() throws IOException {
            long rawLen = readVarint();
            if (rawLen < 0L || rawLen > (data.length - pos)) {
                throw new IOException("Invalid protobuf length " + rawLen);
            }
            return (int) rawLen;
        }

        public Reader message() throws IOException {
            return new Reader(bytes());
        }

        public void skip() throws IOException {
            switch (type) {
                case WIRETYPE_VARINT:
                    readVarint();
                    return;
                case WIRETYPE_FIXED64:
                    require(8);
                    pos += 8;
                    return;
                case WIRETYPE_LENGTH_DELIMITED:
                    pos += readCheckedLength();
                    return;
                case WIRETYPE_FIXED32:
                    require(4);
                    pos += 4;
                    return;
                default:
                    throw new IOException("Unsupported wire type " + type);
            }
        }

        private long readVarint() throws IOException {
            long result = 0L;
            int shift = 0;
            while (true) {
                require(1);
                int b = data[pos++] & 0xFF;
                result |= (long) (b & 0x7F) << shift;
                if ((b & 0x80) == 0) {
                    return result;
                }
                shift += 7;
                if (shift >= 64) {
                    throw new IOException("Malformed varint");
                }
            }
        }

        private void require(int length) throws IOException {
            if (length < 0 || (long) pos + length > data.length) {
                throw new IOException("Truncated protobuf message");
            }
        }
    }
}
