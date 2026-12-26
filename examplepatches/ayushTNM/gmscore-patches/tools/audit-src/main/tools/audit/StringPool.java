package tools.audit;

import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;

/**
 * A ResStringPool chunk (ResourceTypes.h, android-14.0.0_r1: ResStringPool_header, ResStringPool_ref,
 * ResStringPool_span), decoded with every offset and length checked against the chunk. Strings keep their
 * pool order; styles are kept as their raw span words so that two pools compare exactly.
 */
final class StringPool {
    static final int TYPE = 0x0001;
    static final long NO_INDEX = 0xFFFFFFFFL;
    private static final int UTF8_FLAG = 1 << 8;

    final List<String> strings;
    final List<List<Long>> styles;
    final boolean utf8;
    final boolean sorted;

    private StringPool(List<String> strings, List<List<Long>> styles, boolean utf8, boolean sorted) {
        this.strings = strings;
        this.styles = styles;
        this.utf8 = utf8;
        this.sorted = sorted;
    }

    /** The pool chunk at {@code at}, which must lie inside {@code parent}. */
    static StringPool read(Bounded parent, long at) {
        String c = parent.check;
        int type = parent.u16(at);
        int headerSize = parent.u16(at + 2);
        long size = parent.u32(at + 4);
        AuditFailure.require(type == TYPE, c, "string pool type " + type + " at " + at);
        AuditFailure.require(headerSize == 28, c, "string pool header size " + headerSize);
        Bounded chunk = parent.slice(at, size);
        long stringCount = chunk.u32(at + 8);
        long styleCount = chunk.u32(at + 12);
        long flags = chunk.u32(at + 16);
        long stringsStart = chunk.u32(at + 20);
        long stylesStart = chunk.u32(at + 24);
        AuditFailure.require((flags & ~0x101L) == 0, c, "unknown string pool flags " + Long.toHexString(flags));
        boolean utf8 = (flags & UTF8_FLAG) != 0;
        long offsets = at + headerSize;
        chunk.need(offsets, (stringCount + styleCount) * 4);
        if (stringCount > 0) {
            AuditFailure.require(stringsStart >= headerSize + (stringCount + styleCount) * 4 && stringsStart < size, c,
                    "strings start " + stringsStart);
        }
        long stringsEnd = styleCount > 0 ? stylesStart : size;
        if (styleCount > 0) {
            AuditFailure.require(stylesStart >= stringsStart && stylesStart <= size, c, "styles start " + stylesStart);
        }
        Bounded data = stringCount > 0 ? chunk.slice(at + stringsStart, stringsEnd - stringsStart) : null;
        List<String> strings = new ArrayList<>((int) stringCount);
        for (long i = 0; i < stringCount; i++) {
            long offset = chunk.u32(offsets + i * 4);
            strings.add(utf8 ? utf8String(data, data.start + offset) : utf16String(data, data.start + offset));
        }
        List<List<Long>> styles = new ArrayList<>();
        if (styleCount > 0) {
            Bounded styleData = chunk.slice(at + stylesStart, size - stylesStart);
            for (long i = 0; i < styleCount; i++) {
                long offset = chunk.u32(offsets + (stringCount + i) * 4);
                List<Long> words = new ArrayList<>();
                long p = styleData.start + offset;
                while (true) {
                    long name = styleData.u32(p);
                    if (name == NO_INDEX) break;
                    words.add(name);
                    words.add(styleData.u32(p + 4));
                    words.add(styleData.u32(p + 8));
                    p += 12;
                }
                styles.add(words);
            }
        }
        return new StringPool(List.copyOf(strings), List.copyOf(styles), utf8, (flags & 1) != 0);
    }

    /** The string at {@code ref}, or null for the no-index reference. */
    String at(long ref, String check) {
        if (ref == NO_INDEX) return null;
        AuditFailure.require(ref < strings.size(), check, "string index " + ref + " of " + strings.size());
        return strings.get((int) ref);
    }

    private static String utf8String(Bounded data, long at) {
        long p = at;
        int chars = data.u8(p++);
        if ((chars & 0x80) != 0) chars = (chars & 0x7F) << 8 | data.u8(p++);
        int length = data.u8(p++);
        if ((length & 0x80) != 0) length = (length & 0x7F) << 8 | data.u8(p++);
        data.need(p, length + 1L);
        if (data.u8(p + length) != 0) data.fail("UTF-8 string at " + at + " not terminated");
        String value;
        try {
            value = StandardCharsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT)
                    .decode(ByteBuffer.wrap(data.bytes, (int) p, length)).toString();
        } catch (CharacterCodingException e) {
            throw new AuditFailure(data.check, "malformed UTF-8 string at " + at);
        }
        if (value.length() != chars) data.fail("UTF-8 string at " + at + " has " + value.length() + " chars, header " + chars);
        return value;
    }

    private static String utf16String(Bounded data, long at) {
        long p = at;
        int length = data.u16(p);
        p += 2;
        if ((length & 0x8000) != 0) {
            length = (length & 0x7FFF) << 16 | data.u16(p);
            p += 2;
        }
        data.need(p, length * 2L + 2);
        char[] chars = new char[length];
        for (int i = 0; i < length; i++) chars[i] = (char) data.u16(p + i * 2L);
        if (data.u16(p + length * 2L) != 0) data.fail("UTF-16 string at " + at + " not terminated");
        return new String(chars);
    }
}
