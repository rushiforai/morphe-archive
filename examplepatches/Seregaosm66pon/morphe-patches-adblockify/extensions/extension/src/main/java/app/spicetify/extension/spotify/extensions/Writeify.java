package app.spicetify.extension.spotify.extensions;

import android.content.Context;
import android.text.InputFilter;
import android.text.InputType;
import android.widget.EditText;
import android.widget.LinearLayout;
import app.spicetify.extension.spotify.settings.SpotifySheet;
import app.spicetify.extension.spotify.settings.SpotifyStyle;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * Writeify, after the desktop extension in rxri/spicetify-extensions: a note on a song or an artist,
 * written and read from its menu. The notes stay on the phone. Saving an empty note deletes it, where
 * desktop keeps an empty one.
 */
final class Writeify extends Port {
    static final String ID = "writeify";
    private static final int MAX = 500;
    static final int MAX_LENGTH = 2000;
    static final LocalData NOTES = new LocalData(ID, MAX, false);
    private static final String TEXT = "text";
    private static final String NAME = "name";
    private static final String BY = "by";
    private static final int PREVIEW = 80;

    Writeify() {
        super(ID, "rxri/spicetify-extensions/writeify/writeify.js", "Writeify",
                "Write notes on songs and artists from their menus. Notes stay on this phone.");
    }

    @Override
    List<Action> trackActions(String uri) {
        return uri.startsWith("spotify:track:") || uri.startsWith("spotify:local:")
                ? noteActions(uri) : Collections.emptyList();
    }

    @Override
    List<Action> artistActions(String uri) {
        return uri.startsWith("spotify:artist:") ? noteActions(uri) : Collections.emptyList();
    }

    private static List<Action> noteActions(String uri) {
        Context context = Extensions.appContext();
        if (context == null) return Collections.emptyList();
        return Collections.singletonList(new Action(NOTES.get(context, uri) == null ? "Add note" : "Edit note",
                activity -> edit(activity, uri, () -> {})));
    }

    /** The note's sheet. {@code changed} runs after a save. */
    private static void edit(Context context, String uri, Runnable changed) {
        JSONObject note = NOTES.get(context, uri);
        String[] label = note == null ? ExtensionMenus.label(uri)
                : new String[] {note.optString(NAME), note.optString(BY, null)};
        EditText input = new EditText(context);
        input.setHint("Your note");
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE
                | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        SpotifyStyle.style(input);
        input.setMaxLines(8);
        input.setFilters(new InputFilter[] {new InputFilter.LengthFilter(MAX_LENGTH)});
        input.setText(note == null ? "" : note.optString(TEXT));
        SpotifySheet sheet = new SpotifySheet(context, "Note", label[1] == null ? label[0] : label[0] + " by " + label[1]);
        sheet.view(input)
                .primary("Save", () -> {
                    boolean[] saved = {false};
                    Skips.tap(ID, () -> saved[0] = save(context, uri, input.getText().toString().trim(), label));
                    if (!saved[0]) {
                        // The sheet stays open, so the words aren't lost. Android shows an error only on a focused field.
                        input.requestFocus();
                        input.setError("Couldn't save: " + MAX + " notes is the most this keeps.");
                        return false;
                    }
                    Skips.tap(ID, changed);
                    return true;
                })
                .secondary("Cancel")
                .show();
        sheet.setCanceledOnTouchOutside(false); // a stray tap would lose what was typed
    }

    /** False when there's no room for a new note. */
    private static boolean save(Context context, String uri, String text, String[] label) {
        if (text.isEmpty()) {
            NOTES.remove(context, uri);
            return true;
        }
        try {
            return NOTES.put(context, uri, new JSONObject().put(TEXT, text).put(NAME, label[0]).put(BY, label[1]));
        } catch (JSONException impossible) {
            throw new IllegalStateException(impossible);
        }
    }

    @Override
    void settingsRows(LinearLayout rows, LinearLayout whileOn) {
        LinearLayout holder = SpotifyStyle.column(rows.getContext());
        rows.addView(holder);
        draw(holder);
    }

    private static void draw(LinearLayout holder) {
        Context context = holder.getContext();
        holder.removeAllViews();
        SpotifyStyle.actionRow(holder, "Your notes", LocalData.count(NOTES.all(context).size(), "note"),
                view -> Skips.tap(ID, () -> list(context, () -> draw(holder))));
        LocalData.clearRow(holder, ID, "Delete all notes", "Every note you've written will be deleted.", () -> {
            NOTES.clear(context);
            draw(holder);
        });
    }

    /** The notes, the latest first. A tap opens one. */
    private static void list(Context context, Runnable changed) {
        SpotifySheet sheet = new SpotifySheet(context, "Your notes", null);
        LinearLayout rows = SpotifyStyle.column(sheet.getContext());
        listRows(rows, changed);
        sheet.scrolling(rows).secondary("Close").show();
    }

    private static void listRows(LinearLayout rows, Runnable changed) {
        Context context = rows.getContext();
        rows.removeAllViews();
        List<Map.Entry<String, JSONObject>> notes = new ArrayList<>(NOTES.all(context).entrySet());
        Collections.reverse(notes);
        if (notes.isEmpty()) SpotifyStyle.infoRow(rows, "No notes yet", "Write one from a song's or artist's menu.");
        for (Map.Entry<String, JSONObject> entry : notes) {
            JSONObject note = entry.getValue();
            String by = note.optString(BY);
            String text = note.optString(TEXT).replace('\n', ' ');
            SpotifyStyle.actionRow(rows, note.optString(NAME) + (by.isEmpty() ? "" : " by " + by),
                    text.length() <= PREVIEW ? text : text.substring(0, PREVIEW) + "…",
                    view -> Skips.tap(ID, () -> edit(context, entry.getKey(), () -> {
                        listRows(rows, changed);
                        changed.run();
                    })));
        }
    }
}
