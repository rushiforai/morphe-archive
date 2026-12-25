/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.locket;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {32, 33, 35})
public class LocketMotionPhotoTest {
    private static final byte[] JPEG = {(byte) 0xff, (byte) 0xd8, (byte) 0xff, (byte) 0xd9};
    private static final String OPEN = "<rdf:Description xmlns:rdf='http://www.w3.org/1999/02/22-rdf-syntax-ns#'"
            + " xmlns:c='http://ns.google.com/photos/1.0/camera/'"
            + " xmlns:g='http://ns.google.com/photos/1.0/container/'"
            + " xmlns:i='http://ns.google.com/photos/1.0/container/item/' ";

    private static byte[] box(String type, byte[] data) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        DataOutputStream writer = new DataOutputStream(out);
        writer.writeInt(8 + data.length);
        writer.write(type.getBytes(StandardCharsets.US_ASCII));
        writer.write(data);
        return out.toByteArray();
    }

    private static byte[] join(byte[]... chunks) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        for (byte[] chunk : chunks) out.write(chunk);
        return out.toByteArray();
    }

    private static byte[] boxes() throws IOException {
        return join(box("ftyp", new byte[8]), box("moov", new byte[0]), box("mdat", new byte[]{1, 2}));
    }

    private static String item(String semantic, String mime, int length, int padding) {
        return "<rdf:li><g:Item i:Semantic='" + semantic + "' i:Mime='" + mime + "' i:Length='"
                + length + "' i:Padding='" + padding + "'/></rdf:li>";
    }

    private static String xmp(String flag, String directory) {
        return OPEN + "c:MotionPhoto='" + flag + "'><g:Directory><rdf:Seq>" + directory
                + "</rdf:Seq></g:Directory></rdf:Description>";
    }

    private static LocketMotionPhoto.Segment parse(byte[] fileBytes, String xmp, boolean jpeg) throws IOException {
        File f = Files.createTempFile("motion-photo-test-", ".bin").toFile();
        try {
            Files.write(f.toPath(), fileBytes);
            try (RandomAccessFile input = new RandomAccessFile(f, "r")) {
                return LocketMotionPhoto.parse(input, xmp.getBytes(StandardCharsets.UTF_8), jpeg);
            }
        } finally {
            Files.deleteIfExists(f.toPath());
        }
    }

    @Test public void jpegDirectoryPositionsVideoAfterGainMapAndPadding() throws Exception {
        byte[] clip = boxes();
        byte[] gain = JPEG;
        String metadata = xmp("1", item("Primary", "image/jpeg", 0, 2) + item("GainMap", "image/jpeg", gain.length - 1, 0)
                + item("MotionPhoto", "video/mp4", clip.length, 0));
        LocketMotionPhoto.Segment segment = parse(join(JPEG, new byte[2], gain, clip), metadata, true);
        assertEquals(4 + 2 + gain.length, segment.offset);
        assertEquals(clip.length, segment.length);
        assertEquals("video/mp4", segment.mime);
    }

    @Test public void heicAndAvifUseLastMpvdPayload() throws Exception {
        byte[] clip = boxes();
        byte[] ftyp = box("ftyp", new byte[8]);
        byte[] file = join(ftyp, box("mpvd", clip));
        for (String primary : new String[]{"image/heic", "image/avif"}) {
            String metadata = xmp("1", item("Primary", primary, 0, 8) + item("MotionPhoto", "video/mp4", clip.length, 0));
            LocketMotionPhoto.Segment segment = parse(file, metadata, false);
            assertEquals(ftyp.length + 8, segment.offset);
            assertEquals(clip.length, segment.length);
            assertThrows(IOException.class, () -> parse(join(ftyp, box("free", clip)), metadata, false));
            assertThrows(IOException.class, () -> parse(join(file, box("free", new byte[0])), metadata, false));
        }
    }

    // Model a HEIF MIME item in idat. The preceding unselected item has its own extent.
    private static byte[] heifXmp(byte[] xmp, int extentBytes, boolean truncatedEntry) throws IOException {
        ByteArrayOutputStream info = new ByteArrayOutputStream();
        DataOutputStream entry = new DataOutputStream(info);
        entry.writeInt(0x02000000);
        entry.writeShort(2);
        entry.writeShort(0);
        entry.writeBytes("mime");
        entry.writeBytes("XMP\0application/rdf+xml\0\0");
        byte[] iinf = box("iinf", join(new byte[]{0, 0, 0, 0, 0, 1}, box("infe", info.toByteArray())));

        ByteArrayOutputStream positions = new ByteArrayOutputStream();
        DataOutputStream loc = new DataOutputStream(positions);
        loc.writeInt(0x01000000);
        loc.writeShort(0x4400);
        loc.writeShort(2);
        for (int id = 1; id <= 2; id++) {
            loc.writeShort(id);
            loc.writeShort(1);
            loc.writeShort(0);
            loc.writeShort(id == 1 && truncatedEntry ? 100 : 1);
            loc.writeInt(0);
            loc.writeInt(extentBytes);
        }
        return box("meta", join(new byte[4], iinf, box("iloc", positions.toByteArray()), box("idat", xmp)));
    }

    private static byte[] readHeifXmp(byte[] content, int max) throws IOException {
        File fixture = Files.createTempFile("motion-heif-test-", ".bin").toFile();
        try {
            Files.write(fixture.toPath(), content);
            try (RandomAccessFile input = new RandomAccessFile(fixture, "r")) {
                return LocketHeifMetadata.readXmp(input, max);
            }
        } finally {
            Files.deleteIfExists(fixture.toPath());
        }
    }

    @Test public void heifReadsOnlyTheBoundedMimeExtent() throws Exception {
        byte[] xml = "<xmp/>".getBytes(StandardCharsets.UTF_8);
        assertArrayEquals(xml, readHeifXmp(heifXmp(xml, xml.length, false), xml.length));
        assertThrows(IOException.class, () -> readHeifXmp(heifXmp(xml, xml.length, false), xml.length - 1));
        assertThrows(IOException.class, () -> readHeifXmp(heifXmp(xml, xml.length + 1, false), 256));
        assertThrows(IOException.class, () -> readHeifXmp(heifXmp(xml, xml.length, true), 256));
    }

    @Test public void heifExtendedBoxCannotDeclareZeroSize() throws Exception {
        byte[] malformed = {0, 0, 0, 1, 'm', 'e', 't', 'a', 0, 0, 0, 0, 0, 0, 0, 0};
        assertThrows(IOException.class, () -> readHeifXmp(join(malformed, new byte[32]), 256));
    }

    @Test public void legacyOffsetRequiresFlagAndARealJpegEnd() throws Exception {
        byte[] clip = boxes();
        String explicitLegacy = OPEN + "c:MicroVideo='1' c:MicroVideoOffset='" + clip.length + "'/>";
        assertEquals(4, parse(join(JPEG, clip), explicitLegacy, true).offset);
        assertThrows(IOException.class, () -> parse(join(new byte[4], clip), explicitLegacy, true));
        assertThrows(IOException.class, () -> parse(join(JPEG, clip), explicitLegacy.replace("MicroVideo='1'", "MicroVideo='0'"), true));
    }

    @Test public void malformedMetadataCannotSelectAClip() throws Exception {
        byte[] clip = boxes();
        byte[] file = join(JPEG, clip);
        String items = item("Primary", "image/jpeg", 0, 0) + item("MotionPhoto", "video/quicktime", clip.length, 0);
        assertEquals("video/quicktime", parse(file, xmp("1", items), true).mime);
        assertThrows(IOException.class, () -> parse(file, xmp("0", items), true));
        assertThrows(IOException.class, () -> parse(file, xmp("1", items.replace("Length='" + clip.length, "Length='9999999999999")), true));
        assertThrows(IOException.class, () -> parse(file, "<!DOCTYPE rdf:Description [<!ENTITY x 'x'>]>" + xmp("1", items), true));
        assertThrows(IOException.class, () -> parse(java.util.Arrays.copyOf(file, file.length - 1), xmp("1", items), true));
        byte[] fake = new byte[clip.length];
        assertThrows(IOException.class, () -> parse(join(JPEG, fake), xmp("1", items), true));
    }
    @Test public void exportWritesOnlyToChosenDestinationAndPreservesStagedBytes() throws Exception {
        android.content.Context context = org.robolectric.RuntimeEnvironment.getApplication();
        android.net.Uri photo = android.provider.DocumentsContract.buildDocumentUri("test.photos", "photo-1");
        android.net.Uri alias = android.provider.DocumentsContract.buildDocumentUriUsingTree(
                android.provider.DocumentsContract.buildTreeDocumentUri("test.photos", "folder-1"), "photo-1");
        android.net.Uri target = android.provider.DocumentsContract.buildDocumentUri("test.photos", "clip-1");
        org.robolectric.shadows.ShadowContentResolver resolver = org.robolectric.Shadows.shadowOf(context.getContentResolver());
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        resolver.registerOutputStream(target, output);
        resolver.registerOutputStreamSupplier(alias, () -> { throw new AssertionError("Photo was opened for writing"); });
        File clip = Files.createTempFile("motion-export-test-", ".mp4").toFile();
        byte[] bytes = boxes();
        try {
            Files.write(clip.toPath(), bytes);
            assertThrows(IOException.class, () -> LocketMotionPhoto.export(context, clip, photo, alias));
            assertThrows(IOException.class, () -> LocketMotionPhoto.export(context, clip, photo, photo));
            LocketMotionPhoto.export(context, clip, photo, target);
            assertArrayEquals(bytes, output.toByteArray());
            assertArrayEquals(bytes, Files.readAllBytes(clip.toPath()));
        } finally {
            Files.deleteIfExists(clip.toPath());
        }
    }

    @Test public void emptyOrInterruptedExportDoesNotOpenDestination() throws Exception {
        android.content.Context context = org.robolectric.RuntimeEnvironment.getApplication();
        android.net.Uri photo = android.net.Uri.parse("content://test.photos/document/photo-1");
        android.net.Uri target = android.net.Uri.parse("content://test.photos/document/clip-1");
        org.robolectric.Shadows.shadowOf(context.getContentResolver()).registerOutputStreamSupplier(target,
                () -> { throw new AssertionError("Destination was opened prematurely"); });
        File clip = Files.createTempFile("motion-empty-test-", ".mp4").toFile();
        try {
            assertThrows(IOException.class, () -> LocketMotionPhoto.export(context, clip, photo, target));
            Files.write(clip.toPath(), boxes());
            Thread.currentThread().interrupt();
            try {
                assertThrows(java.io.InterruptedIOException.class,
                        () -> LocketMotionPhoto.export(context, clip, photo, target));
            } finally {
                Thread.interrupted();
            }
        } finally {
            Files.deleteIfExists(clip.toPath());
        }
    }

}
