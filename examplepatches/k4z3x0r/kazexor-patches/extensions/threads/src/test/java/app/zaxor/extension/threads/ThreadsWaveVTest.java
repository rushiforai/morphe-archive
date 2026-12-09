/*
 * Copyright 2026 KazeXor Patches contributors (Threads X0R)
 * Licensed under GPL-3.0.
 */
package app.zaxor.extension.threads;

import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import app.zaxor.extension.threads.media.ThreadsMediaCreation;
import app.zaxor.extension.threads.settings.Settings;
import app.zaxor.extension.threads.settings.SettingsBackup;
import app.zaxor.extension.threads.shared.L10nTranslations;
import app.zaxor.extension.threads.system.ThreadsWaveVController;

import static org.junit.Assert.*;

public final class ThreadsWaveVTest {

    @BeforeClass
    public static void ensureContext() {
        ThreadsX0rUnitTest.initFakeContext();
    }

    @Before
    public void resetState() {
        ThreadsWaveVController.resetForTests();
        Settings.THREADS_ANTI_DOOMSCROLL_TIMER.save(false);
        Settings.THREADS_OFFLINE_POST_VAULT.save(false);
        Settings.THREADS_HIGH_CONTRAST_TIMESTAMPS.save(false);
        Settings.THREADS_METERED_MEDIA_GUARD.save(false);
        Settings.THREADS_PRE_UPLOAD_EXIF_STRIP.save(false);
        Settings.STRIP_UPLOAD_EXIF_GPS.save(false);
    }

    @Test
    public void antiDoomscrollTimer_respectsOnOffBudgetAndCooldown() {
        // OFF never triggers
        assertFalse(ThreadsWaveVController.isSessionBreakDue(30 * 60_000L, 20, 2_000_000L, 0L));

        // ON triggers once budget reached, respects cooldown
        Settings.THREADS_ANTI_DOOMSCROLL_TIMER.save(true);
        assertFalse(ThreadsWaveVController.isSessionBreakDue(19 * 60_000L, 20, 2_000_000L, 0L));
        assertTrue(ThreadsWaveVController.isSessionBreakDue(20 * 60_000L, 20, 2_000_000L, 0L));
        assertFalse(ThreadsWaveVController.isSessionBreakDue(25 * 60_000L, 20, 2_100_000L, 2_000_000L));
        assertTrue(ThreadsWaveVController.isSessionBreakDue(31 * 60_000L, 20, 2_700_000L, 2_000_000L));
    }

    @Test
    public void offlinePostVault_savesExportsAndBlocksWhenOff() throws Exception {
        // OFF ignores writes and exports empty
        List<ThreadsWaveVController.PostBookmark> offList = ThreadsWaveVController.addBookmark(
                Collections.emptyList(), "@kaze", "Draft note", "https://www.threads.com/@kaze/post/1", 1000L);
        assertTrue(offList.isEmpty());
        assertEquals("", ThreadsWaveVController.exportBookmarksJson(offList));

        // ON sanitizes BiDi/control chars, exports UTF-8 JSON, round-trips cleanly
        Settings.THREADS_OFFLINE_POST_VAULT.save(true);
        List<ThreadsWaveVController.PostBookmark> onList = ThreadsWaveVController.addBookmark(
                Collections.emptyList(), "@kaze\u202E", "Clean post\u0007 excerpt", "https://www.threads.com/@kaze/post/1", 1000L);
        assertEquals(1, onList.size());
        assertEquals("@kaze", onList.get(0).author);
        assertEquals("Clean post excerpt", onList.get(0).text);
        String json = ThreadsWaveVController.exportBookmarksJson(onList);
        assertTrue(json.contains("zaxor-threads-bookmarks-v1"));
        List<ThreadsWaveVController.PostBookmark> reparsed = ThreadsWaveVController.parseBookmarksJson(json);
        assertEquals(1, reparsed.size());
        assertEquals("Clean post excerpt", reparsed.get(0).text);

        // Vault JSON payload excluded from SettingsBackup
        String backup = SettingsBackup.create();
        assertFalse(backup.contains(ThreadsWaveVController.KEY_POST_VAULT_JSON));
    }

