/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.locket;

import android.content.Context;
import android.media.MediaExtractor;
import android.media.MediaFormat;
import android.net.Uri;
import android.util.Xml;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;

/** Extracts an existing video range without rewriting the primary image or transcoding media. */
final class LocketMotionPhoto {
    private static final String CAMERA = "http://ns.google.com/photos/1.0/camera/";
    private static final String CONTAINER = "http://ns.google.com/photos/1.0/container/";
    private static final String ITEM = "http://ns.google.com/photos/1.0/container/item/";
    private static final byte[] JPEG_XMP = "http://ns.adobe.com/xap/1.0/\0".getBytes(StandardCharsets.US_ASCII);
    private static final long MAX_FILE = 128L << 20;
    private static final int MAX_XML = 256 << 10;
    private static final String CLIP_PREFIX = "lk-motion-clip-";
    private static final String INPUT_PREFIX = "lk-motion-input-";
    private static final java.util.regex.Pattern TEMP_NAME = java.util.regex.Pattern.compile(
            "lk-(?:(?:motion|trim|reel)-clip--?[0-9]+[.](?:mp4|mov)|motion-input--?[0-9]+[.]tmp)");

    private LocketMotionPhoto() {}

    static final class Segment {
        final long offset;
        final long length;
        final String mime;

        Segment(long offset, long length, String mime) {
            this.offset = offset;
            this.length = length;
            this.mime = mime;
        }
    }

    private static final class Item {
        final String semantic;
        final String mime;
        final long length;
        final long padding;

        Item(XmlPullParser parser) throws IOException {
            semantic = parser.getAttributeValue(ITEM, "Semantic");
            mime = parser.getAttributeValue(ITEM, "Mime");
            length = number(parser.getAttributeValue(ITEM, "Length"));
            padding = number(parser.getAttributeValue(ITEM, "Padding"));
        }
    }

    private static long number(String value) throws IOException {
        if (value == null) return 0L;
        try {
            long parsed = Long.parseLong(value);
            if (parsed >= 0 && parsed <= MAX_FILE) return parsed;
        } catch (NumberFormatException invalid) {
            // Reject invalid metadata, including signed overflow.
        }
        throw new IOException("Invalid Motion Photo length");
    }

