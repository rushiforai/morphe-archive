// extensions/locket/src/test/java/app/zaxor/extension/locket/LocketWave9FeaturesTest.java
// Java / JUnit 4 (JVM) / Unit tests for Wave 9 Morphe Community Essence engines & bilingual coverage

package app.zaxor.extension.locket;

import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class LocketWave9FeaturesTest {

    @Test
    public void usernameLookupParsesHandlesAndPublicProfileUid() {
        Map<String, Object> req = new HashMap<>();
        req.put("username", "  @@kazelab_2026 ");
        assertEquals("kazelab_2026", LocketUsernameLookup.extractUsername(req));
        assertNull(LocketUsernameLookup.extractUsername(Collections.singletonMap("username", "   ")));
        assertNull(LocketUsernameLookup.extractUsername(null));

        String html = "<meta property=\"og:image\" content=\"https://firebasestorage.googleapis.com/v0/b/locket/o/users%2FAbCdEfGhIj123456%2Fprofile.jpg\"/>";
        assertEquals("AbCdEfGhIj123456", LocketUsernameLookup.extractUidFromHtml(html));
        String htmlSlash = "<img src=\"https://cdn.locket.cam/users/ZyxWvUtSrQ98765/pic.jpg\">";
        assertEquals("ZyxWvUtSrQ98765", LocketUsernameLookup.extractUidFromHtml(htmlSlash));
        assertNull(LocketUsernameLookup.extractUidFromHtml("<html>no uid here</html>"));
    }

    @Test
    public void customFontManagerValidatesSfntMagicAndPresets() {
        assertEquals("serif", LocketCustomFontManager.androidFamilyNameForPreset(LocketCustomFontManager.PRESET_SERIF));
        assertEquals("monospace", LocketCustomFontManager.androidFamilyNameForPreset(LocketCustomFontManager.PRESET_MONOSPACE));
        assertEquals("sans-serif-condensed", LocketCustomFontManager.androidFamilyNameForPreset(LocketCustomFontManager.PRESET_CONDENSED));
        assertEquals("casual", LocketCustomFontManager.androidFamilyNameForPreset(LocketCustomFontManager.PRESET_CASUAL));
        assertEquals("sans-serif-thin", LocketCustomFontManager.androidFamilyNameForPreset(LocketCustomFontManager.PRESET_THIN));
        assertNull(LocketCustomFontManager.androidFamilyNameForPreset(LocketCustomFontManager.PRESET_SYSTEM));

        assertTrue(LocketCustomFontManager.isValidFontMagic(new byte[]{0x00, 0x01, 0x00, 0x00}));
        assertTrue(LocketCustomFontManager.isValidFontMagic(new byte[]{'O', 'T', 'T', 'O'}));
        assertTrue(LocketCustomFontManager.isValidFontMagic(new byte[]{'t', 'r', 'u', 'e'}));
        assertTrue(LocketCustomFontManager.isValidFontMagic(new byte[]{'t', 't', 'c', 'f'}));
        assertFalse(LocketCustomFontManager.isValidFontMagic(new byte[]{'P', 'K', 0x03, 0x04}));
        assertFalse(LocketCustomFontManager.isValidFontMagic(new byte[]{0x00, 0x01}));
        assertFalse(LocketCustomFontManager.isValidFontMagic(null));
    }

    @Test
    public void accentColorEngineNormalizesParsesAndBlendsAllPalettes() {
        assertEquals(12, LocketAccentColorEngine.PALETTE_HEX.length);
        assertEquals("#FF2D65", LocketAccentColorEngine.normalizeHex(" #ff2d65 "));
        assertEquals("#123456", LocketAccentColorEngine.normalizeHex("#123456"));
        assertEquals("#FFD871", LocketAccentColorEngine.normalizeHex("not_a_hex"));
        assertEquals("#FFD871", LocketAccentColorEngine.normalizeHex(null));

        assertEquals(0xFFFF2D65, LocketAccentColorEngine.parseHexArgb("#FF2D65", 0));
        assertEquals(0xFF19F1FF, LocketAccentColorEngine.parseHexArgb("19F1FF", 0));
        assertEquals(0x12345678, LocketAccentColorEngine.parseHexArgb("bad", 0x12345678));

        assertEquals(0xFFFFFFFF, LocketAccentColorEngine.blendTowardsWhite(0xFFFF2D65, 1.0f));
        assertEquals(0xFF000000, LocketAccentColorEngine.blendTowardsBlack(0xFFFF2D65, 1.0f));
        assertEquals("Hồng Neon", LocketAccentColorEngine.displayName("#FF2D65", true));
        assertEquals("Cyber Cyan", LocketAccentColorEngine.displayName("#19F1FF", false));
    }

    @Test
    public void exifScrubberNormalizesPathsAndFiltersJpegOnly() {
        assertEquals("/data/user/0/com.locket.Locket/cache/photo.jpg",
                LocketExifScrubber.normalizeLocalPath("file:///data/user/0/com.locket.Locket/cache/photo.jpg"));
        assertNull(LocketExifScrubber.normalizeLocalPath("content://media/external/images/1"));
        assertNull(LocketExifScrubber.normalizeLocalPath("https://example.com/a.jpg"));
        assertTrue(LocketExifScrubber.isJpegPath("/tmp/moment_1.JPG"));
        assertTrue(LocketExifScrubber.isJpegPath("/tmp/moment_2.jpeg"));
        assertFalse(LocketExifScrubber.isJpegPath("/tmp/clip.mp4"));
        assertFalse(LocketExifScrubber.isJpegPath("/tmp/thumb.webp"));
        assertTrue(LocketExifScrubber.ALWAYS_SCRUB_TAGS.length >= 18);
    }

    @Test
    public void wave9FeaturesAndOptionsHaveFullVietnameseTranslations() {
        LocketPatchFeature[] wave9Features = {
                LocketPatchFeature.USERNAME_LOOKUP_BYPASS,
                LocketPatchFeature.SHOW_EMAIL_LOGIN,
                LocketPatchFeature.CUSTOM_APP_FONT,
                LocketPatchFeature.CUSTOM_GOLD_COLOR,
                LocketPatchFeature.PRIVACY_EXIF_SCRUBBER,
                LocketPatchFeature.ALWAYS_SHOW_ZOOM_BUTTON,
                LocketPatchFeature.DISABLE_PLAY_STORE_UPDATES,
        };
        LocketPatchOption[] wave9Options = {
                LocketPatchOption.CUSTOM_FONT_PRESET,
                LocketPatchOption.CUSTOM_FONT_WEIGHT_BOLD,
                LocketPatchOption.GOLD_ACCENT_COLOR,
                LocketPatchOption.SCRUB_EXIF_CAMERA_MODEL,
        };

        Locale prev = Locale.getDefault();
        try {
            Locale.setDefault(new Locale("vi", "VN"));
            for (LocketPatchFeature f : wave9Features) {
                String viTitle = LocketI18n.featureTitle(f);
                String viSub = LocketI18n.featureSubtitle(f);
                assertNotNull(viTitle);
                assertNotNull(viSub);
                assertFalse("Missing VI title for " + f, viTitle.equals(f.title));
                assertFalse("Missing VI subtitle for " + f, viSub.equals(f.subtitle));
            }
            for (LocketPatchOption o : wave9Options) {
                String viTitle = LocketI18n.optionTitle(o);
                String viSub = LocketI18n.optionSubtitle(o);
                assertFalse("Missing VI option title for " + o, viTitle.equals(o.title));
                assertFalse("Missing VI option subtitle for " + o, viSub.equals(o.subtitle));
            }
            assertEquals("top_left", LocketPatchOption.PHOTO_SIGNATURE_POSITION.defaultValue);
        } finally {
            Locale.setDefault(prev);
        }
    }
}
