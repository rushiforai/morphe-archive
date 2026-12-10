/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.appearance;

import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.SortedMap;

/**
 * Writes a minimal resources.arsc for a ResourcesLoader: one package (Zalo's name and id), one type
 * ({@code color}, at Zalo's type id) with only the overridden entries, each a literal ARGB color in
 * the default configuration. Entry indexes and the type id come from Zalo's own resource ids, so the
 * loader's values replace Zalo's (loaders win over the APK on an equal configuration).
 */
final class AccentArsc {
    private AccentArsc() { }

    private static final int RES_STRING_POOL_TYPE = 0x0001;
    private static final int RES_TABLE_TYPE = 0x0002;
    private static final int RES_TABLE_PACKAGE_TYPE = 0x0200;
    private static final int RES_TABLE_TYPE_TYPE = 0x0201;
    private static final int RES_TABLE_TYPE_SPEC_TYPE = 0x0202;
    private static final int UTF8_FLAG = 1 << 8;
    private static final int TYPE_INT_COLOR_ARGB8 = 0x1c;
    private static final int NO_ENTRY = 0xFFFFFFFF;
    /** sizeof(ResTable_config) as written by aapt2 (and found in Zalo's own table). */
    private static final int CONFIG_SIZE = 64;
    private static final int PACKAGE_HEADER_SIZE = 288;

    /** One overridden color: its key name and value. */
    static final class Entry {
        final String name;
        final int color;

        Entry(String name, int color) {
            this.name = name;
            this.color = color;
        }
    }

    /**
     * @param packageId resource package id (0x7f)
     * @param typeId    id of the {@code color} type in Zalo's table
     * @param entries   entry index (low 16 bits of the resource id) to entry
     */
    static byte[] build(String packageName, int packageId, int typeId, SortedMap<Integer, Entry> entries) {
        if (entries.isEmpty()) throw new IllegalArgumentException("no entries");
        if (typeId < 1 || typeId > 0xFF) throw new IllegalArgumentException("bad type id " + typeId);

        String[] typeNames = new String[typeId];
        for (int index = 0; index < typeId - 1; index++) typeNames[index] = "zaxor_type_" + (index + 1);
        typeNames[typeId - 1] = "color";
        String[] keyNames = new String[entries.size()];
        int key = 0;
        for (Entry entry : entries.values()) keyNames[key++] = entry.name;
        byte[] typePool = stringPool(typeNames);
        byte[] keyPool = stringPool(keyNames);

        int entryCount = entries.lastKey() + 1;
        if (entryCount > 0xFFFF) throw new IllegalArgumentException("entry index out of range");

        // ResTable_typeSpec: header, then one config-change mask per entry (none).
        ByteBuffer spec = buffer(16 + 4 * entryCount);
        spec.putShort((short) RES_TABLE_TYPE_SPEC_TYPE).putShort((short) 16).putInt(spec.capacity());
        spec.put((byte) typeId).put((byte) 0).putShort((short) 1).putInt(entryCount);

        // ResTable_type (default config): header, entry offsets, then ResTable_entry + Res_value pairs.
        int headerSize = 20 + CONFIG_SIZE;
        int entriesStart = headerSize + 4 * entryCount;
        ByteBuffer type = buffer(entriesStart + 16 * entries.size());
        type.putShort((short) RES_TABLE_TYPE_TYPE).putShort((short) headerSize).putInt(type.capacity());
        type.put((byte) typeId).put((byte) 0).putShort((short) 0).putInt(entryCount).putInt(entriesStart);
        type.putInt(CONFIG_SIZE);
        for (int index = 4; index < CONFIG_SIZE; index++) type.put((byte) 0);
        int[] offsets = new int[entryCount];
        java.util.Arrays.fill(offsets, NO_ENTRY);
        int offset = 0;
        for (Integer index : entries.keySet()) {
            offsets[index] = offset;
            offset += 16;
        }
        for (int value : offsets) type.putInt(value);
        key = 0;
        for (Entry entry : entries.values()) {
            type.putShort((short) 8).putShort((short) 0).putInt(key++);
            type.putShort((short) 8).put((byte) 0).put((byte) TYPE_INT_COLOR_ARGB8).putInt(entry.color);
        }

        // ResTable_package: id, UTF-16 name[128], string pool offsets, typeIdOffset.
        int packageSize = PACKAGE_HEADER_SIZE + typePool.length + keyPool.length + spec.capacity() + type.capacity();
        ByteBuffer pkg = buffer(packageSize);
        pkg.putShort((short) RES_TABLE_PACKAGE_TYPE).putShort((short) PACKAGE_HEADER_SIZE).putInt(packageSize);
        pkg.putInt(packageId);
        char[] name = packageName.toCharArray();
        if (name.length >= 128) throw new IllegalArgumentException("package name too long");
        for (int index = 0; index < 128; index++) pkg.putChar(index < name.length ? name[index] : '\0');
        pkg.putInt(PACKAGE_HEADER_SIZE);                   // typeStrings
        pkg.putInt(typeId);                                // lastPublicType
        pkg.putInt(PACKAGE_HEADER_SIZE + typePool.length); // keyStrings
        pkg.putInt(keyNames.length);                       // lastPublicKey
        pkg.putInt(0);                                     // typeIdOffset
        pkg.put(typePool).put(keyPool).put(spec.array()).put(type.array());

        byte[] globalPool = stringPool(new String[] { "zaxor" });
        ByteBuffer table = buffer(12 + globalPool.length + packageSize);
        table.putShort((short) RES_TABLE_TYPE).putShort((short) 12).putInt(table.capacity()).putInt(1);
        table.put(globalPool).put(pkg.array());
        return table.array();
    }

    private static ByteBuffer buffer(int size) {
        return ByteBuffer.allocate(size).order(ByteOrder.LITTLE_ENDIAN);
    }

    /** A UTF-8 ResStringPool chunk, 4-byte aligned. */
    private static byte[] stringPool(String[] strings) {
        ByteArrayOutputStream data = new ByteArrayOutputStream();
        int[] offsets = new int[strings.length];
        for (int index = 0; index < strings.length; index++) {
            offsets[index] = data.size();
            byte[] bytes = strings[index].getBytes(StandardCharsets.UTF_8);
            writeLength(data, strings[index].length());
            writeLength(data, bytes.length);
            data.write(bytes, 0, bytes.length);
            data.write(0);
        }
        while (data.size() % 4 != 0) data.write(0);
        int headerSize = 28;
        int stringsStart = headerSize + 4 * strings.length;
        ByteBuffer pool = buffer(stringsStart + data.size());
        pool.putShort((short) RES_STRING_POOL_TYPE).putShort((short) headerSize).putInt(pool.capacity());
        pool.putInt(strings.length).putInt(0).putInt(UTF8_FLAG).putInt(stringsStart).putInt(0);
        for (int value : offsets) pool.putInt(value);
        pool.put(data.toByteArray());
        return pool.array();
    }

    /** UTF-8 pool length: one byte below 0x80, else two bytes with the high bit set. */
    private static void writeLength(ByteArrayOutputStream out, int length) {
        if (length > 0x7FFF) throw new IllegalArgumentException("string too long");
        if (length >= 0x80) out.write(0x80 | (length >> 8));
        out.write(length & 0xFF);
    }
}
