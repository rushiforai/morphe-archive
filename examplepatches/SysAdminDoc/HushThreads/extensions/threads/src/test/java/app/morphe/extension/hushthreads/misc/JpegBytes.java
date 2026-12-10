/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.morphe.extension.hushthreads.misc;

import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;

/**
 * Builds JPEG files byte by byte, the way a phone camera lays them out: the start marker, the
 * header segments, the tables, two scans with stuffed bytes and restart markers, and the end.
 */
final class JpegBytes {
    static final int APP0 = 0xE0;
    static final int APP1 = 0xE1;
    static final int APP2 = 0xE2;
    static final int APP13 = 0xED;
    static final int APP14 = 0xEE;
    static final int COM = 0xFE;

    private final ByteArrayOutputStream bytes = new ByteArrayOutputStream();

    private JpegBytes() {
    }

    /** A file so far holding only the start marker. */
    static JpegBytes jpeg() {
        return new JpegBytes().raw(0xFF, 0xD8);
    }

    JpegBytes raw(int... values) {
        for (int value : values) bytes.write(value);
        return this;
    }

    JpegBytes raw(byte[] data) {
        bytes.write(data, 0, data.length);
        return this;
    }

    JpegBytes segment(int marker, byte[] payload) {
        int length = payload.length + 2;
        return raw(0xFF, marker, length >> 8, length & 0xFF).raw(payload);
    }

    /** The tables, both scans and the end marker: everything a viewer needs to draw it. */
    JpegBytes picture() {
        byte[] quantization = new byte[65];
        for (int i = 1; i < quantization.length; i++) quantization[i] = (byte) i;
        byte[] huffman = new byte[18];
        huffman[2] = 1;
        segment(0xDB, quantization);
        segment(0xC0, new byte[]{8, 0, 16, 0, 16, 1, 1, 0x11, 0});
        segment(0xC4, huffman);
        segment(0xDD, new byte[]{0, 4});
        segment(0xDA, new byte[]{1, 1, 0, 0, 63, 0});
        raw(0x12, 0x34, 0xFF, 0x00, 0x56, 0xFF, 0xD0, 0x78, 0x9A, 0xFF, 0xD1, 0xBC);
        segment(0xC4, huffman);
        segment(0xDA, new byte[]{1, 1, 0, 0, 63, 0});
        raw(0xDE, 0xFF, 0x00, 0xF0);
        return raw(0xFF, 0xD9);
    }

    byte[] bytes() {
        return bytes.toByteArray();
    }

    /** A phone photo: JFIF, Exif with the camera, an orientation and a GPS position, then XMP. */
    static byte[] withGpsExif() {
        return jpeg().segment(APP0, jfif()).segment(APP1, exif(true, 6, true, true))
                .segment(APP1, xmp()).picture().bytes();
    }

    static byte[] jfif() {
        return join(ascii("JFIF\0"), new byte[]{1, 2, 0, 0, 1, 0, 1, 0, 0});
    }

    /** A JFIF extension segment holding a thumbnail. */
    static byte[] jfxx() {
        return join(ascii("JFXX\0"), new byte[]{0x10, (byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xD9});
    }

    /**
     * An Exif payload. [orientation] 0 leaves the tag out. [camera] adds Make and Model, [gps] a
     * GPS directory with a latitude. With only an orientation it is laid out the way the scrubber
     * writes its own.
     */
    static byte[] exif(boolean little, int orientation, boolean camera, boolean gps) {
        ByteBuffer b = ByteBuffer.allocate(256).order(little ? ByteOrder.LITTLE_ENDIAN : ByteOrder.BIG_ENDIAN);
        b.put(ascii("Exif\0\0"));
        byte order = (byte) (little ? 'I' : 'M');
        b.put(order).put(order).putShort((short) 42).putInt(8);
        int entries = (camera ? 2 : 0) + (orientation > 0 ? 1 : 0) + (gps ? 1 : 0);
        byte[] make = ascii("Google\0");
        byte[] model = ascii("Pixel 9 Pro\0");
        int next = 8 + 2 + 12 * entries + 4;
        int makeAt = next;
        int modelAt = makeAt + make.length;
        if (camera) next += make.length + model.length;
        int gpsAt = next;
        b.putShort((short) entries);
        if (camera) {
            entry(b, 0x010F, 2, make.length).putInt(makeAt);
            entry(b, 0x0110, 2, model.length).putInt(modelAt);
        }
        if (orientation > 0) entry(b, JpegScrubber.ORIENTATION_TAG, 3, 1).putShort((short) orientation).putShort((short) 0);
        if (gps) entry(b, 0x8825, 4, 1).putInt(gpsAt);
        b.putInt(0);
        if (camera) b.put(make).put(model);
        if (gps) {
            b.putShort((short) 2);
            entry(b, 0x0001, 2, 2).put(ascii("N\0\0\0"));
            entry(b, 0x0002, 5, 3).putInt(gpsAt + 2 + 24 + 4);
            b.putInt(0);
            b.putInt(40).putInt(1).putInt(42).putInt(1).putInt(4632).putInt(100);
        }
        byte[] out = new byte[b.position()];
        System.arraycopy(b.array(), 0, out, 0, out.length);
        return out;
    }

    private static ByteBuffer entry(ByteBuffer b, int tag, int type, int count) {
        return b.putShort((short) tag).putShort((short) type).putInt(count);
    }

    static byte[] xmp() {
        return join(ascii("http://ns.adobe.com/xap/1.0/\0"), ascii("<x:xmpmeta xmlns:x=\"adobe:ns:meta/\">"
                + "<rdf:Description exif:GPSLatitude=\"40,42.77N\" tiff:Model=\"Pixel 9 Pro\"/></x:xmpmeta>"));
    }

    static byte[] icc() {
        return join(ascii("ICC_PROFILE\0"), new byte[]{1, 1, 0, 0, 2, 0x30, 'a', 'p', 'p', 'l', 2, 0x10});
    }

    static byte[] iptc() {
        return join(ascii("Photoshop 3.0\0"), join(ascii("8BIM"), join(new byte[]{4, 4, 0, 0, 0, 0, 0, 12}, ascii("Springfield\0"))));
    }

    static byte[] mpf() {
        return join(ascii("MPF\0"), new byte[]{'I', 'I', 42, 0, 8, 0, 0, 0});
    }

    static byte[] adobe() {
        return join(ascii("Adobe"), new byte[]{0, 100, 0, 0, 0, 0, 1});
    }

    static byte[] comment() {
        return ascii("Shot at 40.71N 74.00W");
    }

    /** What some phones put after the end marker: a second picture, or a motion photo's video. */
    static byte[] trailer() {
        return join(new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xD9}, ascii("ftypmp42"));
    }

    static byte[] ascii(String text) {
        return text.getBytes(StandardCharsets.US_ASCII);
    }

    static byte[] join(byte[] a, byte[] b) {
        byte[] out = new byte[a.length + b.length];
        System.arraycopy(a, 0, out, 0, a.length);
        System.arraycopy(b, 0, out, a.length, b.length);
        return out;
    }
}
