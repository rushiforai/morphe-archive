package tools.audit;

import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.zip.CRC32;
import java.util.zip.DataFormatException;
import java.util.zip.Inflater;

/**
 * An APK read as a ZIP archive with every field bounded: the end of central directory record (single disk,
 * no ZIP64), every central directory record, its local header, the data and the optional data descriptor.
 * Names must agree between central and local headers, be valid UTF-8 and occur once (a duplicate fails, it is
 * never masked); local records must lie in order before the central directory without overlapping; the
 * inflated size and CRC-32 are computed and compared. What lies between the last local record and the central
 * directory is kept as the gap, where an APK Signing Block may sit.
 */
final class ZipArchive {
    private static final int LOCAL = 0x04034b50;
    private static final int CENTRAL = 0x02014b50;
    private static final int END = 0x06054b50;
    private static final int DESCRIPTOR = 0x08074b50;
    static final int STORED = 0;
    static final int DEFLATED = 8;

    /**
     * One entry: its data offset in the file, method, sizes, the SHA-256 of its inflated bytes and, for the
     * entries the audit decodes ({@link #KEEP}), the inflated bytes themselves.
     */
    record Entry(String name, int method, long crc, long compressedSize, long size, long localOffset, long dataOffset,
                 String sha256, byte[] data) {
        public byte[] data() {
            AuditFailure.require(data != null, "zip/internal", name + " was not kept");
            return data;
        }
    }

    /** Entries whose inflated bytes are kept: the decoded resources (every res/**.xml), profiles and DEX. */
    static boolean keep(String name) {
        return name.equals(ResourceAudit.MANIFEST) || (name.startsWith("res/") && name.endsWith(".xml")) || name.equals("resources.arsc") || name.startsWith("assets/dexopt/")
                || name.startsWith("assets/art-profile/") || ArchiveAudit.DEX.matcher(name).matches();
    }

    final Map<String, Entry> entries;
    final List<String> order;
    final long centralOffset;
    final long dataEnd;
    final byte[] bytes;
    final int commentLength;

    private ZipArchive(Map<String, Entry> entries, List<String> order, long centralOffset, long dataEnd, byte[] bytes,
                       int commentLength) {
        this.entries = entries;
        this.order = order;
        this.centralOffset = centralOffset;
        this.dataEnd = dataEnd;
        this.bytes = bytes;
        this.commentLength = commentLength;
    }

    /** The bytes between the end of the last local record and the central directory (empty when none). */
    byte[] gap() {
        Bounded b = Bounded.of(bytes, "zip/format");
        return b.copy(dataEnd, centralOffset - dataEnd);
    }

