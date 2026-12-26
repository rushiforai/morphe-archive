package dev.jason.gboardpatches.extension.clipboard;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.List;

import org.junit.Test;

public final class GboardClipboardSearchViewTest {
    @Test public void filterEntriesMatchesCaseInsensitivelySkipsBlanksAndLimits() {
        List<String> entries = Arrays.asList("Hello World", "hello again", "  ", null, "Other note");
        assertEquals(Arrays.asList("Hello World", "hello again"), GboardClipboardSearchView.filterEntries(entries, "HELLO", 10));
        assertEquals(Arrays.asList("Hello World"), GboardClipboardSearchView.filterEntries(entries, "", 1));
        assertTrue(GboardClipboardSearchView.filterEntries(entries, "zzz", 10).isEmpty());
        assertTrue(GboardClipboardSearchView.filterEntries(null, "x", 10).isEmpty());
    }
}