    @Test
    public void highContrastTimestamps_wcagRatioAndOnOffToggle() {
        assertTrue(ThreadsWaveVController.isTimestampOrReplyMeta("3h"));
        assertTrue(ThreadsWaveVController.isTimestampOrReplyMeta("15m"));
        assertTrue(ThreadsWaveVController.isTimestampOrReplyMeta("12 replies"));
        assertTrue(ThreadsWaveVController.isTimestampOrReplyMeta("5 bình luận"));
        assertFalse(ThreadsWaveVController.isTimestampOrReplyMeta("This is a regular long post sentence."));

        assertTrue(ThreadsWaveVController.computeContrastRatio(
                ThreadsWaveVController.HC_DARK_TEXT_ARGB, ThreadsWaveVController.HC_DARK_BG_REF_ARGB) >= 10.0);
        assertTrue(ThreadsWaveVController.computeContrastRatio(
                ThreadsWaveVController.HC_LIGHT_TEXT_ARGB, ThreadsWaveVController.HC_LIGHT_BG_REF_ARGB) >= 10.0);

        assertEquals(0, ThreadsWaveVController.resolveHighContrastMetaColor(true));
        Settings.THREADS_HIGH_CONTRAST_TIMESTAMPS.save(true);
        assertEquals(ThreadsWaveVController.HC_DARK_TEXT_ARGB, ThreadsWaveVController.resolveHighContrastMetaColor(true));
        assertEquals(ThreadsWaveVController.HC_LIGHT_TEXT_ARGB, ThreadsWaveVController.resolveHighContrastMetaColor(false));
    }

    @Test
    public void meteredMediaGuard_mutesAndSkipsPrefetchOnCellularOnlyWhenOn() {
        assertFalse(ThreadsWaveVController.shouldSkipMeteredPreload(true));
        assertEquals(1.0f, ThreadsWaveVController.resolveMeteredVideoVolume(1.0f, true), 0.001f);

        Settings.THREADS_METERED_MEDIA_GUARD.save(true);
        assertTrue(ThreadsWaveVController.shouldSkipMeteredPreload(true));
        assertFalse(ThreadsWaveVController.shouldSkipMeteredPreload(false));
        assertEquals(0.0f, ThreadsWaveVController.resolveMeteredVideoVolume(1.0f, true), 0.001f);
        assertEquals(1.0f, ThreadsWaveVController.resolveMeteredVideoVolume(1.0f, false), 0.001f);
    }

    @Test
    public void preUploadExifStrip_stripsWhenOnAndPreservesWhenOff() throws Exception {
        ByteArrayOutputStream jpeg = new ByteArrayOutputStream();
        jpeg.write(new byte[]{(byte) 0xFF, (byte) 0xD8});
        byte[] exif = "Exif\0\0GPS_SECRET_48.85".getBytes(StandardCharsets.US_ASCII);
        jpeg.write(new byte[]{(byte) 0xFF, (byte) 0xE1, 0x00, (byte) (exif.length + 2)});
        jpeg.write(exif);
        jpeg.write(new byte[]{(byte) 0xFF, (byte) 0xDA, 0x00, 0x04, 0x01, 0x02, 0x11, (byte) 0xFF, (byte) 0xD9});
        byte[] raw = jpeg.toByteArray();

        // OFF passes raw JPEG untouched
        assertSame(raw, ThreadsWaveVController.stripJpegIfEnabled(raw));

        // ON strips EXIF/GPS cleanly
        Settings.THREADS_PRE_UPLOAD_EXIF_STRIP.save(true);
        byte[] cleaned = ThreadsWaveVController.stripJpegIfEnabled(raw);
        String cleanedStr = new String(cleaned, StandardCharsets.ISO_8859_1);
        assertFalse(cleanedStr.contains("GPS_SECRET"));

        // Verify Vietnamese translations exist for all 5 Wave V titles
        Map<String, String> vi = L10nTranslations.of("vi");
        assertNotNull(vi.get("Anti-doomscroll session budget & break reminder"));
        assertNotNull(vi.get("Offline private post bookmark vault (JSON)"));
        assertNotNull(vi.get("High-contrast post timestamps & replies (WCAG AA)"));
        assertNotNull(vi.get("Metered cellular auto-mute & video preload guard"));
        assertNotNull(vi.get("Pre-upload photo EXIF & GPS metadata stripper"));
    }

