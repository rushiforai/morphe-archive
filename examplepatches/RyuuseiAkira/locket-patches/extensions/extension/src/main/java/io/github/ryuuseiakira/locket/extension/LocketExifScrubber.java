// extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketExifScrubber.java
// Java / Android API 26+ / Lossless JPEG marker-stream & MP4/MOV GPS metadata scrubber prior to Firebase Storage upload

package io.github.ryuuseiakira.locket.extension;

import android.media.ExifInterface;
import android.net.Uri;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.ByteArrayOutputStream;
import java.io.EOFException;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.RandomAccessFile;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Losslessly strips sensitive GPS coordinates, XMP, IPTC, COM comments, embedded IFD1 thumbnails,
 * timezone offset tags, and device metadata from local JPEG and MP4/MOV files right before
 * {@code ReactNativeFirebaseStorageModule.putFile} reads them for upload.
 *
 * <p>JPEG scrubbing operates at the marker-stream level — preserving only {@code SOI}/{@code APP0}/
 * {@code ICC_PROFILE APP2}/{@code Adobe APP14}/{@code SOF}/{@code DQT}/{@code DHT}/{@code DRI}/
 * {@code SOS} plus a minimal synthetic {@code APP1} carrying orientation (and optionally Make/Model
 * when {@link LocketPatchOption#EXIF_STRIP_CAMERA_MODEL} is OFF). MP4/MOV scrubbing zeros ISO-6709
 * GPS location boxes ({@code ©xyz}, {@code loci}, and QuickTime {@code location.ISO6709} metadata
 * values) in-place without shifting chunk offsets.
 */
@SuppressWarnings("unused")
public final class LocketExifScrubber {

    private static final byte[] ICC_PREFIX = "ICC_PROFILE\0".getBytes(StandardCharsets.US_ASCII);
    private static final byte[] ADOBE_PREFIX = "Adobe".getBytes(StandardCharsets.US_ASCII);
    private static final byte[] EXIF_HEADER = {'E', 'x', 'i', 'f', 0, 0};

    private static final int BOX_FTYP = 0x66747970; // 'ftyp'
    private static final int BOX_MOOV = 0x6D6F6F76; // 'moov'
    private static final int BOX_TRAK = 0x7472616B; // 'trak'
    private static final int BOX_UDTA = 0x75647461; // 'udta'
    private static final int BOX_META = 0x6D657461; // 'meta'
    private static final int BOX_KEYS = 0x6B657973; // 'keys'
    private static final int BOX_ILST = 0x696C7374; // 'ilst'
    private static final int BOX_DATA = 0x64617461; // 'data'
    private static final int BOX_FREE = 0x66726565; // 'free'
    private static final int BOX_CXYZ = 0xA978797A; // '©xyz'
    private static final int BOX_LOCI = 0x6C6F6369; // 'loci'
    private static final int BOX_MDAT = 0x6D646174; // 'mdat'
    private static final int BOX_WIDE = 0x77696465; // 'wide'

    private static final int MAX_MP4_DEPTH = 10;

    private LocketExifScrubber() {
    }

    /**
     * Hooked at entry of {@code ReactNativeFirebaseStorageModule.putFile(..., String localFilePath, ...)}.
     */
    public static void scrubBeforeUpload(String localFilePath) {
        if (LocketPatchesSettings.isPaused()
                || !LocketPatchesSettings.isApplied(LocketPatchFeature.PRIVACY_EXIF_SCRUBBER)
                || !LocketPatchesSettings.isActive(LocketPatchFeature.PRIVACY_EXIF_SCRUBBER)) {
            return;
        }
        if (localFilePath == null || localFilePath.trim().isEmpty()) {
            return;
        }
        String trimmed = localFilePath.trim();
        if (trimmed.startsWith("content://")) {
            LocketPatchesLogger.debug("ExifScrubber", "Skipped read-only content:// upload URI");
            return;
        }
        File file = resolveLocalFile(trimmed);
        if (file == null || !file.isFile() || !file.canWrite() || file.length() < 8L) {
            return;
        }

        boolean stripDeviceModel = LocketPatchesSettings.getOptionBoolean(LocketPatchOption.EXIF_STRIP_CAMERA_MODEL);
        try {
            if (isJpegFile(file)) {
                int orientation = readOrientationSafe(file);
                String make = stripDeviceModel ? null : readTagSafe(file, ExifInterface.TAG_MAKE);
                String model = stripDeviceModel ? null : readTagSafe(file, ExifInterface.TAG_MODEL);
                if (scrubJpegFile(file, orientation, make, model)) {
                    LocketPatchesLogger.debug("ExifScrubber", "Scrubbed JPEG metadata segments from " + file.getName());
                }
            } else if (isMp4OrMovFile(file)) {
                if (scrubMp4LocationAtoms(file)) {
                    LocketPatchesLogger.debug("ExifScrubber", "Zeroed MP4/MOV GPS location atoms in " + file.getName());
                }
            }
        } catch (Throwable t) {
            LocketPatchesLogger.debug("ExifScrubber", "Skipped metadata scrub for " + file.getName() + ": " + t.getMessage());
        }
    }

    /**
     * Losslessly scrubs JPEG metadata segments ({@code APP1..APP15} except {@code ICC_PROFILE APP2}
     * and {@code Adobe APP14}, plus {@code COM}) from {@code file}, preserving pixel data untouched
     * and emitting a minimal orientation-only (plus optional Make/Model) {@code APP1} segment.
     */
    static boolean scrubJpegFile(File file, int orientation, String preserveMake, String preserveModel) throws IOException {
        File parent = file.getParentFile();
        File tmp = File.createTempFile(".locket_scrub_", ".tmp", parent != null ? parent : file.getAbsoluteFile().getParentFile());
        boolean replaced = false;
        boolean strippedAny = false;
        try {
            try (InputStream in = new BufferedInputStream(new FileInputStream(file), 32768);
                 OutputStream out = new BufferedOutputStream(new FileOutputStream(tmp, false), 32768)) {
                int b0 = in.read();
                int b1 = in.read();
                if (b0 != 0xFF || b1 != 0xD8) {
                    return false;
                }
                out.write(0xFF);
                out.write(0xD8);

                byte[] syntheticApp1 = buildMinimalExifApp1(orientation, preserveMake, preserveModel);
                boolean emittedApp1 = false;

                while (true) {
                    int prefix = in.read();
                    if (prefix == -1) {
                        break;
                    }
                    if (prefix != 0xFF) {
                        return false;
                    }
                    int marker = in.read();
                    while (marker == 0xFF) {
                        marker = in.read();
                    }
                    if (marker == -1) {
                        break;
                    }
                    if (marker == 0xD9) { // EOI
                        if (!emittedApp1 && syntheticApp1 != null) {
                            out.write(syntheticApp1);
                            emittedApp1 = true;
                        }
                        out.write(0xFF);
                        out.write(0xD9);
                        break;
                    }
                    if (marker == 0xDA) { // SOS: copy marker + all entropy data verbatim
                        if (!emittedApp1 && syntheticApp1 != null) {
                            out.write(syntheticApp1);
                            emittedApp1 = true;
                        }
                        out.write(0xFF);
                        out.write(0xDA);
                        copyRemaining(in, out);
                        break;
                    }
                    if ((marker >= 0xD0 && marker <= 0xD7) || marker == 0x01) { // standalone RSTn / TEM
                        out.write(0xFF);
                        out.write(marker);
                        continue;
                    }
                    int lenHi = in.read();
                    int lenLo = in.read();
                    if (lenHi == -1 || lenLo == -1) {
                        return false;
                    }
                    int segLen = (lenHi << 8) | lenLo;
                    if (segLen < 2) {
                        return false;
                    }
                    int payloadLen = segLen - 2;
                    byte[] payload = readExact(in, payloadLen);

                    boolean keep;
                    if (marker == 0xE0) { // APP0 (JFIF)
                        keep = true;
                    } else if (marker == 0xE2) { // APP2: preserve ICC color profile only
                        keep = startsWith(payload, ICC_PREFIX);
                    } else if (marker == 0xEE) { // APP14: preserve Adobe color transform header only
                        keep = startsWith(payload, ADOBE_PREFIX);
                    } else if ((marker >= 0xE1 && marker <= 0xEF) || marker == 0xFE) {
                        keep = false;
                    } else {
                        keep = true;
                    }
                    if (!keep) {
                        strippedAny = true;
                    }

                    if (keep) {
                        // Place minimal APP1 right after APP0 (or before first non-APP0 segment).
                        if (marker != 0xE0 && !emittedApp1 && syntheticApp1 != null) {
                            out.write(syntheticApp1);
                            emittedApp1 = true;
                        }
                        out.write(0xFF);
                        out.write(marker);
                        out.write(lenHi);
                        out.write(lenLo);
                        out.write(payload);
                        if (marker == 0xE0 && !emittedApp1 && syntheticApp1 != null) {
                            out.write(syntheticApp1);
                            emittedApp1 = true;
                        }
                    }
                }
                out.flush();
            }

            if (!strippedAny) {
                return false;
            }
            if (tmp.renameTo(file)) {
                replaced = true;
            } else {
                try (InputStream src = new BufferedInputStream(new FileInputStream(tmp), 32768);
                     OutputStream dst = new BufferedOutputStream(new FileOutputStream(file, false), 32768)) {
                    copyRemaining(src, dst);
                    dst.flush();
                }
                replaced = true;
            }
            return true;
        } finally {
            if (tmp.exists() && (!replaced || !tmp.equals(file))) {
                //noinspection ResultOfMethodCallIgnored
                tmp.delete();
            }
        }
    }

    /**
     * Builds a minimal big-endian ({@code MM}) EXIF {@code APP1} segment containing only
     * {@code Orientation} (when 2..8) and optionally {@code Make}/{@code Model} — zero GPS, XMP,
     * IPTC, COM, thumbnail, MakerNote, or timezone tags. Returns {@code null} if nothing to write.
     */
    static byte[] buildMinimalExifApp1(int orientation, String make, String model) {
        boolean writeOrient = orientation >= 2 && orientation <= 8;
        byte[] makeBytes = toNullTerminatedAscii(make);
        byte[] modelBytes = toNullTerminatedAscii(model);
        int entryCount = (writeOrient ? 1 : 0) + (makeBytes != null ? 1 : 0) + (modelBytes != null ? 1 : 0);
        if (entryCount == 0) {
            return null;
        }

        // TIFF header (8B) + IFD0 count (2B) + entries (12B * N) + nextIFD (4B) + overflow ASCII data
        int ifdDataStart = 8 + 2 + (entryCount * 12) + 4;
        ByteArrayOutputStream tiff = new ByteArrayOutputStream(ifdDataStart + 64);
        ByteArrayOutputStream extra = new ByteArrayOutputStream(64);

        // TIFF Header: 'M','M', 0x002A, offset=8
        tiff.write('M');
        tiff.write('M');
        writeU16BE(tiff, 0x002A);
        writeU32BE(tiff, 8);

        // IFD0 entry count (tags MUST be sorted in ascending tag-ID order: 0x010F, 0x0110, 0x0112)
        writeU16BE(tiff, entryCount);

        if (makeBytes != null) {
            writeAsciiIfdEntry(tiff, extra, 0x010F, makeBytes, ifdDataStart);
        }
        if (modelBytes != null) {
            writeAsciiIfdEntry(tiff, extra, 0x0110, modelBytes, ifdDataStart);
        }
        if (writeOrient) {
            writeU16BE(tiff, 0x0112); // TAG_ORIENTATION
            writeU16BE(tiff, 3);      // SHORT
            writeU32BE(tiff, 1);      // count = 1
            writeU16BE(tiff, orientation);
            writeU16BE(tiff, 0);      // padding
        }

        writeU32BE(tiff, 0); // nextIFD = 0 (no IFD1 thumbnail!)
        byte[] extraBytes = extra.toByteArray();
        tiff.write(extraBytes, 0, extraBytes.length);
        byte[] tiffBytes = tiff.toByteArray();

        int segLen = 2 + EXIF_HEADER.length + tiffBytes.length;
        if (segLen > 0xFFFF) {
            return null;
        }
        ByteArrayOutputStream seg = new ByteArrayOutputStream(2 + segLen);
        seg.write(0xFF);
        seg.write(0xE1); // APP1
        writeU16BE(seg, segLen);
        seg.write(EXIF_HEADER, 0, EXIF_HEADER.length);
        seg.write(tiffBytes, 0, tiffBytes.length);
        return seg.toByteArray();
    }

    private static void writeAsciiIfdEntry(
            ByteArrayOutputStream tiff,
            ByteArrayOutputStream extra,
            int tagId,
            byte[] asciiBytes,
            int ifdDataStart
    ) {
        writeU16BE(tiff, tagId);
        writeU16BE(tiff, 2); // ASCII
        writeU32BE(tiff, asciiBytes.length);
        if (asciiBytes.length <= 4) {
            tiff.write(asciiBytes, 0, asciiBytes.length);
            for (int i = asciiBytes.length; i < 4; i++) {
                tiff.write(0);
            }
        } else {
            int offset = ifdDataStart + extra.size();
            writeU32BE(tiff, offset);
            extra.write(asciiBytes, 0, asciiBytes.length);
            if ((asciiBytes.length & 1) != 0) {
                extra.write(0); // word align
            }
        }
    }

    private static byte[] toNullTerminatedAscii(String raw) {
        if (raw == null) {
            return null;
        }
        String trimmed = raw.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        if (trimmed.length() > 64) {
            trimmed = trimmed.substring(0, 64);
        }
        byte[] src = trimmed.getBytes(StandardCharsets.US_ASCII);
        byte[] out = new byte[src.length + 1];
        System.arraycopy(src, 0, out, 0, src.length);
        out[src.length] = 0;
        return out;
    }

    /**
     * Scans ISO BMFF (MP4/MOV) boxes in-place and zeroes ISO-6709 GPS location atoms
     * ({@code ©xyz}, {@code loci}, and QuickTime {@code meta/keys+ilst} location entries) without
     * changing file size or chunk offsets.
     */
    static boolean scrubMp4LocationAtoms(File file) throws IOException {
        try (RandomAccessFile raf = new RandomAccessFile(file, "rw")) {
            long len = raf.length();
            if (len < 16L) {
                return false;
            }
            return walkMp4Boxes(raf, 0L, len, 0);
        }
    }

    private static boolean walkMp4Boxes(RandomAccessFile raf, long start, long end, int depth) throws IOException {
        if (depth > MAX_MP4_DEPTH || start < 0L || end <= start) {
            return false;
        }
        boolean modified = false;
        long pos = start;
        while (pos + 8L <= end) {
            raf.seek(pos);
            long size32 = raf.readInt() & 0xFFFFFFFFL;
            int type = raf.readInt();
            long headerSize = 8L;
            long boxSize = size32;
            if (size32 == 1L) {
                if (pos + 16L > end) {
                    break;
                }
                boxSize = raf.readLong();
                headerSize = 16L;
            } else if (size32 == 0L) {
                boxSize = end - pos;
            }
            if (boxSize < headerSize || boxSize > end - pos) {
                break;
            }
            long payloadStart = pos + headerSize;
            long boxEnd = pos + boxSize;

            if (type == BOX_CXYZ || type == BOX_LOCI) {
                // Convert box type to 'free' and zero all GPS payload bytes in-place.
                raf.seek(pos + 4L);
                raf.writeInt(BOX_FREE);
                zeroRange(raf, payloadStart, boxEnd - payloadStart);
                modified = true;
            } else if (type == BOX_MOOV || type == BOX_TRAK || type == BOX_UDTA) {
                modified |= walkMp4Boxes(raf, payloadStart, boxEnd, depth + 1);
            } else if (type == BOX_META) {
                modified |= scrubMp4MetaBox(raf, payloadStart, boxEnd, depth + 1);
            }
            pos = boxEnd;
        }
        return modified;
    }

    private static boolean scrubMp4MetaBox(RandomAccessFile raf, long payloadStart, long boxEnd, int depth) throws IOException {
        if (boxEnd - payloadStart < 12L) {
            return false;
        }
        // Standard ISO meta box is a FullBox (+4 bytes version/flags); QuickTime meta sometimes omits them.
        long childStart = payloadStart + 4L;
        if (!looksLikeBoxAt(raf, childStart, boxEnd) && looksLikeBoxAt(raf, payloadStart, boxEnd)) {
            childStart = payloadStart;
        }
        boolean modified = false;
        Set<Integer> locationKeyIndices = new HashSet<>();
        long ilstPayloadStart = -1L;
        long ilstEnd = -1L;

        long pos = childStart;
        while (pos + 8L <= boxEnd) {
            raf.seek(pos);
            long size32 = raf.readInt() & 0xFFFFFFFFL;
            int type = raf.readInt();
            long headerSize = 8L;
            long boxSize = size32;
            if (size32 == 1L && pos + 16L <= boxEnd) {
                boxSize = raf.readLong();
                headerSize = 16L;
            } else if (size32 == 0L) {
                boxSize = boxEnd - pos;
            }
            if (boxSize < headerSize || boxSize > boxEnd - pos) {
                break;
            }
            long subPayload = pos + headerSize;
            long subEnd = pos + boxSize;

            if (type == BOX_CXYZ || type == BOX_LOCI) {
                raf.seek(pos + 4L);
                raf.writeInt(BOX_FREE);
                zeroRange(raf, subPayload, subEnd - subPayload);
                modified = true;
            } else if (type == BOX_KEYS) {
                collectLocationKeyIndices(raf, subPayload, subEnd, locationKeyIndices);
            } else if (type == BOX_ILST) {
                ilstPayloadStart = subPayload;
                ilstEnd = subEnd;
            } else if (type == BOX_UDTA || type == BOX_META) {
                modified |= walkMp4Boxes(raf, subPayload, subEnd, depth + 1);
            }
            pos = subEnd;
        }

        if (ilstPayloadStart >= 0L && ilstEnd > ilstPayloadStart) {
            modified |= scrubMp4IlstBox(raf, ilstPayloadStart, ilstEnd, locationKeyIndices);
        }
        return modified;
    }

    private static void collectLocationKeyIndices(
            RandomAccessFile raf,
            long payloadStart,
            long boxEnd,
            Set<Integer> outIndices
    ) throws IOException {
        if (boxEnd - payloadStart < 8L) {
            return;
        }
        raf.seek(payloadStart + 4L); // skip FullBox version+flags
        int entryCount = raf.readInt();
        if (entryCount <= 0 || entryCount > 4096) {
            return;
        }
        long pos = payloadStart + 8L;
        for (int idx = 1; idx <= entryCount && pos + 8L <= boxEnd; idx++) {
            raf.seek(pos);
            long keySize = raf.readInt() & 0xFFFFFFFFL;
            raf.readInt(); // namespace e.g. 'mdta'
            if (keySize < 8L || keySize > boxEnd - pos) {
                break;
            }
            int nameLen = (int) Math.min(256L, keySize - 8L);
            byte[] buf = new byte[nameLen];
            raf.readFully(buf);
            String keyName = new String(buf, StandardCharsets.UTF_8).toLowerCase(java.util.Locale.US);
            if (keyName.contains("location") || keyName.contains("gps") || keyName.contains("iso6709")) {
                outIndices.add(idx);
            }
            pos += keySize;
        }
    }

    private static boolean scrubMp4IlstBox(
            RandomAccessFile raf,
            long payloadStart,
            long boxEnd,
            Set<Integer> locationKeyIndices
    ) throws IOException {
        boolean modified = false;
        long pos = payloadStart;
        while (pos + 8L <= boxEnd) {
            raf.seek(pos);
            long size32 = raf.readInt() & 0xFFFFFFFFL;
            int type = raf.readInt();
            long boxSize = size32 == 0L ? (boxEnd - pos) : size32;
            if (boxSize < 8L || boxSize > boxEnd - pos) {
                break;
            }
            long itemPayload = pos + 8L;
            long itemEnd = pos + boxSize;
            if (type == BOX_CXYZ || type == BOX_LOCI) {
                raf.seek(pos + 4L);
                raf.writeInt(BOX_FREE);
                zeroRange(raf, itemPayload, itemEnd - itemPayload);
                modified = true;
            } else if (locationKeyIndices.contains(type)) {
                // Zero inner 'data' atom value bytes (after 8B header + 8B data type/locale header).
                long sub = itemPayload;
                while (sub + 8L <= itemEnd) {
                    raf.seek(sub);
                    long subSize = raf.readInt() & 0xFFFFFFFFL;
                    int subType = raf.readInt();
                    if (subSize < 8L || subSize > itemEnd - sub) {
                        break;
                    }
                    if (subType == BOX_DATA && subSize > 16L) {
                        zeroRange(raf, sub + 16L, subSize - 16L);
                        modified = true;
                    }
                    sub += subSize;
                }
            }
            pos = itemEnd;
        }
        return modified;
    }

    private static boolean looksLikeBoxAt(RandomAccessFile raf, long offset, long end) throws IOException {
        if (offset + 8L > end) {
            return false;
        }
        raf.seek(offset);
        long size = raf.readInt() & 0xFFFFFFFFL;
        int type = raf.readInt();
        if (size < 8L || size > end - offset) {
            return false;
        }
        return type == BOX_KEYS || type == BOX_ILST || type == BOX_UDTA
                || type == 0x68646C72 /* hdlr */ || type == BOX_CXYZ || type == BOX_LOCI || type == BOX_FREE;
    }

    private static void zeroRange(RandomAccessFile raf, long offset, long length) throws IOException {
        if (length <= 0L) {
            return;
        }
        byte[] zeros = new byte[(int) Math.min(4096L, length)];
        raf.seek(offset);
        long remaining = length;
        while (remaining > 0L) {
            int chunk = (int) Math.min(zeros.length, remaining);
            raf.write(zeros, 0, chunk);
            remaining -= chunk;
        }
    }

    private static int readOrientationSafe(File file) {
        try {
            ExifInterface exif = new ExifInterface(file.getAbsolutePath());
            return exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
        } catch (Throwable ignored) {
            return ExifInterface.ORIENTATION_NORMAL;
        }
    }

    private static String readTagSafe(File file, String tag) {
        try {
            ExifInterface exif = new ExifInterface(file.getAbsolutePath());
            return exif.getAttribute(tag);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static byte[] readExact(InputStream in, int len) throws IOException {
        byte[] buf = new byte[len];
        int off = 0;
        while (off < len) {
            int r = in.read(buf, off, len - off);
            if (r < 0) {
                throw new EOFException("Unexpected EOF inside JPEG segment");
            }
            off += r;
        }
        return buf;
    }

    private static void copyRemaining(InputStream in, OutputStream out) throws IOException {
        byte[] buf = new byte[32768];
        int n;
        while ((n = in.read(buf)) != -1) {
            if (n > 0) {
                out.write(buf, 0, n);
            }
        }
    }

    private static boolean startsWith(byte[] data, byte[] prefix) {
        if (data == null || data.length < prefix.length) {
            return false;
        }
        for (int i = 0; i < prefix.length; i++) {
            if (data[i] != prefix[i]) {
                return false;
            }
        }
        return true;
    }

    private static void writeU16BE(OutputStream out, int v) {
        try {
            out.write((v >>> 8) & 0xFF);
            out.write(v & 0xFF);
        } catch (IOException ignored) {
        }
    }

    private static void writeU32BE(OutputStream out, int v) {
        try {
            out.write((v >>> 24) & 0xFF);
            out.write((v >>> 16) & 0xFF);
            out.write((v >>> 8) & 0xFF);
            out.write(v & 0xFF);
        } catch (IOException ignored) {
        }
    }

    static File resolveLocalFile(String rawPath) {
        if (rawPath == null) {
            return null;
        }
        String trimmed = rawPath.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        if (trimmed.startsWith("file://")) {
            try {
                String path = Uri.parse(trimmed).getPath();
                return path == null || path.isEmpty() ? null : new File(path);
            } catch (RuntimeException ignored) {
                return new File(trimmed.substring("file://".length()));
            }
        }
        if (trimmed.startsWith("content://")) {
            return null;
        }
        return new File(trimmed);
    }

    private static boolean isJpegFile(File file) {
        byte[] header = new byte[2];
        try (FileInputStream in = new FileInputStream(file)) {
            int read = in.read(header);
            return read == 2 && (header[0] & 0xFF) == 0xFF && (header[1] & 0xFF) == 0xD8;
        } catch (IOException ignored) {
            return false;
        }
    }

    private static boolean isMp4OrMovFile(File file) {
        byte[] header = new byte[8];
        try (FileInputStream in = new FileInputStream(file)) {
            int read = in.read(header);
            if (read < 8) {
                return false;
            }
            int type = ((header[4] & 0xFF) << 24)
                    | ((header[5] & 0xFF) << 16)
                    | ((header[6] & 0xFF) << 8)
                    | (header[7] & 0xFF);
            return type == BOX_FTYP || type == BOX_MOOV || type == BOX_MDAT || type == BOX_WIDE || type == BOX_FREE;
        } catch (IOException ignored) {
            return false;
        }
    }
}
