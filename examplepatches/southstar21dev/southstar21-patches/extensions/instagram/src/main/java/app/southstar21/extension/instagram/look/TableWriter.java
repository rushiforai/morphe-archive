package app.southstar21.extension.instagram.look;

import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Writes a compiled resource table (resources.arsc) that holds only the values Look overrides,
 * each under the resource number Instagram gave it, so Android can lay it over Instagram's own
 * table through a resources loader.
 *
 * <p>One package (0x7f), one type spec per type used, and one type chunk per type and
 * configuration. Entries are simple values (a color or a dimension). Names are kept
 * so a lookup by name in this table answers what Instagram's would.
 */
public final class TableWriter {
    /** Res_value data types. */
    public static final int TYPE_DIMENSION = 0x05;
    public static final int TYPE_INT_COLOR_ARGB8 = 0x1c;

    /** A qualifier set, as Android's ResTable_config. Only what Look needs. */
    public static final class Config implements Comparable<Config> {
        public static final int NIGHT_YES = 0x20;
        public static final int NIGHT_NO = 0x10;
        public final int uiModeNight;
        public final int sdkVersion;

        public Config(int uiModeNight, int sdkVersion) {
            this.uiModeNight = uiModeNight;
            this.sdkVersion = sdkVersion;
        }

        public static final Config DEFAULT = new Config(0, 0);

        @Override
        public int compareTo(Config o) {
            if (uiModeNight != o.uiModeNight) return Integer.compare(uiModeNight, o.uiModeNight);
            return Integer.compare(sdkVersion, o.sdkVersion);
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof Config && compareTo((Config) o) == 0;
        }

        @Override
        public int hashCode() {
            return uiModeNight * 31 + sdkVersion;
        }
    }

    private static final class Value {
        final String name;
        final int type;
        final int data;

        Value(String name, int type, int data) {
            this.name = name;
            this.type = type;
            this.data = data;
        }
    }

    /** type id -> type name. */
    private final TreeMap<Integer, String> typeNames = new TreeMap<>();
    /** type id -> config -> entry index -> value. */
    private final TreeMap<Integer, TreeMap<Config, TreeMap<Integer, Value>>> values = new TreeMap<>();
    private final String packageName;

    public TableWriter(String packageName) {
        this.packageName = packageName;
    }

    /** Puts a value at a full resource number such as 0x7f060123. */
    private void put(int resId, String typeName, String entryName, Config config, int dataType, int data) {
        if ((resId >>> 24) != 0x7f) throw new IllegalArgumentException("Not an app resource: " + Integer.toHexString(resId));
        int type = (resId >>> 16) & 0xff;
        int entry = resId & 0xffff;
        typeNames.put(type, typeName);
        values.computeIfAbsent(type, k -> new TreeMap<>())
                .computeIfAbsent(config, k -> new TreeMap<>())
                .put(entry, new Value(entryName, dataType, data));
    }

    /**
     * Puts one override so it wins whatever qualifiers Instagram's own entries use: the default
     * configuration and the night-no and night-yes ones for this Android version, with the day
     * value in the first two and the night value in the last.
     */
    public void putOverride(int resId, String typeName, String entryName, int dataType, int day, int night, int sdk) {
        put(resId, typeName, entryName, Config.DEFAULT, dataType, day);
        put(resId, typeName, entryName, new Config(Config.NIGHT_NO, sdk), dataType, day);
        put(resId, typeName, entryName, new Config(Config.NIGHT_YES, sdk), dataType, night);
    }

    public boolean isEmpty() {
        return values.isEmpty();
    }

