package app.hushmessenger.extension;

import android.content.Context;
import android.content.Intent;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

/**
 * The rows under Use system emoji for an emoji font of your own (#255): its status, Choose and Remove. The picked file is
 * checked to load in Android and to have emoji before its copy replaces the old one. A copy outlives the page that
 * started it, so its state is process-wide and it comes back to whichever page shows the rows then. One per settings page.
 */
final class EmojiFontRow {
    /** A picker's provider can stall, so a copy that hasn't finished by then is given up and Choose works again. */
    static int copyTimeoutMillis = 120_000;
    /** The copy running now, if any, one at a time. Main thread only. */
    private static Job job;
    /** Whether Remove is still on the font save thread. Main thread only. */
    private static boolean removing;
    private static java.lang.ref.WeakReference<EmojiFontRow> shown = new java.lang.ref.WeakReference<>(null);
    private final SettingsActivity page;
    private TextView status;
    private Button choose, remove;

    EmojiFontRow(SettingsActivity page) {
        this.page = page;
    }

    void addTo(LinearLayout content) {
        SettingsUi ui = page.ui;
        SettingsText text = page.text;
        shown = new java.lang.ref.WeakReference<>(this);
        ui.add(content, ui.text(text.get("emoji_font"), 14, ui.text, true), 12);
        status = ui.text("", 13, ui.muted, false);
        status.setTag("emoji_font_status");
        status.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        ui.add(content, status, 8);
        choose = ui.button(text.get("emoji_font_choose"));
        choose.setTag("emoji_font_choose");
        choose.setOnClickListener(view -> pick());
        ui.add(content, choose, 8);
        remove = ui.destructiveButton(text.get("emoji_font_remove"));
        remove.setTag("emoji_font_remove");
        remove.setOnClickListener(view -> remove());
        ui.add(content, remove, 8);
        ui.add(content, ui.text(text.get("emoji_font_help"), 13, ui.muted, false), 8);
        refresh();
    }

    void refresh() {
        page.updateRestartRow();
        if (status == null) return;
        SettingsText text = page.text;
        boolean busy = job != null;
        String name = Settings.preferences.getString(OwnEmojiFont.NAME_KEY, "");
        boolean copy = OwnEmojiFont.file(page).isFile();
        String line = busy ? text.get("font_file_copying")
            : name.isEmpty() ? text.get("emoji_font_none", OwnEmojiFont.MAX_MEGABYTES)
            : !copy ? text.get("emoji_font_missing", name) : text.get("emoji_font_using", name);
        if (!line.contentEquals(status.getText())) status.setText(line);
        choose.setEnabled(!busy && !removing);
        remove.setEnabled(!busy && !removing);
        // A copy no name points at still gets a way out.
        remove.setVisibility(!name.isEmpty() || copy ? View.VISIBLE : View.GONE);
    }

    /** The system picker for a font file, asked for the way Use your own font asks. No storage permission is needed. */
    private void pick() {
        if (job != null || removing) return;
        Intent picker = new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*")
            .putExtra(Intent.EXTRA_MIME_TYPES, FontFileRow.FONT_TYPES);
        try { page.startActivityForResult(picker, SettingsActivity.PICK_EMOJI_FONT); }
        catch (android.content.ActivityNotFoundException missing) { page.feedback(page.text.get("font_file_no_picker"), Toast.LENGTH_LONG); }
        catch (RuntimeException error) { page.feedback(page.text.get("font_file_picker_failed"), Toast.LENGTH_LONG); }
    }

    /** The picker's answer. Cancelled says nothing; only a provider's grant is read, never a path with Messenger's own access. */
    void fontResult(int result, Intent data) {
        if (result != android.app.Activity.RESULT_OK || data == null || data.getData() == null) return;
        if (!"content".equals(data.getData().getScheme())) {
            page.feedback(page.text.get("font_file_unreadable"), Toast.LENGTH_LONG);
            return;
        }
        if (job != null || removing) {
            page.feedback(page.text.get("font_file_busy"), Toast.LENGTH_LONG);
            return;
        }
        Job started = new Job(page.getApplicationContext(), data.getData(), page.text);
        job = started;
        refresh();
        started.handler.postDelayed(started.deadline, Math.max(1, copyTimeoutMillis));
        try {
            started.worker.start();
        } catch (RuntimeException | OutOfMemoryError error) {
            android.util.Log.w("HushMessenger", "Can't start the emoji font copy: " + error.getClass().getSimpleName());
            started.handler.removeCallbacks(started.deadline);
            job = null;
            refresh();
            page.feedback(page.text.get("font_file_not_saved"), Toast.LENGTH_LONG);
        }
    }

    /**
     * Back to the phone's emoji: the name goes first, so it never points at a deleted file, then the copy. Runs on the
     * font save thread under FontFile.LOCK, the way Use your own font removes its copy.
     */
    private void remove() {
        if (job != null || removing) return;
        Context app = page.getApplicationContext();
        android.content.SharedPreferences prefs = Settings.preferences;
        SettingsText text = page.text;
        android.os.Handler main = new android.os.Handler(android.os.Looper.getMainLooper());
        removing = true;
        refresh();
        try {
            FontFileRow.FONT_WRITES.execute(() -> {
                boolean gone = false;
                try {
                    java.io.File copy = OwnEmojiFont.file(app);
                    synchronized (FontFile.LOCK) {
                        gone = OwnFont.save(prefs, OwnEmojiFont.NAME_KEY, "");
                        if (gone && copy.exists() && !copy.delete())
                            android.util.Log.i("HushMessenger", "The emoji font copy couldn't be removed");
                    }
                } catch (RuntimeException failure) {
                    android.util.Log.w("HushMessenger", "Can't remove the emoji font: " + failure.getClass().getSimpleName());
                }
                boolean removed = gone;
                main.post(() -> {
                    removing = false;
                    say(app, text.get(removed ? "emoji_font_removed" : "emoji_font_remove_failed"));
                });
            });
        } catch (java.util.concurrent.RejectedExecutionException refused) {
            removing = false;
            refresh();
            page.feedback(text.get("emoji_font_remove_failed"), Toast.LENGTH_LONG);
        }
    }

