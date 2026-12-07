package io.github.sabopura.violatv.appearance;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * A small compiled resource table (the resources.arsc format) that gives some of the app's own resources other
 * values: Android's ResourcesLoader puts it over the app's table, so the app's layouts, styles and code read the
 * new value wherever they read the resource. It holds one package with the app's package id, and for each value
 * the resource's id, its type's and entry's names, the configuration it is for, and the value: a colour, or a
 * reference to another resource of the app.
 */
final class ResourceTable {
    /** The configuration that matches any device. */
    static final int ANY = 0;
    /** The configuration of dark mode (values-night): ResTable_config's uiMode, night "yes". */
    static final int NIGHT = 0x20;
    /** Res_value types: a reference to another resource, and an #AARRGGBB colour. */
    static final int REFERENCE = 0x01;
    static final int COLOR = 0x1c;
    /** ResTable_config's size, and the place of its uiMode byte in it. */
    private static final int CONFIG_SIZE = 64;
    private static final int UI_MODE_AT = 29;
    /** A typeSpec entry's flag: its value changes with the uiMode (dark mode). */
    private static final int CHANGES_WITH_UI_MODE = 0x1000;
    private static final int NO_ENTRY = 0xFFFFFFFF;

    private final int packageId;
    private final String packageName;
    /** Each type's name by its id, for the types up to the highest one used. */
    private final Map<Integer, String> typeNames;
    /** Values by type id, then configuration, then entry: {value type, data, key}. */
    private final TreeMap<Integer, TreeMap<Integer, TreeMap<Integer, int[]>>> values = new TreeMap<>();
    private final List<String> keys = new ArrayList<>();
    private final Map<String, Integer> keyIndex = new HashMap<>();

    /** A table for the package [packageId] named [packageName], whose types up to the highest used are named [typeNames]. */
    ResourceTable(int packageId, String packageName, Map<Integer, String> typeNames) {
        this.packageId = packageId;
        this.packageName = packageName;
        this.typeNames = typeNames;
    }

    /** Gives the resource [id], entry [key] of its type, the value [data] of type [kind] in [config]. */
    void put(int id, String key, int config, int kind, int data) {
        if (id >>> 24 != packageId) throw new IllegalArgumentException("0x" + Integer.toHexString(id) + " is another package's");
        Integer index = keyIndex.get(key);
        if (index == null) {
            index = keys.size();
            keys.add(key);
            keyIndex.put(key, index);
        }
        values.computeIfAbsent(id >> 16 & 0xFF, type -> new TreeMap<>()).computeIfAbsent(config, any -> new TreeMap<>())
            .put(id & 0xFFFF, new int[] {kind, data, index});
    }

    boolean isEmpty() {
        return values.isEmpty();
    }

    /** The table, compiled. */
    byte[] bytes() {
        Chunk body = new Chunk();
        body.add(stringPool(new ArrayList<>()));
        body.add(packageChunk());
        Chunk table = new Chunk();
        table.u16(0x0002).u16(12).u32(12 + body.size()).u32(1);
        table.add(body.bytes());
        return table.bytes();
    }

    private byte[] packageChunk() {
        int highest = values.lastKey();
        List<String> types = new ArrayList<>();
        for (int type = 1; type <= highest; type++) {
            String name = typeNames.get(type);
            types.add(name == null ? "violatv_unused_" + type : name);
        }
        byte[] typePool = stringPool(types);
        byte[] keyPool = stringPool(keys);
        Chunk body = new Chunk();
        body.add(typePool);
        body.add(keyPool);
        for (Map.Entry<Integer, TreeMap<Integer, TreeMap<Integer, int[]>>> type : values.entrySet()) {
            int count = 0;
            for (TreeMap<Integer, int[]> entries : type.getValue().values()) count = Math.max(count, entries.lastKey() + 1);
            body.add(typeSpec(type.getKey(), count, type.getValue()));
            for (Map.Entry<Integer, TreeMap<Integer, int[]>> config : type.getValue().entrySet()) {
                body.add(typeChunk(type.getKey(), count, config.getKey(), config.getValue()));
            }
        }
        int headerSize = 288;
        Chunk header = new Chunk();
        header.u16(0x0200).u16(headerSize).u32(headerSize + body.size()).u32(packageId);
        for (int i = 0; i < 128; i++) header.u16(i < packageName.length() ? packageName.charAt(i) : 0);
        header.u32(headerSize).u32(types.size()).u32(headerSize + typePool.length).u32(keys.size()).u32(0);
        header.add(body.bytes());
        return header.bytes();
    }

