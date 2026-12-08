package app.czyeru.extension.battlecats;

import android.annotation.TargetApi;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.opengl.GLSurfaceView;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.util.Log;
import android.view.PixelCopy;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.io.OutputStream;

/** Screenshot button and text notes for the Equip screen. Never reads or changes the real deck. */
@SuppressWarnings("unused")
public final class DeckToolsOverlay {
    private static final String SCENE = "AdptionInit_E";
    private static final String NOTES_KEY = "deck.notes";

    /** UI thread only. */
    private static OverlayKit.Panel panel;
    private static boolean capturing;

    private DeckToolsOverlay() {
    }

    public static void init() {
        try {
            BattleCatsBridge.register(new BattleCatsBridge.Listener() {
                @Override
                public void onScene(String scene) {
                    update(scene);
                }
            });
        } catch (Throwable t) {
            Log.w(OverlayKit.TAG, "Deck tools init", t);
        }
    }

    private static void update(String scene) {
        if (panel != null) {
            panel.remove();
            panel = null;
        }
        Activity a = BattleCatsBridge.activity();
        if (a == null || !SCENE.equals(scene)) return;
        panel = new OverlayKit.Panel(a, "deck", "Deck", true, 0);
        panel.body.addView(OverlayKit.button(a, "Screenshot", () -> capture(a)));
        panel.body.addView(OverlayKit.button(a, "Notes", () -> showNotes(a)));
        panel.show();
    }

    // Screenshot.

    /** Copies only the game's own surface, so the overlay is not in the picture. */
    @TargetApi(26) // The game needs API 32.
    private static void capture(Activity a) {
        GLSurfaceView view = OverlayKit.gameView(a);
        if (capturing || view == null) return;
        if (view.getWidth() <= 0 || view.getHeight() <= 0) {
            toast(a, "The game is not ready for a screenshot.");
            return;
        }
        Bitmap full = Bitmap.createBitmap(view.getWidth(), view.getHeight(), Bitmap.Config.ARGB_8888);
        capturing = true;
        try {
            PixelCopy.request(view, full, result -> {
                if (result == PixelCopy.SUCCESS) {
                    save(a, full);
                } else {
                    capturing = false;
                    toast(a, "Screenshot failed (" + result + ").");
                }
            }, new Handler(Looper.getMainLooper()));
        } catch (Throwable t) {
            capturing = false;
            Log.w(OverlayKit.TAG, "PixelCopy", t);
            toast(a, "Screenshot failed.");
        }
    }

    private static void save(Activity a, Bitmap full) {
        new Thread(() -> {
            Uri saved = null;
            try {
                saved = write(a.getContentResolver(), cropTo16By9(full));
            } catch (Throwable t) {
                Log.w(OverlayKit.TAG, "Saving the screenshot", t);
            }
            Uri uri = saved;
            BattleCatsBridge.runOnUi(() -> {
                capturing = false;
                if (uri == null) toast(a, "Could not save the screenshot.");
                else if (!a.isFinishing() && !a.isDestroyed()) offerShare(a, uri);
            });
        }, "BattleCatsScreenshot").start();
    }

    /**
     * Removes the side bars on screens wider than 16:9. Centred bars are an inference: the native
     * code decides the layout and does not report it.
     */
    private static Bitmap cropTo16By9(Bitmap full) {
        int width = full.getHeight() * 16 / 9;
        if (full.getWidth() <= width) return full;
        return Bitmap.createBitmap(full, (full.getWidth() - width) / 2, 0, width, full.getHeight());
    }

    private static Uri write(ContentResolver resolver, Bitmap picture) throws IOException {
        ContentValues values = new ContentValues();
        values.put(MediaStore.Images.Media.DISPLAY_NAME,
                "BattleCats_" + System.currentTimeMillis() + ".png");
        values.put(MediaStore.Images.Media.MIME_TYPE, "image/png");
        values.put(MediaStore.Images.Media.RELATIVE_PATH,
                Environment.DIRECTORY_PICTURES + "/Battle Cats");
        values.put(MediaStore.Images.Media.IS_PENDING, 1);
        Uri uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
        if (uri == null) throw new IOException("MediaStore refused the picture");
        try {
            try (OutputStream out = resolver.openOutputStream(uri)) {
                if (out == null || !picture.compress(Bitmap.CompressFormat.PNG, 100, out)) {
                    throw new IOException("Could not write the picture");
                }
            }
            ContentValues done = new ContentValues();
            done.put(MediaStore.Images.Media.IS_PENDING, 0);
            resolver.update(uri, done, null, null);
            return uri;
        } catch (Throwable t) {
            resolver.delete(uri, null, null);
            throw t;
        }
    }

