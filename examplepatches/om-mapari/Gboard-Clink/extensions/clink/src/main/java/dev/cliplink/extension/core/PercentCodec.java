package dev.cliplink.extension.core;

import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;

/** Percent encoding (RFC 3986). Unreserved characters are A-Z a-z 0-9 - . _ ~ */
public final class PercentCodec {
    private static final char[] UPPER_HEX = "0123456789ABCDEF".toCharArray();

    private PercentCodec() {
    }

    public static String encode(String text) {
        byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
        StringBuilder out = new StringBuilder(bytes.length);
        for (byte b : bytes) {
            int v = b & 0xff;
            boolean unreserved = (v >= 'a' && v <= 'z') || (v >= 'A' && v <= 'Z')
                    || (v >= '0' && v <= '9') || v == '-' || v == '.' || v == '_' || v == '~';
            if (unreserved) {
                out.append((char) v);
            } else {
                out.append('%').append(UPPER_HEX[v >> 4]).append(UPPER_HEX[v & 0x0f]);
            }
        }
        return out.toString();
    }

    /**
     * Decodes percent-encoded text.
     *
     * @throws IllegalArgumentException for a bad escape or for bytes that are not UTF-8
     */
    public static String decode(String text) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream(text.length());
        int i = 0;
        while (i < text.length()) {
            char c = text.charAt(i);
            if (c == '%') {
                if (i + 2 >= text.length()) {
                    throw new IllegalArgumentException("bad percent escape");
                }
                int high = hexValue(text.charAt(i + 1));
                int low = hexValue(text.charAt(i + 2));
                if (high < 0 || low < 0) {
                    throw new IllegalArgumentException("bad percent escape");
                }
                bytes.write((high << 4) | low);
                i += 3;
            } else if (c < 0x80) {
                bytes.write(c);
                i++;
            } else {
                throw new IllegalArgumentException("non-ASCII character in encoded text");
            }
        }
        try {
            return StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT)
                    .decode(ByteBuffer.wrap(bytes.toByteArray()))
                    .toString();
        } catch (CharacterCodingException e) {
            throw new IllegalArgumentException("text is not UTF-8");
        }
    }

    private static int hexValue(char c) {
        if (c >= '0' && c <= '9') {
            return c - '0';
        }
        if (c >= 'a' && c <= 'f') {
            return c - 'a' + 10;
        }
        if (c >= 'A' && c <= 'F') {
            return c - 'A' + 10;
        }
        return -1;
    }
}
