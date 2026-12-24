package app.morphe.extension.swiftkey.mods.layout;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import org.junit.Test;

public class LayoutPresetsTest {
    private static SwiftKeyLayoutCodec.Key k(String label, double width) {
        return new SwiftKeyLayoutCodec.Key(
                null,
                "",
                null,
                "",
                label,
                "",
                width,
                (byte) 0,
                null,
                null
        );
    }

    private static SwiftKeyLayoutCodec.Layout sampleRuLayout() {
        SwiftKeyLayoutCodec.Row r0 = new SwiftKeyLayoutCodec.Row(0, (byte) 0, 1.0,
                new java.util.ArrayList<>(Arrays.asList(k("1", 10), k("2", 10), k("3", 10), k("4", 10), k("5", 10),
                        k("6", 10), k("7", 10), k("8", 10), k("9", 10), k("0", 10))));
        SwiftKeyLayoutCodec.Row r1 = new SwiftKeyLayoutCodec.Row(0, (byte) 0, 1.0,
                new java.util.ArrayList<>(Arrays.asList(k("й", 20), k("е", 20), k("ь", 20), k("р", 20), k("н", 20))));
        SwiftKeyLayoutCodec.Row r2 = new SwiftKeyLayoutCodec.Row(0, (byte) 0, 1.0,
                new java.util.ArrayList<>(Arrays.asList(k("<", 15), k(",", 15), k(" ", 40), k(".", 15), k(">", 15))));
        return new SwiftKeyLayoutCodec.Layout(null,
                Arrays.asList(r0, r1, r2), new byte[0]);
    }

    @Test
    public void arrowsTopRightMovesArrowsToRow0AndNormalizes() {
        SwiftKeyLayoutCodec.Layout l = sampleRuLayout();
        LayoutPresets.ApplyResult res = LayoutPresets.apply(l, LayoutPresets.Preset.ARROWS_TOP_RIGHT);
        assertTrue(res.modifiedKeys >= 2);
        assertEquals(12, l.rows.get(0).keys.size());
        assertEquals(3, l.rows.get(2).keys.size());
        assertEquals(100.0, l.rows.get(0).totalWidth(), 0.2);
        assertEquals(100.0, l.rows.get(2).totalWidth(), 0.2);
    }

    @Test
    public void passwordRuEnSetsLatinHints() {
        SwiftKeyLayoutCodec.Layout l = sampleRuLayout();
        LayoutPresets.ApplyResult res = LayoutPresets.apply(l, LayoutPresets.Preset.PASSWORD_RU_EN);
        assertTrue(res.modifiedKeys >= 5);
        assertEquals("q", l.rows.get(1).keys.get(0).hint);
        assertTrue(l.rows.get(1).keys.get(0).longPress.startsWith("q"));
    }

    @Test
    public void jbak2XmlImportAppliesHintsAndPopups() {
        SwiftKeyLayoutCodec.Layout l = sampleRuLayout();
        String xml = "<?xml version=\"1.0\" encoding=\"utf-8\"?>"
                + "<Keyboard>"
                + "<Row><Key android:keyLabel=\"е\" android:smallLabel=\"ё\" android:popupCharacters=\"ё€\"/>"
                + "<Key android:keyLabel=\"р\\n₽\" android:popupCharacters=\"₽®\"/></Row>"
                + "</Keyboard>";
        byte[] bytes = xml.getBytes(StandardCharsets.UTF_8);
        assertTrue(LayoutPresets.looksLikeJbak2OrZip(bytes));
        LayoutPresets.ApplyResult res = LayoutPresets.importJbak2IntoLayout(l, bytes);
        assertEquals(2, res.modifiedKeys);
        assertEquals("ё", l.rows.get(1).keys.get(1).hint);
        assertEquals("₽", l.rows.get(1).keys.get(3).hint);
    }

