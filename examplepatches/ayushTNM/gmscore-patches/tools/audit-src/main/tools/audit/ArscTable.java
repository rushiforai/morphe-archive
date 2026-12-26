package tools.audit;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * resources.arsc read as ResourceTypes.h (android-14.0.0_r1) lays it out: ResTable_header, the global value
 * string pool, then ResTable_package chunks with their type and key string pools, ResTable_typeSpec and
 * ResTable_type chunks (dense, 16-bit offset and sparse forms; full and compact entries; simple and map
 * entries) and the library, overlayable and staged-alias chunks. Every offset and count is bounded by the
 * chunk that holds it. The model keeps entries keyed by type id, configuration bytes and entry index, so
 * two tables compare by content, independent of the order of their chunks.
 */
final class ArscTable {
    static final int TABLE = 0x0002;
    static final int PACKAGE = 0x0200;
    static final int TYPE = 0x0201;
    static final int TYPE_SPEC = 0x0202;
    static final int LIBRARY = 0x0203;
    static final int OVERLAYABLE = 0x0204;
    static final int STAGED_ALIAS = 0x0206;
    private static final long NO_ENTRY = 0xFFFFFFFFL;
    private static final int FLAG_SPARSE = 0x01;
    private static final int FLAG_OFFSET16 = 0x02;
    static final int ENTRY_COMPLEX = 0x0001;
    static final int ENTRY_PUBLIC = 0x0002;
    static final int ENTRY_WEAK = 0x0004;
    static final int ENTRY_COMPACT = 0x0008;

    /** A simple value: Res_value type and data. */
    record Value(int type, long data) {
    }

    /**
     * One entry. {@code flags} holds the semantic flags (complex, public, weak) without the compact encoding
     * bit; {@code value} is set for simple entries, {@code parent} and {@code map} for map entries.
     */
    record Entry(int flags, long key, Value value, long parent, List<long[]> map, boolean compact) {
        boolean same(Entry other) {
            if (flags != other.flags || key != other.key || parent != other.parent) return false;
            if (value == null ? other.value != null : !value.equals(other.value)) return false;
            if (map == null || other.map == null) return map == other.map;
            if (map.size() != other.map.size()) return false;
            for (int i = 0; i < map.size(); i++) if (!Arrays.equals(map.get(i), other.map.get(i))) return false;
            return true;
        }

        String describe() {
            if (map == null) return String.format("flags=%x key=%d value=%02x:%08x", flags, key, value.type, value.data);
            StringBuilder s = new StringBuilder(String.format("flags=%x key=%d parent=%08x map=", flags, key, parent));
            for (long[] m : map) s.append(String.format("[%08x %02x:%08x]", m[0], m[1], m[2]));
            return s.toString();
        }
    }

    /** One package: its header fields, pools, type specs, entries and other chunks. */
    static final class Package {
        long id;
        String name;
        int headerSize;
        long lastPublicType;
        long lastPublicKey;
        long typeIdOffset;
        StringPool typeStrings;
        StringPool keyStrings;
        final Map<Integer, long[]> specs = new TreeMap<>();
        /** Entries by "typeId/config hex" then entry index. */
        final Map<String, Map<Integer, Entry>> types = new TreeMap<>();
        /** Library, overlayable and staged-alias chunks by type, as their raw bytes in order. */
        final Map<Integer, List<String>> other = new TreeMap<>();
        /** How each type chunk is stored: its flags and the number of compact entries. */
        final Map<String, String> encodings = new TreeMap<>();
        int typeChunks;

        int entryCount() {
            int count = 0;
            for (Map<Integer, Entry> entries : types.values()) count += entries.size();
            return count;
        }
    }

    final StringPool values;
    final List<Package> packages;

    private ArscTable(StringPool values, List<Package> packages) {
        this.values = values;
        this.packages = packages;
    }

    static ArscTable read(byte[] bytes) {
        String c = "table/format";
        Bounded all = Bounded.of(bytes, c);
        AuditFailure.require(all.u16(0) == TABLE && all.u16(2) == 12, c, "not a ResTable_header");
        long size = all.u32(4);
        AuditFailure.require(size == bytes.length, c, "table size " + size + " but entry has " + bytes.length);
        long packageCount = all.u32(8);
        long at = 12;
        StringPool values = null;
        List<Package> packages = new ArrayList<>();
        while (at < size) {
            int type = all.u16(at);
            long chunkSize = all.u32(at + 4);
            AuditFailure.require(chunkSize >= 8, c, "chunk size " + chunkSize + " at " + at);
            all.need(at, chunkSize);
            if (type == StringPool.TYPE) {
                AuditFailure.require(values == null && packages.isEmpty(), c, "second or late value string pool");
                values = StringPool.read(all, at);
            } else if (type == PACKAGE) {
                packages.add(readPackage(all.slice(at, chunkSize), at));
            } else {
                throw new AuditFailure(c, "unknown table chunk " + Integer.toHexString(type) + " at " + at);
            }
            at += chunkSize;
        }
        AuditFailure.require(at == size, c, "chunks overrun the table");
        AuditFailure.require(values != null, c, "no value string pool");
        AuditFailure.require(packageCount == packages.size(), c,
                "header counts " + packageCount + " packages, table has " + packages.size());
        return new ArscTable(values, List.copyOf(packages));
    }

