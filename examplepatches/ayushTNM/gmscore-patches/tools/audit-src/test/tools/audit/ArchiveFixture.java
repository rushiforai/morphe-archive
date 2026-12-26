package tools.audit;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.Deflater;
import java.util.zip.Inflater;
import java.util.zip.ZipEntry;

/**
 * Test-only archive derivatives of the standard input: the unsigned output layout (mapped resources, the three
 * original v1 files removed, the two dexopt profile entries re-encoded and the ART profile added), ABI
 * derivatives, and byte-level ZIP corruptions on written archives (duplicate names by equal-length renames in
 * local and central headers, CRC changes). No checker code is used here.
 */
final class ArchiveFixture {
    static final String PROFILE = "assets/dexopt/baseline.prof";
    static final String PROFILE_METADATA = "assets/dexopt/baseline.profm";
    static final String ART_PROFILE = "assets/art-profile/baseline.prof";

    private ArchiveFixture() {
    }

    /** The unsigned output layout from the mapped fixture; {@code artProfile} is the content to add. */
    static ZipFixture unsignedOutput(ZipFixture mapped, byte[] profile, byte[] metadata, byte[] artProfile) {
        ZipFixture out = mapped.without("META-INF/CERT.RSA").without("META-INF/CERT.SF").without("META-INF/MANIFEST.MF");
        out = out.with(PROFILE, profile).with(PROFILE_METADATA, metadata);
        return out.plus(ART_PROFILE, artProfile, ZipEntry.STORED);
    }

    /**
     * A profile entry re-encoded the way a writer would: the same header fields and the same inflated body,
     * deflated again at the best compression. {@code header} is 17 bytes for baseline.prof (magic, version,
     * count u8, sizes) and 18 for baseline.profm (magic, version, count u16, sizes).
     */
    static byte[] recompress(byte[] entry, int header) throws IOException {
        int inflatedSize = RawChunks.u32(entry, header - 8);
        int deflatedSize = RawChunks.u32(entry, header - 4);
        Inflater inflater = new Inflater();
        byte[] body = new byte[inflatedSize];
        try {
            inflater.setInput(entry, header, deflatedSize);
            int n = 0;
            while (n < body.length) n += inflater.inflate(body, n, body.length - n);
        } catch (java.util.zip.DataFormatException e) {
            throw new IOException(e);
        } finally {
            inflater.end();
        }
        Deflater deflater = new Deflater(Deflater.BEST_COMPRESSION);
        ByteArrayOutputStream deflated = new ByteArrayOutputStream();
        try {
            deflater.setInput(body);
            deflater.finish();
            byte[] chunk = new byte[8192];
            while (!deflater.finished()) deflated.write(chunk, 0, deflater.deflate(chunk));
        } finally {
            deflater.end();
        }
        byte[] d = deflated.toByteArray();
        byte[] out = new byte[header + d.length];
        System.arraycopy(entry, 0, out, 0, header - 8);
        RawChunks.put32(out, header - 8, inflatedSize);
        RawChunks.put32(out, header - 4, d.length);
        System.arraycopy(d, 0, out, header, d.length);
        return out;
    }

    /** ABI derivative: only {@code abi}'s native tree remains. */
    static ZipFixture onlyAbi(ZipFixture fixture, String abi) {
        List<ZipFixture.Item> items = new ArrayList<>();
        for (ZipFixture.Item item : fixture.items) {
            if (item.name().startsWith("lib/") && !item.name().startsWith("lib/" + abi + "/")) continue;
            items.add(item);
        }
        return new ZipFixture(items);
    }

    /** Central records of a written archive: offset of the record and of its local header, and the name. */
    record Record(int central, int local, String name) {
    }

    static List<Record> records(byte[] zip) {
        int end = -1;
        for (int i = zip.length - 22; i >= 0; i--) {
            if (RawChunks.u32(zip, i) == 0x06054b50) {
                end = i;
                break;
            }
        }
        int count = RawChunks.u16(zip, end + 10);
        int at = RawChunks.u32(zip, end + 16);
        List<Record> records = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            int nameLength = RawChunks.u16(zip, at + 28);
            String name = new String(zip, at + 46, nameLength, StandardCharsets.UTF_8);
            records.add(new Record(at, RawChunks.u32(zip, at + 42), name));
            at += 46 + nameLength + RawChunks.u16(zip, at + 30) + RawChunks.u16(zip, at + 32);
        }
        return records;
    }

    /** Renames {@code from} to {@code to} (equal length) in both its local and central header. */
    static byte[] rename(byte[] zip, String from, String to) {
        byte[] t = to.getBytes(StandardCharsets.UTF_8);
        if (t.length != from.getBytes(StandardCharsets.UTF_8).length) throw new IllegalArgumentException("lengths differ");
        byte[] copy = zip.clone();
        for (Record r : records(zip)) {
            if (!r.name.equals(from)) continue;
            System.arraycopy(t, 0, copy, r.central + 46, t.length);
            System.arraycopy(t, 0, copy, r.local + 30, t.length);
            return copy;
        }
        throw new IllegalStateException("no entry " + from);
    }

    /** Flips one CRC bit of {@code name} in both headers (and in its data descriptor, if any). */
    static byte[] corruptCrc(byte[] zip, String name, boolean local) {
        byte[] copy = zip.clone();
        for (Record r : records(zip)) {
            if (!r.name.equals(name)) continue;
            copy[r.central + 16] ^= 1;
            if (local) copy[r.local + 14] ^= 1;
            return copy;
        }
        throw new IllegalStateException("no entry " + name);
    }
}
