package io.github.sabopura.violatv.appearance;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.util.HashMap;
import java.util.Map;

import org.junit.Test;

/** The table Android lays over the app's resources: every value where the parser looks for it, nothing else. */
public class ResourceTableTest {
    private static Map<Integer, String> typeNames() {
        Map<Integer, String> names = new HashMap<>();
        names.put(1, "anim");
        names.put(6, "color");
        names.put(9, "font");
        return names;
    }

    @Test
    public void valuesLandInTheirTypeConfigurationAndEntry() {
        ResourceTable table = new ResourceTable(0x7f, "tv.twitch.android.app", typeNames());
        assertTrue(table.isEmpty());
        table.put(0x7f060030, "background_base", ResourceTable.NIGHT, ResourceTable.COLOR, 0xFF0C0B11);
        table.put(0x7f060030, "background_base", ResourceTable.ANY, ResourceTable.COLOR, 0xFFFDFDFF);
        table.put(0x7f0606c8, "text_base", ResourceTable.NIGHT, ResourceTable.COLOR, 0xFFEDECF1);
        table.put(0x7f090005, "roobert_regular", ResourceTable.ANY, ResourceTable.REFERENCE, 0x7f090002);
        assertFalse(table.isEmpty());

        ArscReader read = new ArscReader(table.bytes());
        assertEquals(0x7f, read.packageId);
        assertEquals("tv.twitch.android.app", read.packageName);
        // Every type up to the highest used has a name; those without one get a stand-in nothing uses.
        assertEquals(9, read.types.size());
        assertEquals("anim", read.types.get(0));
        assertEquals("violatv_unused_2", read.types.get(1));
        assertEquals("color", read.types.get(5));
        assertEquals("font", read.types.get(8));
        assertEquals(3, read.keys.size());
        assertArrayEquals(new int[] {ResourceTable.COLOR, 0xFF0C0B11}, read.values.get("color/background_base@32"));
        assertArrayEquals(new int[] {ResourceTable.COLOR, 0xFFFDFDFF}, read.values.get("color/background_base@0"));
        assertArrayEquals(new int[] {ResourceTable.COLOR, 0xFFEDECF1}, read.values.get("color/text_base@32"));
        assertArrayEquals(new int[] {ResourceTable.REFERENCE, 0x7f090002}, read.values.get("font/roobert_regular@0"));
        assertEquals("a colour with a dark mode value changes with the uiMode", 0x1000, (int) read.flags.get("color/text_base"));
        assertEquals(0, (int) read.flags.get("font/roobert_regular"));
        assertEquals("colours in two configurations, fonts in one", 3, read.typeChunks);
        assertEquals(4, read.values.size());
    }

    @Test
    public void anotherPackagesResourceOrALongNameIsRefused() {
        ResourceTable table = new ResourceTable(0x7f, "app", typeNames());
        assertThrows(IllegalArgumentException.class, () -> table.put(0x01060000, "black", ResourceTable.ANY, ResourceTable.COLOR, 0));
        StringBuilder name = new StringBuilder();
        for (int i = 0; i < 130; i++) name.append('a');
        table.put(0x7f060001, name.toString(), ResourceTable.ANY, ResourceTable.COLOR, 0);
        assertThrows(IllegalArgumentException.class, table::bytes);
        ResourceTable wide = new ResourceTable(0x7f, "app", typeNames());
        StringBuilder japanese = new StringBuilder();
        for (int i = 0; i < 50; i++) japanese.append('名');
        wide.put(0x7f060001, japanese.toString(), ResourceTable.ANY, ResourceTable.COLOR, 0);
        assertThrows("50 characters are 150 bytes of UTF-8", IllegalArgumentException.class, wide::bytes);
    }
}
