package app.zaxor.extension.zalo.update;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.List;

import org.junit.Test;

public class ChangelogTest {
    private static final String NOTES = "## [1.9.0](https://github.com/x/y/compare/v1.8.0...v1.9.0) (2026-11-29)\n\n"
        + "### ✨ New Features\n\n"
        + "* **zalo:** add Liquid glass navigation bar patch ([af52017](https://github.com/x/y/commit/af52017f91b3))\n"
        + "* **zalo:** `Rich text` toolbar (#42)\n\n"
        + "### 🐛 Bug Fixes\n\n"
        + "* crash on [start](https://example.com)\n\n"
        + "### Performance Improvements\n\n"
        + "* faster list\n\n"
        + "### Known issues\n\n"
        + "* video save is slow\n\n"
        + "### 🚀 Updated App Support\n\n"
        + "* **zalo:** support 26.12.01\n\n"
        + "### Chores\n\n"
        + "* bump\n\n"
        + "### Empty\n";

    @Test
    public void sectionsAndItems() {
        List<Changelog.Section> sections = Changelog.parse(NOTES);
        assertEquals(6, sections.size());
        assertEquals(Changelog.Kind.FEAT, sections.get(0).kind);
        assertEquals(2, sections.get(0).items.size());
        Changelog.Item first = sections.get(0).items.get(0);
        assertEquals("zalo", first.scope);
        assertEquals("add Liquid glass navigation bar patch", first.text);
        assertEquals("Rich text toolbar", sections.get(0).items.get(1).text);
        assertEquals(Changelog.Kind.FIX, sections.get(1).kind);
        assertNull(sections.get(1).items.get(0).scope);
        assertEquals("crash on start", sections.get(1).items.get(0).text);
        assertEquals(Changelog.Kind.PERF, sections.get(2).kind);
        assertEquals(Changelog.Kind.WARN, sections.get(3).kind);
        assertEquals(Changelog.Kind.APP, sections.get(4).kind);
        assertEquals("support 26.12.01", sections.get(4).items.get(0).text);
        assertEquals(Changelog.Kind.OTHER, sections.get(5).kind);
        assertEquals("Chores", sections.get(5).heading);
    }

    @Test
    public void emptyNotes() {
        assertTrue(Changelog.parse("").isEmpty());
        assertTrue(Changelog.parse(null).isEmpty());
        assertTrue(Changelog.parse("## [1.0.0](x) (2026-01-01)").isEmpty());
    }

    @Test public void wrappedLinesAreBoundedAndReferencesRemainReadable() {
        StringBuilder notes = new StringBuilder("### Fixes\n* **UI:** [open](https://example.org) (#12) (abc1234, deadbee)\n");
        for (int n = 0; n < 600; n++) notes.append("more content\n");
        notes.append("* keep (draft) [unfinished\n");
        List<Changelog.Item> items = Changelog.parse(notes.toString()).get(0).items;
        assertEquals("UI", items.get(0).scope);
        assertTrue(items.get(0).text.startsWith("open more"));
        assertTrue(items.get(0).text.length() <= 4096);
        assertEquals("keep (draft) [unfinished", items.get(1).text);
    }
}
