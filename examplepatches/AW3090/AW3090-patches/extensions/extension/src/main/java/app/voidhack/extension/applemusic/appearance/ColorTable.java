package app.voidhack.extension.applemusic.appearance;

import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;

/** Builds a minimal resources.arsc that gives the listed color resources a new value. */
final class ColorTable {
    private ColorTable() {}

    /** ids must be sorted color resource ids from one package and one type. */
    static byte[] build(String packageName, int[] ids, String[] names, int argb, int sdk) {
        int type = (ids[0] >>> 16) & 0xff;
        int count = (ids[ids.length - 1] & 0xffff) + 1;
        String[] types = new String[type];
        for (int i = 0; i < type; i++) types[i] = i == type - 1 ? "color" : "unused" + i;
        byte[] typeStrings = strings(types);
        byte[] keyStrings = strings(names);

        ByteBuffer spec = buffer(16 + 4 * count);
        spec.putShort((short) 0x0202).putShort((short) 16).putInt(spec.capacity());
        spec.put((byte) type).put((byte) 0).putShort((short) 0).putInt(count);
        for (int id : ids) spec.putInt(16 + 4 * (id & 0xffff), 0x40000000);

        // One entry set for day and one for night, both qualified with the platform version.
        byte[] day = values(type, count, ids, argb, sdk, 0);
        byte[] night = values(type, count, ids, argb, sdk, 0x20);

        ByteBuffer pkg = buffer(288 + typeStrings.length + keyStrings.length + spec.capacity() + day.length + night.length);
        pkg.putShort((short) 0x0200).putShort((short) 288).putInt(pkg.capacity()).putInt(ids[0] >>> 24);
        for (int i = 0; i < Math.min(packageName.length(), 127); i++) pkg.putChar(12 + 2 * i, packageName.charAt(i));
        pkg.position(268);
        pkg.putInt(288).putInt(0).putInt(288 + typeStrings.length).putInt(0).putInt(0);
        pkg.put(typeStrings).put(keyStrings).put(spec.array()).put(day).put(night);

        byte[] global = strings(new String[0]);
        ByteBuffer table = buffer(12 + global.length + pkg.capacity());
        table.putShort((short) 0x0002).putShort((short) 12).putInt(table.capacity()).putInt(1);
        table.put(global).put(pkg.array());
        return table.array();
    }

    private static byte[] values(int type, int count, int[] ids, int argb, int sdk, int uiMode) {
        int header = 20 + 64;
        int start = header + 4 * count;
        ByteBuffer values = buffer(start + 16 * ids.length);
        values.putShort((short) 0x0201).putShort((short) header).putInt(values.capacity());
        values.put((byte) type).put((byte) 0).putShort((short) 0).putInt(count).putInt(start);
        values.putInt(64); // configuration size, unset fields stay zero
        values.putShort(20 + 24, (short) sdk);
        values.put(20 + 29, (byte) uiMode);
        values.position(header);
        for (int i = 0; i < count; i++) values.putInt(-1);
        for (int i = 0; i < ids.length; i++) {
            values.putInt(header + 4 * (ids[i] & 0xffff), 16 * i);
            values.putShort((short) 8).putShort((short) 2).putInt(i);
            values.putShort((short) 8).put((byte) 0).put((byte) 0x1c).putInt(argb);
        }
        return values.array();
    }

    private static ByteBuffer buffer(int size) {
        return ByteBuffer.allocate(size).order(ByteOrder.LITTLE_ENDIAN);
    }

    // UTF-8 string pool for short ASCII names.
    private static byte[] strings(String[] values) {
        ByteArrayOutputStream data = new ByteArrayOutputStream();
        int[] offsets = new int[values.length];
        for (int i = 0; i < values.length; i++) {
            offsets[i] = data.size();
            byte[] text = values[i].getBytes(StandardCharsets.UTF_8);
            data.write(text.length);
            data.write(text.length);
            data.write(text, 0, text.length);
            data.write(0);
        }
        while (data.size() % 4 != 0) data.write(0);
        int start = 28 + 4 * values.length;
        ByteBuffer pool = buffer(start + data.size());
        pool.putShort((short) 0x0001).putShort((short) 28).putInt(pool.capacity());
        pool.putInt(values.length).putInt(0).putInt(0x100).putInt(values.length == 0 ? 0 : start).putInt(0);
        for (int offset : offsets) pool.putInt(offset);
        pool.put(data.toByteArray());
        return pool.array();
    }
}
