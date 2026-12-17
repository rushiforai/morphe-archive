package app.template.extension.zalo.notes;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * How notes from a backup join the notes on this device: per key (account and conversation) the note
 * with the newer {@code updatedAt} wins, a tie keeps the local note, and a note present on one side only
 * is kept. Android-free.
 */
public final class NoteMerge {
    private NoteMerge() { }

    /**
     * The entries of {@code incoming} that must be written to {@code local}: those absent there or newer than
     * the local note. Blank incoming notes are never written. {@code local} and {@code incoming} are not changed.
     */
    public static Map<String, Note> toWrite(Map<String, Note> local, Map<String, Note> incoming) {
        Map<String, Note> write = new LinkedHashMap<>();
        for (Map.Entry<String, Note> entry : incoming.entrySet()) {
            Note note = entry.getValue();
            if (note == null || note.isBlank() || NoteCodec.accountOf(entry.getKey()) == null) continue;
            Note current = local.get(entry.getKey());
            if (current == null || note.updatedAt > current.updatedAt) write.put(entry.getKey(), note);
        }
        return write;
    }
}
