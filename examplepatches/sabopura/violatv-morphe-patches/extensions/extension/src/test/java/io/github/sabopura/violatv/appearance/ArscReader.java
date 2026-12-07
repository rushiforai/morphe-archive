package io.github.sabopura.violatv.appearance;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * For tests: reads a compiled resource table back the way Android's parser walks it (chunk by chunk, each size and
 * offset checked), into its package, type names, key names, typeSpec flags and values.
 */
final class ArscReader {
    int packageId;
    String packageName;
    final List<String> types = new ArrayList<>();
    final List<String> keys = new ArrayList<>();
    /** "type/key@uiMode" → {value type, data}. */
    final Map<String, int[]> values = new HashMap<>();
    /** "type/key" → its typeSpec flags. */
    final Map<String, Integer> flags = new HashMap<>();
    int typeChunks;

    ArscReader(byte[] bytes) {
        ByteBuffer in = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN);
        assertEquals("table", 0x0002, in.getShort(0));
        assertEquals(12, in.getShort(2));
        assertEquals("the table's size is the file's", bytes.length, in.getInt(4));
        assertEquals("one package", 1, in.getInt(8));
        int at = 12;
        assertEquals("the global string pool", 0x0001, in.getShort(at));
        assertEquals("no strings", 0, in.getInt(at + 8));
        at += in.getInt(at + 4);
        readPackage(in, at);
        assertEquals("the package ends the table", bytes.length, at + in.getInt(at + 4));
    }

    private void readPackage(ByteBuffer in, int start) {
        assertEquals(0x0200, in.getShort(start));
        int headerSize = in.getShort(start + 2);
        assertEquals(288, headerSize);
        packageId = in.getInt(start + 8);
        StringBuilder name = new StringBuilder();
        for (int i = 0; i < 128; i++) {
            char c = in.getChar(start + 12 + 2 * i);
            if (c == 0) break;
            name.append(c);
        }
        packageName = name.toString();
        int typeStrings = in.getInt(start + 268);
        assertEquals("the type names come right after the header", headerSize, typeStrings);
        types.addAll(pool(in, start + typeStrings));
        assertEquals("the last public type", types.size(), in.getInt(start + 272));
        int keyStrings = in.getInt(start + 276);
        keys.addAll(pool(in, start + keyStrings));
        assertEquals(keys.size(), in.getInt(start + 280));
        int end = start + in.getInt(start + 4);
        int at = start + keyStrings + in.getInt(start + keyStrings + 4);
        Map<Integer, int[]> specFlags = new HashMap<>();
        while (at < end) {
            int type = in.getShort(at) & 0xFFFF;
            int size = in.getInt(at + 4);
            assertTrue("chunks stay on 4-byte boundaries", size % 4 == 0 && size > 0);
            int id = in.get(at + 8) & 0xFF;
            int count = in.getInt(at + 12);
            if (type == 0x0202) {
                assertEquals(16 + 4 * count, size);
                int[] entryFlags = new int[count];
                for (int i = 0; i < count; i++) entryFlags[i] = in.getInt(at + 16 + 4 * i);
                specFlags.put(id, entryFlags);
            } else {
                assertEquals("a type chunk", 0x0201, type);
                typeChunks++;
                int header = in.getShort(at + 2);
                int entriesStart = in.getInt(at + 16);
                assertEquals(header + 4 * count, entriesStart);
                assertEquals("a 64-byte configuration", 64, in.getInt(at + 20));
                int uiMode = in.get(at + 20 + 29) & 0xFF;
                for (int i = 0; i < count; i++) {
                    int offset = in.getInt(at + header + 4 * i);
                    if (offset == -1) continue;
                    int entry = at + entriesStart + offset;
                    assertEquals(8, in.getShort(entry));
                    String key = keys.get(in.getInt(entry + 4));
                    assertEquals(8, in.getShort(entry + 8));
                    String where = types.get(id - 1) + "/" + key;
                    values.put(where + "@" + uiMode, new int[] {in.get(entry + 11) & 0xFF, in.getInt(entry + 12)});
                    flags.put(where, specFlags.get(id)[i]);
                }
            }
            at += size;
        }
        assertEquals(end, at);
    }

    private static List<String> pool(ByteBuffer in, int start) {
        assertEquals(0x0001, in.getShort(start));
        int count = in.getInt(start + 8);
        assertEquals("UTF-8", 0x100, in.getInt(start + 16));
        int stringsStart = in.getInt(start + 20);
        List<String> strings = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            int at = start + stringsStart + in.getInt(start + 28 + 4 * i);
            int length = in.get(at + 1) & 0xFF;
            byte[] utf8 = new byte[length];
            for (int b = 0; b < length; b++) utf8[b] = in.get(at + 2 + b);
            assertEquals("each string ends with a zero", 0, in.get(at + 2 + length));
            strings.add(new String(utf8, StandardCharsets.UTF_8));
        }
        assertEquals("a pool stays on 4-byte boundaries", 0, in.getInt(start + 4) % 4);
        return strings;
    }
}
