package app.morphe.extension.swiftkey.mods.layout;

import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.util.Enumeration;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class SwiftKeyLayoutCodecTest {

    @Test
    public void roundTripAllBundledLayoutsByteForByte() throws Exception {
        File zipFile = findCustomLayoutsZip();
        assertNotNull("custom-layouts.zip should exist", zipFile);
        int count = 0;
        try (ZipFile zip = new ZipFile(zipFile)) {
            Enumeration<? extends ZipEntry> entries = zip.entries();
            while (entries.hasMoreElements()) {
                ZipEntry entry = entries.nextElement();
                if (!entry.getName().endsWith(".json")) continue;
                byte[] zlib = readAll(zip.getInputStream(entry));
                byte[] raw = SwiftKeyLayoutCodec.inflate(zlib);
                SwiftKeyLayoutCodec.Layout parsed = SwiftKeyLayoutCodec.parseRaw(raw);
                assertFalse("Layout should have rows: " + entry.getName(), parsed.rows.isEmpty());
                byte[] rebuilt = SwiftKeyLayoutCodec.serializeRaw(parsed);
                assertArrayEquals("Round-trip mismatch in " + entry.getName(), raw, rebuilt);

                byte[] recompressed = SwiftKeyLayoutCodec.serializeZlib(parsed);
                byte[] reparsedRaw = SwiftKeyLayoutCodec.inflate(recompressed);
                assertArrayEquals("Zlib round-trip mismatch in " + entry.getName(), raw, reparsedRaw);
                count++;
            }
        }
        assertEquals("Expected all 87 custom layouts to round-trip", 87, count);
    }

    @Test
    public void editKeyFieldsAndNormalizeWidths() throws Exception {
        File zipFile = findCustomLayoutsZip();
        assertNotNull(zipFile);
        byte[] zlib;
        try (ZipFile zip = new ZipFile(zipFile)) {
            ZipEntry entry = zip.getEntry("res/raw/keyboard_layout_custom_ru_kirhe_arr.json");
            assertNotNull(entry);
            zlib = readAll(zip.getInputStream(entry));
        }

        SwiftKeyLayoutCodec.Layout layout = SwiftKeyLayoutCodec.parseZlib(zlib);
        SwiftKeyLayoutCodec.Row row = layout.rows.get(1);
        SwiftKeyLayoutCodec.Key key = row.keys.get(0);
        key.label = "ё";
        key.longPress = "е é è";
        key.hint = "e";
        key.width = 14.0;
        row.normalizeWidths();
        double sum = row.totalWidth();
        assertTrue("Normalized widths should sum close to 100, got " + sum, Math.abs(sum - 100.0) < 0.5);

        byte[] saved = SwiftKeyLayoutCodec.serializeZlib(layout);
        SwiftKeyLayoutCodec.Layout reloaded = SwiftKeyLayoutCodec.parseZlib(saved);
        SwiftKeyLayoutCodec.Key reloadedKey = reloaded.rows.get(1).keys.get(0);
        assertEquals("ё", reloadedKey.label);
        assertEquals("е é è", reloadedKey.longPress);
        assertEquals("e", reloadedKey.hint);

        reloadedKey.hint = null;
        SwiftKeyLayoutCodec.Layout reloadedNull = SwiftKeyLayoutCodec.parseZlib(SwiftKeyLayoutCodec.serializeZlib(reloaded));
        assertNull(reloadedNull.rows.get(1).keys.get(0).hint);
    }

    @Test
    public void displayTextMapsCommonIcons() {
        SwiftKeyLayoutCodec.Key shift = new SwiftKeyLayoutCodec.Key(null, "", null, "", "icon_ShiftKey", "", 10.0, (byte) 1, null, null);
        SwiftKeyLayoutCodec.Key del = new SwiftKeyLayoutCodec.Key(null, "", null, "", "icon_DeleteKey", "", 10.0, (byte) 1, null, null);
        SwiftKeyLayoutCodec.Key left = new SwiftKeyLayoutCodec.Key(null, "", null, "", "icon_leftArrow", "", 9.0, (byte) 1, null, null);
        assertEquals("⇧", SwiftKeyLayoutCodec.keyDisplayText(shift));
        assertEquals("⌫", SwiftKeyLayoutCodec.keyDisplayText(del));
        assertEquals("‹", SwiftKeyLayoutCodec.keyDisplayText(left));

        SwiftKeyLayoutCodec.Key ques = new SwiftKeyLayoutCodec.Key(null, "", null, "", "label_Question", "", 9.0, (byte) 1, "label_Num1Extras", null);
        SwiftKeyLayoutCodec.Key excla = new SwiftKeyLayoutCodec.Key(null, "", null, "", "label_Exclamation2", "", 9.0, (byte) 1, null, null);
        SwiftKeyLayoutCodec.Key abc = new SwiftKeyLayoutCodec.Key(null, "", null, "", "label_ABC", "", 15.0, (byte) 1, null, null);
        SwiftKeyLayoutCodec.Key comma = new SwiftKeyLayoutCodec.Key(null, "", null, "", "label_Comma", "", 9.0, (byte) 1, null, null);
        SwiftKeyLayoutCodec.Key num7 = new SwiftKeyLayoutCodec.Key(null, "", null, "", "label_Num7", "", 9.0, (byte) 1, null, null);
        SwiftKeyLayoutCodec.Key semi = new SwiftKeyLayoutCodec.Key(null, "", null, "", "label_Semicolon", "", 9.0, (byte) 1, null, null);
        assertEquals("?", SwiftKeyLayoutCodec.keyDisplayText(ques));
        assertEquals("", SwiftKeyLayoutCodec.hintPreviewText(ques));
        assertEquals("!", SwiftKeyLayoutCodec.keyDisplayText(excla));
        assertEquals("ABC", SwiftKeyLayoutCodec.keyDisplayText(abc));
        assertEquals(",", SwiftKeyLayoutCodec.keyDisplayText(comma));
        assertEquals("7", SwiftKeyLayoutCodec.keyDisplayText(num7));
        assertEquals(";", SwiftKeyLayoutCodec.keyDisplayText(semi));
    }

    private static File findCustomLayoutsZip() {
        File[] candidates = new File[] {
                new File("../patches/src/main/resources/swiftkey/custom-layouts.zip"),
                new File("../../patches/src/main/resources/swiftkey/custom-layouts.zip"),
                new File("patches/src/main/resources/swiftkey/custom-layouts.zip"),
        };
        for (File f : candidates) {
            if (f.isFile()) return f;
        }
        return null;
    }

    private static byte[] readAll(InputStream in) throws Exception {
        try (InputStream stream = in; ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buf = new byte[8192];
            int n;
            while ((n = stream.read(buf)) > 0) {
                out.write(buf, 0, n);
            }
            return out.toByteArray();
        }
    }
}