    private static void offerShare(Activity a, Uri uri) {
        dialog(a).setTitle("Saved to Pictures/Battle Cats")
                .setPositiveButton("Share", (d, w) -> OverlayKit.guarded(() -> {
                    Intent send = new Intent(Intent.ACTION_SEND);
                    send.setType("image/png");
                    send.putExtra(Intent.EXTRA_STREAM, uri);
                    send.setClipData(ClipData.newRawUri(null, uri));
                    send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    a.startActivity(Intent.createChooser(send, "Share deck"));
                }))
                .setNegativeButton("Close", null)
                .show();
    }

    // Notes.

    private static void showNotes(Activity a) {
        JSONArray notes;
        try {
            notes = load(a);
        } catch (JSONException e) {
            // Saving now would replace notes that may still be recoverable.
            Log.w(OverlayKit.TAG, "Deck notes", e);
            toast(a, "The saved notes cannot be read. They were left unchanged.");
            return;
        }
        String[] names = new String[notes.length()];
        for (int i = 0; i < names.length; i++) {
            JSONObject note = notes.optJSONObject(i);
            names[i] = note == null ? "?" : note.optString("name");
        }
        dialog(a).setTitle(names.length == 0 ? "No deck notes yet" : "Deck notes")
                .setItems(names, (d, which) -> OverlayKit.guarded(() -> edit(a, notes, which)))
                .setPositiveButton("New", (d, w) -> OverlayKit.guarded(() -> edit(a, notes, -1)))
                .setNegativeButton("Close", null)
                .show();
    }

    /** @param index the note to change, or -1 for a new one. */
    private static void edit(Activity a, JSONArray notes, int index) {
        JSONObject old = index < 0 ? null : notes.optJSONObject(index);
        EditText name = field(a, "Name", old == null ? "" : old.optString("name"));
        name.setSingleLine(true);
        EditText text = field(a, "Cats, order, combos, ...", old == null ? "" : old.optString("text"));
        text.setMinLines(3);
        LinearLayout body = new LinearLayout(a);
        body.setOrientation(LinearLayout.VERTICAL);
        int pad = OverlayKit.dp(a, 16);
        body.setPadding(pad, 0, pad, 0);
        body.addView(name);
        body.addView(text);
        ScrollView scroll = new ScrollView(a);
        scroll.addView(body);

        AlertDialog.Builder builder = dialog(a).setTitle(index < 0 ? "New deck note" : "Deck note")
                .setView(scroll)
                .setPositiveButton("Save", null)
                .setNegativeButton("Cancel", null);
        if (index >= 0) builder.setNeutralButton("Delete", null);
        AlertDialog shown = builder.create();
        shown.setCanceledOnTouchOutside(false);
        shown.show();
        // Set here so that an empty name does not close the dialog and lose the text.
        shown.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> OverlayKit.guarded(() -> {
            String title = name.getText().toString().trim();
            if (title.isEmpty()) {
                name.setError("Enter a name");
                return;
            }
            try {
                JSONObject note = new JSONObject();
                note.put("name", title);
                note.put("text", text.getText().toString());
                if (index < 0) notes.put(note);
                else notes.put(index, note);
            } catch (JSONException e) {
                throw new IllegalStateException(e);
            }
            store(a, notes);
            shown.dismiss();
            showNotes(a);
        }));
        if (index < 0) return;
        shown.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(v -> OverlayKit.guarded(() ->
                dialog(a).setTitle("Delete this note?")
                        .setPositiveButton("Delete", (d, w) -> OverlayKit.guarded(() -> {
                            notes.remove(index);
                            store(a, notes);
                            shown.dismiss();
                            showNotes(a);
                        }))
                        .setNegativeButton("Cancel", null)
                        .show()));
    }

    private static EditText field(Context c, String hint, String value) {
        EditText e = new EditText(c);
        e.setHint(hint);
        e.setText(value);
        // The game is landscape. Without this the keyboard covers the whole dialog.
        e.setImeOptions(EditorInfo.IME_FLAG_NO_EXTRACT_UI);
        return e;
    }

    private static JSONArray load(Context c) throws JSONException {
        return new JSONArray(OverlayKit.prefs(c).getString(NOTES_KEY, "[]"));
    }

    private static void store(Context c, JSONArray notes) {
        OverlayKit.prefs(c).edit().putString(NOTES_KEY, notes.toString()).apply();
    }

    private static AlertDialog.Builder dialog(Activity a) {
        return new AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert);
    }

    private static void toast(Context c, String message) {
        Toast.makeText(c, message, Toast.LENGTH_LONG).show();
    }
}
