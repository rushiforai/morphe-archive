package app.morphe.extension.swiftkey.mods.settings;

import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ModSearchIndexTest {

    private static boolean containsId(List<ModSearchIndex.Entry> results, String id) {
        for (ModSearchIndex.Entry e : results) {
            if (id.equals(e.id)) return true;
        }
        return false;
    }

    @Test
    public void russianQueriesMatchExpectedFeatures() {
        assertTrue(containsId(ModSearchIndex.search("стекло"), "liquid_glass"));
        assertTrue(containsId(ModSearchIndex.search("зоны жестов"), "gesture_zones"));
        assertTrue(containsId(ModSearchIndex.search("бесшовные"), "seamless_borders"));
        assertTrue(containsId(ModSearchIndex.search("подсказки"), "top_bars"));
        ModSearchIndex.Entry topBars = ModSearchIndex.all().stream()
                .filter(e -> "top_bars".equals(e.id)).findFirst().orElseThrow();
        assertEquals(ModSearchIndex.SECTION_TOOLBAR, topBars.section);
        assertTrue(containsId(ModSearchIndex.search("пробел"), "spacebar_swipe"));
        assertTrue(containsId(ModSearchIndex.search("микрофон"), "gigaam_voice"));
    }

    @Test
    public void englishQueriesMatchExpectedFeatures() {
        assertTrue(containsId(ModSearchIndex.search("liquid glass"), "liquid_glass"));
        assertTrue(containsId(ModSearchIndex.search("gesture"), "gesture_zones"));
        assertTrue(containsId(ModSearchIndex.search("seamless"), "seamless_borders"));
        assertTrue(containsId(ModSearchIndex.search("spacebar"), "spacebar_swipe"));
        assertTrue(containsId(ModSearchIndex.search("candidate"), "top_bars"));
        assertTrue(containsId(ModSearchIndex.search("backup"), "backup_reset"));
    }

    @Test
    public void caseInsensitiveAndMultiWordQueriesWork() {
        assertTrue(containsId(ModSearchIndex.search("LIQUID GLASS"), "liquid_glass"));
        assertTrue(containsId(ModSearchIndex.search("Зоны Жестов"), "gesture_zones"));
        assertTrue(containsId(ModSearchIndex.search("цвета акцент"), "theme_studio"));
        assertTrue(containsId(ModSearchIndex.search("keys cafe wave"), "keys_cafe"));
    }

    @Test
    public void emptyAndUnknownQueriesReturnEmptyList() {
        assertTrue(ModSearchIndex.search(null).isEmpty());
        assertTrue(ModSearchIndex.search("").isEmpty());
        assertTrue(ModSearchIndex.search("   ").isEmpty());
        assertTrue(ModSearchIndex.search("zzzyyyxxx_no_such_feature").isEmpty());
        assertFalse(ModSearchIndex.all().isEmpty());
    }
}
