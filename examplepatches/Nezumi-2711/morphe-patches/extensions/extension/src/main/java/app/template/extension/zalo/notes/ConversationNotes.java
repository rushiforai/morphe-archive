package app.template.extension.zalo.notes;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.LinkedHashMap;
import java.util.Map;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.shared.ZaloEnv;

/**
 * The private notes of the "Conversation notes" patch, in their own preferences file ({@value #FILE}, not
 * {@code nezumi_settings}): one entry per note, key {@code <account id>:<conversation uid>}, value the
 * {@link NoteCodec} JSON. Local only. A note is addressed by the account that was signed in when its
 * editor opened, so switching account never files a note under the wrong one.
 */
public final class ConversationNotes {
    private ConversationNotes() { }

    private static final String TAG = "ConversationNotes";
    static final String FILE = "nezumi_notes";
    /** Longest note the editor accepts (UTF-16 units), to keep one preferences entry small. */
    public static final int MAX_LENGTH = 20_000;

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    /** The key of {@code uid}'s note for the signed-in account; null when the account is unknown. */
    public static String keyFor(String uid) {
        return NoteCodec.key(ZaloEnv.currentAccount(Patch.CONVERSATION_NOTES), uid);
    }

    /** The stored note for {@code key}, or null when there is none (or it is unreadable). */
    public static Note get(Context context, String key) {
        if (context == null || key == null) return null;
        try {
            Note note = NoteCodec.decode(prefs(context).getString(key, null));
            return note == null || note.isBlank() ? null : note;
        } catch (RuntimeException failure) {
            NezumiLog.swallowedOnce(Patch.CONVERSATION_NOTES, TAG, "note unreadable", failure);
            return null;
        }
    }

    /** True when {@code key} has a non-blank note. */
    public static boolean has(Context context, String key) {
        return get(context, key) != null;
    }

    /** Stores {@code note} under {@code key}; a blank note deletes the entry instead. */
    public static void put(Context context, String key, Note note) {
        if (context == null || key == null) return;
        if (note == null || note.isBlank()) {
            remove(context, key);
            return;
        }
        prefs(context).edit().putString(key, NoteCodec.encode(note)).apply();
    }

    public static void remove(Context context, String key) {
        if (context == null || key == null) return;
        prefs(context).edit().remove(key).apply();
    }

    /** Every readable note by key, for the backup. */
    public static Map<String, Note> all(Context context) {
        Map<String, Note> notes = new LinkedHashMap<>();
        if (context == null) return notes;
        for (Map.Entry<String, ?> entry : prefs(context).getAll().entrySet()) {
            if (!(entry.getValue() instanceof String)) continue;
            Note note = NoteCodec.decode((String) entry.getValue());
            if (note != null && !note.isBlank() && NoteCodec.accountOf(entry.getKey()) != null) notes.put(entry.getKey(), note);
        }
        return notes;
    }

    /**
     * Merges {@code incoming} (a backup's notes) into the store, per key keeping the note with the newer
     * {@code updatedAt}; notes on one side only stay. Returns how many notes were written.
     */
    public static int merge(Context context, Map<String, Note> incoming) {
        if (context == null || incoming == null || incoming.isEmpty()) return 0;
        Map<String, Note> write = NoteMerge.toWrite(all(context), incoming);
        if (write.isEmpty()) return 0;
        SharedPreferences.Editor editor = prefs(context).edit();
        for (Map.Entry<String, Note> entry : write.entrySet()) editor.putString(entry.getKey(), NoteCodec.encode(entry.getValue()));
        editor.commit();
        return write.size();
    }
}