    @Test
    public void buildDiffLinesReportsMovedAndUpdatedKeys() {
        SwiftKeyLayoutCodec.Layout before = sampleRuLayout();
        SwiftKeyLayoutCodec.Layout after = before.copy();
        LayoutPresets.apply(after, LayoutPresets.Preset.ARROWS_TOP_RIGHT);
        String diff = String.join("\n", LayoutPresets.buildDiffLines(before, after, true));
        assertTrue(diff.contains("добавлены:"));
        assertTrue(diff.contains("удалены:"));

        SwiftKeyLayoutCodec.Layout typoAfter = before.copy();
        LayoutPresets.apply(typoAfter, LayoutPresets.Preset.TYPOGRAPHY_TEXT);
        String typoDiff = String.join("\n", LayoutPresets.buildDiffLines(before, typoAfter, true));
        assertTrue(typoDiff.contains("₽"));
        assertTrue(typoDiff.contains("№"));
        assertTrue(typoDiff.contains("удержание +"));
    }

    @Test
    public void jbak2ImportHandlesCp1251BooleanSmallLabelCodesLongCodeAndIconGuard() throws Exception {
        SwiftKeyLayoutCodec.Layout l = sampleRuLayout();
        l.rows.get(2).keys.get(1).hint = "icon_CommaKey";

        String cp1251Xml = "<?xml version=\"1.0\" encoding=\"windows-1251\"?>"
                + "<Keyboard>"
                + "<Row>"
                + "<Key android:keyLabel=\"е\" android:smallLabel=\"true\" android:longCode=\"1105\" android:popupCharacters=\"€\"/>"
                + "<Key android:codes=\"1088\" android:keyLabel=\"р&#10;№\" android:popupCharacters=\"№®\"/>"
                + "<Key android:keyLabel=\",\" android:smallLabel=\"«»\" android:popupCharacters=\"«»\"/>"
                + "<Key android:codes=\"-5111\" android:keyLabel=\"\"/>"
                + "</Row>"
                + "</Keyboard>";
        byte[] cpBytes = cp1251Xml.getBytes(java.nio.charset.Charset.forName("windows-1251"));
        assertTrue(LayoutPresets.looksLikeJbak2OrZip(cpBytes));

        LayoutPresets.ApplyResult res = LayoutPresets.importJbak2IntoLayout(l, cpBytes, "ru_cp1251.xml");
        assertEquals(3, res.modifiedKeys);
        assertEquals(4, res.parsedKeys);
        assertEquals(1, res.skippedKeys);
        // Boolean smallLabel="true" must not overwrite hint
        assertTrue(l.rows.get(1).keys.get(1).hint == null || !"true".equals(l.rows.get(1).keys.get(1).hint));
        // longCode 1105 is 'ё'
        assertTrue(l.rows.get(1).keys.get(1).longPress.contains("ё"));
        assertTrue(l.rows.get(1).keys.get(1).longPress.contains("€"));
        // &#10; newline hint parsed
        assertEquals("№", l.rows.get(1).keys.get(3).hint);
        // SwiftKey icon_CommaKey hint MUST remain protected
        assertEquals("icon_CommaKey", l.rows.get(2).keys.get(1).hint);
    }

    @Test
    public void listZipXmlEntriesFindsMultipleXmlAndSkipsMacMetadata() throws Exception {
        java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
        try (java.util.zip.ZipOutputStream zos = new java.util.zip.ZipOutputStream(bos)) {
            zos.putNextEntry(new java.util.zip.ZipEntry("__MACOSX/._ru.xml"));
            zos.write("<Key/>".getBytes(StandardCharsets.UTF_8));
            zos.closeEntry();

            zos.putNextEntry(new java.util.zip.ZipEntry("keyboards/ru_custom.xml"));
            zos.write("<Keyboard><Row><Key android:keyLabel=\"е\" android:smallLabel=\"ё\"/></Row></Keyboard>".getBytes(StandardCharsets.UTF_8));
            zos.closeEntry();

            zos.putNextEntry(new java.util.zip.ZipEntry("keyboards/en_custom.xml"));
            zos.write("<Keyboard><Row><Key android:keyLabel=\"e\" android:smallLabel=\"é\"/></Row></Keyboard>".getBytes(StandardCharsets.UTF_8));
            zos.closeEntry();
        }
        java.util.List<LayoutPresets.ZipXmlEntry> entries = LayoutPresets.listZipXmlEntries(bos.toByteArray());
        assertEquals(2, entries.size());
        assertEquals("keyboards/ru_custom.xml", entries.get(0).name);
        assertEquals("keyboards/en_custom.xml", entries.get(1).name);
    }

