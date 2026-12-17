package app.template.extension.zalo.notes;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.util.LinkedHashMap;
import java.util.Map;

import org.junit.Test;

public class NoteMergeTest {
    private static Note note(String text, long updatedAt) {
        return new Note(text, null, updatedAt);
    }

    private static Map<String, Note> map(Object... entries) {
        Map<String, Note> map = new LinkedHashMap<>();
        for (int index = 0; index < entries.length; index += 2) map.put((String) entries[index], (Note) entries[index + 1]);
        return map;
    }

    @Test
    public void newerIncomingNoteWins() {
        Note newer = note("backup", 200);
        Map<String, Note> write = NoteMerge.toWrite(map("1:a", note("local", 100)), map("1:a", newer));
        assertEquals(1, write.size());
        assertSame(newer, write.get("1:a"));
    }

    @Test
    public void olderOrEqualIncomingNoteLoses() {
        Map<String, Note> local = map("1:a", note("local", 100), "1:b", note("local", 100));
        Map<String, Note> write = NoteMerge.toWrite(local, map("1:a", note("old", 99), "1:b", note("same time", 100)));
        assertTrue(write.isEmpty());
    }

    @Test
    public void noteOnOneSideOnlyIsKept() {
        Note onlyInBackup = note("backup only", 5);
        Map<String, Note> local = map("1:local", note("local only", 1));
        Map<String, Note> write = NoteMerge.toWrite(local, map("1:backup", onlyInBackup));
        // The backup-only note is added; the local-only one is not in the write set, so the store keeps it.
        assertEquals(1, write.size());
        assertSame(onlyInBackup, write.get("1:backup"));
        assertEquals(1, local.size());
    }

    @Test
    public void accountsAreMergedSeparately() {
        Map<String, Note> write = NoteMerge.toWrite(map("1:a", note("one", 100), "2:a", note("two", 100)),
            map("1:a", note("older", 50), "2:a", note("newer", 150)));
        assertEquals(1, write.size());
        assertEquals("newer", write.get("2:a").text);
    }

    @Test
    public void blankAndMalformedIncomingEntriesAreIgnored() {
        Map<String, Note> write = NoteMerge.toWrite(map(), map("1:a", note("  \n", 9), "broken", note("x", 9), "1:b", null));
        assertTrue(write.isEmpty());
    }
}