    @Test
    public void exifStripActiveGateActivatesOnEitherStripFlagAndStrictScrubberHandlesEdgeCases() throws Exception {
        // SEC-H3: either STRIP_UPLOAD_EXIF_GPS or THREADS_PRE_UPLOAD_EXIF_STRIP activates ExifInterface guards
        assertFalse(ThreadsMediaCreation.isExifStripActiveForFlags(true, true));
        Settings.THREADS_PRE_UPLOAD_EXIF_STRIP.save(true);
        assertTrue(ThreadsMediaCreation.isExifStripActiveForFlags(false, true));
        assertFalse(ThreadsMediaCreation.isExifStripActiveForFlags(true, false));
        Settings.THREADS_PRE_UPLOAD_EXIF_STRIP.save(false);
        Settings.STRIP_UPLOAD_EXIF_GPS.save(true);
        assertTrue(ThreadsMediaCreation.isExifStripActiveForFlags(true, false));
        assertEquals(32 * 1024 * 1024, ThreadsMediaCreation.MAX_JPEG_BYTES);

        // Build progressive multi-scan JPEG with JFIF embedded thumbnail, Orientation=6 + GPS EXIF,
        // ICC_PROFILE APP2, Adobe APP14, post-SOS COM, second SOS scan, and post-EOI Motion Photo trailer
        ByteArrayOutputStream jpeg = new ByteArrayOutputStream();
        jpeg.write(new byte[]{(byte) 0xFF, (byte) 0xD8}); // SOI
        // APP0 JFIF with 2x1 embedded RGB thumbnail (6 extra bytes -> payload=20, segLen=22)
        byte[] jfifThumb = new byte[]{
                'J', 'F', 'I', 'F', 0, 1, 2, 0, 0, 1, 0, 1,
                2, 1, // Xthumb=2, Ythumb=1
                10, 20, 30, 40, 50, 60 // thumbnail pixels
        };
        writeSeg(jpeg, 0xE0, jfifThumb);
        // APP1 EXIF with Orientation=6 (0x0112) and GPS IFD pointer (0x8825) + secret string
        ByteArrayOutputStream exif = new ByteArrayOutputStream();
        exif.write(new byte[]{'E', 'x', 'i', 'f', 0, 0, 'M', 'M', 0x00, 0x2A, 0, 0, 0, 8, 0, 2});
        exif.write(new byte[]{0x01, 0x12, 0x00, 0x03, 0, 0, 0, 1, 0x00, 0x06, 0x00, 0x00});
        exif.write(new byte[]{(byte) 0x88, 0x25, 0x00, 0x04, 0, 0, 0, 1, 0, 0, 0, 0x30});
        exif.write(new byte[]{0, 0, 0, 0});
        exif.write("GPS_SECRET_COORD".getBytes(StandardCharsets.US_ASCII));
        writeSeg(jpeg, 0xE1, exif.toByteArray());
        // APP2 ICC_PROFILE & APP14 Adobe (both must survive)
        writeSeg(jpeg, 0xE2, "ICC_PROFILE\0\u0001\u0001P3".getBytes(StandardCharsets.ISO_8859_1));
        writeSeg(jpeg, 0xEE, "Adobe\0d\0\0\0\0\0".getBytes(StandardCharsets.ISO_8859_1));
        // Scan 1
        writeSeg(jpeg, 0xDA, new byte[]{0x01, 0x01, 0x00, 0x00, 0x3F, 0x00});
        jpeg.write(new byte[]{0x11, (byte) 0xFF, 0x00, 0x22});
        // Post-SOS COM (must be stripped in progressive loop!)
        writeSeg(jpeg, 0xFE, "POST_SOS_SECRET".getBytes(StandardCharsets.US_ASCII));
        // Scan 2 (progressive continuation, must be preserved!)
        writeSeg(jpeg, 0xDA, new byte[]{0x01, 0x02, 0x00, 0x01, 0x3F, 0x00});
        jpeg.write(new byte[]{0x33, 0x44});
        // EOI + post-EOI Motion Photo trailer
        jpeg.write(new byte[]{(byte) 0xFF, (byte) 0xD9});
        jpeg.write("ftypmp42_TRAILER".getBytes(StandardCharsets.US_ASCII));

        byte[] clean = ThreadsMediaCreation.scrubJpegStrictOrNull(jpeg.toByteArray());
        assertNotNull(clean);
        String ascii = new String(clean, StandardCharsets.ISO_8859_1);
        assertTrue("JFIF header kept", ascii.contains("JFIF"));
        assertTrue("ICC_PROFILE kept", ascii.contains("ICC_PROFILE"));
        assertTrue("Adobe APP14 kept", ascii.contains("Adobe"));
        assertFalse("GPS secret stripped", ascii.contains("GPS_SECRET_COORD"));
        assertFalse("Post-SOS COM stripped", ascii.contains("POST_SOS_SECRET"));
        assertFalse("Post-EOI trailer stripped", ascii.contains("ftypmp42_TRAILER"));
        // Verify JFIF thumbnail stripped to segLen=16 with Xthumb=0, Ythumb=0
        assertEquals(0xFF, clean[2] & 0xFF);
        assertEquals(0xE0, clean[3] & 0xFF);
        assertEquals(16, ((clean[4] & 0xFF) << 8) | (clean[5] & 0xFF));
        assertEquals(0, clean[18] & 0xFF);
        assertEquals(0, clean[19] & 0xFF);
        // Verify minimal Orientation=6 APP1 preserved right after JFIF
        assertEquals(0xFF, clean[20] & 0xFF);
        assertEquals(0xE1, clean[21] & 0xFF);
        assertEquals(34, ((clean[22] & 0xFF) << 8) | (clean[23] & 0xFF));
        assertEquals(6, clean[20 + 29] & 0xFF);
        // Verify progressive second SOS scan survived (count 0xFF 0xDA occurrences == 2)
        int sosCount = 0;
        for (int k = 0; k + 1 < clean.length; k++) {
            if ((clean[k] & 0xFF) == 0xFF && (clean[k + 1] & 0xFF) == 0xDA) sosCount++;
        }
        assertEquals("Both progressive SOS scans must survive", 2, sosCount);

        // Reject illegal 0x00 marker outside scan
        byte[] illegalZero = new byte[]{
                (byte) 0xFF, (byte) 0xD8, (byte) 0xFF, 0x00,
                (byte) 0xFF, (byte) 0xDA, 0x00, 0x04, 0x01, 0x02, 0x11, (byte) 0xFF, (byte) 0xD9
        };
        assertNull(ThreadsMediaCreation.scrubJpegStrictOrNull(illegalZero));

        // Unsigned-long TIFF IFD0 offset overflow (0xFFFFFFFF) must not crash
        ByteArrayOutputStream badTiff = new ByteArrayOutputStream();
        badTiff.write(new byte[]{(byte) 0xFF, (byte) 0xD8});
        writeSeg(badTiff, 0xE1, new byte[]{
                'E', 'x', 'i', 'f', 0, 0, 'M', 'M', 0x00, 0x2A,
                (byte) 0xFF, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF, 0, 0, 0, 0
        });
        writeSeg(badTiff, 0xDA, new byte[]{0x01, 0x02});
        badTiff.write(new byte[]{0x55, (byte) 0xFF, (byte) 0xD9});
        assertNotNull(ThreadsMediaCreation.scrubJpegStrictOrNull(badTiff.toByteArray()));
    }