    @Test
    public void landscapeCompactLowersTopRowHeightOnlyAndReportsInDiff() {
        SwiftKeyLayoutCodec.Layout before = sampleRuLayout();
        SwiftKeyLayoutCodec.Layout after = before.copy();
        LayoutPresets.ApplyResult res = LayoutPresets.apply(after, LayoutPresets.Preset.LANDSCAPE_COMPACT);
        assertEquals(1, res.modifiedRows);
        assertEquals(0.78, after.rows.get(0).height, 0.001);
        assertEquals(1.00, after.rows.get(1).height, 0.001);
        assertEquals(1.00, after.rows.get(2).height, 0.001);

        // Idempotent on second apply
        LayoutPresets.ApplyResult second = LayoutPresets.apply(after, LayoutPresets.Preset.LANDSCAPE_COMPACT);
        assertEquals(0, second.modifiedRows);

        String diff = String.join("\n", LayoutPresets.buildDiffLines(before, after, true));
        assertTrue(diff.contains("высота ряда: 1.00 → 0.78"));
    }

    @Test
    public void arrowsTopRightMovesIconHintArrowsAndRemovesDuplicates() {
        SwiftKeyLayoutCodec.Key leftIcon = k("icon_leftArrow", 10);
        SwiftKeyLayoutCodec.Key rightIcon = k("icon_rightArrow", 10);
        SwiftKeyLayoutCodec.Row r0 = new SwiftKeyLayoutCodec.Row(0, (byte) 0, 1.0,
                new java.util.ArrayList<>(Arrays.asList(k("1", 50), k("2", 50))));
        SwiftKeyLayoutCodec.Row r1 = new SwiftKeyLayoutCodec.Row(0, (byte) 0, 1.0,
                new java.util.ArrayList<>(Arrays.asList(leftIcon, k(" ", 80), rightIcon)));
        SwiftKeyLayoutCodec.Row r2 = new SwiftKeyLayoutCodec.Row(0, (byte) 0, 1.0,
                new java.util.ArrayList<>(Arrays.asList(leftIcon.copy(), k(" ", 80), rightIcon.copy())));
        SwiftKeyLayoutCodec.Layout l = new SwiftKeyLayoutCodec.Layout(null, Arrays.asList(r0, r1, r2), new byte[0]);

        LayoutPresets.ApplyResult res = LayoutPresets.apply(l, LayoutPresets.Preset.ARROWS_TOP_RIGHT);
        assertEquals(6, res.modifiedKeys); // 4 removed from r1+r2, 2 added to r0
        assertEquals(4, l.rows.get(0).keys.size());
        assertEquals("icon_leftArrow", l.rows.get(0).keys.get(2).label);
        assertEquals("icon_rightArrow", l.rows.get(0).keys.get(3).label);
        assertEquals(1, l.rows.get(1).keys.size());
        assertEquals(1, l.rows.get(2).keys.size());
        assertEquals(100.0, l.rows.get(0).totalWidth(), 0.2);
        assertEquals(100.0, l.rows.get(1).totalWidth(), 0.2);
        assertEquals(100.0, l.rows.get(2).totalWidth(), 0.2);
    }
}