    static Segment parse(RandomAccessFile input, byte[] xmp, boolean jpeg) throws IOException {
        if (xmp == null || xmp.length == 0 || xmp.length > MAX_XML) throw new IOException("Motion Photo XMP missing");
        String evidence = new String(xmp, StandardCharsets.UTF_8).replaceFirst("\\x00+$", "");
        if (evidence.contains("<!DOCTYPE") || evidence.contains("<!ENTITY")) throw new IOException("Unsafe XMP declaration");
        String motion = null;
        String legacy = null;
        long legacyOffset = 0;
        List<Item> items = new ArrayList<>();
        int directory = 0;
        try {
            XmlPullParser parser = Xml.newPullParser();
            parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, true);
            parser.setFeature(XmlPullParser.FEATURE_PROCESS_DOCDECL, false);
            parser.setInput(new StringReader(evidence));
            for (int event = parser.next(); event != XmlPullParser.END_DOCUMENT; event = parser.next()) {
                if (event == XmlPullParser.END_TAG && parser.getDepth() == directory) directory = 0;
                if (event != XmlPullParser.START_TAG) continue;
                String value = parser.getAttributeValue(CAMERA, "MotionPhoto");
                if (value != null) motion = value;
                value = parser.getAttributeValue(CAMERA, "MicroVideo");
                if (value != null) legacy = value;
                value = parser.getAttributeValue(CAMERA, "MicroVideoOffset");
                if (value != null) legacyOffset = number(value);
                if (CONTAINER.equals(parser.getNamespace()) && "Directory".equals(parser.getName())) {
                    if (directory != 0 || !items.isEmpty()) throw new IOException("Duplicate Motion Photo directory");
                    directory = parser.getDepth();
                }
                if (directory > 0 && CONTAINER.equals(parser.getNamespace()) && "Item".equals(parser.getName())) {
                    if (items.size() >= 24) throw new IOException("Too many Motion Photo items");
                    items.add(new Item(parser));
                }
            }
        } catch (XmlPullParserException | RuntimeException invalid) {
            throw new IOException("Invalid Motion Photo XMP", invalid);
        }
        long length = input.length();
        if (motion == null && jpeg && "1".equals(legacy) && legacyOffset > 0) {
            long offset = length - legacyOffset;
            requireJpegEnd(input, offset);
            Segment clip = new Segment(offset, legacyOffset, "video/mp4");
            validateBoxes(input, clip);
            return clip;
        }
        if (!"1".equals(motion) || items.size() < 2) throw new IOException("No Motion Photo video");
        Item primary = items.get(0);
        if (!"Primary".equals(primary.semantic) || primary.length != 0
                || (jpeg ? !"image/jpeg".equals(primary.mime)
                : !"image/heic".equals(primary.mime) && !"image/avif".equals(primary.mime))) {
            throw new IOException("Invalid Motion Photo primary item");
        }
        long cursor = length;
        int clipItem = -1;
        if (cursor > MAX_FILE) throw new IOException("Motion Photo too large");
        Segment clip = null;
        for (int i = items.size() - 1; i >= 1; --i) {
            Item item = items.get(i);
            cursor -= item.length;
            if (cursor < 0 || item.padding != 0) throw new IOException("Invalid Motion Photo item range");
            if (!"MotionPhoto".equals(item.semantic)) continue;
            if (clip != null || item.length == 0
                    || (!"video/mp4".equals(item.mime) && !"video/quicktime".equals(item.mime))) {
                throw new IOException("Invalid Motion Photo video item");
            }
            clip = new Segment(cursor, item.length, item.mime);
            clipItem = i;
        }
        if (clip == null || cursor < primary.padding + 2) throw new IOException("Motion Photo payload missing");
        if (clip.offset + clip.length != length) throw new IOException("Video item must end the Motion Photo");
        if (jpeg) {
            Item previous = items.get(clipItem - 1);
            if ("GainMap".equals(previous.semantic) && "image/jpeg".equals(previous.mime)) {
                // Some Ultra HDR writers record the gain map extent before inserting metadata.
                // Its real end marker and the video extent still establish the clip boundary.
                requireJpegEnd(input, clip.offset);
            } else {
                requireJpegEnd(input, cursor - primary.padding);
            }
        } else {
            if ((primary.padding != 8 && primary.padding != 16) || clip.offset != cursor) {
                throw new IOException("Invalid HEIF Motion Photo payload placement");
            }
            long header = clip.offset - primary.padding;
            long boxSize = findFinalVideoBox(input, header, primary.padding);
            if (boxSize != length - header) throw new IOException("Invalid mpvd extent");
        }
        validateBoxes(input, clip);
        return clip;
    }

    private static void requireJpegEnd(RandomAccessFile input, long end) throws IOException {
        if (end < 4 || end > input.length()) throw new IOException("Missing primary JPEG");
        input.seek(end - 2);
        if (input.readUnsignedShort() != 0xffd9) throw new IOException("Missing JPEG end marker");
    }

    private static long findFinalVideoBox(RandomAccessFile input, long expected, long headerWidth) throws IOException {
        long pos = 0;
        for (int count = 0; count < 4096 && pos <= expected; ++count) {
            input.seek(pos);
            long size = input.readInt() & 0xffffffffL;
            int type = input.readInt();
            long advance = size == 1 ? input.readLong() : size;
            if (pos == expected && type == 0x6d707664 && headerWidth == (size == 1 ? 16 : 8)
                    && advance >= headerWidth) return advance;
            if (advance < (size == 1 ? 16 : 8) || advance > expected - pos) break;
            pos += advance;
        }
        throw new IOException("Missing final mpvd box");
    }

    private static void validateBoxes(RandomAccessFile input, Segment clip) throws IOException {
        long end = clip.offset + clip.length;
        if (clip.offset < 0 || end > input.length()) throw new IOException("Video range outside file");
        boolean movie = false, data = false;
        long pos = clip.offset;
        int boxes = 0;
        while (pos < end) {
            if (end - pos < 8 || ++boxes > 4096) throw new IOException("Invalid video box sequence");
            input.seek(pos);
            long size = input.readInt() & 0xffffffffL;
            int type = input.readInt();
            long advance = size == 1 ? input.readLong() : size == 0 ? end - pos : size;
            if (advance < (size == 1 ? 16 : 8) || advance > end - pos) throw new IOException("Video box exceeds range");
            if (type == 0x6d6f6f76) movie = true;
            if (type == 0x6d646174) data = true;
            pos += advance;
        }
        if (!movie || !data) throw new IOException("Video boxes missing");
    }

    static byte[] readJpegXmp(RandomAccessFile input) throws IOException {
        input.seek(2);
        while (input.getFilePointer() < input.length()) {
            if (input.readUnsignedByte() != 0xff) throw new IOException("Invalid JPEG marker");
            int marker;
            do { marker = input.readUnsignedByte(); } while (marker == 0xff);
            if (marker == 0xda || marker == 0xd9) return null;
            int size = input.readUnsignedShort() - 2;
            long next = input.getFilePointer() + size;
            if (size < 0 || next > input.length()) throw new IOException("Invalid JPEG segment");
            if (marker == 0xe1 && size > JPEG_XMP.length) {
                byte[] namespace = new byte[JPEG_XMP.length];
                input.readFully(namespace);
                if (java.util.Arrays.equals(namespace, JPEG_XMP)) {
                    byte[] xmp = new byte[size - JPEG_XMP.length];
                    input.readFully(xmp);
                    return xmp;
                }
            }
            input.seek(next);
        }
        return null;
    }

    static File prepare(Context context, Uri source) throws IOException {
        File cache = context.getCacheDir();
        clearExpiredStages(cache);
        File photo = File.createTempFile(INPUT_PREFIX, ".tmp", cache);
        File result = null;
        boolean prepared = false;
        try {
            try (InputStream in = context.getContentResolver().openInputStream(source);
                    OutputStream out = new FileOutputStream(photo)) {
                copy(in, out, MAX_FILE, false);
            }
            try (RandomAccessFile input = new RandomAccessFile(photo, "r")) {
                boolean jpeg = input.readUnsignedShort() == 0xffd8;
                byte[] xmp = jpeg ? readJpegXmp(input) : LocketHeifMetadata.readXmp(input, MAX_XML);
                if (xmp == null) xmp = new android.media.ExifInterface(photo.getPath()).getAttributeBytes("Xmp");
                Segment clip = parse(input, xmp, jpeg);
                result = File.createTempFile(CLIP_PREFIX, "video/quicktime".equals(clip.mime) ? ".mov" : ".mp4", cache);
                try (FileInputStream in = new FileInputStream(photo); OutputStream out = new FileOutputStream(result)) {
                    in.getChannel().position(clip.offset);
                    copy(in, out, clip.length, true);
                }
            }
            validateTrack(result);
            prepared = true;
            return result;
        } finally {
            photo.delete();
            if (!prepared && result != null) result.delete();
        }
    }

    private static void validateTrack(File clip) throws IOException {
        MediaExtractor extractor = new MediaExtractor();
        try {
            extractor.setDataSource(clip.getPath());
            for (int i = 0; i < extractor.getTrackCount(); i++) {
                String mime = extractor.getTrackFormat(i).getString(MediaFormat.KEY_MIME);
                if (mime == null || !mime.startsWith("video/")) continue;
                extractor.selectTrack(i);
                if (extractor.getSampleTime() >= 0) return;
                extractor.unselectTrack(i);
            }
            throw new IOException("Motion Photo clip contains no video samples");
        } finally {
            extractor.release();
        }
    }

    static void clearExpiredStages(File cache) {
        File[] stages = cache.listFiles((directory, name) -> TEMP_NAME.matcher(name).matches());
        if (stages == null) return;
        long cutoff = System.currentTimeMillis() - java.util.concurrent.TimeUnit.DAYS.toMillis(1);
        for (File stage : stages) {
            long modified = stage.lastModified();
            if (modified > 0 && modified < cutoff && stage.isFile()) stage.delete();
        }
    }

    static File restore(Context context, String filename) {
        if (filename == null || !filename.matches("lk-(?:motion|trim|reel)-clip--?[0-9]+[.](mov|mp4)")) return null;
        File file = new File(context.getCacheDir(), filename);
        return file.isFile() && file.length() > 0 && file.length() <= MAX_FILE ? file : null;
    }

    static boolean isExportTarget(Uri photo, Uri target) {
        if (photo == null || target == null || !"content".equals(target.getScheme()) || photo.equals(target)) return false;
        if (!java.util.Objects.equals(photo.getAuthority(), target.getAuthority())) return true;
        try {
            return !android.provider.DocumentsContract.getDocumentId(photo)
                    .equals(android.provider.DocumentsContract.getDocumentId(target));
        } catch (IllegalArgumentException notDocumentUris) {
            return true;
        }
    }

    static void export(Context context, File source, Uri photo, Uri target) throws IOException {
        if (!isExportTarget(photo, target)) throw new IOException("Choose a separate video destination");
        if (Thread.currentThread().isInterrupted()) throw new InterruptedIOException();
        try (FileInputStream in = new FileInputStream(source)) {
            long length = in.getChannel().size();
            if (length <= 0 || length > MAX_FILE) throw new IOException("Staged video is unavailable");
            if (Thread.currentThread().isInterrupted()) throw new InterruptedIOException();
            try (OutputStream out = context.getContentResolver().openOutputStream(target, "wt")) {
                copy(in, out, length, true);
            }
        }
    }

    private static void copy(InputStream in, OutputStream out, long limit, boolean exact) throws IOException {
        if (in == null || out == null) throw new IOException("File is unavailable");
        byte[] buffer = new byte[32 * 1024];
        long remaining = limit;
        while (remaining > 0) {
            if (Thread.currentThread().isInterrupted()) throw new InterruptedIOException();
            int count = in.read(buffer, 0, (int) Math.min(buffer.length, remaining));
            if (count < 0) {
                if (exact) throw new EOFException("Truncated Motion Photo video");
                return;
            }
            if (count == 0) throw new IOException("Input stopped making progress");
            out.write(buffer, 0, count);
            remaining -= count;
        }
        if (!exact && in.read() != -1) throw new IOException("Motion Photo too large");
    }
}