    static ZipArchive read(byte[] bytes, String what) {
        String c = "zip/format " + what;
        Bounded all = Bounded.of(bytes, c);
        long end = -1;
        for (long at = bytes.length - 22L; at >= Math.max(0, bytes.length - 22L - 0xFFFF); at--) {
            if (all.s32(at) == END && at + 22 + all.u16(at + 20) == bytes.length) {
                end = at;
                break;
            }
        }
        AuditFailure.require(end >= 0, c, "no end of central directory record");
        AuditFailure.require(all.u16(end + 4) == 0 && all.u16(end + 6) == 0, c, "multi-disk archive");
        int count = all.u16(end + 8);
        AuditFailure.require(count == all.u16(end + 10), c, "entry counts disagree");
        long centralSize = all.u32(end + 12);
        long centralOffset = all.u32(end + 16);
        AuditFailure.require(count != 0xFFFF && centralSize != 0xFFFFFFFFL && centralOffset != 0xFFFFFFFFL, c, "ZIP64 archive");
        AuditFailure.require(centralOffset + centralSize == end, c, "central directory does not end at the end record");
        Bounded central = all.slice(centralOffset, centralSize);
        Map<String, Entry> entries = new LinkedHashMap<>();
        List<String> order = new ArrayList<>();
        Set<String> names = new HashSet<>();
        long at = centralOffset;
        long previousEnd = 0;
        for (int i = 0; i < count; i++) {
            AuditFailure.require(central.s32(at) == CENTRAL, c, "central record " + i + " signature");
            int flags = central.u16(at + 8);
            int method = central.u16(at + 10);
            long crc = central.u32(at + 16);
            long compressed = central.u32(at + 20);
            long size = central.u32(at + 24);
            int nameLength = central.u16(at + 28);
            int extraLength = central.u16(at + 30);
            int commentLength = central.u16(at + 32);
            AuditFailure.require(central.u16(at + 34) == 0, c, "central record " + i + " disk number");
            long local = central.u32(at + 42);
            String name = name(central.copy(at + 46, nameLength), c);
            central.need(at + 46, (long) nameLength + extraLength + commentLength);
            AuditFailure.require((flags & 0x0001) == 0, c, name + " is encrypted");
            AuditFailure.require((flags & ~0x0808) == 0, c, name + " has unsupported flags " + Integer.toHexString(flags));
            AuditFailure.require(method == STORED || method == DEFLATED, c, name + " method " + method);
            AuditFailure.require(names.add(name), "zip/duplicate", name);
            // Local header.
            AuditFailure.require(local >= previousEnd && local + 30 <= centralOffset, c, name + " local header out of order or bounds");
            AuditFailure.require(all.s32(local) == LOCAL, c, name + " local header signature");
            int localFlags = all.u16(local + 6);
            AuditFailure.require(localFlags == flags && all.u16(local + 8) == method, c, name + " local flags/method disagree");
            int localNameLength = all.u16(local + 26);
            int localExtraLength = all.u16(local + 28);
            String localName = name(all.copy(local + 30, localNameLength), c);
            AuditFailure.require(localName.equals(name), c, "central name " + name + " but local name " + localName);
            long data = local + 30 + localNameLength + localExtraLength;
            boolean descriptor = (flags & 0x0008) != 0;
            if (!descriptor) {
                AuditFailure.require(all.u32(local + 14) == crc && all.u32(local + 18) == compressed
                        && all.u32(local + 22) == size, c, name + " local CRC/sizes disagree with the central record");
            }
            AuditFailure.require(method != STORED || compressed == size, c, name + " stored sizes differ");
            AuditFailure.require(data + compressed <= centralOffset, c, name + " data past the central directory");
            long recordEnd = data + compressed;
            if (descriptor) {
                long d = recordEnd;
                if (all.s32(d) == DESCRIPTOR) d += 4;
                AuditFailure.require(all.u32(d) == crc && all.u32(d + 4) == compressed && all.u32(d + 8) == size, c,
                        name + " data descriptor disagrees");
                recordEnd = d + 12;
            }
            AuditFailure.require(recordEnd <= centralOffset, c, name + " record past the central directory");
            CRC32 crc32 = new CRC32();
            MessageDigest digest = sha256();
            byte[] kept = inflate(all, data, compressed, size, method, name, c, crc32, digest, keep(name));
            AuditFailure.require(crc32.getValue() == crc, "zip/crc", name + " CRC " + Long.toHexString(crc32.getValue())
                    + " but recorded " + Long.toHexString(crc));
            entries.put(name, new Entry(name, method, crc, compressed, size, local, data,
                    HexFormat.of().formatHex(digest.digest()), kept));
            order.add(name);
            previousEnd = recordEnd;
            at += 46L + nameLength + extraLength + commentLength;
        }
        AuditFailure.require(at == centralOffset + centralSize, c, "central directory size disagrees with its records");
        return new ZipArchive(entries, List.copyOf(order), centralOffset, previousEnd, bytes, all.u16(end + 20));
    }

    private static String name(byte[] raw, String c) {
        try {
            String name = StandardCharsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT).decode(ByteBuffer.wrap(raw)).toString();
            AuditFailure.require(!name.isEmpty() && !name.startsWith("/") && !name.contains("\\") && !name.contains("\0")
                    && !name.equals("..") && !name.startsWith("../") && !name.contains("/../") && !name.endsWith("/.."),
                    c, "unsafe entry name " + name);
            return name;
        } catch (CharacterCodingException e) {
            throw new AuditFailure(c, "entry name is not UTF-8");
        }
    }

    private static MessageDigest sha256() {
        try {
            return MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    /** Inflates in chunks into the CRC and digest; returns the bytes only when {@code keep}. */
    private static byte[] inflate(Bounded all, long data, long compressed, long size, int method, String name, String c,
                                  CRC32 crc, MessageDigest digest, boolean keep) {
        AuditFailure.require(size <= Integer.MAX_VALUE - 16, c, name + " too large");
        all.need(data, compressed);
        if (method == STORED) {
            crc.update(all.bytes, (int) data, (int) compressed);
            digest.update(all.bytes, (int) data, (int) compressed);
            return keep ? all.copy(data, compressed) : null;
        }
        byte[] out = keep ? new byte[(int) size] : null;
        byte[] chunk = new byte[64 * 1024];
        Inflater inflater = new Inflater(true);
        try {
            inflater.setInput(all.bytes, (int) data, (int) compressed);
            long n = 0;
            while (!inflater.finished()) {
                int k = inflater.inflate(chunk);
                if (k == 0 && (inflater.needsInput() || inflater.needsDictionary())) break;
                AuditFailure.require(n + k <= size, c, name + " inflates past its recorded size " + size);
                crc.update(chunk, 0, k);
                digest.update(chunk, 0, k);
                if (out != null) System.arraycopy(chunk, 0, out, (int) n, k);
                n += k;
            }
            AuditFailure.require(inflater.finished() && n == size, c, name + " inflates to " + n + " bytes, recorded " + size);
            AuditFailure.require(inflater.getRemaining() == 0, c, name + " has data after its deflate stream");
        } catch (DataFormatException e) {
            throw new AuditFailure(c, name + " deflate data is corrupt");
        } finally {
            inflater.end();
        }
        return out;
    }
}
