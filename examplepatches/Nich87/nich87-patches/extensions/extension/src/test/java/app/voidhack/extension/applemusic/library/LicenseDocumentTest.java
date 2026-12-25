package app.voidhack.extension.applemusic.library;

import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class LicenseDocumentTest {
    @Test public void onlyAppliedPatchesContributeDocuments() {
        for (int mask = 0; mask < 8; mask++) {
            boolean pronunciation = (mask & 1) != 0;
            boolean usb = (mask & 2) != 0;
            boolean sing = (mask & 4) != 0;
            List<String> expected = new ArrayList<>();
            if (pronunciation) {
                expected.add("voidhack/lyrics/kuromoji/LICENSE.md");
                expected.add("voidhack/lyrics/kuromoji/NOTICE.md");
                expected.add("voidhack/lyrics/kuromoji/CONTRIBUTORS.md");
            }
            if (usb) expected.add("voidhack/quality/LICENSE-DecentUsbAudio.txt");
            if (sing) {
                expected.add("voidhack/sing/LICENSE-ONNXRuntime.txt");
                expected.add("voidhack/sing/ThirdPartyNotices-ONNXRuntime.txt");
                expected.add("voidhack/sing/NOTICE-UVR-MDX-NET.txt");
            }
            List<String> actual = new ArrayList<>();
            for (LicenseDocument document : LicenseDocument.forPatches(pronunciation, usb, sing)) {
                actual.add(document.asset);
            }
            assertEquals("Patch combination " + mask, expected, actual);
        }
    }

    @Test public void documentsAndLocalizedTitlesAreBundled() throws IOException {
        assertTrue(resource("licenses/LICENSE").contains("GNU GENERAL PUBLIC LICENSE"));
        assertTrue(resource("licenses/NOTICE").contains("Morphe NOTICE"));
        String index = resource("licenses/THIRD_PARTY_LICENSES.md");
        String english = resource("applemusic/settings/values/strings.xml");
        String japanese = resource("applemusic/settings/values-ja/strings.xml");
        for (LicenseDocument document : LicenseDocument.forPatches(true, true, true)) {
            String key = "voidhack_settings_" + document.titleKey;
            assertTrue(key, english.contains(key));
            assertTrue(key, japanese.contains(key));
            String path = document.asset.replace("voidhack/lyrics/kuromoji/", "applemusic/lyrics/kuromoji/META-INF/")
                    .replace("voidhack/quality/", "applemusic/quality/notices/")
                    .replace("voidhack/sing/", "applemusic/sing-runtime/notices/");
            assertTrue(path, index.contains(path.substring(path.lastIndexOf('/') + 1)));
            assertTrue(path, !resource(path).isBlank());
        }
    }

    @Test public void longNoticesRetainAllLinesIncludingWhitespaceAndNonAsciiText() throws IOException {
        String text = resource("applemusic/sing-runtime/notices/ThirdPartyNotices-ONNXRuntime.txt");
        String original = "日本語\n\n" + text.replace("\r\n", "\n") + "\n  Last line  ";
        List<String> blocks = LicenseDocument.readBlocks(new ByteArrayInputStream(original.getBytes(StandardCharsets.UTF_8)));
        assertTrue(blocks.size() > 1);
        assertEquals(original, String.join("\n", blocks));
    }

    private static String resource(String path) throws IOException {
        try (InputStream input = LicenseDocumentTest.class.getResourceAsStream("/" + path)) {
            assertNotNull(path, input);
            return new String(input.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