    private static EmojiFontRow shownRow() {
        EmojiFontRow row = shown.get();
        return row != null && row.page.isDestroyed() ? null : row;
    }

    /** On the shown page when there is one, or a toast of its own once settings have closed. */
    private static void say(Context app, String message) {
        EmojiFontRow row = shownRow();
        if (row != null) {
            row.refresh();
            row.page.feedback(message, Toast.LENGTH_LONG);
            return;
        }
        if (SettingsActivity.toast != null) SettingsActivity.toast.cancel();
        SettingsActivity.toast = Toast.makeText(app, message, Toast.LENGTH_LONG);
        SettingsActivity.toast.show();
    }

    /** What a refused file says. The emoji keep the font they had. */
    static String refusal(SettingsText text, FontFile.Refusal reason, boolean noEmoji) {
        switch (reason) {
            case NOT_A_FONT: return text.get("font_file_not_font");
            case TOO_LARGE: return text.get("emoji_font_too_large", OwnEmojiFont.MAX_MEGABYTES);
            case WONT_LOAD: return text.get(noEmoji ? "emoji_font_no_emoji" : "font_file_wont_load");
            case NOT_SAVED: return text.get("font_file_not_saved");
            default: return text.get("font_file_unreadable");
        }
    }

    /**
     * A picked font file's copy on a thread of its own. The copy moves in only from RUNNING, and the deadline ends
     * RUNNING, so a copy that was given up on never replaces the emoji font.
     */
    private static final class Job implements Runnable {
        static final int RUNNING = 0, SAVING = 1, GIVEN_UP = 2;
        final java.util.concurrent.atomic.AtomicInteger state = new java.util.concurrent.atomic.AtomicInteger(RUNNING);
        final android.os.Handler handler = new android.os.Handler(android.os.Looper.getMainLooper());
        final Runnable deadline = this::giveUp;
        final Context app;
        final android.net.Uri uri;
        final SettingsText words;
        final Thread worker;

        Job(Context app, android.net.Uri uri, SettingsText words) {
            this.app = app;
            this.uri = uri;
            this.words = words;
            worker = new Thread(this, "HushMessengerEmojiFontCopy");
            worker.setDaemon(true);
        }

        @Override public void run() {
            String message = words.get("font_file_not_saved");
            try {
                message = copy();
            } catch (RuntimeException | OutOfMemoryError | LinkageError error) {
                android.util.Log.e("HushMessenger", "Can't copy the emoji font: " + error.getClass().getSimpleName());
            } finally {
                boolean givenUp = state.get() == GIVEN_UP;
                String said = message;
                handler.post(() -> {
                    handler.removeCallbacks(deadline);
                    if (job == this) job = null;
                    // A copy given up on said so then, and changed nothing after.
                    if (givenUp) {
                        EmojiFontRow row = shownRow();
                        if (row != null) row.refresh();
                    } else say(app, said);
                });
            }
        }

        /** Use your own font's copy, with the emoji check and limit, and the name saved under FontFile.LOCK. */
        private String copy() {
            android.content.SharedPreferences prefs = Settings.preferences;
            String name = FontFileRow.fontName(app, uri);
            boolean[] noEmoji = new boolean[1];
            try {
                java.io.InputStream input;
                try {
                    input = app.getContentResolver().openInputStream(uri);
                } catch (java.io.IOException | RuntimeException error) {
                    // The class only: a provider's message can carry the document's name or address.
                    throw new FontFile.Refused(FontFile.Refusal.UNREADABLE, error.getClass().getSimpleName());
                }
                FontFile.copy(input, OwnEmojiFont.file(app), OwnEmojiFont.check(noEmoji), new FontFile.Choice() {
                    private boolean wrote;
                    private Object before;

                    @Override public boolean save() {
                        if (!state.compareAndSet(RUNNING, SAVING)) return false;
                        before = prefs.getAll().get(OwnEmojiFont.NAME_KEY);
                        wrote = true;
                        return prefs.edit().putString(OwnEmojiFont.NAME_KEY, name).commit();
                    }

                    @Override public void undo() {
                        if (wrote) OwnFont.restore(prefs, OwnEmojiFont.NAME_KEY, before);
                    }
                }, OwnEmojiFont.MAX_BYTES);
                return words.get("emoji_font_saved");
            } catch (FontFile.Refused refused) {
                android.util.Log.w("HushMessenger", "Emoji font not taken: " + refused.reason + (noEmoji[0] ? ", no emoji" : ""));
                return refusal(words, refused.reason, noEmoji[0]);
            }
        }

        /** The deadline, on the main thread. A copy already moving in finishes and says how it went. */
        void giveUp() {
            if (!state.compareAndSet(RUNNING, GIVEN_UP)) return;
            if (job == this) job = null;
            worker.interrupt();
            say(app, words.get("font_file_timeout"));
        }
    }
}
