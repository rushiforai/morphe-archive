package app.template.extension.zalo.notes;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.LinkedHashMap;
import java.util.Map;

import org.junit.Test;

public class NoteBackupTest {
    private static final String STYLES = "{\"styles\":[{\"start\":0,\"len\":2,\"st\":\"b\"}],\"ver\":0}";

    @Test
    public void sectionIsGroupedByAccountThenConversation() {
        Map<String, Note> notes = new LinkedHashMap<>();
        notes.put("200:group_9", new Note("g", null, 3L));
        notes.put("100:7", new Note("hi \"you\"", STYLES, 1L));
        notes.put("100:5", new Note("five", null, 2L));
        assertEquals("{\"100\":{\"5\":{\"text\":\"five\",\"updatedAt\":2},"
            + "\"7\":{\"text\":\"hi \\\"you\\\"\",\"styles\":" + NoteCodec.quoted(STYLES) + ",\"updatedAt\":1}},"
            + "\"200\":{\"group_9\":{\"text\":\"g\",\"updatedAt\":3}}}", NoteBackup.toJson(notes));
    }

    @Test
    public void sectionRoundTrips() {
        Map<String, Note> notes = new LinkedHashMap<>();
        notes.put("100:7", new Note("line one\nline two 😀", STYLES, 1_765_000_000_123L));
        notes.put("100:group_9", new Note("g", null, 2L));
        notes.put("200:7", new Note("other account", null, 3L));
        NoteBackup.Section section = NoteBackup.fromJson(NoteBackup.toJson(notes));
        assertEquals(0, section.skipped);
        assertEquals(notes, section.notes);
    }

    @Test
    public void blankNotesAndBadKeysAreNotExported() {
        Map<String, Note> notes = new LinkedHashMap<>();
        notes.put("1:a", new Note("  ", null, 1L));
        notes.put("no-colon", new Note("x", null, 1L));
        assertEquals("{}", NoteBackup.toJson(notes));
        assertEquals("{}", NoteBackup.toJson(new LinkedHashMap<>()));
    }

    @Test
    public void badEntriesAreSkippedAndCounted() {
        String json = "{\"1\":{\"ok\":{\"text\":\"fine\",\"updatedAt\":5},"
            + "\"noText\":{\"updatedAt\":5},\"blank\":{\"text\":\" \",\"updatedAt\":5},\"notObject\":3},\"2\":\"nope\"}";
        NoteBackup.Section section = NoteBackup.fromJson(json);
        assertEquals(1, section.notes.size());
        assertEquals("fine", section.notes.get("1:ok").text);
        assertEquals(4, section.skipped);
    }

    @Test
    public void malformedDocumentGivesAnEmptySection() {
        for (String json : new String[] { null, "", "{", "[]", "\"x\"" }) {
            NoteBackup.Section section = NoteBackup.fromJson(json);
            assertTrue(json, section.notes.isEmpty());
        }
    }
}
