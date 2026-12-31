package app.template.extension;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.TreeMap;

/** Writes a minimal resources.arsc holding color values for resource ids of one type. */
final class ArscTable {
    private static ByteBuffer chunk(int type, int headerSize, int size) {
        ByteBuffer b = ByteBuffer.allocate(size).order(ByteOrder.LITTLE_ENDIAN);
        b.putShort((short) type).putShort((short) headerSize).putInt(size);
        return b;
    }

    private static byte[] join(ByteBuffer head, byte[]... parts) {
        for (byte[] part : parts) head.put(part);
        return head.array();
    }

    /** UTF-16 string pool. */
    private static byte[] pool(String[] strings) {
        int data = 0;
        for (String s : strings) data += 4 + s.length() * 2;
        data = (data + 3) & ~3;
        int start = 28 + strings.length * 4;
        ByteBuffer b = chunk(0x0001, 28, start + data);
        b.putInt(strings.length).putInt(0).putInt(0).putInt(start).putInt(0);
        int offset = 0;
        for (String s : strings) {
            b.putInt(offset);
            offset += 4 + s.length() * 2;
        }
        for (String s : strings) {
            b.putShort((short) s.length()).put(s.getBytes(StandardCharsets.UTF_16LE)).putShort((short) 0);
        }
        return b.array();
    }

    private static byte[] values(int typeId, int count, TreeMap<Integer, Integer> colors, boolean night) {
        int header = 20 + 64;
        int start = header + count * 4;
        ByteBuffer b = chunk(0x0201, header, start + colors.size() * 16);
        b.put((byte) typeId).put((byte) 0).putShort((short) 0).putInt(count).putInt(start);
        b.putInt(64);                       // ResTable_config size
        if (night) b.put(20 + 29, (byte) 0x20);  // uiMode = night
        b.position(header);
        int[] offsets = new int[count];
        java.util.Arrays.fill(offsets, -1);
        int n = 0;
        for (int id : colors.keySet()) offsets[id & 0xffff] = 16 * n++;
        for (int o : offsets) b.putInt(o);
        for (int id : colors.keySet()) {
            // entry: size, flags, key index; value: size, res0, type (ARGB8), data
            b.putShort((short) 8).putShort((short) 0).putInt(id & 0xffff);
            b.putShort((short) 8).put((byte) 0).put((byte) 0x1c).putInt(colors.get(id));
        }
        return b.array();
    }

    static byte[] colors(String packageName, TreeMap<Integer, Integer> colors) {
        int first = colors.firstKey(), typeId = (first >> 16) & 0xff;
        int count = (colors.lastKey() & 0xffff) + 1;

        String[] types = new String[typeId];
        for (int i = 0; i < typeId; i++) types[i] = i == typeId - 1 ? "color" : "t" + i;
        String[] keys = new String[count];
        for (int i = 0; i < count; i++) keys[i] = "c" + i;
        byte[] typePool = pool(types), keyPool = pool(keys);

        ByteBuffer spec = chunk(0x0202, 16, 16 + count * 4);
        spec.put((byte) typeId).put((byte) 0).putShort((short) 0).putInt(count);
        for (int i = 0; i < count; i++) spec.putInt(colors.containsKey((first & 0xffff0000) | i) ? 0x200 : 0);

        byte[] normal = values(typeId, count, colors, false);
        byte[] night = values(typeId, count, colors, true);

        int size = 288 + typePool.length + keyPool.length + spec.capacity() + normal.length + night.length;
        ByteBuffer pkg = chunk(0x0200, 288, size);
        pkg.putInt(first >>> 24);
        for (int i = 0; i < 127 && i < packageName.length(); i++) pkg.putChar(12 + i * 2, packageName.charAt(i));
        pkg.position(268);
        pkg.putInt(288).putInt(types.length).putInt(288 + typePool.length).putInt(keys.length).putInt(0);
        byte[] packageChunk = join(pkg, typePool, keyPool, spec.array(), normal, night);

        byte[] global = pool(new String[0]);
        ByteBuffer table = chunk(0x0002, 12, 12 + global.length + packageChunk.length);
        table.putInt(1);
        return join(table, global, packageChunk);
    }
}