    private static Package readPackage(Bounded chunk, long at) {
        String c = chunk.check;
        Package p = new Package();
        p.headerSize = chunk.u16(at + 2);
        AuditFailure.require(p.headerSize == 288 || p.headerSize == 284, c, "package header size " + p.headerSize);
        long size = chunk.u32(at + 4);
        p.id = chunk.u32(at + 8);
        char[] name = new char[128];
        int length = 0;
        while (length < 128 && (name[length] = (char) chunk.u16(at + 12 + length * 2L)) != 0) length++;
        AuditFailure.require(length < 128, c, "package name not terminated");
        for (int i = length; i < 128; i++) {
            AuditFailure.require(chunk.u16(at + 12 + i * 2L) == 0, c, "bytes after the package name");
        }
        p.name = new String(name, 0, length);
        long typeStrings = chunk.u32(at + 268);
        p.lastPublicType = chunk.u32(at + 272);
        long keyStrings = chunk.u32(at + 276);
        p.lastPublicKey = chunk.u32(at + 280);
        p.typeIdOffset = p.headerSize == 288 ? chunk.u32(at + 284) : 0;
        AuditFailure.require(typeStrings >= p.headerSize && keyStrings > typeStrings, c, "pool offsets of " + p.name);
        p.typeStrings = StringPool.read(chunk, at + typeStrings);
        long typeEnd = at + typeStrings + chunk.u32(at + typeStrings + 4);
        AuditFailure.require(typeEnd == at + keyStrings, c, "key strings do not follow the type strings");
        p.keyStrings = StringPool.read(chunk, at + keyStrings);
        long next = at + keyStrings + chunk.u32(at + keyStrings + 4);
        while (next < at + size) {
            int type = chunk.u16(next);
            int headerSize = chunk.u16(next + 2);
            long chunkSize = chunk.u32(next + 4);
            AuditFailure.require(chunkSize >= 8 && headerSize >= 8 && headerSize <= chunkSize, c, "chunk at " + next);
            Bounded sub = chunk.slice(next, chunkSize);
            switch (type) {
                case TYPE_SPEC -> readSpec(sub, next, headerSize, p);
                case TYPE -> readType(sub, next, headerSize, p);
                case LIBRARY, OVERLAYABLE, STAGED_ALIAS -> p.other.computeIfAbsent(type, k -> new ArrayList<>())
                        .add(HexFormat.of().formatHex(sub.copy(next, chunkSize)));
                default -> throw new AuditFailure(c, "unknown package chunk " + Integer.toHexString(type) + " at " + next);
            }
            next += chunkSize;
        }
        AuditFailure.require(next == at + size, c, "chunks overrun package " + p.name);
        return p;
    }

    private static void readSpec(Bounded sub, long at, int headerSize, Package p) {
        String c = sub.check;
        AuditFailure.require(headerSize == 16, c, "type spec header size " + headerSize);
        int id = sub.u8(at + 8);
        AuditFailure.require(id != 0 && sub.u8(at + 9) == 0, c, "type spec id/res0 at " + at);
        long entryCount = sub.u32(at + 12);
        AuditFailure.require(16 + entryCount * 4 == sub.length(), c, "type spec size at " + at);
        long[] spec = new long[(int) entryCount + 1];
        spec[0] = sub.u16(at + 10); // types count
        for (int i = 0; i < entryCount; i++) spec[i + 1] = sub.u32(at + 16 + i * 4L);
        AuditFailure.require(p.specs.put(id, spec) == null, c, "duplicate type spec " + id);
    }

