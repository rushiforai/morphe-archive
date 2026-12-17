package app.template.extension.zalo.notes;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;

import app.template.extension.zalo.chat.richtext.RichTextParser;

/**
 * The notes section of a settings backup, next to {@code "files"}:
 * <pre>{@code "notes":{"<account id>":{"<conversation uid>":{"text":"..","styles":"..","updatedAt":123}}}}</pre>
 * {@code styles} (rtf params as a string) is left out for a plain note. Old versions of the app read only
 * {@code "files"} and ignore this section, and a backup without it restores no notes. Pure Java (own JSON
 * writer and reader), so the shape is unit tested on the JVM.
 */
public final class NoteBackup {
    private NoteBackup() { }

    /** A parsed section: the notes that are usable, and how many entries were left out. */
    public static final class Section {
        /** Note by {@link NoteCodec#key} in the stored order. */
        public final Map<String, Note> notes = new LinkedHashMap<>();
        public int skipped;
    }

    /** The section's JSON object for {@code notes} (keyed by {@link NoteCodec#key}); blank notes and malformed keys are left out. */
    public static String toJson(Map<String, Note> notes) {
        Map<String, Map<String, Note>> byAccount = new TreeMap<>();
        for (Map.Entry<String, Note> entry : notes.entrySet()) {
            String account = NoteCodec.accountOf(entry.getKey());
            Note note = entry.getValue();
            if (account == null || note == null || note.isBlank()) continue;
            byAccount.computeIfAbsent(account, ignored -> new TreeMap<>()).put(NoteCodec.uidOf(entry.getKey()), note);
        }
        StringBuilder out = new StringBuilder("{");
        boolean firstAccount = true;
        for (Map.Entry<String, Map<String, Note>> account : byAccount.entrySet()) {
            if (!firstAccount) out.append(',');
            firstAccount = false;
            out.append(NoteCodec.quoted(account.getKey())).append(":{");
            boolean firstNote = true;
            for (Map.Entry<String, Note> note : account.getValue().entrySet()) {
                if (!firstNote) out.append(',');
                firstNote = false;
                out.append(NoteCodec.quoted(note.getKey())).append(':').append(NoteCodec.encode(note.getValue()));
            }
            out.append('}');
        }
        return out.append('}').toString();
    }

    /** Parses a section object; a malformed document gives an empty result, a malformed entry is skipped and counted. */
    public static Section fromJson(String json) {
        Section section = new Section();
        Object root;
        try {
            root = new RichTextParser.JsonReader(json == null ? "" : json).readDocument();
        } catch (IllegalArgumentException malformed) {
            return section;
        }
        if (!(root instanceof Map)) return section;
        for (Map.Entry<?, ?> account : ((Map<?, ?>) root).entrySet()) {
            if (!(account.getKey() instanceof String) || !(account.getValue() instanceof Map)) {
                section.skipped++;
                continue;
            }
            for (Map.Entry<?, ?> entry : ((Map<?, ?>) account.getValue()).entrySet()) {
                String key = entry.getKey() instanceof String ? NoteCodec.key((String) account.getKey(), (String) entry.getKey()) : null;
                Note note = key == null || !(entry.getValue() instanceof Map) ? null : NoteCodec.fromMap((Map<?, ?>) entry.getValue());
                if (note == null || note.isBlank()) section.skipped++;
                else section.notes.put(key, note);
            }
        }
        return section;
    }
}
