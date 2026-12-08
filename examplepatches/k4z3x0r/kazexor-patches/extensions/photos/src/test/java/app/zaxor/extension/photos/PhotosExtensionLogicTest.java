// extensions/photos/src/test/java/app/zaxor/extension/photos/PhotosExtensionLogicTest.java
// Java / JUnit 4 / Comprehensive logic, EXIF scrubber, URL sanitizer, DCIM, promo, backup & PBKDF2 security tests

package app.zaxor.extension.photos;

import android.content.SharedPreferences;

import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class PhotosExtensionLogicTest {

    private InMemoryPrefs mockPrefs;

    private enum FakeCategory { MONETIZATION, GTM, FREE_FEATURES, BACKUP, GNP_IN_APP, URGENT_PRIVACY_LEGAL, BROKEN_STATE }
    private enum FakeSurface { ALL_PHOTOS_GRID, ASK_PHOTOS, MY_FITS }

    @Before
    public void setUp() {
        mockPrefs = new InMemoryPrefs();
        PhotosSettings.resetForTesting(mockPrefs);
        for (PhotosPatchFeature f : PhotosPatchFeature.values()) {
            PhotosSettings.markApplied(f.id);
        }
    }

    @Test
    public void testFeatureCountAndUniqueIds() {
        assertEquals(29, PhotosPatchFeature.values().length);
        Set<String> ids = new HashSet<>();
        for (PhotosPatchFeature f : PhotosPatchFeature.values()) {
            assertTrue("Duplicate id: " + f.id, ids.add(f.id));
            assertEquals(f, PhotosPatchFeature.fromId(f.id));
            assertFalse(f.titleEn.isEmpty());
            assertFalse(f.titleVi.isEmpty());
        }
    }

    @Test
    public void testDcimCameraFolderSeparation() {
        assertEquals(1, PhotosHooks.cameraFolderDecision("/storage/emulated/0/DCIM/Camera/IMG_001.jpg"));
        assertEquals(0, PhotosHooks.cameraFolderDecision("/storage/emulated/0/DCIM/Screenshots/shot.png"));
        assertEquals(0, PhotosHooks.cameraFolderDecision("/storage/emulated/0/DCIM/Restored/old.jpg"));
        assertEquals(0, PhotosHooks.cameraFolderDecision("/storage/emulated/0/DCIM/Camera/mars_files/secret.jpg"));

        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.ONLY_REAL_CAMERA_DCIM, false);
        assertEquals(-1, PhotosHooks.cameraFolderDecision("/storage/emulated/0/DCIM/Screenshots/shot.png"));
    }

    @Test
    public void testPromoSuppressionPreservesLegalAndBrokenState() {
        assertFalse(PhotosHooks.shouldSuppressPromo(FakeCategory.URGENT_PRIVACY_LEGAL, "privacy_notice", FakeSurface.ALL_PHOTOS_GRID));
        assertFalse(PhotosHooks.shouldSuppressPromo(FakeCategory.BROKEN_STATE, "storage_full_warning", FakeSurface.ALL_PHOTOS_GRID));
        assertTrue(PhotosHooks.shouldSuppressPromo(FakeCategory.MONETIZATION, "google_one_upsell", FakeSurface.ALL_PHOTOS_GRID));
        assertTrue(PhotosHooks.shouldSuppressPromo(FakeCategory.GTM, "ask_photos_banner", FakeSurface.ASK_PHOTOS));
        assertTrue(PhotosHooks.shouldSuppressPromo(FakeCategory.FREE_FEATURES, "print_photobook_offer", FakeSurface.ALL_PHOTOS_GRID));

        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.HIDE_STORAGE_PROMOS, false);
        assertFalse(PhotosHooks.shouldSuppressPromo(FakeCategory.MONETIZATION, "google_one_upsell", FakeSurface.ALL_PHOTOS_GRID));
    }

    @Test
    public void testShareUrlSanitizer() {
        String dirty = "Check out (https://photos.app.goo.gl/abc123?utm_source=android&si=xyz99&key=keepMe#top) and HTTPS://example.com/#/album?utm_source=x.";
        String clean = PhotosHooks.sanitizeTextUrls(dirty);
        assertEquals("Check out (https://photos.app.goo.gl/abc123?key=keepMe#top) and HTTPS://example.com/#/album?utm_source=x.", clean);

        assertEquals("https://photos.google.com/share/AF1Qip",
                PhotosHooks.sanitizeSingleUrl("https://photos.google.com/share/AF1Qip?fbclid=123&gclid=456&utm_campaign=x"));
        assertEquals("https://github.com/org/repo?ref=main",
                PhotosHooks.sanitizeSingleUrl("https://github.com/org/repo?ref=main"));
    }

    @Test
    public void testExifScrubberStripsExifGpsXmpAndPostEoiWhilePreservingIccAndScan() throws Exception {
        ByteArrayOutputStream jpeg = new ByteArrayOutputStream();
        // SOI
        jpeg.write(new byte[]{(byte) 0xFF, (byte) 0xD8});
        // APP0 JFIF (KEEP)
        byte[] app0 = "JFIF\u0000\u0001\u0001\u0000\u0000\u0001\u0000\u0001\u0000\u0000".getBytes(StandardCharsets.ISO_8859_1);
        writeSegment(jpeg, 0xE0, app0);
        // APP1 EXIF with little-endian TIFF IFD0 containing tag 0x8825 (GPS) (STRIP)
        byte[] exif = new byte[]{
                'E', 'x', 'i', 'f', 0, 0,
                'I', 'I', 0x2A, 0x00, 0x08, 0x00, 0x00, 0x00,
                0x01, 0x00, // 1 IFD entry
                0x25, (byte) 0x88, 0x04, 0x00, 0x01, 0x00, 0x00, 0x00, 0x1A, 0x00, 0x00, 0x00
        };
        writeSegment(jpeg, 0xE1, exif);
        // APP1 XMP (STRIP)
        writeSegment(jpeg, 0xE1, "http://ns.adobe.com/xap/1.0/\u0000<x:xmpmeta/>".getBytes(StandardCharsets.ISO_8859_1));
        // APP2 ICC_PROFILE (KEEP)
        writeSegment(jpeg, 0xE2, "ICC_PROFILE\u0000\u0001\u0001XYZ".getBytes(StandardCharsets.ISO_8859_1));
        // COM comment (STRIP)
        writeSegment(jpeg, 0xFE, "Camera Serial 99999".getBytes(StandardCharsets.ISO_8859_1));
        // SOS + entropy + EOI
        writeSegment(jpeg, 0xDA, new byte[]{0x01, 0x01, 0x00, 0x00, 0x3F, 0x00});
        jpeg.write(new byte[]{0x11, 0x22, 0x33, (byte) 0xFF, 0x00, 0x44, (byte) 0xFF, (byte) 0xD9});
        // Post-EOI Motion Photo trailer (STRIP)
        jpeg.write("ftypmp42FAKEVIDEO".getBytes(StandardCharsets.ISO_8859_1));

        PhotosExifScrubber.ScrubResult res = PhotosExifScrubber.inspectAndScrub(jpeg.toByteArray());
        assertTrue(res.report.validJpeg);
        assertTrue(res.report.hasExif);
        assertTrue(res.report.hasGpsTag);
        assertTrue(res.report.hasXmp);
        assertTrue(res.report.hasComment);
        assertTrue(res.report.hasPostEoiTrailer);
        assertNotNull(res.cleanedBytes);

        // Re-inspect scrubbed output: zero EXIF/GPS/XMP/COM/trailer, ICC preserved!
        PhotosExifScrubber.ScrubResult verify = PhotosExifScrubber.inspectAndScrub(res.cleanedBytes);
        assertTrue(verify.report.validJpeg);
        assertFalse(verify.report.hasExif);
        assertFalse(verify.report.hasGpsTag);
        assertFalse(verify.report.hasXmp);
        assertFalse(verify.report.hasComment);
        assertFalse(verify.report.hasPostEoiTrailer);
        String cleanedAscii = new String(res.cleanedBytes, StandardCharsets.ISO_8859_1);
        assertTrue(cleanedAscii.contains("ICC_PROFILE"));
        assertFalse(cleanedAscii.contains("Camera Serial"));
        assertFalse(cleanedAscii.contains("ftypmp42"));
    }

    private static void writeSegment(ByteArrayOutputStream out, int marker, byte[] payload) throws Exception {
        int len = payload.length + 2;
        out.write(0xFF);
        out.write(marker);
        out.write((len >> 8) & 0xFF);
        out.write(len & 0xFF);
        out.write(payload);
    }

    @Test
    public void testJsonBackupExcludesSecurityKeysAndPreservesAppLockOnReset() {
        assertTrue(PhotosAppLock.setCustomPin("2468"));
        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.BIOMETRIC_APP_LOCK, true);
        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.PRIVACY_RECENTS_SHIELD, true);
        PhotosSettings.setViewerBrightnessPct(95);
        PhotosSettings.setLanguage("vi");

        String json = PhotosSettings.exportJson();
        assertFalse(json.contains(PhotosSettings.KEY_PIN_HASH));
        assertFalse(json.contains("biometric_app_lock"));
        assertFalse(json.contains("privacy_recents_shield"));
        assertTrue(json.contains("95"));

        // Attempt malicious injection of security key & out-of-range int via import
        String tampered = "{\"schema\":\"kazexor-photos-x0r-v1\",\"booleans\":{\"feat_biometric_app_lock\":false,\"feat_amoled_dark_theme\":false},\"integers\":{\"photos_viewer_brightness_pct\":999}}";
        assertTrue(PhotosSettings.importJson(tampered));
        assertTrue(PhotosSettings.isFeatureToggledOn(PhotosPatchFeature.BIOMETRIC_APP_LOCK));
        assertEquals(100, PhotosSettings.getViewerBrightnessPct()); // clamped to 100
        assertFalse(PhotosSettings.isFeatureToggledOn(PhotosPatchFeature.AMOLED_DARK_THEME));

        // Reset must preserve AppLock & PIN
        PhotosSettings.resetNonSecurityDefaults();
        assertTrue(PhotosAppLock.hasCustomPin());
        assertTrue(PhotosSettings.isFeatureToggledOn(PhotosPatchFeature.BIOMETRIC_APP_LOCK));
        assertTrue(PhotosSettings.isFeatureToggledOn(PhotosPatchFeature.AMOLED_DARK_THEME));
    }

    @Test
    public void testMasterPauseImmunityAndPbkdf2Verification() {
        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.BIOMETRIC_APP_LOCK, true);
        PhotosSettings.setMasterPaused(true);
        assertTrue(PhotosSettings.isFeatureActive(PhotosPatchFeature.BIOMETRIC_APP_LOCK));
        assertFalse(PhotosSettings.isFeatureActive(PhotosPatchFeature.HIDE_STORAGE_PROMOS));

        String hash = PhotosAppLock.hashPinPbkdf2("135790");
        assertNotNull(hash);
        assertTrue(PhotosAppLock.verifyPinHash("135790", hash));
        assertFalse(PhotosAppLock.verifyPinHash("135791", hash));
    }

    @Test
    public void testExifScrubberOverflowProgressiveAndTruncatedJpegSecurity() throws Exception {
        // 1. Crafted TIFF ifdOffset = 0x7FFFFFFF must NEVER throw ArrayIndexOutOfBoundsException
        ByteArrayOutputStream crafted = new ByteArrayOutputStream();
        crafted.write(new byte[]{(byte) 0xFF, (byte) 0xD8});
        byte[] badExif = new byte[]{
                'E', 'x', 'i', 'f', 0, 0,
                'I', 'I', 0x2A, 0x00, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF, 0x7F,
                0x00, 0x00
        };
        writeSegment(crafted, 0xE1, badExif);
        writeSegment(crafted, 0xDA, new byte[]{0x01, 0x01, 0x00, 0x00, 0x3F, 0x00});
        crafted.write(new byte[]{0x11, 0x22, (byte) 0xFF, (byte) 0xD9});
        PhotosExifScrubber.ScrubResult r1 = PhotosExifScrubber.inspectAndScrub(crafted.toByteArray());
        assertTrue(r1.report.validJpeg);
        assertTrue(r1.report.hasExif);
        assertFalse(r1.report.hasGpsTag);

        // 2. Post-SOS EXIF/COM in progressive/multi-scan JPEG MUST be detected and stripped!
        ByteArrayOutputStream prog = new ByteArrayOutputStream();
        prog.write(new byte[]{(byte) 0xFF, (byte) 0xD8});
        writeSegment(prog, 0xDA, new byte[]{0x01, 0x01, 0x00, 0x00, 0x3F, 0x00});
        prog.write(new byte[]{0x10, 0x20});
        writeSegment(prog, 0xFE, "HiddenAfterSos".getBytes(StandardCharsets.ISO_8859_1));
        writeSegment(prog, 0xDA, new byte[]{0x01, 0x01, 0x00, 0x00, 0x3F, 0x00});
        prog.write(new byte[]{0x30, 0x40, (byte) 0xFF, (byte) 0xD9});
        PhotosExifScrubber.ScrubResult r2 = PhotosExifScrubber.inspectAndScrub(prog.toByteArray());
        assertTrue(r2.report.validJpeg);
        assertTrue(r2.report.hasComment);
        assertFalse(new String(r2.cleanedBytes, StandardCharsets.ISO_8859_1).contains("HiddenAfterSos"));

        // 3. Truncated JPEG (no SOS/EOI) must be rejected as invalid
        PhotosExifScrubber.ScrubResult r3 = PhotosExifScrubber.inspectAndScrub(new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xFF});
        assertFalse(r3.report.validJpeg);
        assertNull(r3.cleanedBytes);
    }

    @Test
    public void testLoggerRedactionAndDiacriticSearch() {
        String raw = "Auth failed for user@example.com with Bearer ya29.secret_token_12345\n"
                + "Cookie: SID=abc111; HSID=def222; SAPISID=ghi333\n"
                + "Failed reading /storage/emulated/0/DCIM/Camera/passport.jpg";
        String red = PhotosLogger.redact(raw);
        assertFalse(red.contains("user@example.com"));
        assertFalse(red.contains("secret_token"));
        assertFalse(red.contains("SID=abc111"));
        assertFalse(red.contains("SAPISID=ghi333"));
        assertFalse(red.contains("passport.jpg"));

        assertEquals("xoa exif & toa do gps", PhotosI18n.normalizeSearch("Xóa EXIF & tọa độ GPS"));
    }

    private static final class InMemoryPrefs implements SharedPreferences {
        private final Map<String, Object> data = new HashMap<>();

        @Override public Map<String, ?> getAll() { return new HashMap<>(data); }
        @Override public String getString(String key, String def) { Object v = data.get(key); return v instanceof String ? (String) v : def; }
        @Override public Set<String> getStringSet(String key, Set<String> def) { return def; }
        @Override public int getInt(String key, int def) { Object v = data.get(key); return v instanceof Integer ? (Integer) v : def; }
        @Override public long getLong(String key, long def) { Object v = data.get(key); return v instanceof Long ? (Long) v : def; }
        @Override public float getFloat(String key, float def) { Object v = data.get(key); return v instanceof Float ? (Float) v : def; }
        @Override public boolean getBoolean(String key, boolean def) { Object v = data.get(key); return v instanceof Boolean ? (Boolean) v : def; }
        @Override public boolean contains(String key) { return data.containsKey(key); }
        @Override public void registerOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener l) {}
        @Override public void unregisterOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener l) {}
        @Override public Editor edit() {
            return new Editor() {
                private final Map<String, Object> staged = new HashMap<>();
                private final Set<String> removed = new HashSet<>();
                private boolean cleared;
                @Override public Editor putString(String k, String v) { staged.put(k, v); return this; }
                @Override public Editor putStringSet(String k, Set<String> v) { staged.put(k, v); return this; }
                @Override public Editor putInt(String k, int v) { staged.put(k, v); return this; }
                @Override public Editor putLong(String k, long v) { staged.put(k, v); return this; }
                @Override public Editor putFloat(String k, float v) { staged.put(k, v); return this; }
                @Override public Editor putBoolean(String k, boolean v) { staged.put(k, v); return this; }
                @Override public Editor remove(String k) { removed.add(k); return this; }
                @Override public Editor clear() { cleared = true; return this; }
                @Override public boolean commit() { apply(); return true; }
                @Override public void apply() {
                    if (cleared) data.clear();
                    for (String k : removed) data.remove(k);
                    data.putAll(staged);
                }
            };
        }
    }
}