    @Test
    public void offlinePostVault_persistsAcrossSharedPreferencesAndRespectsOffToggle() throws Exception {
        // OFF: save/load/import return empty/failure
        assertTrue(ThreadsWaveVController.saveBookmark("@kaze", "Should not save", "").isEmpty());
        assertTrue(ThreadsWaveVController.loadBookmarks().isEmpty());
        assertEquals(-1, ThreadsWaveVController.importBookmarksJson("{\"schema\":\"zaxor-threads-bookmarks-v1\",\"bookmarks\":[]}"));

        // ON: persists, searches, removes, and imports via SharedPreferences
        Settings.THREADS_OFFLINE_POST_VAULT.save(true);
        List<ThreadsWaveVController.PostBookmark> saved = ThreadsWaveVController.saveBookmark(
                "@kaze", "Persisted offline thread excerpt", "https://www.threads.com/@kaze/post/42");
        assertEquals(1, saved.size());
        List<ThreadsWaveVController.PostBookmark> reloaded = ThreadsWaveVController.loadBookmarks();
        assertEquals(1, reloaded.size());
        assertEquals("Persisted offline thread excerpt", reloaded.get(0).text);
        assertEquals(1, ThreadsWaveVController.searchBookmarks("excerpt").size());
        assertEquals(0, ThreadsWaveVController.searchBookmarks("missing").size());

        String exported = ThreadsWaveVController.exportBookmarksJson(reloaded);
        assertTrue(ThreadsWaveVController.removeBookmark(reloaded.get(0).id));
        assertTrue(ThreadsWaveVController.loadBookmarks().isEmpty());
        assertEquals(1, ThreadsWaveVController.importBookmarksJson(exported));
        assertEquals(1, ThreadsWaveVController.loadBookmarks().size());

        // Backup must never leak private vault contents
        assertFalse(SettingsBackup.create().contains(ThreadsWaveVController.KEY_POST_VAULT_JSON));

        // OFF hides persisted bookmarks without wiping them
        Settings.THREADS_OFFLINE_POST_VAULT.save(false);
        assertTrue(ThreadsWaveVController.loadBookmarks().isEmpty());
        Settings.THREADS_OFFLINE_POST_VAULT.save(true);
        assertEquals(1, ThreadsWaveVController.loadBookmarks().size());
    }

    private static void writeSeg(ByteArrayOutputStream out, int marker, byte[] payload) throws Exception {
        out.write(0xFF);
        out.write(marker);
        int len = payload.length + 2;
        out.write((len >>> 8) & 0xFF);
        out.write(len & 0xFF);
        out.write(payload);
    }
}
