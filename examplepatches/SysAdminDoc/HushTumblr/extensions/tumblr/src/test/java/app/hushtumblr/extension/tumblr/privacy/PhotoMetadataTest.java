/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.privacy;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import android.media.ExifInterface;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.EnumSet;

import app.hushtumblr.extension.shared.SettingsContextRule;
import app.hushtumblr.extension.shared.settings.HushTumblrPause;
import app.hushtumblr.extension.shared.settings.PauseForTests;
import app.hushtumblr.extension.tumblr.settings.PatchFamily;
import app.hushtumblr.extension.tumblr.settings.PatchFamilyForTests;
import app.hushtumblr.extension.tumblr.settings.Settings;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class PhotoMetadataTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private static final String SERIAL = "SN-TEST-0042";
    private static final String MAKER_NOTE = "SECRET-MAKER-NOTE-BYTES!";
    private static final byte[] SCAN = "picture data the strip never reads".getBytes(StandardCharsets.US_ASCII);

    @Before public void installedHook() {
        PatchFamilyForTests.inBuild(EnumSet.of(PatchFamily.STRIP_PHOTO_LOCATION));
        PatchFamilyForTests.capabilities(EnumSet.of(PatchFamily.Capability.PHOTO_UPLOADS));
    }

    @After public void restore() {
        Settings.STRIP_PHOTO_LOCATION.resetToDefault();
        PatchFamilyForTests.inBuild(null);
        PatchFamilyForTests.capabilities(null);
        PauseForTests.resume();
    }

    @Test public void blanksLocationSerialAndMakerNoteButKeepsOrientationAndThePicture() throws IOException {
        byte[] photo = jpeg();
        ExifInterface before = new ExifInterface(new ByteArrayInputStream(photo));
        assertNotNull("the fixture's location isn't readable", before.getAttribute(ExifInterface.TAG_GPS_LATITUDE));
        assertNotNull("the fixture's maker note isn't readable", before.getAttribute(ExifInterface.TAG_MAKER_NOTE));
        assertTrue(contains(photo, SERIAL) && contains(photo, MAKER_NOTE));

        byte[] stripped = PhotoMetadata.strip(photo);

        assertEquals("the photo changed length", photo.length, stripped.length);
        assertFalse("the serial number is still in the bytes", contains(stripped, SERIAL));
        assertFalse("the maker note is still in the bytes", contains(stripped, MAKER_NOTE));
        ExifInterface after = new ExifInterface(new ByteArrayInputStream(stripped));
        assertNull(after.getAttribute(ExifInterface.TAG_GPS_LATITUDE));
        assertNull(after.getAttribute(ExifInterface.TAG_GPS_LONGITUDE));
        assertNull(after.getAttribute(ExifInterface.TAG_MAKER_NOTE));
        assertEquals(ExifInterface.ORIENTATION_ROTATE_90,
                after.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_UNDEFINED));
        assertEquals("TestCam Co", after.getAttribute(ExifInterface.TAG_MAKE));
        assertEquals("2026:12:25 10:00:00", after.getAttribute(ExifInterface.TAG_DATETIME_ORIGINAL));
        assertArrayEquals("the picture itself changed", Arrays.copyOfRange(photo, photo.length - SCAN.length - 2, photo.length),
                Arrays.copyOfRange(stripped, stripped.length - SCAN.length - 2, stripped.length));
        assertArrayEquals("the caller's photo was written to", jpeg(), photo);

        byte[] png = {(byte) 0x89, 'P', 'N', 'G', 13, 10, 26, 10, 0, 0, 0, 0};
        assertSame("a PNG isn't a JPEG to strip", png, PhotoMetadata.strip(png));
    }

    @Test public void startsOffAndFollowsTheSwitchPauseAndAMissingHook() {
        assertFalse(Settings.STRIP_PHOTO_LOCATION.defaultValue);
        assertFalse(Settings.STRIP_PHOTO_LOCATION.rebootApp);
        assertFalse(PhotoMetadata.on());
        Settings.STRIP_PHOTO_LOCATION.save(true);
        assertTrue(PhotoMetadata.on());
        PauseForTests.pause(HushTumblrPause.Reason.SWITCH);
        assertFalse(PhotoMetadata.on());
        PauseForTests.resume();
        SettingsContextRule.withoutContext(() -> assertFalse(PhotoMetadata.on()));
        PatchFamilyForTests.capabilities(EnumSet.noneOf(PatchFamily.Capability.class));
        assertFalse(PhotoMetadata.on());
    }

    private static boolean contains(byte[] haystack, String needle) {
        return new String(haystack, StandardCharsets.ISO_8859_1).contains(needle);
    }

    /**
     * A JPEG whose EXIF block, big-endian, has IFD0 (make, model, orientation 6 and pointers to the
     * EXIF and GPS directories), an EXIF directory with the time taken, a maker note and the body's
     * serial number, and a GPS directory with a latitude and longitude, then a scan the strip skips.
     */
    private static byte[] jpeg() {
        ByteBuffer tiff = ByteBuffer.allocate(296);
        tiff.put(new byte[]{'M', 'M', 0, 42}).putInt(8);
        // IFD0 at 8: five entries, data from 74.
        tiff.putShort((short) 5);
        entry(tiff, 0x010F, 2, 11, 74);
        entry(tiff, 0x0110, 2, 8, 85);
        tiff.putShort((short) 0x0112).putShort((short) 3).putInt(1).putShort((short) 6).putShort((short) 0);
        entry(tiff, 0x8769, 4, 1, 94);
        entry(tiff, 0x8825, 4, 1, 194);
        tiff.putInt(0);
        tiff.put("TestCam Co\0".getBytes(StandardCharsets.US_ASCII)).put("Probe 9\0".getBytes(StandardCharsets.US_ASCII));
        tiff.put((byte) 0);
        // The EXIF directory at 94: three entries, data from 136.
        tiff.putShort((short) 3);
        entry(tiff, 0x9003, 2, 20, 136);
        entry(tiff, 0x927C, 7, MAKER_NOTE.length(), 156);
        entry(tiff, 0xA431, 2, SERIAL.length() + 1, 180);
        tiff.putInt(0);
        tiff.put("2026:12:25 10:00:00\0".getBytes(StandardCharsets.US_ASCII));
        tiff.put(MAKER_NOTE.getBytes(StandardCharsets.US_ASCII));
        tiff.put((SERIAL + "\0").getBytes(StandardCharsets.US_ASCII)).put((byte) 0);
        // The GPS directory at 194: four entries, data from 248.
        tiff.putShort((short) 4);
        tiff.putShort((short) 1).putShort((short) 2).putInt(2).put(new byte[]{'N', 0, 0, 0});
        entry(tiff, 2, 5, 3, 248);
        tiff.putShort((short) 3).putShort((short) 2).putInt(2).put(new byte[]{'E', 0, 0, 0});
        entry(tiff, 4, 5, 3, 272);
        tiff.putInt(0);
        for (int value : new int[]{48, 51, 30, 2, 17, 40}) tiff.putInt(value).putInt(1);
        assertEquals(296, tiff.position());

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        out.write(0xFF);
        out.write(0xD8);
        int length = 2 + 6 + tiff.capacity();
        out.write(0xFF);
        out.write(0xE1);
        out.write(length >> 8);
        out.write(length);
        out.write(new byte[]{'E', 'x', 'i', 'f', 0, 0}, 0, 6);
        out.write(tiff.array(), 0, tiff.capacity());
        out.write(new byte[]{(byte) 0xFF, (byte) 0xDA, 0, 2}, 0, 4);
        out.write(SCAN, 0, SCAN.length);
        out.write(0xFF);
        out.write(0xD9);
        return out.toByteArray();
    }

    private static void entry(ByteBuffer tiff, int tag, int type, int count, int offset) {
        tiff.putShort((short) tag).putShort((short) type).putInt(count).putInt(offset);
    }
}
