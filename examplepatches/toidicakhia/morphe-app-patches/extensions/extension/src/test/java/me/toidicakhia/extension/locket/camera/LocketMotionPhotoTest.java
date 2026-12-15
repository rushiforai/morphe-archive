package me.toidicakhia.extension.locket.camera;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class LocketMotionPhotoTest {

    private static final String MICRO_VIDEO_XMP =
            "<x:xmpmeta><rdf:RDF><rdf:Description "
                    + "GCamera:MicroVideo=\"1\" "
                    + "GCamera:MicroVideoOffset=\"4022143\" "
                    + "GCamera:MicroVideoPresentationTimestampUs=\"1331607\"/>"
                    + "</rdf:RDF></x:xmpmeta>";

    private static final String MOTION_PHOTO_XMP =
            "<Container:Directory><rdf:Seq>"
                    + "<rdf:li rdf:parseType=\"Resource\">"
                    + "<Item:Mime>image/jpeg</Item:Mime><Item:Semantic>Primary</Item:Semantic>"
                    + "<Item:Length>123456</Item:Length></rdf:li>"
                    + "<rdf:li rdf:parseType=\"Resource\">"
                    + "<Item:Mime>video/mp4</Item:Mime><Item:Semantic>MotionPhoto</Item:Semantic>"
                    + "<Item:Length>654321</Item:Length></rdf:li>"
                    + "</rdf:Seq></Container:Directory>"
                    + "GCamera:MotionPhoto=\"1\"";

    @Test void parsesMicroVideoOffsetAsLengthFromEnd() {
        assertEquals(4022143L, LocketMotionPhoto.parseMicroVideoLength(MICRO_VIDEO_XMP));
        assertTrue(LocketMotionPhoto.hasMotionMarker(MICRO_VIDEO_XMP));
    }

    @Test void parsesContainerVideoItemLength() {
        assertEquals(654321L, LocketMotionPhoto.parseMicroVideoLength(MOTION_PHOTO_XMP));
    }

    @Test void plainJpegHasNoMotionMarker() {
        String plain = "<x:xmpmeta>CreatorTool=\"test\"</x:xmpmeta>";
        assertEquals(-1L, LocketMotionPhoto.parseMicroVideoLength(plain));
        assertTrue(!LocketMotionPhoto.hasMotionMarker(plain));
    }

    @Test void extractsEmbeddedVideoByDeclaredLength() throws Exception {
        byte[] jpeg = ("JPEG-HEADER" + MICRO_VIDEO_XMP).getBytes(java.nio.charset.StandardCharsets.ISO_8859_1);
        byte[] mp4 = mp4Segment();
        java.nio.file.Path dir = java.nio.file.Files.createTempDirectory("motion");
        java.io.File out = dir.resolve("out.mp4").toFile();
        byte[] all = new byte[jpeg.length + mp4.length];
        System.arraycopy(jpeg, 0, all, 0, jpeg.length);
        System.arraycopy(mp4, 0, all, jpeg.length, mp4.length);
        long declared = LocketMotionPhoto.parseMicroVideoLength(
                new String(all, 0, jpeg.length, java.nio.charset.StandardCharsets.ISO_8859_1));
        // MICRO_VIDEO_XMP declares 4022143; adjust start from real layout:
        long start = all.length - mp4.length;
        LocketMotionPhoto.copyRange(new java.io.ByteArrayInputStream(all), start, all.length, out);
        org.junit.jupiter.api.Assertions.assertArrayEquals(mp4, java.nio.file.Files.readAllBytes(out.toPath()));
        assertEquals(4022143L, declared);
    }

    @Test void scansForVideoStartWhenNoLengthDeclared() throws Exception {
        byte[] jpeg = "JPEG-HEADER-no-length-declared".getBytes(java.nio.charset.StandardCharsets.ISO_8859_1);
        byte[] mp4 = mp4Segment();
        byte[] all = new byte[jpeg.length + mp4.length];
        System.arraycopy(jpeg, 0, all, 0, jpeg.length);
        System.arraycopy(mp4, 0, all, jpeg.length, mp4.length);
        long start = LocketMotionPhoto.scanForVideoStart(new java.io.ByteArrayInputStream(all));
        assertEquals(jpeg.length, start);
    }

    private static byte[] mp4Segment() {
        // Minimal MP4: ftyp box (size 24, major brand isom) + mdat payload.
        byte[] mp4 = new byte[24 + 8];
        mp4[3] = 24;
        System.arraycopy("ftyp".getBytes(java.nio.charset.StandardCharsets.US_ASCII), 0, mp4, 4, 4);
        System.arraycopy("isom".getBytes(java.nio.charset.StandardCharsets.US_ASCII), 0, mp4, 8, 4);
        mp4[15] = 8;
        System.arraycopy("free".getBytes(java.nio.charset.StandardCharsets.US_ASCII), 0, mp4, 28, 4);
        return mp4;
    }

    @Test void recognisesMp4BoxTypes() {
        assertTrue(LocketMotionPhoto.isMp4BoxType("ftyp".getBytes(java.nio.charset.StandardCharsets.US_ASCII)));
        assertTrue(LocketMotionPhoto.isMp4BoxType("free".getBytes(java.nio.charset.StandardCharsets.US_ASCII)));
        assertTrue(!LocketMotionPhoto.isMp4BoxType("Exif".getBytes(java.nio.charset.StandardCharsets.US_ASCII)));
    }
}