    public byte[] write() {
        // Key strings: every entry name once.
        List<String> keys = new ArrayList<>();
        Map<String, Integer> keyIndex = new TreeMap<>();
        for (TreeMap<Config, TreeMap<Integer, Value>> byConfig : values.values()) {
            for (TreeMap<Integer, Value> entries : byConfig.values()) {
                for (Value v : entries.values()) {
                    if (!keyIndex.containsKey(v.name)) {
                        keyIndex.put(v.name, keys.size());
                        keys.add(v.name);
                    }
                }
            }
        }
        // Type strings: index i names type id i + 1, so ids we don't use get a placeholder.
        int maxType = typeNames.isEmpty() ? 0 : typeNames.lastKey();
        List<String> types = new ArrayList<>();
        for (int t = 1; t <= maxType; t++) {
            String n = typeNames.get(t);
            types.add(n != null ? n : "look_unused_" + t);
        }

        byte[] typeStrings = stringPool(types);
        byte[] keyStrings = stringPool(keys);

        ByteArrayOutputStream body = new ByteArrayOutputStream();
        for (Map.Entry<Integer, TreeMap<Config, TreeMap<Integer, Value>>> t : values.entrySet()) {
            int typeId = t.getKey();
            int entryCount = 0;
            for (TreeMap<Integer, Value> entries : t.getValue().values()) {
                entryCount = Math.max(entryCount, entries.lastKey() + 1);
            }
            byte[] spec = typeSpec(typeId, entryCount);
            body.write(spec, 0, spec.length);
            for (Map.Entry<Config, TreeMap<Integer, Value>> c : t.getValue().entrySet()) {
                byte[] chunk = typeChunk(typeId, entryCount, c.getKey(), c.getValue(), keyIndex);
                body.write(chunk, 0, chunk.length);
            }
        }
        byte[] bodyBytes = body.toByteArray();

        int packageHeader = 288;
        int packageSize = packageHeader + typeStrings.length + keyStrings.length + bodyBytes.length;
        ByteBuffer pkg = le(packageSize);
        pkg.putShort((short) 0x0200).putShort((short) packageHeader).putInt(packageSize);
        pkg.putInt(0x7f);
        char[] name = new char[128];
        packageName.getChars(0, Math.min(packageName.length(), 127), name, 0);
        for (char ch : name) pkg.putChar(ch);
        pkg.putInt(packageHeader); // typeStrings
        pkg.putInt(0); // lastPublicType
        pkg.putInt(packageHeader + typeStrings.length); // keyStrings
        pkg.putInt(0); // lastPublicKey
        pkg.putInt(0); // typeIdOffset
        pkg.put(typeStrings).put(keyStrings).put(bodyBytes);

        byte[] globalStrings = stringPool(new ArrayList<>());
        int tableSize = 12 + globalStrings.length + packageSize;
        ByteBuffer table = le(tableSize);
        table.putShort((short) 0x0002).putShort((short) 12).putInt(tableSize).putInt(1);
        table.put(globalStrings).put(pkg.array());
        return table.array();
    }

    private static byte[] typeSpec(int typeId, int entryCount) {
        int size = 16 + 4 * entryCount;
        ByteBuffer b = le(size);
        b.putShort((short) 0x0202).putShort((short) 16).putInt(size);
        b.put((byte) typeId).put((byte) 0).putShort((short) 0).putInt(entryCount);
        // Every entry may vary by night mode and SDK version, as Instagram's do.
        for (int i = 0; i < entryCount; i++) b.putInt(0x1000 | 0x0400);
        return b.array();
    }

    private static final int CONFIG_SIZE = 64;

    private static byte[] typeChunk(int typeId, int entryCount, Config config, TreeMap<Integer, Value> entries,
                                    Map<String, Integer> keyIndex) {
        int header = 20 + CONFIG_SIZE;
        int offsets = 4 * entryCount;
        int entriesSize = 16 * entries.size();
        int size = header + offsets + entriesSize;
        ByteBuffer b = le(size);
        b.putShort((short) 0x0201).putShort((short) header).putInt(size);
        b.put((byte) typeId).put((byte) 0).putShort((short) 0);
        b.putInt(entryCount);
        b.putInt(header + offsets); // entriesStart
        // ResTable_config
        int configStart = b.position();
        b.putInt(CONFIG_SIZE);
        b.position(configStart + 24);
        b.putShort((short) config.sdkVersion).putShort((short) 0);
        b.put((byte) 0); // screenLayout
        b.put((byte) config.uiModeNight); // uiMode: type any, night as given
        b.position(configStart + CONFIG_SIZE);
        // Offsets
        int offset = 0;
        for (int i = 0; i < entryCount; i++) {
            if (entries.containsKey(i)) {
                b.putInt(offset);
                offset += 16;
            } else {
                b.putInt(0xffffffff);
            }
        }
        for (Value v : entries.values()) {
            b.putShort((short) 8).putShort((short) 0).putInt(keyIndex.get(v.name));
            b.putShort((short) 8).put((byte) 0).put((byte) v.type).putInt(v.data);
        }
        return b.array();
    }

    /** A UTF-8 string pool. */
    static byte[] stringPool(List<String> strings) {
        ByteArrayOutputStream data = new ByteArrayOutputStream();
        int[] offsets = new int[strings.size()];
        for (int i = 0; i < strings.size(); i++) {
            offsets[i] = data.size();
            byte[] utf8 = strings.get(i).getBytes(StandardCharsets.UTF_8);
            int chars = strings.get(i).length();
            writeLength8(data, chars);
            writeLength8(data, utf8.length);
            data.write(utf8, 0, utf8.length);
            data.write(0);
        }
        while (data.size() % 4 != 0) data.write(0);
        int header = 28;
        int stringsStart = strings.isEmpty() ? 0 : header + 4 * strings.size();
        int size = header + 4 * strings.size() + data.size();
        ByteBuffer b = le(size);
        b.putShort((short) 0x0001).putShort((short) header).putInt(size);
        b.putInt(strings.size()).putInt(0).putInt(0x100).putInt(stringsStart).putInt(0);
        for (int o : offsets) b.putInt(o);
        b.put(data.toByteArray());
        return b.array();
    }

    private static void writeLength8(ByteArrayOutputStream out, int len) {
        if (len > 0x7f) {
            out.write(((len >> 8) & 0x7f) | 0x80);
        }
        out.write(len & 0xff);
    }

    private static ByteBuffer le(int size) {
        return ByteBuffer.allocate(size).order(ByteOrder.LITTLE_ENDIAN);
    }
}