    /** Which configurations each entry of the type varies with: the uiMode, for an entry with a dark mode value. */
    private static byte[] typeSpec(int type, int count, TreeMap<Integer, TreeMap<Integer, int[]>> configs) {
        Chunk chunk = new Chunk();
        chunk.u16(0x0202).u16(16).u32(16 + 4 * count).u8(type).u8(0).u16(0).u32(count);
        TreeMap<Integer, int[]> night = configs.get(NIGHT);
        for (int entry = 0; entry < count; entry++) chunk.u32(night != null && night.containsKey(entry) ? CHANGES_WITH_UI_MODE : 0);
        return chunk.bytes();
    }

    private static byte[] typeChunk(int type, int count, int uiMode, TreeMap<Integer, int[]> entries) {
        int headerSize = 20 + CONFIG_SIZE;
        int entriesStart = headerSize + 4 * count;
        Chunk chunk = new Chunk();
        chunk.u16(0x0201).u16(headerSize).u32(entriesStart + 16 * entries.size()).u8(type).u8(0).u16(0).u32(count).u32(entriesStart);
        chunk.u32(CONFIG_SIZE);
        for (int at = 4; at < CONFIG_SIZE; at++) chunk.u8(at == UI_MODE_AT ? uiMode : 0);
        int offset = 0;
        for (int entry = 0; entry < count; entry++) {
            chunk.u32(entries.containsKey(entry) ? offset : NO_ENTRY);
            if (entries.containsKey(entry)) offset += 16;
        }
        for (int[] value : entries.values()) chunk.u16(8).u16(0).u32(value[2]).u16(8).u8(0).u8(value[0]).u32(value[1]);
        return chunk.bytes();
    }

    /** A pool of UTF-8 [strings] (names of short length only: each under 128 characters). */
    private static byte[] stringPool(List<String> strings) {
        Chunk data = new Chunk();
        List<Integer> offsets = new ArrayList<>();
        for (String string : strings) {
            byte[] utf8 = string.getBytes(StandardCharsets.UTF_8);
            if (string.length() > 0x7F || utf8.length > 0x7F) throw new IllegalArgumentException(string + " is too long");
            offsets.add(data.size());
            data.u8(string.length()).u8(utf8.length).add(utf8).u8(0);
        }
        while (data.size() % 4 != 0) data.u8(0);
        int stringsStart = strings.isEmpty() ? 0 : 28 + 4 * strings.size();
        Chunk pool = new Chunk();
        pool.u16(0x0001).u16(28).u32(28 + 4 * strings.size() + data.size()).u32(strings.size()).u32(0).u32(0x100).u32(stringsStart).u32(0);
        for (int offset : offsets) pool.u32(offset);
        pool.add(data.bytes());
        return pool.bytes();
    }

    /** Little-endian bytes, as the table is written. */
    private static final class Chunk {
        private final ByteArrayOutputStream out = new ByteArrayOutputStream();

        Chunk u8(int value) {
            out.write(value);
            return this;
        }

        Chunk u16(int value) {
            return u8(value & 0xFF).u8(value >> 8 & 0xFF);
        }

        Chunk u32(int value) {
            return u16(value & 0xFFFF).u16(value >>> 16);
        }

        Chunk add(byte[] bytes) {
            out.write(bytes, 0, bytes.length);
            return this;
        }

        int size() {
            return out.size();
        }

        byte[] bytes() {
            return out.toByteArray();
        }
    }
}
