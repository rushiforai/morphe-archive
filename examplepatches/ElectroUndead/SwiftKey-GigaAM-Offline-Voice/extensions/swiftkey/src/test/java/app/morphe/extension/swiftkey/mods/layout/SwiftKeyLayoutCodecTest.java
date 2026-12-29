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
    @Test public void tufiUsesNativeOptionalDigitRow() throws Exception {
        try (ZipFile zip = new ZipFile(findCustomLayoutsZip())) {
            for (String lang : new String[]{"ru", "en"}) {
                var entry = zip.getEntry("res/raw/keyboard_layout_custom_" + lang + "_kirhe_tufi_arr.json");
                var layout = SwiftKeyLayoutCodec.parseZlib(readAll(zip.getInputStream(entry)));
                assertTrue(SwiftKeyLayoutCodec.optionalizeNumberRow(layout));
                assertEquals(3, layout.rows.get(0).flags);
                assertFalse(SwiftKeyLayoutCodec.optionalizeNumberRow(layout));
                layout.rows.remove(0);
                assertFalse(SwiftKeyLayoutCodec.optionalizeNumberRow(layout));
            }
        }
    }

    @Test
    public void tufiBottomRowPlacesPeriodBeforeArrows() throws Exception {
        try (ZipFile zip = new ZipFile(findCustomLayoutsZip())) {
            for (String lang : new String[]{"ru", "en"}) {
                ZipEntry entry = zip.getEntry("res/raw/keyboard_layout_custom_" + lang + "_kirhe_tufi_arr.json");
                assertNotNull(entry);
                SwiftKeyLayoutCodec.Layout layout = SwiftKeyLayoutCodec.parseZlib(readAll(zip.getInputStream(entry)));
                int checkedRows = 0;
                for (SwiftKeyLayoutCodec.Row row : layout.rows) {
                    int leftArrowIdx = -1;
                    int rightArrowIdx = -1;
                    int periodIdx = -1;
                    for (int i = 0; i < row.keys.size(); i++) {
                        String label = row.keys.get(i).label;
                        if ("icon_leftArrow".equals(label)) leftArrowIdx = i;
                        else if ("icon_rightArrow".equals(label)) rightArrowIdx = i;
                        else if (".".equals(label)) periodIdx = i;
                    }
                    if (leftArrowIdx >= 0 && rightArrowIdx == leftArrowIdx + 1 && periodIdx >= 0) {
                        assertTrue("Expected '.' before arrows in " + entry.getName()
                                        + " (period=" + periodIdx + ", left=" + leftArrowIdx + ")",
                                periodIdx < leftArrowIdx);
                        checkedRows++;
                    }
                }
                assertTrue("Expected at least 4 bottom rows checked in " + entry.getName(), checkedRows >= 4);
            }
        }
    }

    @Test
    public void tufiBottomRowsIncludeEnRuLanguageKey() throws Exception {
        try (ZipFile zip = new ZipFile(findCustomLayoutsZip())) {
            String[] suffixes = {"", "_compact", "_pc"};
            for (String lang : new String[]{"ru", "en"}) {
                String expectedKey = "ru".equals(lang) ? "En" : "Ru";
                for (String suffix : suffixes) {
                    String name = "res/raw/keyboard_layout_custom_" + lang + "_kirhe_tufi_arr" + suffix + ".json";
                    ZipEntry entry = zip.getEntry(name);
                    assertNotNull("Missing entry " + name, entry);
                    SwiftKeyLayoutCodec.Layout layout = SwiftKeyLayoutCodec.parseZlib(readAll(zip.getInputStream(entry)));
                    int checkedRows = 0;
                    for (SwiftKeyLayoutCodec.Row row : layout.rows) {
                        if (row.keys.isEmpty() || !"123".equals(row.keys.get(0).label)) continue;
                        checkedRows++;
                        SwiftKeyLayoutCodec.Key langKey = row.keys.get(1);
                        assertEquals("Expected " + expectedKey + " at idx 1 in " + name, expectedKey, langKey.label);
                        assertEquals("Expected LayoutSwitchingKey type in " + name, 0x00090000, langKey.keyType());

                        int dotIdx = -1;
                        int leftIdx = -1;
                        int rightIdx = -1;
                        int spaceIdx = -1;
                        for (int i = 0; i < row.keys.size(); i++) {
                            SwiftKeyLayoutCodec.Key k = row.keys.get(i);
                            if (k.isSpacebar()) spaceIdx = i;
                            else if (".".equals(k.label)) dotIdx = i;
                            else if ("icon_leftArrow".equals(k.label)) leftIdx = i;
                            else if ("icon_rightArrow".equals(k.label)) rightIdx = i;
                        }
                        assertTrue("Expected space < '.' < '<' in " + name, spaceIdx >= 0 && spaceIdx < dotIdx && dotIdx < leftIdx);
                        assertEquals("Expected '>' immediately after '<' in " + name, leftIdx + 1, rightIdx);
                        double total = row.totalWidth();
                        assertTrue("Expected row width near 100.0 in " + name + ", got " + total, total >= 99.5 && total <= 100.5);
                    }
                    assertTrue("Expected at least 12 bottom rows in " + name + ", got " + checkedRows, checkedRows >= 12);
                }
            }
        }
    }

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
        assertEquals("Expected all 93 custom layouts to round-trip", 93, count);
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

    @Test
    public void lonePeriodIsScaledDownAndAccentsAppendWithoutDuplicates() {
        assertEquals(0.26f, app.morphe.extension.swiftkey.CustomLayoutsRuntime.digitScaleFactor(".", null), 0.001f);
        assertEquals(0.26f, app.morphe.extension.swiftkey.CustomLayoutsRuntime.digitScaleFactor(".", ""), 0.001f);

        SwiftKeyLayoutCodec.Key enE = new SwiftKeyLayoutCodec.Key(null, "", null, "", "e", "у", 9.1, (byte) 1, "у", null);
        SwiftKeyLayoutCodec.Key ruE = new SwiftKeyLayoutCodec.Key(null, "", null, "", "е", "ё t", 9.1, (byte) 1, "t ё", null);
        SwiftKeyLayoutCodec.Row row = new SwiftKeyLayoutCodec.Row(0, (byte) 0, 20.0, java.util.Arrays.asList(enE, ruE));
        SwiftKeyLayoutCodec.Layout layout = new SwiftKeyLayoutCodec.Layout(null, java.util.Collections.singletonList(row), null);

        assertTrue(app.morphe.extension.swiftkey.CustomLayoutsRuntime.applyAllAccentsForce(layout));
        assertTrue(enE.longPress.startsWith("у "));
        assertTrue(enE.longPress.contains("é"));
        assertTrue(ruE.longPress.startsWith("ё t "));
        assertEquals(1, ruE.longPress.split("ё", -1).length - 1);
    }

    @Test
    public void setAllRowHeightsAppliesAndClampsAcrossAllRows() {
        SwiftKeyLayoutCodec.Row r0 = new SwiftKeyLayoutCodec.Row(0, (byte) 0, 0.85, new java.util.ArrayList<>());
        SwiftKeyLayoutCodec.Row r1 = new SwiftKeyLayoutCodec.Row(0, (byte) 0, 1.00, new java.util.ArrayList<>());
        SwiftKeyLayoutCodec.Row r2 = new SwiftKeyLayoutCodec.Row(0, (byte) 0, 1.10, new java.util.ArrayList<>());
        SwiftKeyLayoutCodec.Layout layout = new SwiftKeyLayoutCodec.Layout(null, java.util.Arrays.asList(r0, r1, r2), null);

        assertEquals(3, layout.setAllRowHeights(1.20));
        assertEquals(1.20, r0.height, 0.0001);
        assertEquals(1.20, r1.height, 0.0001);
        assertEquals(1.20, r2.height, 0.0001);

        layout.setAllRowHeights(0.10);
        assertEquals(0.50, r0.height, 0.0001);
        assertEquals(0.50, r2.height, 0.0001);

        layout.setAllRowHeights(3.00);
        assertEquals(1.60, r1.height, 0.0001);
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