    private static void readType(Bounded sub, long at, int headerSize, Package p) {
        String c = sub.check;
        int id = sub.u8(at + 8);
        int flags = sub.u8(at + 9);
        AuditFailure.require(id != 0 && sub.u16(at + 10) == 0, c, "type id/reserved at " + at);
        AuditFailure.require((flags & ~(FLAG_SPARSE | FLAG_OFFSET16)) == 0, c, "unknown type flags " + flags);
        long entryCount = sub.u32(at + 12);
        long entriesStart = sub.u32(at + 16);
        long configSize = sub.u32(at + 20);
        AuditFailure.require(configSize >= 4 && 20 + configSize == headerSize, c, "config size " + configSize);
        String config = HexFormat.of().formatHex(sub.copy(at + 20, configSize));
        String key = String.format("%02x/%s", id, config);
        boolean sparse = (flags & FLAG_SPARSE) != 0;
        boolean offset16 = (flags & FLAG_OFFSET16) != 0;
        long offsetsAt = at + headerSize;
        long width = sparse || !offset16 ? 4 : 2;
        sub.need(offsetsAt, entryCount * width);
        AuditFailure.require(entriesStart >= headerSize + entryCount * width && entriesStart <= sub.length(), c,
                "entries start " + entriesStart);
        Bounded entries = sub.slice(at + entriesStart, sub.length() - entriesStart);
        Map<Integer, Entry> map = new HashMap<>();
        int lastIndex = -1;
        for (long i = 0; i < entryCount; i++) {
            int index;
            long offset;
            if (sparse) {
                index = sub.u16(offsetsAt + i * 4);
                offset = sub.u16(offsetsAt + i * 4 + 2) * 4L;
                AuditFailure.require(index > lastIndex, c, "sparse entries not ascending in type " + id);
                lastIndex = index;
            } else if (offset16) {
                index = (int) i;
                int raw = sub.u16(offsetsAt + i * 2);
                offset = raw == 0xFFFF ? NO_ENTRY : raw * 4L;
            } else {
                index = (int) i;
                offset = sub.u32(offsetsAt + i * 4);
            }
            if (offset == NO_ENTRY) continue;
            Entry entry = readEntry(entries, entries.start + offset, p);
            AuditFailure.require(map.put(index, entry) == null, c, "duplicate entry " + index + " in type " + id);
        }
        long[] spec = p.specs.get(id);
        AuditFailure.require(spec != null, c, "type " + id + " before its spec");
        for (int index : map.keySet()) {
            AuditFailure.require(index < spec.length - 1, c, "entry " + index + " past the spec of type " + id);
        }
        AuditFailure.require(p.types.put(key, map) == null, c, "duplicate configuration of type " + id);
        long compact = map.values().stream().filter(Entry::compact).count();
        p.encodings.put(key, flags + "/" + compact);
        p.typeChunks++;
    }

    private static Entry readEntry(Bounded entries, long at, Package p) {
        String c = entries.check;
        int flags = entries.u16(at + 2);
        AuditFailure.require((flags & 0xF0) == 0 || (flags & ENTRY_COMPACT) != 0, c, "unknown entry flags " + flags);
        if ((flags & ENTRY_COMPACT) != 0) {
            AuditFailure.require((flags & ENTRY_COMPLEX) == 0, c, "compact map entry");
            long key = entries.u16(at);
            checkKey(key, p, c);
            return new Entry(flags & 0x07, key, new Value(flags >> 8, entries.u32(at + 4)), 0, null, true);
        }
        AuditFailure.require((flags & 0xFF00) == 0, c, "unknown entry flags " + flags);
        int size = entries.u16(at);
        long key = entries.u32(at + 4);
        checkKey(key, p, c);
        if ((flags & ENTRY_COMPLEX) == 0) {
            AuditFailure.require(size == 8, c, "simple entry size " + size);
            AuditFailure.require(entries.u16(at + 8) == 8 && entries.u8(at + 10) == 0, c, "Res_value header");
            return new Entry(flags, key, new Value(entries.u8(at + 11), entries.u32(at + 12)), 0, null, false);
        }
        AuditFailure.require(size == 16, c, "map entry size " + size);
        long parent = entries.u32(at + 8);
        long count = entries.u32(at + 12);
        entries.need(at + 16, count * 12);
        List<long[]> map = new ArrayList<>();
        for (long i = 0; i < count; i++) {
            long m = at + 16 + i * 12;
            AuditFailure.require(entries.u16(m + 4) == 8 && entries.u8(m + 6) == 0, c, "map Res_value header");
            map.add(new long[] {entries.u32(m), entries.u8(m + 7), entries.u32(m + 8)});
        }
        return new Entry(flags, key, null, parent, List.copyOf(map), false);
    }

    private static void checkKey(long key, Package p, String c) {
        AuditFailure.require(key < p.keyStrings.strings.size(), c, "key index " + key + " of " + p.keyStrings.strings.size());
    }

    /** The package with id 0x7f, which must be the only package. */
    Package single() {
        AuditFailure.require(packages.size() == 1, "table/package", "table has " + packages.size() + " packages");
        return packages.get(0);
    }

    static String utf8(byte[] bytes) {
        return new String(bytes, StandardCharsets.UTF_8);
    }
}
