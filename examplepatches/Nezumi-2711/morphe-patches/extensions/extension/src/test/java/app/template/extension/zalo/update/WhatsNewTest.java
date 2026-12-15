package app.template.extension.zalo.update;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.Test;

import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.settings.SearchIndex;

public class WhatsNewTest {
    @Test
    public void registryIsWellFormed() {
        assertFalse(WhatsNew.ALL.isEmpty());
        Set<String> ids = new HashSet<>();
        for (WhatsNew.Entry entry : WhatsNew.ALL) {
            String name = "entry " + entry.id;
            assertNotNull(name, entry.id);
            assertTrue(name + ": duplicate id", ids.add(entry.id));
            assertNotNull(name + ": mock", entry.mock);
            assertNotNull(name + ": icon", entry.icon);
            for (boolean vi : new boolean[] { true, false }) {
                assertFalse(name + ": title", entry.title(vi).trim().isEmpty());
                assertFalse(name + ": body", entry.body(vi).trim().isEmpty());
            }
            if (entry.settingsKey != null) {
                assertTrue(name + ": unknown settings key " + entry.settingsKey, SearchIndex.has(entry.settingsKey));
            }
            assertTrue(name + ": 1 to 3 steps", entry.steps.size() >= 1 && entry.steps.size() <= 3);
            if (entry.patchId != null) {
                boolean known = false;
                for (Patch patch : Patch.values()) known |= patch.id.equals(entry.patchId);
                assertTrue(name + ": unknown patch id " + entry.patchId, known);
            }
            for (WhatsNew.Step step : entry.steps) {
                WhatsNew.Mock screen = entry.mockOf(step);
                if (step.compare) {
                    assertTrue(name + ": a compare step spotlights nothing", step.slot == null);
                } else {
                    assertTrue(name + ": slot " + step.slot + " not on " + screen, screen.slots.contains(step.slot));
                }
                assertFalse(name + ": caption", step.caption(true).trim().isEmpty());
                assertFalse(name + ": caption", step.caption(false).trim().isEmpty());
            }
        }
    }

    @Test
    public void carouselKeepsTheNewest() {
        List<WhatsNew.Entry> entries = new ArrayList<>();
        for (int i = 0; i < WhatsNewPrompt.MAX_ENTRIES + 3; i++) {
            entries.add(new WhatsNew.Entry("e" + i, "search", null, WhatsNew.Mock.PICKER, "t", "t", "b", "b"));
        }
        List<WhatsNew.Entry> shown = WhatsNewPrompt.newest(entries);
        assertEquals(WhatsNewPrompt.MAX_ENTRIES, shown.size());
        assertEquals("e0", shown.get(0).id);
        assertEquals(2, WhatsNewPrompt.newest(entries.subList(0, 2)).size());
    }
}
